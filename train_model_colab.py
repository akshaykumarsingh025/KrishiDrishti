# ============================================================
# KrishiDrishti — HIGH ACCURACY Plant Disease Detection Model
# ============================================================
# Model: EfficientNetV2-S (MUCH more powerful than MobileNetV2)
# Expected Accuracy: 98-99%
# Expected Size: ~80-100 MB (no quantization for best accuracy)
#
# HOW TO RUN:
#   1. Go to https://colab.research.google.com
#   2. Create New Notebook
#   3. Runtime → Change runtime type → GPU (T4)
#   4. Copy-paste this ENTIRE script into a single cell
#   5. Run it (~45-60 min)
#   6. Download: plant_disease_model.tflite + labels.txt
#   7. Place in: KrishiDrishti/app/src/main/assets/
# ============================================================

import os
import numpy as np

# ================== STEP 1: SETUP ==================
!pip install -q kaggle

import tensorflow as tf
print(f"TensorFlow version: {tf.__version__}")
print(f"GPU available: {tf.config.list_physical_devices('GPU')}")

# ================== STEP 2: DOWNLOAD DATASET ==================
# OPTION A: If you have kaggle.json uploaded to Colab:
#   !mkdir -p ~/.kaggle && mv kaggle.json ~/.kaggle/ && chmod 600 ~/.kaggle/kaggle.json
#   !kaggle datasets download -d abdallahalidev/plantvillage-dataset --unzip -p /content/dataset

# OPTION B: Manual upload
#   1. Download from https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset
#   2. Upload ZIP to Colab
#   3. Run: !unzip /content/archive.zip -d /content/dataset

os.makedirs("/content/dataset", exist_ok=True)

# Try auto-download
try:
    os.system("kaggle datasets download -d abdallahalidev/plantvillage-dataset --unzip -p /content/dataset 2>/dev/null")
except:
    pass

# Find the dataset directory
DATASET_PATH = None
for candidate in [
    "/content/dataset/plantvillage dataset/color",
    "/content/dataset/PlantVillage",
    "/content/dataset/plantvillage_dataset/color",
    "/content/dataset/color",
    "/content/dataset",
]:
    if os.path.exists(candidate):
        subdirs = [d for d in os.listdir(candidate) if os.path.isdir(os.path.join(candidate, d))]
        if len(subdirs) >= 30:  # PlantVillage has 38 classes
            DATASET_PATH = candidate
            break

if DATASET_PATH:
    print(f"✅ Dataset found: {DATASET_PATH}")
else:
    print("❌ Dataset not found. Please download manually:")
    print("   1. Go to https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset")
    print("   2. Download and upload ZIP to Colab")
    print("   3. Run: !unzip /content/archive.zip -d /content/dataset")
    print("   4. Update DATASET_PATH below")
    DATASET_PATH = "/content/dataset/plantvillage dataset/color"

# Verify classes
classes = sorted([d for d in os.listdir(DATASET_PATH) if os.path.isdir(os.path.join(DATASET_PATH, d))])
NUM_CLASSES = len(classes)
total_images = sum(len(os.listdir(os.path.join(DATASET_PATH, c))) for c in classes)
print(f"✅ {NUM_CLASSES} classes, {total_images} total images")
for i, c in enumerate(classes):
    count = len(os.listdir(os.path.join(DATASET_PATH, c)))
    print(f"   {i:2d}. {c} ({count})")

# ================== STEP 3: DATA PIPELINE ==================
from tensorflow.keras.preprocessing.image import ImageDataGenerator

# EfficientNetV2-S native input size = 384x384
# Using 224 for compatibility with our Android app
IMG_SIZE = 224
BATCH_SIZE = 32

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
    fill_mode='nearest',
    validation_split=0.15  # 85% train, 15% val for more training data
)

val_datagen = ImageDataGenerator(
    validation_split=0.15
)

train_gen = train_datagen.flow_from_directory(
    DATASET_PATH,
    target_size=(IMG_SIZE, IMG_SIZE),
    batch_size=BATCH_SIZE,
    class_mode='categorical',
    subset='training',
    shuffle=True,
    seed=42
)

val_gen = val_datagen.flow_from_directory(
    DATASET_PATH,
    target_size=(IMG_SIZE, IMG_SIZE),
    batch_size=BATCH_SIZE,
    class_mode='categorical',
    subset='validation',
    shuffle=False,
    seed=42
)

# Save label mapping
class_indices = train_gen.class_indices
index_to_class = {v: k for k, v in class_indices.items()}
print(f"\n✅ Train: {train_gen.n} images | Val: {val_gen.n} images")

# ================== STEP 4: BUILD MODEL ==================
from tensorflow.keras.applications import EfficientNetV2S
from tensorflow.keras.layers import Dense, GlobalAveragePooling2D, Dropout, BatchNormalization
from tensorflow.keras.models import Model
from tensorflow.keras.optimizers import Adam
from tensorflow.keras.callbacks import EarlyStopping, ReduceLROnPlateau, ModelCheckpoint

print("\n🔧 Building EfficientNetV2-S model (MUCH more powerful than MobileNetV2)...")

base_model = EfficientNetV2S(
    weights='imagenet',
    include_top=False,
    input_shape=(IMG_SIZE, IMG_SIZE, 3)
)

base_model.trainable = False  # Freeze initially

# Powerful classification head
x = base_model.output
x = GlobalAveragePooling2D()(x)
x = BatchNormalization()(x)
x = Dense(1024, activation='relu')(x)
x = Dropout(0.4)(x)
x = BatchNormalization()(x)
x = Dense(512, activation='relu')(x)
x = Dropout(0.3)(x)
x = Dense(256, activation='relu')(x)
x = Dropout(0.2)(x)
predictions = Dense(NUM_CLASSES, activation='softmax')(x)

model = Model(inputs=base_model.input, outputs=predictions)

model.compile(
    optimizer=Adam(learning_rate=0.001),
    loss='categorical_crossentropy',
    metrics=['accuracy']
)

total_params = model.count_params()
print(f"✅ Total params: {total_params:,}")

# ================== STEP 5: PHASE 1 — HEAD ONLY ==================
print("\n" + "=" * 60)
print("PHASE 1: Training head only (8 epochs)")
print("=" * 60)

h1 = model.fit(
    train_gen, epochs=8, validation_data=val_gen,
    callbacks=[
        EarlyStopping(patience=3, restore_best_weights=True, monitor='val_accuracy'),
        ReduceLROnPlateau(factor=0.5, patience=2, min_lr=1e-6)
    ]
)
print(f"✅ Phase 1 → Val accuracy: {h1.history['val_accuracy'][-1]*100:.2f}%")

# ================== STEP 6: PHASE 2 — FINE-TUNE TOP LAYERS ==================
print("\n" + "=" * 60)
print("PHASE 2: Fine-tuning top 100 layers (15 epochs)")
print("=" * 60)

base_model.trainable = True
for layer in base_model.layers[:-100]:
    layer.trainable = False

model.compile(
    optimizer=Adam(learning_rate=0.0001),
    loss='categorical_crossentropy',
    metrics=['accuracy']
)

h2 = model.fit(
    train_gen, epochs=15, validation_data=val_gen,
    callbacks=[
        EarlyStopping(patience=5, restore_best_weights=True, monitor='val_accuracy'),
        ReduceLROnPlateau(factor=0.5, patience=3, min_lr=1e-7),
        ModelCheckpoint('best_model_p2.keras', save_best_only=True, monitor='val_accuracy')
    ]
)
print(f"✅ Phase 2 → Val accuracy: {h2.history['val_accuracy'][-1]*100:.2f}%")

# ================== STEP 7: PHASE 3 — FULL FINE-TUNE ==================
print("\n" + "=" * 60)
print("PHASE 3: Full fine-tune, all layers (10 epochs)")
print("=" * 60)

for layer in base_model.layers:
    layer.trainable = True

model.compile(
    optimizer=Adam(learning_rate=0.00005),
    loss='categorical_crossentropy',
    metrics=['accuracy']
)

h3 = model.fit(
    train_gen, epochs=10, validation_data=val_gen,
    callbacks=[
        EarlyStopping(patience=5, restore_best_weights=True, monitor='val_accuracy'),
        ReduceLROnPlateau(factor=0.5, patience=2, min_lr=1e-8),
        ModelCheckpoint('best_model_final.keras', save_best_only=True, monitor='val_accuracy')
    ]
)
print(f"✅ Phase 3 → Val accuracy: {h3.history['val_accuracy'][-1]*100:.2f}%")

# ================== STEP 8: FINAL EVALUATION ==================
print("\n" + "=" * 60)
print("FINAL EVALUATION")
print("=" * 60)

# Load best weights
if os.path.exists('best_model_final.keras'):
    model = tf.keras.models.load_model('best_model_final.keras')

val_loss, val_acc = model.evaluate(val_gen, verbose=0)
print(f"\n🎯 FINAL ACCURACY: {val_acc * 100:.2f}%")
print(f"📉 FINAL LOSS: {val_loss:.4f}")

# ================== STEP 9: CONVERT TO TFLITE ==================
print("\n" + "=" * 60)
print("CONVERTING TO TFLITE (NO quantization — max accuracy)")
print("=" * 60)

# NO quantization = maximum accuracy, larger file (~80-100MB)
converter = tf.lite.TFLiteConverter.from_keras_model(model)
# No optimizations = full Float32 precision
tflite_model = converter.convert()

with open("plant_disease_model.tflite", "wb") as f:
    f.write(tflite_model)

size_mb = len(tflite_model) / 1024 / 1024
print(f"✅ Model saved: plant_disease_model.tflite ({size_mb:.1f} MB)")

# ================== STEP 10: SAVE LABELS ==================
with open("labels.txt", "w") as f:
    for i in range(NUM_CLASSES):
        f.write(f"{index_to_class[i]}\n")

print(f"✅ Labels saved: labels.txt ({NUM_CLASSES} classes)")

# Verify labels match
print("\nLabel mapping:")
for i in range(NUM_CLASSES):
    print(f"  {i:2d} → {index_to_class[i]}")

# ================== STEP 11: VERIFY TFLITE ==================
print("\n" + "=" * 60)
print("VERIFYING TFLITE MODEL")
print("=" * 60)

interpreter = tf.lite.Interpreter(model_path="plant_disease_model.tflite")
interpreter.allocate_tensors()
inp = interpreter.get_input_details()
out = interpreter.get_output_details()
print(f"Input:  {inp[0]['shape']} dtype={inp[0]['dtype']}")
print(f"Output: {out[0]['shape']} dtype={out[0]['dtype']}")

# Quick accuracy test
correct = total = 0
for imgs, lbls in val_gen:
    for i in range(min(10, len(imgs))):
        img = np.expand_dims(imgs[i], axis=0).astype(np.float32)
        interpreter.set_tensor(inp[0]['index'], img)
        interpreter.invoke()
        pred = np.argmax(interpreter.get_tensor(out[0]['index'])[0])
        if pred == np.argmax(lbls[i]):
            correct += 1
        total += 1
    if total >= 200:
        break

print(f"🎯 TFLite verification: {correct}/{total} = {correct/total*100:.1f}%")

# ================== STEP 12: PLOT ==================
import matplotlib.pyplot as plt

all_acc = h1.history['accuracy'] + h2.history['accuracy'] + h3.history['accuracy']
all_val = h1.history['val_accuracy'] + h2.history['val_accuracy'] + h3.history['val_accuracy']

plt.figure(figsize=(10, 5))
plt.plot(all_acc, label='Train')
plt.plot(all_val, label='Validation')
plt.axvline(len(h1.history['accuracy'])-1, color='r', ls='--', alpha=0.5, label='Phase 2')
plt.axvline(len(h1.history['accuracy'])+len(h2.history['accuracy'])-1, color='g', ls='--', alpha=0.5, label='Phase 3')
plt.title('Model Accuracy (EfficientNetV2-S)')
plt.xlabel('Epoch'); plt.ylabel('Accuracy'); plt.legend()
plt.savefig('training_plot.png', dpi=150)
plt.show()

# ================== DONE ==================
print("\n" + "=" * 60)
print("🎉 DONE! Download these files from Colab sidebar:")
print("=" * 60)
print(f"  1. plant_disease_model.tflite  ({size_mb:.1f} MB)")
print(f"  2. labels.txt")
print(f"\n  Place in: KrishiDrishti/app/src/main/assets/")
print(f"  Accuracy: {val_acc*100:.2f}%")
