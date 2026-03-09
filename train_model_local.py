# ============================================================
# KrishiDrishti — LOCAL Machine Training Script
# ============================================================
# Model: EfficientNetV2-S (High-accuracy plant disease detection)
# Expected Accuracy: 98-99%
# Expected Size: ~80-100 MB (no quantization for max accuracy)
#
# PREREQUISITES:
#   pip install tensorflow matplotlib numpy
#
# DATASET SETUP:
#   1. Download from https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset
#   2. Extract so you have a folder with 38 subdirectories (one per class)
#   3. Pass the path via --dataset argument
#
# HOW TO RUN:
#   python train_model_local.py --dataset "D:\path\to\plantvillage\color"
#
# OPTIONAL ARGUMENTS:
#   --output      Output directory for model files (default: ./output)
#   --epochs      Max epochs per phase [head, finetune, full] (default: 8 15 10)
#   --batch-size  Batch size (default: 16, use 8 if you run out of memory)
#   --img-size    Image size (default: 224)
#   --gpu-memory  GPU memory limit in MB (default: auto, set if OOM errors)
#   --cpu-only    Force CPU training (slower but always works)
#   --resume      Resume from a saved checkpoint
#
# OUTPUT:
#   output/plant_disease_model.tflite  — Deploy to Android app
#   output/labels.txt                  — Class labels
#   output/training_plot.png           — Accuracy curves
#   output/best_model_final.keras      — Full Keras model (for future fine-tuning)
#
# PLACE OUTPUT IN: KrishiDrishti/app/src/main/assets/
# ============================================================

import os
import sys
import argparse
import time
import numpy as np


def setup_gpu(gpu_memory_limit=None, cpu_only=False):
    """Configure GPU/CPU for training."""
    import tensorflow as tf

    if cpu_only:
        os.environ["CUDA_VISIBLE_DEVICES"] = "-1"
        print("⚙️  Forced CPU-only mode")
        return

    gpus = tf.config.list_physical_devices("GPU")
    # Also check for DirectML devices (Windows native GPU support)
    dml_devices = tf.config.list_physical_devices("DML") if hasattr(tf.config, "list_physical_devices") else []

    if gpus:
        try:
            for gpu in gpus:
                if gpu_memory_limit:
                    tf.config.set_logical_device_configuration(
                        gpu,
                        [tf.config.LogicalDeviceConfiguration(
                            memory_limit=gpu_memory_limit
                        )],
                    )
                    print(f"⚙️  GPU memory limited to {gpu_memory_limit} MB")
                else:
                    tf.config.experimental.set_memory_growth(gpu, True)
                    print("⚙️  GPU memory growth enabled")
            print(f"✅ CUDA GPU detected: {gpus}")
        except RuntimeError as e:
            print(f"⚠️  GPU config error: {e}")
    elif dml_devices:
        print(f"✅ DirectML GPU detected: {dml_devices}")
        print("   Using tensorflow-directml-plugin for GPU acceleration")
    else:
        print("❌ CRITICAL: No GPU detected! The script is set to run STRICTLY on GPU.")
        print("   To fix this on native Windows, install the DirectML plugin:")
        print("     pip install tensorflow-directml-plugin")
        print("   Then re-run this script.")
        sys.exit(1)


def find_dataset(dataset_path):
    """Locate the dataset directory containing class subdirectories."""
    if not os.path.exists(dataset_path):
        return None

    # Check if this directory itself has class subdirectories
    subdirs = [
        d for d in os.listdir(dataset_path)
        if os.path.isdir(os.path.join(dataset_path, d))
    ]
    if len(subdirs) >= 30:
        return dataset_path

    # Common nested structures from Kaggle downloads
    candidates = [
        os.path.join(dataset_path, "plantvillage dataset", "color"),
        os.path.join(dataset_path, "PlantVillage"),
        os.path.join(dataset_path, "plantvillage_dataset", "color"),
        os.path.join(dataset_path, "color"),
    ]
    for candidate in candidates:
        if os.path.exists(candidate):
            sub = [
                d for d in os.listdir(candidate)
                if os.path.isdir(os.path.join(candidate, d))
            ]
            if len(sub) >= 30:
                return candidate

    return None


def create_data_generators(dataset_path, img_size, batch_size):
    """Create train and validation data generators with augmentation."""
    from tensorflow.keras.preprocessing.image import ImageDataGenerator

    # EfficientNetV2S has include_preprocessing=True by default,
    # so it expects RAW [0, 255] pixel values — do NOT rescale here!
    # Aggressive augmentation for real-world robustness
    train_datagen = ImageDataGenerator(
        rotation_range=40,
        width_shift_range=0.25,
        height_shift_range=0.25,
        shear_range=0.2,
        zoom_range=0.3,
        horizontal_flip=True,
        brightness_range=[0.7, 1.3],
        channel_shift_range=30,
        fill_mode="nearest",
        validation_split=0.15,
    )

    val_datagen = ImageDataGenerator(
        validation_split=0.15,
    )

    train_gen = train_datagen.flow_from_directory(
        dataset_path,
        target_size=(img_size, img_size),
        batch_size=batch_size,
        class_mode="categorical",
        subset="training",
        shuffle=True,
        seed=42,
    )

    val_gen = val_datagen.flow_from_directory(
        dataset_path,
        target_size=(img_size, img_size),
        batch_size=batch_size,
        class_mode="categorical",
        subset="validation",
        shuffle=False,
        seed=42,
    )

    return train_gen, val_gen


def build_model(num_classes, img_size):
    """Build EfficientNetV2-S with custom classification head."""
    from tensorflow.keras.applications import EfficientNetV2S
    from tensorflow.keras.layers import (
        Dense, GlobalAveragePooling2D, Dropout, BatchNormalization,
    )
    from tensorflow.keras.models import Model
    from tensorflow.keras.optimizers import Adam

    print("\n🔧 Building EfficientNetV2-S model...")

    base_model = EfficientNetV2S(
        weights="imagenet",
        include_top=False,
        input_shape=(img_size, img_size, 3),
    )
    base_model.trainable = False  # Freeze initially

    # Powerful classification head
    x = base_model.output
    x = GlobalAveragePooling2D()(x)
    x = BatchNormalization()(x)
    x = Dense(1024, activation="relu")(x)
    x = Dropout(0.4)(x)
    x = BatchNormalization()(x)
    x = Dense(512, activation="relu")(x)
    x = Dropout(0.3)(x)
    x = Dense(256, activation="relu")(x)
    x = Dropout(0.2)(x)
    predictions = Dense(num_classes, activation="softmax")(x)

    model = Model(inputs=base_model.input, outputs=predictions)
    model.compile(
        optimizer=Adam(learning_rate=0.001),
        loss="categorical_crossentropy",
        metrics=["accuracy"],
    )

    total_params = model.count_params()
    print(f"✅ Total params: {total_params:,}")

    return model, base_model


def train_phase(model, train_gen, val_gen, phase_name, epochs, callbacks):
    """Run a training phase and return the history."""
    print(f"\n{'=' * 60}")
    print(f"  {phase_name}")
    print(f"{'=' * 60}")

    start = time.time()
    history = model.fit(
        train_gen,
        epochs=epochs,
        validation_data=val_gen,
        callbacks=callbacks,
    )
    elapsed = time.time() - start

    best_val_acc = max(history.history["val_accuracy"]) * 100
    print(f"✅ {phase_name} → Best val accuracy: {best_val_acc:.2f}%  ({elapsed / 60:.1f} min)")

    return history


def convert_to_tflite(model, output_dir):
    """Convert Keras model to TFLite (full float32 for max accuracy)."""
    import tensorflow as tf

    print(f"\n{'=' * 60}")
    print("  CONVERTING TO TFLITE (full Float32 — max accuracy)")
    print(f"{'=' * 60}")

    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    tflite_model = converter.convert()

    tflite_path = os.path.join(output_dir, "plant_disease_model.tflite")
    with open(tflite_path, "wb") as f:
        f.write(tflite_model)

    size_mb = len(tflite_model) / 1024 / 1024
    print(f"✅ Model saved: {tflite_path} ({size_mb:.1f} MB)")

    return tflite_path, size_mb


def verify_tflite(tflite_path, val_gen):
    """Run a quick accuracy check on the TFLite model."""
    import tensorflow as tf

    print(f"\n{'=' * 60}")
    print("  VERIFYING TFLITE MODEL")
    print(f"{'=' * 60}")

    interpreter = tf.lite.Interpreter(model_path=tflite_path)
    interpreter.allocate_tensors()
    inp = interpreter.get_input_details()
    out = interpreter.get_output_details()

    print(f"  Input:  {inp[0]['shape']} dtype={inp[0]['dtype']}")
    print(f"  Output: {out[0]['shape']} dtype={out[0]['dtype']}")

    correct = total = 0
    for imgs, lbls in val_gen:
        for i in range(min(10, len(imgs))):
            img = np.expand_dims(imgs[i], axis=0).astype(np.float32)
            interpreter.set_tensor(inp[0]["index"], img)
            interpreter.invoke()
            pred = np.argmax(interpreter.get_tensor(out[0]["index"])[0])
            if pred == np.argmax(lbls[i]):
                correct += 1
            total += 1
        if total >= 200:
            break

    acc = correct / total * 100 if total > 0 else 0
    print(f"🎯 TFLite verification: {correct}/{total} = {acc:.1f}%")
    return acc


def save_labels(class_indices, output_dir):
    """Save class labels ordered by index."""
    index_to_class = {v: k for k, v in class_indices.items()}
    num_classes = len(index_to_class)
    labels_path = os.path.join(output_dir, "labels.txt")

    with open(labels_path, "w") as f:
        for i in range(num_classes):
            f.write(f"{index_to_class[i]}\n")

    print(f"✅ Labels saved: {labels_path} ({num_classes} classes)")

    print("\nLabel mapping:")
    for i in range(num_classes):
        print(f"  {i:2d} → {index_to_class[i]}")

    return labels_path


def plot_training(histories, output_dir):
    """Plot training curves across all phases."""
    import matplotlib
    matplotlib.use("Agg")  # Non-interactive backend for headless systems
    import matplotlib.pyplot as plt

    all_acc, all_val = [], []
    phase_boundaries = []
    for h in histories:
        all_acc.extend(h.history["accuracy"])
        all_val.extend(h.history["val_accuracy"])
        phase_boundaries.append(len(all_acc) - 1)

    plt.figure(figsize=(12, 6))
    plt.plot(all_acc, label="Train Accuracy", linewidth=2)
    plt.plot(all_val, label="Validation Accuracy", linewidth=2)

    colors = ["r", "g", "b"]
    labels = ["Phase 2 Start", "Phase 3 Start", "End"]
    for i, boundary in enumerate(phase_boundaries[:-1]):
        plt.axvline(
            boundary, color=colors[i], ls="--", alpha=0.5,
            label=labels[i],
        )

    plt.title("KrishiDrishti — Model Accuracy (EfficientNetV2-S)", fontsize=14)
    plt.xlabel("Epoch")
    plt.ylabel("Accuracy")
    plt.legend()
    plt.grid(True, alpha=0.3)
    plt.tight_layout()

    plot_path = os.path.join(output_dir, "training_plot.png")
    plt.savefig(plot_path, dpi=150)
    print(f"✅ Training plot saved: {plot_path}")
    plt.close()


def main():
    parser = argparse.ArgumentParser(
        description="KrishiDrishti — Train plant disease detection model locally",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python train_model_local.py --dataset "D:\\Datasets\\PlantVillage\\color"
  python train_model_local.py --dataset ./dataset --batch-size 8 --cpu-only
  python train_model_local.py --dataset ./dataset --gpu-memory 4096
  python train_model_local.py --dataset ./dataset --resume output/best_model_p2.keras
        """,
    )
    parser.add_argument(
        "--dataset", default=r"D:\Software\Projects\KrishiDrishti\dataset\plantvillage dataset\color",
        help="Path to dataset folder (should contain 38 class subdirectories)",
    )
    parser.add_argument(
        "--output", default="./output",
        help="Output directory for model files (default: ./output)",
    )
    parser.add_argument(
        "--epochs", nargs=3, type=int, default=[8, 15, 10],
        metavar=("HEAD", "FINETUNE", "FULL"),
        help="Max epochs for each phase (default: 8 15 10)",
    )
    parser.add_argument(
        "--batch-size", type=int, default=16,
        help="Batch size — reduce to 8 or 4 if you get OOM errors (default: 16)",
    )
    parser.add_argument(
        "--img-size", type=int, default=224,
        help="Image input size (default: 224)",
    )
    parser.add_argument(
        "--gpu-memory", type=int, default=None,
        help="GPU memory limit in MB (default: auto)",
    )
    parser.add_argument(
        "--cpu-only", action="store_true",
        help="Force CPU-only training (much slower)",
    )
    parser.add_argument(
        "--resume", type=str, default=None,
        help="Path to a .keras checkpoint to resume training from",
    )

    args = parser.parse_args()

    # ==================== BANNER ====================
    print("=" * 60)
    print("  KrishiDrishti — Local Model Training")
    print("  Model: EfficientNetV2-S | Target: 98-99% accuracy")
    print("=" * 60)
    print(f"  Dataset:    {args.dataset}")
    print(f"  Output:     {args.output}")
    print(f"  Batch size: {args.batch_size}")
    print(f"  Image size: {args.img_size}")
    print(f"  Epochs:     Phase1={args.epochs[0]}, Phase2={args.epochs[1]}, Phase3={args.epochs[2]}")
    print(f"  CPU only:   {args.cpu_only}")
    if args.resume:
        print(f"  Resume from: {args.resume}")
    print("=" * 60)

    # ==================== GPU SETUP ====================
    setup_gpu(gpu_memory_limit=args.gpu_memory, cpu_only=args.cpu_only)

    import tensorflow as tf
    print(f"\nTensorFlow version: {tf.__version__}")
    print(f"GPU devices: {tf.config.list_physical_devices('GPU')}")

    # ==================== FIND DATASET ====================
    dataset_path = find_dataset(args.dataset)
    if not dataset_path:
        print(f"\n❌ Dataset not found at: {args.dataset}")
        print("   Make sure the path contains subdirectories like:")
        print("     Apple___Apple_scab/")
        print("     Apple___Black_rot/")
        print("     Corn_(maize)___Cercospora_leaf_spot/")
        print("     ... (38 class folders total)")
        print("\n   Download from: https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset")
        sys.exit(1)

    # List classes
    classes = sorted([
        d for d in os.listdir(dataset_path)
        if os.path.isdir(os.path.join(dataset_path, d))
    ])
    num_classes = len(classes)
    total_images = sum(
        len(os.listdir(os.path.join(dataset_path, c))) for c in classes
    )
    print(f"\n✅ Dataset: {dataset_path}")
    print(f"✅ {num_classes} classes, {total_images:,} total images")
    for i, c in enumerate(classes):
        count = len(os.listdir(os.path.join(dataset_path, c)))
        print(f"   {i:2d}. {c} ({count})")

    # ==================== OUTPUT DIR ====================
    os.makedirs(args.output, exist_ok=True)

    # ==================== DATA GENERATORS ====================
    from tensorflow.keras.callbacks import (
        EarlyStopping, ReduceLROnPlateau, ModelCheckpoint,
    )
    from tensorflow.keras.optimizers import Adam

    train_gen, val_gen = create_data_generators(
        dataset_path, args.img_size, args.batch_size,
    )
    print(f"\n✅ Train: {train_gen.n:,} images | Val: {val_gen.n:,} images")

    # ==================== BUILD OR RESUME MODEL ====================
    if args.resume and os.path.exists(args.resume):
        print(f"\n📂 Loading model from checkpoint: {args.resume}")
        model = tf.keras.models.load_model(args.resume)
        base_model = model.layers[1]  # EfficientNetV2S is usually the 2nd layer
        print("✅ Model loaded from checkpoint")
    else:
        model, base_model = build_model(num_classes, args.img_size)

    overall_start = time.time()

    # ==================== PHASE 1: HEAD ONLY ====================
    p1_checkpoint = os.path.join(args.output, "best_model_p1.keras")
    h1 = train_phase(
        model, train_gen, val_gen,
        "PHASE 1: Training classification head only",
        epochs=args.epochs[0],
        callbacks=[
            EarlyStopping(patience=3, restore_best_weights=True, monitor="val_accuracy"),
            ReduceLROnPlateau(factor=0.5, patience=2, min_lr=1e-6),
            ModelCheckpoint(p1_checkpoint, save_best_only=True, monitor="val_accuracy"),
        ],
    )

    # ==================== PHASE 2: FINE-TUNE TOP LAYERS ====================
    print("\n⚙️  Unfreezing top 100 layers for fine-tuning...")
    base_model.trainable = True
    for layer in base_model.layers[:-100]:
        layer.trainable = False

    model.compile(
        optimizer=Adam(learning_rate=0.0001),
        loss="categorical_crossentropy",
        metrics=["accuracy"],
    )

    p2_checkpoint = os.path.join(args.output, "best_model_p2.keras")
    h2 = train_phase(
        model, train_gen, val_gen,
        "PHASE 2: Fine-tuning top 100 layers",
        epochs=args.epochs[1],
        callbacks=[
            EarlyStopping(patience=5, restore_best_weights=True, monitor="val_accuracy"),
            ReduceLROnPlateau(factor=0.5, patience=3, min_lr=1e-7),
            ModelCheckpoint(p2_checkpoint, save_best_only=True, monitor="val_accuracy"),
        ],
    )

    # ==================== PHASE 3: FULL FINE-TUNE ====================
    print("\n⚙️  Unfreezing ALL layers for full fine-tuning...")
    for layer in base_model.layers:
        layer.trainable = True

    model.compile(
        optimizer=Adam(learning_rate=0.00005),
        loss="categorical_crossentropy",
        metrics=["accuracy"],
    )

    final_checkpoint = os.path.join(args.output, "best_model_final.keras")
    h3 = train_phase(
        model, train_gen, val_gen,
        "PHASE 3: Full fine-tune (all layers)",
        epochs=args.epochs[2],
        callbacks=[
            EarlyStopping(patience=5, restore_best_weights=True, monitor="val_accuracy"),
            ReduceLROnPlateau(factor=0.5, patience=2, min_lr=1e-8),
            ModelCheckpoint(final_checkpoint, save_best_only=True, monitor="val_accuracy"),
        ],
    )

    total_time = time.time() - overall_start

    # ==================== LOAD BEST MODEL ====================
    if os.path.exists(final_checkpoint):
        model = tf.keras.models.load_model(final_checkpoint)
        print("📂 Loaded best checkpoint for final evaluation")

    # ==================== FINAL EVALUATION ====================
    print(f"\n{'=' * 60}")
    print("  FINAL EVALUATION")
    print(f"{'=' * 60}")

    val_loss, val_acc = model.evaluate(val_gen, verbose=0)
    print(f"\n🎯 FINAL ACCURACY: {val_acc * 100:.2f}%")
    print(f"📉 FINAL LOSS:     {val_loss:.4f}")
    print(f"⏱️  TOTAL TIME:     {total_time / 60:.1f} minutes")

    # ==================== CONVERT TO TFLITE ====================
    tflite_path, size_mb = convert_to_tflite(model, args.output)

    # ==================== SAVE LABELS ====================
    save_labels(train_gen.class_indices, args.output)

    # ==================== VERIFY TFLITE ====================
    tflite_acc = verify_tflite(tflite_path, val_gen)

    # ==================== PLOT ====================
    plot_training([h1, h2, h3], args.output)

    # ==================== SUMMARY ====================
    print(f"\n{'=' * 60}")
    print("  🎉 TRAINING COMPLETE!")
    print(f"{'=' * 60}")
    print(f"  Model:       {tflite_path} ({size_mb:.1f} MB)")
    print(f"  Labels:      {os.path.join(args.output, 'labels.txt')}")
    print(f"  Checkpoint:  {final_checkpoint}")
    print(f"  Plot:        {os.path.join(args.output, 'training_plot.png')}")
    print(f"  Keras Acc:   {val_acc * 100:.2f}%")
    print(f"  TFLite Acc:  {tflite_acc:.1f}%")
    print(f"  Total Time:  {total_time / 60:.1f} minutes")
    print(f"\n  📱 Deploy to Android:")
    print(f"     Copy these to KrishiDrishti/app/src/main/assets/")
    print(f"       → {os.path.join(args.output, 'plant_disease_model.tflite')}")
    print(f"       → {os.path.join(args.output, 'labels.txt')}")
    print(f"{'=' * 60}")


if __name__ == "__main__":
    main()
