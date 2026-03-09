# KrishiDrishti — Crop Disease Detection & Smart Farming App

## Complete Implementation Plan (Zero Server, Zero Paid APIs)

---

## 1. APP OVERVIEW

**Name**: KrishiDrishti (कृषि दृष्टि — "Farm Vision")
**Tagline**: "Snap. Detect. Cure." — Instant crop disease detection in your language
**Platform**: Android (Kotlin, Jetpack Compose)
**Min SDK**: 24 (Android 7.0) — covers 95%+ of Indian Android devices
**Target SDK**: 35
**Architecture**: MVVM + Clean Architecture
**Offline**: 95% offline — only weather needs internet (free API)

---

## 2. CORE FEATURES (MVP)

| # | Feature | How It Works | Online/Offline |
|---|---------|-------------|----------------|
| 1 | **Crop Disease Detection** | Camera/gallery photo → TFLite model → disease name + confidence | 100% Offline |
| 2 | **Treatment Recommendations** | Local SQLite DB of 38 diseases → remedies, pesticides, organic alternatives | 100% Offline |
| 3 | **Crop Encyclopedia** | Browse 50+ crops, common diseases, symptoms, prevention tips | 100% Offline |
| 4 | **Weather Dashboard** | Current + 5-day forecast for farmer's location | Online (Free API) |
| 5 | **Soil Moisture Info** | Display soil moisture data for farmer's district | Online (Free Govt API) |
| 6 | **Scan History** | All previous scans saved with date, photo, result, treatment | 100% Offline |
| 7 | **Multi-language UI** | Hindi, English, Tamil, Telugu, Kannada, Marathi, Bengali, Gujarati | 100% Offline |
| 8 | **KCC FAQ Search** | Search through Kisan Call Centre Q&A database locally | 100% Offline |
| 9 | **Soil Health Analyzer** | Input soil test values (NPK, pH, EC) → get health score + recommendations | 100% Offline |
| 10 | **Fertilizer Calculator** | Select crop + soil type + field size → exact fertilizer dosage (rule-based) | 100% Offline |
| 11 | **Crop-Soil Compatibility** | Check which crops suit your soil type + district climate | 100% Offline |
| 12 | **Soil Moisture Tracker** | Real-time soil moisture at multiple depths + irrigation advisory | Online (Free API) |
| 13 | **Soil Health Card Lookup** | View govt Soil Health Card data for your farm/district | Online (Free Govt Portal) |

### V2 Features (Post-Launch)
- Community forum (Firebase free tier)
- Crop calendar and planting scheduler
- Mandi price lookup (free govt API)
- Soil test history with trend charts

---

## 3. TECH STACK (All Free/Open Source)

| Layer | Technology | Why | Cost |
|-------|-----------|-----|------|
| **Language** | Kotlin | Modern Android standard | Free |
| **UI** | Jetpack Compose + Material3 | Modern declarative UI | Free |
| **Architecture** | MVVM + Clean Architecture | Testable, maintainable | Free |
| **DI** | Hilt (Dagger) | Google's recommended DI | Free |
| **Local DB** | Room (SQLite) | Offline-first, typed queries | Free |
| **ML Inference** | TensorFlow Lite | On-device ML, optimized for mobile | Free |
| **Camera** | CameraX | Jetpack camera API, easy to use | Free |
| **Image Loading** | Coil | Kotlin-first, Compose native | Free |
| **Navigation** | Compose Navigation | Type-safe navigation | Free |
| **Networking** | Ktor Client | Lightweight, Kotlin-native HTTP | Free |
| **JSON** | Kotlinx Serialization | Kotlin-native, no reflection | Free |
| **Location** | Google Play Services Location | For weather API coordinates | Free |
| **Weather API** | Open-Meteo API | No API key, unlimited, free forever | Free |
| **Charts** | Vico | Compose-native charting | Free |
| **Analytics** | Firebase Analytics | Free tier (unlimited events) | Free |
| **Crash Reports** | Firebase Crashlytics | Free tier (unlimited) | Free |
| **Ads** | Google AdMob | Monetization (banner + interstitial) | Free (earns $) |
| **Build** | Gradle KTS | Standard Android build | Free |

---

## 4. ML MODEL — CROP DISEASE DETECTION

### 4.1 Primary Model: PlantVillage TFLite

**Dataset**: PlantVillage Dataset
- **Source**: https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset
- **Alternative**: https://github.com/spMohanty/PlantVillage-Dataset
- **Size**: 54,306 images
- **Classes**: 38 classes (14 crop species, 26 diseases + healthy)
- **Format**: 256x256 RGB JPG images

**Crops Covered** (all common in India):
```
Apple, Blueberry, Cherry, Corn (Maize), Grape, Orange, Peach,
Pepper (Bell), Potato, Raspberry, Soybean, Squash, Strawberry, Tomato
```

**Diseases Covered** (38 classes):
```
Apple___Apple_scab
Apple___Black_rot
Apple___Cedar_apple_rust
Apple___healthy
Blueberry___healthy
Cherry_(including_sour)___Powdery_mildew
Cherry_(including_sour)___healthy
Corn_(maize)___Cercospora_leaf_spot_Gray_leaf_spot
Corn_(maize)___Common_rust_
Corn_(maize)___Northern_Leaf_Blight
Corn_(maize)___healthy
Grape___Black_rot
Grape___Esca_(Black_Measles)
Grape___Leaf_blight_(Isariopsis_Leaf_Spot)
Grape___healthy
Orange___Haunglongbing_(Citrus_greening)
Peach___Bacterial_spot
Peach___healthy
Pepper,_bell___Bacterial_spot
Pepper,_bell___healthy
Potato___Early_blight
Potato___Late_blight
Potato___healthy
Raspberry___healthy
Soybean___healthy
Squash___Powdery_mildew
Strawberry___Leaf_scorch
Strawberry___healthy
Tomato___Bacterial_spot
Tomato___Early_blight
Tomato___Late_blight
Tomato___Leaf_Mold
Tomato___Septoria_leaf_spot
Tomato___Spider_mites Two-spotted_spider_mite
Tomato___Target_Spot
Tomato___Tomato_Yellow_Leaf_Curl_Virus
Tomato___Tomato_mosaic_virus
Tomato___healthy
```

### 4.2 Additional Indian Crops Model (Train Custom)

For crops NOT in PlantVillage (Rice, Wheat, Cotton, Sugarcane — major Indian crops), use these free datasets:

| Dataset | Source | Crops |
|---------|--------|-------|
| Rice Leaf Disease | https://www.kaggle.com/datasets/vbookshelf/rice-leaf-diseases | Rice (Brown Spot, Hispa, Leaf Blast) |
| Wheat Disease | https://www.kaggle.com/datasets/olyadgetch/wheat-leaf-dataset | Wheat rust, septoria |
| Cotton Disease | https://www.kaggle.com/datasets/janmejaybhoi/cotton-disease-dataset | Cotton leaf diseases |
| Indian Crop Disease | https://www.kaggle.com/datasets/aman2000jaiswal/indian-crop-disease-dataset | Multiple Indian crops |
| AI Kosh Agriculture | https://aikosh.indiaai.gov.in (search "Agriculture") | Various Indian crop data |

### 4.3 Model Training & Conversion Pipeline

**Option A — Use Pre-trained TFLite (Fastest)**:
```
Pre-trained PlantVillage models available at:
- https://www.kaggle.com/code/emmarex/plant-disease-detection-using-keras (train + export)
- https://github.com/e9t/plant-disease-classification-tflite
- TensorFlow Hub: search "plant disease" for ready TFLite models
```

**Option B — Train Your Own (Recommended for Indian crops)**:

```python
# train_model.py — Run in Google Colab (FREE GPU)
# Or use AI Kosh free GPU compute: https://aikosh.indiaai.gov.in

import tensorflow as tf
from tensorflow.keras.applications import MobileNetV2
from tensorflow.keras.layers import Dense, GlobalAveragePooling2D, Dropout
from tensorflow.keras.models import Model
from tensorflow.keras.preprocessing.image import ImageDataGenerator

# ============================================
# STEP 1: Load PlantVillage Dataset
# ============================================
# Upload dataset to Colab or mount Google Drive
DATASET_PATH = "/content/PlantVillage"  # or your path
IMG_SIZE = 224  # MobileNetV2 input size
BATCH_SIZE = 32
NUM_CLASSES = 38  # PlantVillage has 38 classes

# Data augmentation for better generalization
train_datagen = ImageDataGenerator(
    rescale=1./255,
    rotation_range=25,
    width_shift_range=0.2,
    height_shift_range=0.2,
    shear_range=0.2,
    zoom_range=0.2,
    horizontal_flip=True,
    fill_mode='nearest',
    validation_split=0.2
)

train_generator = train_datagen.flow_from_directory(
    DATASET_PATH,
    target_size=(IMG_SIZE, IMG_SIZE),
    batch_size=BATCH_SIZE,
    class_mode='categorical',
    subset='training'
)

val_generator = train_datagen.flow_from_directory(
    DATASET_PATH,
    target_size=(IMG_SIZE, IMG_SIZE),
    batch_size=BATCH_SIZE,
    class_mode='categorical',
    subset='validation'
)

# Save class indices mapping (IMPORTANT — needed in Android app)
import json
class_indices = train_generator.class_indices
# Reverse: index -> class name
index_to_class = {v: k for k, v in class_indices.items()}
with open("class_labels.json", "w") as f:
    json.dump(index_to_class, f, indent=2)

# ============================================
# STEP 2: Build Model (MobileNetV2 — optimized for mobile)
# ============================================
base_model = MobileNetV2(
    weights='imagenet',
    include_top=False,
    input_shape=(IMG_SIZE, IMG_SIZE, 3)
)

# Freeze base model layers
base_model.trainable = False

# Add classification head
x = base_model.output
x = GlobalAveragePooling2D()(x)
x = Dropout(0.3)(x)
x = Dense(256, activation='relu')(x)
x = Dropout(0.2)(x)
predictions = Dense(NUM_CLASSES, activation='softmax')(x)

model = Model(inputs=base_model.input, outputs=predictions)

model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=0.001),
    loss='categorical_crossentropy',
    metrics=['accuracy']
)

# ============================================
# STEP 3: Train
# ============================================
# Phase 1: Train only the head (5 epochs)
history = model.fit(
    train_generator,
    epochs=5,
    validation_data=val_generator
)

# Phase 2: Fine-tune last 30 layers of MobileNetV2
base_model.trainable = True
for layer in base_model.layers[:-30]:
    layer.trainable = False

model.compile(
    optimizer=tf.keras.optimizers.Adam(learning_rate=0.0001),
    loss='categorical_crossentropy',
    metrics=['accuracy']
)

history_fine = model.fit(
    train_generator,
    epochs=10,
    validation_data=val_generator
)

# Expected accuracy: ~96-98% on PlantVillage

# ============================================
# STEP 4: Convert to TFLite (for Android)
# ============================================
# Save Keras model first
model.save("plant_disease_model.h5")

# Convert to TFLite with quantization (smaller file)
converter = tf.lite.TFLiteConverter.from_keras_model(model)

# Post-training quantization — reduces model from ~14MB to ~3.5MB
converter.optimizations = [tf.lite.Optimize.DEFAULT]

# Optional: Full integer quantization for fastest inference
# converter.representative_dataset = representative_data_gen
# converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS_INT8]

tflite_model = converter.convert()

# Save TFLite model
with open("plant_disease_model.tflite", "wb") as f:
    f.write(tflite_model)

print(f"TFLite model size: {len(tflite_model) / 1024 / 1024:.2f} MB")
# Expected: ~3.5MB with quantization, ~14MB without

# ============================================
# STEP 5: Also export labels file
# ============================================
with open("labels.txt", "w") as f:
    for i in range(NUM_CLASSES):
        f.write(f"{index_to_class[i]}\n")

print("Done! Files to copy to Android app:")
print("  1. plant_disease_model.tflite -> app/src/main/assets/")
print("  2. labels.txt -> app/src/main/assets/")
print("  3. class_labels.json -> for reference")
```

### 4.4 Model Specs for Android

| Property | Value |
|----------|-------|
| Architecture | MobileNetV2 (transfer learning) |
| Input Size | 224 x 224 x 3 (RGB) |
| Output | 38 floats (softmax probabilities) |
| File Size | ~3.5 MB (quantized) / ~14 MB (float32) |
| Inference Time | ~50-100ms on mid-range phone |
| Accuracy | ~96-98% on PlantVillage test set |
| Format | .tflite |

---

## 5. FREE APIs USED

### 5.1 Weather API — Open-Meteo (NO API KEY, UNLIMITED, FREE)

```
Base URL: https://api.open-meteo.com/v1/forecast

Example Request:
GET https://api.open-meteo.com/v1/forecast?latitude=28.6139&longitude=77.209&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,weather_code&timezone=Asia/Kolkata&forecast_days=7

Features:
- Current weather (temp, humidity, wind, rain)
- 7-day forecast
- Hourly data
- NO API key required
- NO rate limits for reasonable usage
- NO payment ever
- Supports any lat/long on Earth

Docs: https://open-meteo.com/en/docs
```

### 5.2 Soil Moisture — Open-Meteo (Also Free)

```
GET https://api.open-meteo.com/v1/forecast?latitude=28.6139&longitude=77.209&hourly=soil_moisture_0_to_1cm,soil_moisture_1_to_3cm,soil_moisture_3_to_9cm,soil_temperature_0cm&timezone=Asia/Kolkata

Returns: soil moisture at multiple depths + soil temperature
Free, no key required.
```

### 5.3 Geocoding — Open-Meteo (Free)

```
GET https://geocoding-api.open-meteo.com/v1/search?name=Pune&count=5&language=en&format=json

Returns: city name, lat, long, country, state
Free, no key required.
```

### 5.4 Government APIs (Free, Open Data)

| API | URL | Data |
|-----|-----|------|
| Soil Health Card | https://soilhealth.dac.gov.in/ | Soil nutrient data by farm |
| data.gov.in Agriculture | https://data.gov.in/sector/Agriculture | Multiple agriculture datasets |
| Kisan Call Centre Data | https://data.gov.in (search "KCC") | Q&A transcripts for FAQ DB |
| IMD Weather | https://mausam.imd.gov.in/ | Indian weather data |
| Mandi Prices (V2) | https://data.gov.in/resource/current-daily-price-various-commodities-various-markets-mandi | Free daily mandi prices |

---

## 6. PROJECT STRUCTURE

```
KrishiDrishti/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── assets/
│   │   │   │   ├── plant_disease_model.tflite          # TFLite model (~3.5MB)
│   │   │   │   ├── labels.txt                           # 38 class labels
│   │   │   │   ├── disease_treatments.json              # Treatment DB (bundled)
│   │   │   │   ├── crop_encyclopedia.json               # Crop info DB (bundled)
│   │   │   │   └── kcc_faq.json                         # KCC Q&A database (bundled)
│   │   │   │
│   │   │   ├── java/com/aikosh/krishidrishti/
│   │   │   │   │
│   │   │   │   ├── KrishiDrishtiApp.kt                  # Application class
│   │   │   │   │
│   │   │   │   ├── di/                                  # Dependency Injection
│   │   │   │   │   ├── AppModule.kt                     # App-level Hilt module
│   │   │   │   │   ├── DatabaseModule.kt                # Room DB provider
│   │   │   │   │   ├── NetworkModule.kt                 # Ktor client provider
│   │   │   │   │   └── MLModule.kt                      # TFLite interpreter provider
│   │   │   │   │
│   │   │   │   ├── data/                                # Data Layer
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── db/
│   │   │   │   │   │   │   ├── KrishiDatabase.kt        # Room database
│   │   │   │   │   │   │   ├── dao/
│   │   │   │   │   │   │   │   ├── ScanHistoryDao.kt    # Scan history CRUD
│   │   │   │   │   │   │   │   ├── CropDao.kt           # Crop encyclopedia queries
│   │   │   │   │   │   │   │   ├── DiseaseDao.kt        # Disease & treatment queries
│   │   │   │   │   │   │   │   ├── FaqDao.kt            # KCC FAQ search
│   │   │   │   │   │   │   │   ├── SoilTestDao.kt       # Soil test history CRUD
│   │   │   │   │   │   │   │   └── FertilizerDao.kt     # Fertilizer recommendation queries
│   │   │   │   │   │   │   └── entity/
│   │   │   │   │   │   │       ├── ScanHistoryEntity.kt  # Scan result record
│   │   │   │   │   │   │       ├── CropEntity.kt         # Crop info
│   │   │   │   │   │   │       ├── DiseaseEntity.kt      # Disease info + treatment
│   │   │   │   │   │   │       ├── FaqEntity.kt          # FAQ Q&A pair
│   │   │   │   │   │   │       ├── SoilTestEntity.kt     # Soil test input + health score
│   │   │   │   │   │   │       └── FertilizerRuleEntity.kt # Crop-wise fertilizer rules
│   │   │   │   │   │   │
│   │   │   │   │   │   └── datastore/
│   │   │   │   │   │       └── UserPreferences.kt       # Settings (language, location)
│   │   │   │   │   │
│   │   │   │   │   ├── remote/
│   │   │   │   │   │   ├── api/
│   │   │   │   │   │   │   ├── WeatherApi.kt            # Open-Meteo weather
│   │   │   │   │   │   │   └── SoilApi.kt               # Open-Meteo soil data
│   │   │   │   │   │   └── dto/
│   │   │   │   │   │       ├── WeatherResponse.kt       # Weather JSON model
│   │   │   │   │   │       └── SoilResponse.kt          # Soil JSON model
│   │   │   │   │   │
│   │   │   │   │   ├── ml/
│   │   │   │   │   │   ├── PlantDiseaseClassifier.kt    # TFLite inference wrapper
│   │   │   │   │   │   └── ImagePreprocessor.kt         # Bitmap → ByteBuffer
│   │   │   │   │   │
│   │   │   │   │   │
│   │   │   │   │   ├── soil/
│   │   │   │   │   │   ├── SoilHealthAnalyzer.kt        # NPK/pH scoring engine (rule-based)
│   │   │   │   │   │   └── FertilizerCalculator.kt      # Crop-wise fertilizer dosage calc
│   │   │   │   │   │
│   │   │   │   │   └── repository/
│   │   │   │   │       ├── ScanRepository.kt            # Scan history repo
│   │   │   │   │       ├── WeatherRepository.kt         # Weather data repo
│   │   │   │   │       ├── CropRepository.kt            # Crop/disease info repo
│   │   │   │   │       ├── FaqRepository.kt             # FAQ search repo
│   │   │   │   │       └── SoilRepository.kt            # Soil test + fertilizer repo
│   │   │   │   │
│   │   │   │   ├── domain/                              # Domain Layer
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── ScanResult.kt                # Disease detection result
│   │   │   │   │   │   ├── Weather.kt                   # Weather domain model
│   │   │   │   │   │   ├── Crop.kt                      # Crop domain model
│   │   │   │   │   │   ├── Disease.kt                   # Disease domain model
│   │   │   │   │   │   ├── Treatment.kt                 # Treatment domain model
│   │   │   │   │   │   ├── FaqItem.kt                   # FAQ domain model
│   │   │   │   │   │   ├── SoilTest.kt                  # Soil test input + health score
│   │   │   │   │   │   ├── SoilHealth.kt                # Soil health analysis result
│   │   │   │   │   │   └── FertilizerRecommendation.kt  # Fertilizer dosage result
│   │   │   │   │   │
│   │   │   │   │   └── usecase/
│   │   │   │   │       ├── ClassifyDiseaseUseCase.kt    # Run inference + get treatment
│   │   │   │   │       ├── GetWeatherUseCase.kt         # Fetch weather
│   │   │   │   │       ├── GetScanHistoryUseCase.kt     # List past scans
│   │   │   │   │       ├── SearchFaqUseCase.kt          # Search KCC FAQ
│   │   │   │   │       ├── GetCropInfoUseCase.kt        # Get crop details
│   │   │   │   │       ├── AnalyzeSoilUseCase.kt        # Score soil health from inputs
│   │   │   │   │       ├── CalculateFertilizerUseCase.kt # Compute fertilizer dosage
│   │   │   │   │       └── GetSoilMoistureUseCase.kt    # Fetch real-time soil moisture
│   │   │   │   │
│   │   │   │   └── ui/                                  # Presentation Layer
│   │   │   │       ├── theme/
│   │   │   │       │   ├── Color.kt                     # Green/earth theme colors
│   │   │   │       │   ├── Type.kt                      # Typography (Noto Sans for Indic)
│   │   │   │       │   ├── Theme.kt                     # Material3 theme
│   │   │   │       │   └── Shape.kt                     # Rounded shapes
│   │   │   │       │
│   │   │   │       ├── navigation/
│   │   │   │       │   ├── NavGraph.kt                  # Navigation graph
│   │   │   │       │   └── Screen.kt                    # Route definitions
│   │   │   │       │
│   │   │   │       ├── components/                      # Reusable composables
│   │   │   │       │   ├── CameraPreview.kt             # CameraX preview composable
│   │   │   │       │   ├── DiseaseResultCard.kt         # Detection result display
│   │   │   │       │   ├── WeatherCard.kt               # Weather widget
│   │   │   │       │   ├── CropCard.kt                  # Crop info card
│   │   │   │       │   ├── ScanHistoryItem.kt           # History list item
│   │   │   │       │   ├── ConfidenceMeter.kt           # Circular confidence indicator
│   │   │   │       │   ├── LanguageSelector.kt          # Language picker
│   │   │   │       │   ├── LoadingOverlay.kt            # Loading state
│   │   │   │       │   ├── SoilHealthGauge.kt           # NPK/pH visual gauge
│   │   │   │       │   ├── SoilMoistureCard.kt          # Soil moisture depth chart
│   │   │   │       │   └── FertilizerCard.kt            # Fertilizer dosage display
│   │   │   │       │
│   │   │   │       └── screens/
│   │   │   │           ├── home/
│   │   │   │           │   ├── HomeScreen.kt            # Main dashboard
│   │   │   │           │   └── HomeViewModel.kt
│   │   │   │           │
│   │   │   │           ├── scan/
│   │   │   │           │   ├── ScanScreen.kt            # Camera + capture
│   │   │   │           │   ├── ScanViewModel.kt
│   │   │   │           │   ├── ResultScreen.kt          # Disease result + treatment
│   │   │   │           │   └── ResultViewModel.kt
│   │   │   │           │
│   │   │   │           ├── history/
│   │   │   │           │   ├── HistoryScreen.kt         # Past scan list
│   │   │   │           │   └── HistoryViewModel.kt
│   │   │   │           │
│   │   │   │           ├── weather/
│   │   │   │           │   ├── WeatherScreen.kt         # Weather dashboard
│   │   │   │           │   └── WeatherViewModel.kt
│   │   │   │           │
│   │   │   │           ├── encyclopedia/
│   │   │   │           │   ├── CropListScreen.kt        # Browse crops
│   │   │   │           │   ├── CropDetailScreen.kt      # Crop details
│   │   │   │           │   └── EncyclopediaViewModel.kt
│   │   │   │           │
│   │   │   │           ├── faq/
│   │   │   │           │   ├── FaqScreen.kt             # KCC FAQ search
│   │   │   │           │   └── FaqViewModel.kt
│   │   │   │           │
│   │   │   │           ├── soil/
│   │   │   │           │   ├── SoilDashboardScreen.kt   # Soil health hub (SoilSathi)
│   │   │   │           │   ├── SoilTestInputScreen.kt   # Enter NPK, pH, EC values
│   │   │   │           │   ├── SoilTestResultScreen.kt  # Health score + recommendations
│   │   │   │           │   ├── FertilizerScreen.kt      # Fertilizer calculator
│   │   │   │           │   ├── SoilMoistureScreen.kt    # Real-time moisture + irrigation
│   │   │   │           │   ├── SoilHistoryScreen.kt     # Past soil test history
│   │   │   │           │   └── SoilViewModel.kt
│   │   │   │           │
│   │   │   │           └── settings/
│   │   │   │               ├── SettingsScreen.kt        # Language, location, about
│   │   │   │               └── SettingsViewModel.kt
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── values/
│   │   │   │   │   └── strings.xml                      # English strings
│   │   │   │   ├── values-hi/
│   │   │   │   │   └── strings.xml                      # Hindi strings
│   │   │   │   ├── values-ta/
│   │   │   │   │   └── strings.xml                      # Tamil strings
│   │   │   │   ├── values-te/
│   │   │   │   │   └── strings.xml                      # Telugu strings
│   │   │   │   ├── values-kn/
│   │   │   │   │   └── strings.xml                      # Kannada strings
│   │   │   │   ├── values-mr/
│   │   │   │   │   └── strings.xml                      # Marathi strings
│   │   │   │   ├── values-bn/
│   │   │   │   │   └── strings.xml                      # Bengali strings
│   │   │   │   ├── values-gu/
│   │   │   │   │   └── strings.xml                      # Gujarati strings
│   │   │   │   ├── drawable/                            # Icons, backgrounds
│   │   │   │   ├── font/                                # Noto Sans (Indic support)
│   │   │   │   └── xml/
│   │   │   │       └── file_paths.xml                   # FileProvider paths
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   └── test/                                        # Unit tests
│   │       └── java/com/aikosh/krishidrishti/
│   │           ├── ClassifyDiseaseUseCaseTest.kt
│   │           ├── WeatherRepositoryTest.kt
│   │           └── ScanRepositoryTest.kt
│   │
│   └── build.gradle.kts                                 # App-level build config
│
├── build.gradle.kts                                     # Project-level build config
├── settings.gradle.kts
├── gradle.properties
└── local.properties
```

---

## 7. DATABASE SCHEMA (Room / SQLite)

### 7.1 Entity Definitions

```kotlin
// ===== ScanHistoryEntity.kt =====
@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imagePath: String,           // Local file path to saved photo
    val diseaseName: String,         // Detected disease class name
    val diseaseDisplayName: String,  // Localized display name
    val confidence: Float,           // 0.0 to 1.0
    val cropName: String,            // e.g., "Tomato"
    val isHealthy: Boolean,          // true if classified as healthy
    val latitude: Double?,           // GPS location (optional)
    val longitude: Double?,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""           // User notes
)

// ===== CropEntity.kt =====
@Entity(tableName = "crops")
data class CropEntity(
    @PrimaryKey
    val id: String,                  // e.g., "tomato"
    val nameEn: String,              // English name
    val nameHi: String,              // Hindi name
    val nameTa: String,              // Tamil name
    val nameTe: String,              // Telugu name
    val nameKn: String,              // Kannada name
    val nameMr: String,              // Marathi name
    val nameBn: String,              // Bengali name
    val nameGu: String,              // Gujarati name
    val description: String,         // About the crop
    val season: String,              // Kharif / Rabi / Zaid
    val sowingMonths: String,        // "June,July"
    val harvestMonths: String,       // "October,November"
    val soilType: String,            // "Loamy, Well-drained"
    val waterNeeds: String,          // "Moderate"
    val iconResName: String          // Drawable resource name
)

// ===== DiseaseEntity.kt =====
@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey
    val id: String,                  // Matches TFLite label exactly
    val cropId: String,              // FK to crops table
    val displayNameEn: String,       // "Early Blight"
    val displayNameHi: String,       // "अर्ली ब्लाइट"
    val displayNameTa: String,
    val displayNameTe: String,
    val displayNameKn: String,
    val displayNameMr: String,
    val displayNameBn: String,
    val displayNameGu: String,
    val symptomsEn: String,          // Symptoms description
    val symptomsHi: String,
    val causativeAgent: String,      // "Alternaria solani"
    val chemicalTreatment: String,   // "Mancozeb 75% WP @ 2g/L"
    val organicTreatment: String,    // "Neem oil spray, Trichoderma"
    val preventionTips: String,      // "Crop rotation, avoid overhead irrigation"
    val severity: String,            // "Low" / "Medium" / "High"
    val spreadMode: String           // "Airborne spores" / "Soil-borne"
)

// ===== FaqEntity.kt =====
@Entity(
    tableName = "faq",
    indices = [Index(value = ["questionEn"]), Index(value = ["category"])]
)
data class FaqEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questionEn: String,          // English question
    val questionHi: String,          // Hindi question
    val answerEn: String,            // English answer
    val answerHi: String,            // Hindi answer
    val category: String,            // "pest", "soil", "irrigation", "scheme"
    val cropRelated: String?,        // Optional crop name
    val source: String = "KCC"       // "KCC" (Kisan Call Centre)
)

// ===== SoilTestEntity.kt (SoilSathi Feature) =====
@Entity(tableName = "soil_tests")
data class SoilTestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nitrogen: Float,             // N value (kg/ha)
    val phosphorus: Float,           // P value (kg/ha)
    val potassium: Float,            // K value (kg/ha)
    val ph: Float,                   // pH value (0-14)
    val ec: Float,                   // Electrical Conductivity (dS/m)
    val organicCarbon: Float,        // Organic Carbon %
    val soilType: String,            // "Sandy", "Loamy", "Clayey", "Silty", "Red", "Black"
    val healthScore: Int,            // 0-100 overall health score
    val healthGrade: String,         // "Excellent", "Good", "Fair", "Poor", "Critical"
    val fieldName: String = "",      // User's name for this field
    val fieldSizeAcres: Float = 1f,  // Field size in acres
    val latitude: Double? = null,
    val longitude: Double? = null,
    val district: String = "",
    val state: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

// ===== FertilizerRuleEntity.kt (SoilSathi Feature) =====
// Pre-populated: crop-wise ideal NPK ranges + fertilizer recommendations
@Entity(tableName = "fertilizer_rules")
data class FertilizerRuleEntity(
    @PrimaryKey
    val id: String,                  // e.g., "rice_kharif"
    val cropId: String,              // FK to crops table
    val season: String,              // "Kharif", "Rabi", "Zaid"
    val idealNitrogenMin: Float,     // Ideal N range (kg/ha)
    val idealNitrogenMax: Float,
    val idealPhosphorusMin: Float,   // Ideal P range
    val idealPhosphorusMax: Float,
    val idealPotassiumMin: Float,    // Ideal K range
    val idealPotassiumMax: Float,
    val idealPhMin: Float,           // Ideal pH range
    val idealPhMax: Float,
    val ureaPerAcre: Float,          // Urea dose (kg/acre)
    val dapPerAcre: Float,           // DAP dose (kg/acre)
    val mopPerAcre: Float,           // MOP (Muriate of Potash) dose (kg/acre)
    val sspPerAcre: Float,           // SSP dose (kg/acre)
    val npkRatio: String,            // e.g., "4:2:1" for rice
    val applicationSchedule: String, // "Basal: 50% N + full P + full K. Top dress: 25% N at tillering, 25% N at panicle"
    val organicAlternative: String,  // "Vermicompost 2t/acre + Neem cake 200kg/acre"
    val micronutrientTips: String    // "Apply Zinc Sulphate 10kg/acre for Zn deficiency"
)
```

### 7.2 DAO Interfaces

```kotlin
// ===== ScanHistoryDao.kt =====
@Dao
interface ScanHistoryDao {
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanHistoryEntity>>

    @Query("SELECT * FROM scan_history WHERE cropName = :crop ORDER BY timestamp DESC")
    fun getScansByCrop(crop: String): Flow<List<ScanHistoryEntity>>

    @Query("SELECT * FROM scan_history WHERE id = :id")
    suspend fun getScanById(id: Long): ScanHistoryEntity?

    @Insert
    suspend fun insertScan(scan: ScanHistoryEntity): Long

    @Delete
    suspend fun deleteScan(scan: ScanHistoryEntity)

    @Query("DELETE FROM scan_history")
    suspend fun clearHistory()

    @Query("SELECT COUNT(*) FROM scan_history")
    fun getScanCount(): Flow<Int>
}

// ===== DiseaseDao.kt =====
@Dao
interface DiseaseDao {
    @Query("SELECT * FROM diseases WHERE id = :diseaseId")
    suspend fun getDiseaseById(diseaseId: String): DiseaseEntity?

    @Query("SELECT * FROM diseases WHERE cropId = :cropId")
    fun getDiseasesByCrop(cropId: String): Flow<List<DiseaseEntity>>

    @Query("SELECT * FROM diseases")
    fun getAllDiseases(): Flow<List<DiseaseEntity>>
}

// ===== FaqDao.kt =====
@Dao
interface FaqDao {
    @Query("""
        SELECT * FROM faq 
        WHERE questionEn LIKE '%' || :query || '%' 
        OR answerEn LIKE '%' || :query || '%'
        OR questionHi LIKE '%' || :query || '%'
        LIMIT 20
    """)
    suspend fun searchFaq(query: String): List<FaqEntity>

    @Query("SELECT * FROM faq WHERE category = :category LIMIT 20")
    suspend fun getFaqByCategory(category: String): List<FaqEntity>
}

// ===== SoilTestDao.kt (SoilSathi Feature) =====
@Dao
interface SoilTestDao {
    @Query("SELECT * FROM soil_tests ORDER BY timestamp DESC")
    fun getAllTests(): Flow<List<SoilTestEntity>>

    @Query("SELECT * FROM soil_tests WHERE id = :id")
    suspend fun getTestById(id: Long): SoilTestEntity?

    @Query("SELECT * FROM soil_tests WHERE fieldName = :fieldName ORDER BY timestamp DESC")
    fun getTestsByField(fieldName: String): Flow<List<SoilTestEntity>>

    @Insert
    suspend fun insertTest(test: SoilTestEntity): Long

    @Delete
    suspend fun deleteTest(test: SoilTestEntity)

    @Query("SELECT COUNT(*) FROM soil_tests")
    fun getTestCount(): Flow<Int>

    @Query("SELECT AVG(healthScore) FROM soil_tests WHERE fieldName = :fieldName")
    suspend fun getAvgHealthScore(fieldName: String): Float?
}

// ===== FertilizerDao.kt (SoilSathi Feature) =====
@Dao
interface FertilizerDao {
    @Query("SELECT * FROM fertilizer_rules WHERE cropId = :cropId AND season = :season")
    suspend fun getRuleForCrop(cropId: String, season: String): FertilizerRuleEntity?

    @Query("SELECT * FROM fertilizer_rules WHERE cropId = :cropId")
    suspend fun getAllRulesForCrop(cropId: String): List<FertilizerRuleEntity>

    @Query("SELECT DISTINCT cropId FROM fertilizer_rules")
    suspend fun getCropsWithRules(): List<String>
}
```

### 7.3 Pre-populate Database

```kotlin
// KrishiDatabase.kt
@Database(
    entities = [
        ScanHistoryEntity::class, CropEntity::class, DiseaseEntity::class,
        FaqEntity::class, SoilTestEntity::class, FertilizerRuleEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class KrishiDatabase : RoomDatabase() {
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun cropDao(): CropDao
    abstract fun diseaseDao(): DiseaseDao
    abstract fun faqDao(): FaqDao
    abstract fun soilTestDao(): SoilTestDao
    abstract fun fertilizerDao(): FertilizerDao

    companion object {
        fun create(context: Context): KrishiDatabase {
            return Room.databaseBuilder(
                context,
                KrishiDatabase::class.java,
                "krishi_db"
            )
            .createFromAsset("databases/krishi_db.db")  // Pre-populated DB
            .fallbackToDestructiveMigration()
            .build()
        }
    }
}
```

**Pre-populate strategy**: Create the SQLite DB file with all crop, disease, treatment, and FAQ data using a Python script. Ship the `.db` file in `assets/databases/`. Room loads it on first launch — zero network required.

```python
# scripts/create_database.py — Run on dev machine to create pre-populated DB
import sqlite3
import json

conn = sqlite3.connect("krishi_db.db")
cursor = conn.cursor()

# Create tables matching Room entities
cursor.execute("""
CREATE TABLE crops (
    id TEXT PRIMARY KEY,
    nameEn TEXT, nameHi TEXT, nameTa TEXT, nameTe TEXT,
    nameKn TEXT, nameMr TEXT, nameBn TEXT, nameGu TEXT,
    description TEXT, season TEXT, sowingMonths TEXT,
    harvestMonths TEXT, soilType TEXT, waterNeeds TEXT, iconResName TEXT
)""")

cursor.execute("""
CREATE TABLE diseases (
    id TEXT PRIMARY KEY,
    cropId TEXT, displayNameEn TEXT, displayNameHi TEXT,
    displayNameTa TEXT, displayNameTe TEXT, displayNameKn TEXT,
    displayNameMr TEXT, displayNameBn TEXT, displayNameGu TEXT,
    symptomsEn TEXT, symptomsHi TEXT, causativeAgent TEXT,
    chemicalTreatment TEXT, organicTreatment TEXT,
    preventionTips TEXT, severity TEXT, spreadMode TEXT
)""")

# Insert all 38 PlantVillage disease records
diseases = [
    {
        "id": "Tomato___Early_blight",
        "cropId": "tomato",
        "displayNameEn": "Early Blight",
        "displayNameHi": "अगेती अंगमारी",
        "symptomsEn": "Dark brown circular spots with concentric rings on lower leaves. Spots enlarge and may cause defoliation.",
        "symptomsHi": "निचली पत्तियों पर गहरे भूरे गोलाकार धब्बे। धब्बे बड़े होकर पत्तियों को गिरा सकते हैं।",
        "causativeAgent": "Alternaria solani (fungus)",
        "chemicalTreatment": "Mancozeb 75% WP @ 2g/L water spray every 10-15 days. Chlorothalonil can also be used.",
        "organicTreatment": "Neem oil (5ml/L), Trichoderma viride (5g/L soil drench), Baking soda spray (1 tbsp/gallon).",
        "preventionTips": "Crop rotation with non-solanaceous crops. Remove infected debris. Avoid overhead irrigation. Use disease-free seeds.",
        "severity": "Medium",
        "spreadMode": "Airborne spores, soil-borne"
    },
    # ... (add all 38 diseases here following same structure)
]

for d in diseases:
    cursor.execute(
        "INSERT INTO diseases VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
        tuple(d.values())
    )

conn.commit()
conn.close()
# Copy krishi_db.db to app/src/main/assets/databases/
```

---

## 8. KEY CODE — ML INFERENCE

### 8.1 PlantDiseaseClassifier.kt

```kotlin
package com.aikosh.krishidrishti.data.ml

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton

data class ClassificationResult(
    val diseaseId: String,      // e.g., "Tomato___Early_blight"
    val confidence: Float,      // 0.0 to 1.0
    val isHealthy: Boolean,     // true if label contains "healthy"
    val cropName: String,       // e.g., "Tomato"
    val top3: List<Pair<String, Float>>  // Top 3 predictions
)

@Singleton
class PlantDiseaseClassifier @Inject constructor(
    private val context: Context
) {
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()

    // Model parameters
    private val modelFileName = "plant_disease_model.tflite"
    private val labelsFileName = "labels.txt"
    private val inputImageSize = 224
    private val pixelSize = 3  // RGB
    private val numClasses = 38

    init {
        setupModel()
    }

    private fun setupModel() {
        // Load model
        val modelFile = FileUtil.loadMappedFile(context, modelFileName)
        val options = Interpreter.Options().apply {
            setNumThreads(4)  // Use 4 CPU threads
            // setUseNNAPI(true)  // Enable NNAPI for hardware acceleration (optional)
        }
        interpreter = Interpreter(modelFile, options)

        // Load labels
        labels = FileUtil.loadLabels(context, labelsFileName)
    }

    fun classify(bitmap: Bitmap): ClassificationResult {
        // 1. Preprocess: resize to 224x224 and convert to ByteBuffer
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputImageSize, inputImageSize, true)
        val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)

        // 2. Run inference
        val outputArray = Array(1) { FloatArray(numClasses) }
        interpreter?.run(inputBuffer, outputArray)

        // 3. Get results
        val probabilities = outputArray[0]

        // 4. Find top-3 predictions
        val indexedProbs = probabilities.mapIndexed { index, prob -> index to prob }
            .sortedByDescending { it.second }

        val top3 = indexedProbs.take(3).map { (index, prob) ->
            labels[index] to prob
        }

        val topIndex = indexedProbs[0].first
        val topLabel = labels[topIndex]
        val topConfidence = indexedProbs[0].second

        // 5. Parse crop name from label (format: "Crop___Disease")
        val cropName = topLabel.split("___").firstOrNull()
            ?.replace("_", " ")
            ?.trim() ?: "Unknown"

        val isHealthy = topLabel.lowercase().contains("healthy")

        return ClassificationResult(
            diseaseId = topLabel,
            confidence = topConfidence,
            isHealthy = isHealthy,
            cropName = cropName,
            top3 = top3
        )
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(
            4 * inputImageSize * inputImageSize * pixelSize  // 4 bytes per float
        )
        byteBuffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(inputImageSize * inputImageSize)
        bitmap.getPixels(pixels, 0, inputImageSize, 0, 0, inputImageSize, inputImageSize)

        for (pixel in pixels) {
            // Normalize pixel values to [0, 1]
            val r = ((pixel shr 16) and 0xFF) / 255.0f
            val g = ((pixel shr 8) and 0xFF) / 255.0f
            val b = (pixel and 0xFF) / 255.0f

            byteBuffer.putFloat(r)
            byteBuffer.putFloat(g)
            byteBuffer.putFloat(b)
        }

        return byteBuffer
    }

    fun close() {
        interpreter?.close()
    }
}
```

### 8.2 ClassifyDiseaseUseCase.kt

```kotlin
package com.aikosh.krishidrishti.domain.usecase

import android.graphics.Bitmap
import com.aikosh.krishidrishti.data.ml.PlantDiseaseClassifier
import com.aikosh.krishidrishti.data.ml.ClassificationResult
import com.aikosh.krishidrishti.data.local.db.dao.DiseaseDao
import com.aikosh.krishidrishti.domain.model.ScanResult
import javax.inject.Inject

class ClassifyDiseaseUseCase @Inject constructor(
    private val classifier: PlantDiseaseClassifier,
    private val diseaseDao: DiseaseDao
) {
    suspend operator fun invoke(bitmap: Bitmap): ScanResult {
        // 1. Run ML inference
        val classification = classifier.classify(bitmap)

        // 2. Look up treatment info from local DB
        val diseaseInfo = diseaseDao.getDiseaseById(classification.diseaseId)

        // 3. Return combined result
        return ScanResult(
            classification = classification,
            disease = diseaseInfo,
            timestamp = System.currentTimeMillis()
        )
    }
}
```

---

## 9. KEY CODE — WEATHER API

### 9.1 WeatherApi.kt (Ktor Client)

```kotlin
package com.aikosh.krishidrishti.data.remote.api

import com.aikosh.krishidrishti.data.remote.dto.WeatherResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import javax.inject.Inject

class WeatherApi @Inject constructor(
    private val client: HttpClient
) {
    // Open-Meteo API — FREE, NO API KEY, UNLIMITED
    private val baseUrl = "https://api.open-meteo.com/v1/forecast"

    suspend fun getWeather(latitude: Double, longitude: Double): WeatherResponse {
        return client.get(baseUrl) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current", "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,precipitation")
            parameter("daily", "temperature_2m_max,temperature_2m_min,precipitation_sum,weather_code,sunrise,sunset")
            parameter("hourly", "soil_moisture_0_to_1cm,soil_moisture_1_to_3cm,soil_temperature_0cm")
            parameter("timezone", "Asia/Kolkata")
            parameter("forecast_days", 7)
        }.body()
    }
}
```

### 9.2 WeatherResponse.kt

```kotlin
package com.aikosh.krishidrishti.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentWeather,
    val daily: DailyWeather,
    val hourly: HourlyData? = null
)

@Serializable
data class CurrentWeather(
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("wind_speed_10m") val windSpeed: Double,
    val precipitation: Double
)

@Serializable
data class DailyWeather(
    val time: List<String>,
    @SerialName("temperature_2m_max") val maxTemp: List<Double>,
    @SerialName("temperature_2m_min") val minTemp: List<Double>,
    @SerialName("precipitation_sum") val precipitation: List<Double>,
    @SerialName("weather_code") val weatherCode: List<Int>
)

@Serializable
data class HourlyData(
    val time: List<String>,
    @SerialName("soil_moisture_0_to_1cm") val soilMoisture0to1: List<Double>? = null,
    @SerialName("soil_moisture_1_to_3cm") val soilMoisture1to3: List<Double>? = null,
    @SerialName("soil_temperature_0cm") val soilTemp: List<Double>? = null
)
```

---

## 10. KEY CODE — CAMERA SCREEN

### 10.1 ScanScreen.kt

```kotlin
package com.aikosh.krishidrishti.ui.screens.scan

import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun ScanScreen(
    onNavigateToResult: (Long) -> Unit,  // Navigate with scan ID
    viewModel: ScanViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    // Camera setup
    val imageCapture = remember { ImageCapture.Builder().build() }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.onImageSelected(context, it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture
                    )
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Capture Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Instruction text
            Text(
                text = stringResource(R.string.point_camera_at_leaf),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery button
                FilledTonalIconButton(
                    onClick = { galleryLauncher.launch("image/*") }
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery")
                }

                // Capture button (large)
                FloatingActionButton(
                    onClick = {
                        viewModel.captureAndClassify(context, imageCapture)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = "Capture",
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Spacer for symmetry
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Loading overlay
        if (uiState.isAnalyzing) {
            LoadingOverlay(message = stringResource(R.string.analyzing_leaf))
        }
    }

    // Navigate to result when scan is saved
    LaunchedEffect(uiState.savedScanId) {
        uiState.savedScanId?.let { scanId ->
            onNavigateToResult(scanId)
            viewModel.onNavigated()
        }
    }
}
```

### 10.2 ScanViewModel.kt

```kotlin
package com.aikosh.krishidrishti.ui.screens.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.domain.usecase.ClassifyDiseaseUseCase
import com.aikosh.krishidrishti.data.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ScanUiState(
    val isAnalyzing: Boolean = false,
    val savedScanId: Long? = null,
    val error: String? = null
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val classifyDiseaseUseCase: ClassifyDiseaseUseCase,
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState = _uiState.asStateFlow()

    fun captureAndClassify(context: Context, imageCapture: ImageCapture) {
        _uiState.update { it.copy(isAnalyzing = true, error = null) }

        val photoFile = File(
            context.filesDir,
            "scans/scan_${System.currentTimeMillis()}.jpg"
        ).also { it.parentFile?.mkdirs() }

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                    processImage(bitmap, photoFile.absolutePath)
                }

                override fun onError(exception: ImageCaptureException) {
                    _uiState.update {
                        it.copy(isAnalyzing = false, error = exception.message)
                    }
                }
            }
        )
    }

    fun onImageSelected(context: Context, uri: Uri) {
        _uiState.update { it.copy(isAnalyzing = true, error = null) }

        viewModelScope.launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                // Save to local storage
                val photoFile = File(
                    context.filesDir,
                    "scans/scan_${System.currentTimeMillis()}.jpg"
                ).also { it.parentFile?.mkdirs() }
                photoFile.outputStream().use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }

                processImage(bitmap, photoFile.absolutePath)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isAnalyzing = false, error = e.message)
                }
            }
        }
    }

    private fun processImage(bitmap: Bitmap, imagePath: String) {
        viewModelScope.launch {
            try {
                // 1. Run ML classification
                val result = classifyDiseaseUseCase(bitmap)

                // 2. Save to history DB
                val scanId = scanRepository.saveScan(
                    imagePath = imagePath,
                    result = result
                )

                // 3. Update UI
                _uiState.update {
                    it.copy(isAnalyzing = false, savedScanId = scanId)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isAnalyzing = false, error = e.message)
                }
            }
        }
    }

    fun onNavigated() {
        _uiState.update { it.copy(savedScanId = null) }
    }
}
```

---

## 11. KEY CODE — SOILSATHI: SOIL HEALTH ANALYZER (Rule-Based, No ML, 100% Offline)

### 10A.1 SoilHealthAnalyzer.kt

```kotlin
package com.aikosh.krishidrishti.data.soil

import javax.inject.Inject
import javax.inject.Singleton

data class SoilHealthResult(
    val overallScore: Int,           // 0-100
    val grade: String,               // "Excellent", "Good", "Fair", "Poor", "Critical"
    val nitrogenStatus: NutrientStatus,
    val phosphorusStatus: NutrientStatus,
    val potassiumStatus: NutrientStatus,
    val phStatus: PhStatus,
    val ecStatus: ECStatus,
    val organicCarbonStatus: NutrientStatus,
    val recommendations: List<String>,     // Actionable advice in order of priority
    val suitableCrops: List<String>,       // Crops that suit this soil
    val amendments: List<SoilAmendment>    // What to add to improve soil
)

data class NutrientStatus(
    val value: Float,
    val level: String,       // "Low", "Medium", "High"
    val idealRange: String,  // "280-560 kg/ha"
    val score: Int           // 0-100 for this nutrient
)

data class PhStatus(
    val value: Float,
    val category: String,    // "Strongly Acidic", "Acidic", "Neutral", "Alkaline", "Strongly Alkaline"
    val score: Int
)

data class ECStatus(
    val value: Float,
    val category: String,    // "Normal", "Slightly Saline", "Saline", "Highly Saline"
    val score: Int
)

data class SoilAmendment(
    val name: String,        // "Urea", "Lime", "Gypsum", "Vermicompost"
    val purpose: String,     // "Increase Nitrogen"
    val dosage: String,      // "50 kg/acre"
    val isOrganic: Boolean
)

@Singleton
class SoilHealthAnalyzer @Inject constructor() {

    /**
     * Analyze soil health from test values.
     * All logic is rule-based — no ML model, no API, 100% offline.
     * Rules based on Indian Council of Agricultural Research (ICAR) standards.
     *
     * Reference: https://soilhealth.dac.gov.in/ (Govt Soil Health Card standards)
     */
    fun analyze(
        nitrogen: Float,       // Available N (kg/ha)
        phosphorus: Float,     // Available P (kg/ha)
        potassium: Float,      // Available K (kg/ha)
        ph: Float,             // pH value
        ec: Float,             // EC in dS/m
        organicCarbon: Float,  // OC in %
        soilType: String       // "Sandy", "Loamy", "Clayey", "Black", "Red", "Alluvial"
    ): SoilHealthResult {

        // === NITROGEN ANALYSIS (ICAR Standards) ===
        val nStatus = when {
            nitrogen < 280 -> NutrientStatus(nitrogen, "Low", "280-560 kg/ha", 25)
            nitrogen in 280f..560f -> NutrientStatus(nitrogen, "Medium", "280-560 kg/ha", 65)
            else -> NutrientStatus(nitrogen, "High", "280-560 kg/ha", 95)
        }

        // === PHOSPHORUS ANALYSIS ===
        val pStatus = when {
            phosphorus < 10 -> NutrientStatus(phosphorus, "Low", "10-25 kg/ha", 25)
            phosphorus in 10f..25f -> NutrientStatus(phosphorus, "Medium", "10-25 kg/ha", 65)
            else -> NutrientStatus(phosphorus, "High", "10-25 kg/ha", 95)
        }

        // === POTASSIUM ANALYSIS ===
        val kStatus = when {
            potassium < 110 -> NutrientStatus(potassium, "Low", "110-280 kg/ha", 25)
            potassium in 110f..280f -> NutrientStatus(potassium, "Medium", "110-280 kg/ha", 65)
            else -> NutrientStatus(potassium, "High", "110-280 kg/ha", 95)
        }

        // === pH ANALYSIS ===
        val phStatus = when {
            ph < 4.5 -> PhStatus(ph, "Strongly Acidic", 10)
            ph in 4.5f..5.5f -> PhStatus(ph, "Acidic", 40)
            ph in 5.5f..6.5f -> PhStatus(ph, "Slightly Acidic", 75)
            ph in 6.5f..7.5f -> PhStatus(ph, "Neutral", 100)  // Ideal
            ph in 7.5f..8.5f -> PhStatus(ph, "Alkaline", 70)
            else -> PhStatus(ph, "Strongly Alkaline", 20)
        }

        // === EC ANALYSIS ===
        val ecStatus = when {
            ec < 1.0 -> ECStatus(ec, "Normal", 100)          // Ideal
            ec in 1.0f..2.0f -> ECStatus(ec, "Slightly Saline", 70)
            ec in 2.0f..4.0f -> ECStatus(ec, "Saline", 40)
            else -> ECStatus(ec, "Highly Saline", 10)
        }

        // === ORGANIC CARBON ANALYSIS ===
        val ocStatus = when {
            organicCarbon < 0.4 -> NutrientStatus(organicCarbon, "Low", "0.4-0.75%", 20)
            organicCarbon in 0.4f..0.75f -> NutrientStatus(organicCarbon, "Medium", "0.4-0.75%", 60)
            else -> NutrientStatus(organicCarbon, "High", "0.4-0.75%", 95)
        }

        // === OVERALL SCORE (weighted average) ===
        val overallScore = (
            nStatus.score * 0.20 +    // Nitrogen: 20% weight
            pStatus.score * 0.15 +    // Phosphorus: 15%
            kStatus.score * 0.15 +    // Potassium: 15%
            phStatus.score * 0.20 +   // pH: 20% (critical for nutrient availability)
            ecStatus.score * 0.15 +   // EC: 15%
            ocStatus.score * 0.15     // Organic Carbon: 15%
        ).toInt().coerceIn(0, 100)

        val grade = when {
            overallScore >= 80 -> "Excellent"
            overallScore >= 60 -> "Good"
            overallScore >= 40 -> "Fair"
            overallScore >= 20 -> "Poor"
            else -> "Critical"
        }

        // === RECOMMENDATIONS ===
        val recommendations = mutableListOf<String>()
        val amendments = mutableListOf<SoilAmendment>()

        if (nStatus.level == "Low") {
            recommendations.add("Nitrogen is low. Apply Urea (46-0-0) @ 50-60 kg/acre or use green manure crops like Dhaincha/Sunhemp.")
            amendments.add(SoilAmendment("Urea", "Increase Nitrogen", "50-60 kg/acre", false))
            amendments.add(SoilAmendment("Vermicompost", "Increase Nitrogen + OC", "2 tonnes/acre", true))
        }

        if (pStatus.level == "Low") {
            recommendations.add("Phosphorus is low. Apply DAP (18-46-0) @ 50 kg/acre or SSP (0-16-0) @ 100 kg/acre.")
            amendments.add(SoilAmendment("DAP", "Increase Phosphorus", "50 kg/acre", false))
            amendments.add(SoilAmendment("Bone Meal", "Increase Phosphorus (organic)", "100 kg/acre", true))
        }

        if (kStatus.level == "Low") {
            recommendations.add("Potassium is low. Apply MOP/Muriate of Potash (0-0-60) @ 35 kg/acre.")
            amendments.add(SoilAmendment("MOP", "Increase Potassium", "35 kg/acre", false))
            amendments.add(SoilAmendment("Wood Ash", "Increase Potassium (organic)", "200 kg/acre", true))
        }

        if (ph < 5.5) {
            recommendations.add("Soil is too acidic (pH $ph). Apply agricultural lime @ 2-4 quintals/acre to raise pH.")
            amendments.add(SoilAmendment("Agricultural Lime", "Raise pH", "2-4 quintals/acre", false))
        } else if (ph > 8.5) {
            recommendations.add("Soil is too alkaline (pH $ph). Apply Gypsum @ 2-5 quintals/acre to lower pH.")
            amendments.add(SoilAmendment("Gypsum", "Lower pH", "2-5 quintals/acre", false))
        }

        if (ec > 2.0) {
            recommendations.add("Soil salinity is high (EC: $ec dS/m). Apply Gypsum and improve drainage. Grow salt-tolerant crops like barley, mustard.")
            amendments.add(SoilAmendment("Gypsum", "Reduce Salinity", "3-5 quintals/acre", false))
        }

        if (ocStatus.level == "Low") {
            recommendations.add("Organic carbon is low. Add FYM (Farm Yard Manure) @ 5 tonnes/acre or vermicompost @ 2 tonnes/acre.")
            amendments.add(SoilAmendment("FYM", "Increase Organic Carbon", "5 tonnes/acre", true))
        }

        if (recommendations.isEmpty()) {
            recommendations.add("Your soil is in excellent condition! Maintain health with crop rotation and regular organic matter addition.")
        }

        // === SUITABLE CROPS BASED ON SOIL ===
        val suitableCrops = getSuitableCrops(ph, soilType, nStatus.level, ec)

        return SoilHealthResult(
            overallScore = overallScore,
            grade = grade,
            nitrogenStatus = nStatus,
            phosphorusStatus = pStatus,
            potassiumStatus = kStatus,
            phStatus = phStatus,
            ecStatus = ecStatus,
            organicCarbonStatus = ocStatus,
            recommendations = recommendations,
            suitableCrops = suitableCrops,
            amendments = amendments
        )
    }

    private fun getSuitableCrops(ph: Float, soilType: String, nLevel: String, ec: Float): List<String> {
        val crops = mutableListOf<String>()

        // pH-based crop suitability (ICAR data)
        when {
            ph < 5.5 -> crops.addAll(listOf("Tea", "Rice", "Potato", "Blueberry", "Pineapple"))
            ph in 5.5f..6.5f -> crops.addAll(listOf("Rice", "Maize", "Wheat", "Soybean", "Groundnut", "Potato"))
            ph in 6.5f..7.5f -> crops.addAll(listOf("Wheat", "Rice", "Maize", "Cotton", "Sugarcane", "Tomato", "Onion", "Most vegetables"))
            ph in 7.5f..8.5f -> crops.addAll(listOf("Barley", "Cotton", "Sunflower", "Mustard", "Chickpea", "Date Palm"))
            else -> crops.addAll(listOf("Barley", "Date Palm", "Berseem"))  // Very alkaline
        }

        // Soil type based additions
        when (soilType.lowercase()) {
            "sandy" -> crops.addAll(listOf("Groundnut", "Watermelon", "Carrot", "Radish"))
            "clayey", "black" -> crops.addAll(listOf("Cotton", "Soybean", "Chickpea", "Wheat"))
            "loamy" -> crops.addAll(listOf("Most crops thrive in loamy soil"))
            "red" -> crops.addAll(listOf("Groundnut", "Millets", "Tobacco", "Pulses"))
            "alluvial" -> crops.addAll(listOf("Rice", "Wheat", "Sugarcane", "Jute"))
        }

        // High salinity — only salt-tolerant crops
        if (ec > 4.0) {
            return listOf("Barley", "Mustard", "Date Palm", "Berseem", "Para Grass")
        }

        return crops.distinct().take(10)
    }
}
```

### 10A.2 FertilizerCalculator.kt

```kotlin
package com.aikosh.krishidrishti.data.soil

import com.aikosh.krishidrishti.data.local.db.dao.FertilizerDao
import com.aikosh.krishidrishti.data.local.db.entity.FertilizerRuleEntity
import javax.inject.Inject
import javax.inject.Singleton

data class FertilizerDosage(
    val cropName: String,
    val season: String,
    val fieldSizeAcres: Float,
    val ureaKg: Float,              // Total Urea needed
    val dapKg: Float,               // Total DAP needed
    val mopKg: Float,               // Total MOP needed
    val sspKg: Float,               // Total SSP needed (alternative to DAP)
    val npkRatio: String,           // e.g., "4:2:1"
    val applicationSchedule: String, // When to apply what
    val organicAlternative: String,  // Organic option
    val micronutrientTips: String,   // Micronutrient advice
    val estimatedCostInr: Float,     // Approx cost in INR
    val adjustedForSoil: Boolean     // Whether dosage was adjusted for current soil test
)

@Singleton
class FertilizerCalculator @Inject constructor(
    private val fertilizerDao: FertilizerDao
) {
    // Current market prices (approx, can be updated via Remote Config)
    companion object {
        const val UREA_PRICE_PER_KG = 6.0f      // ₹ (govt subsidized price)
        const val DAP_PRICE_PER_KG = 27.0f       // ₹
        const val MOP_PRICE_PER_KG = 17.0f       // ₹
        const val SSP_PRICE_PER_KG = 8.0f        // ₹
    }

    /**
     * Calculate fertilizer dosage for a crop.
     *
     * @param cropId Crop ID matching DB (e.g., "rice", "wheat", "tomato")
     * @param season "Kharif", "Rabi", or "Zaid"
     * @param fieldSizeAcres Field size in acres
     * @param soilNitrogen Current soil N (kg/ha) — from soil test (optional)
     * @param soilPhosphorus Current soil P (kg/ha) — optional
     * @param soilPotassium Current soil K (kg/ha) — optional
     *
     * If soil test values are provided, dosage is ADJUSTED:
     * - If soil N is already high → reduce Urea
     * - If soil P is low → increase DAP
     * - etc.
     */
    suspend fun calculate(
        cropId: String,
        season: String,
        fieldSizeAcres: Float,
        soilNitrogen: Float? = null,
        soilPhosphorus: Float? = null,
        soilPotassium: Float? = null
    ): FertilizerDosage? {

        // Fetch rule from pre-populated DB
        val rule = fertilizerDao.getRuleForCrop(cropId, season)
            ?: fertilizerDao.getAllRulesForCrop(cropId).firstOrNull()
            ?: return null

        // Base dosage per acre (from DB)
        var ureaPerAcre = rule.ureaPerAcre
        var dapPerAcre = rule.dapPerAcre
        var mopPerAcre = rule.mopPerAcre
        var sspPerAcre = rule.sspPerAcre
        var adjustedForSoil = false

        // Adjust based on soil test values (if provided)
        if (soilNitrogen != null) {
            adjustedForSoil = true
            when {
                soilNitrogen > 560 -> ureaPerAcre *= 0.5f   // High N — halve urea
                soilNitrogen > 280 -> ureaPerAcre *= 0.75f  // Medium N — reduce 25%
                soilNitrogen < 140 -> ureaPerAcre *= 1.25f  // Very low — increase 25%
                // Low N — keep as-is (default dosage)
            }
        }

        if (soilPhosphorus != null) {
            adjustedForSoil = true
            when {
                soilPhosphorus > 25 -> dapPerAcre *= 0.5f   // High P
                soilPhosphorus > 10 -> dapPerAcre *= 0.75f  // Medium P
                soilPhosphorus < 5 -> dapPerAcre *= 1.25f   // Very low P
            }
        }

        if (soilPotassium != null) {
            adjustedForSoil = true
            when {
                soilPotassium > 280 -> mopPerAcre *= 0.5f
                soilPotassium > 110 -> mopPerAcre *= 0.75f
                soilPotassium < 55 -> mopPerAcre *= 1.25f
            }
        }

        // Calculate total for field size
        val totalUrea = ureaPerAcre * fieldSizeAcres
        val totalDap = dapPerAcre * fieldSizeAcres
        val totalMop = mopPerAcre * fieldSizeAcres
        val totalSsp = sspPerAcre * fieldSizeAcres

        // Estimate cost
        val cost = (totalUrea * UREA_PRICE_PER_KG) +
                   (totalDap * DAP_PRICE_PER_KG) +
                   (totalMop * MOP_PRICE_PER_KG)

        return FertilizerDosage(
            cropName = cropId,
            season = season,
            fieldSizeAcres = fieldSizeAcres,
            ureaKg = totalUrea,
            dapKg = totalDap,
            mopKg = totalMop,
            sspKg = totalSsp,
            npkRatio = rule.npkRatio,
            applicationSchedule = rule.applicationSchedule,
            organicAlternative = rule.organicAlternative,
            micronutrientTips = rule.micronutrientTips,
            estimatedCostInr = cost,
            adjustedForSoil = adjustedForSoil
        )
    }
}
```

### 10A.3 Sample Fertilizer Rules Data (Pre-populated in DB)

```python
# Add to scripts/create_database.py

cursor.execute("""
CREATE TABLE fertilizer_rules (
    id TEXT PRIMARY KEY,
    cropId TEXT, season TEXT,
    idealNitrogenMin REAL, idealNitrogenMax REAL,
    idealPhosphorusMin REAL, idealPhosphorusMax REAL,
    idealPotassiumMin REAL, idealPotassiumMax REAL,
    idealPhMin REAL, idealPhMax REAL,
    ureaPerAcre REAL, dapPerAcre REAL, mopPerAcre REAL, sspPerAcre REAL,
    npkRatio TEXT, applicationSchedule TEXT,
    organicAlternative TEXT, micronutrientTips TEXT
)""")

cursor.execute("""
CREATE TABLE soil_tests (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nitrogen REAL, phosphorus REAL, potassium REAL,
    ph REAL, ec REAL, organicCarbon REAL, soilType TEXT,
    healthScore INTEGER, healthGrade TEXT,
    fieldName TEXT, fieldSizeAcres REAL,
    latitude REAL, longitude REAL, district TEXT, state TEXT,
    timestamp INTEGER, notes TEXT
)""")

fertilizer_rules = [
    {
        "id": "rice_kharif", "cropId": "rice", "season": "Kharif",
        "idealNitrogenMin": 280, "idealNitrogenMax": 560,
        "idealPhosphorusMin": 10, "idealPhosphorusMax": 25,
        "idealPotassiumMin": 110, "idealPotassiumMax": 280,
        "idealPhMin": 5.5, "idealPhMax": 6.5,
        "ureaPerAcre": 110, "dapPerAcre": 50, "mopPerAcre": 35, "sspPerAcre": 100,
        "npkRatio": "4:2:1",
        "applicationSchedule": "Basal: 50% N (55kg Urea) + full P (50kg DAP) + 50% K (17kg MOP) at transplanting. 1st Top dress: 25% N at tillering (21 days). 2nd Top dress: 25% N at panicle initiation (45 days). Remaining K at panicle.",
        "organicAlternative": "Vermicompost 2t/acre + Azolla green manure + Neem cake 200kg/acre + PSB (Phosphate Solubilizing Bacteria)",
        "micronutrientTips": "Apply Zinc Sulphate 10kg/acre for Zinc deficiency (common in rice). Iron deficiency: FeSO4 5kg/acre."
    },
    {
        "id": "wheat_rabi", "cropId": "wheat", "season": "Rabi",
        "idealNitrogenMin": 280, "idealNitrogenMax": 560,
        "idealPhosphorusMin": 15, "idealPhosphorusMax": 30,
        "idealPotassiumMin": 120, "idealPotassiumMax": 280,
        "idealPhMin": 6.0, "idealPhMax": 7.5,
        "ureaPerAcre": 130, "dapPerAcre": 55, "mopPerAcre": 25, "sspPerAcre": 110,
        "npkRatio": "6:3:1",
        "applicationSchedule": "Basal: 50% N + full P + full K at sowing. 1st Top dress: 25% N at first irrigation (21 days - CRI stage). 2nd Top dress: 25% N at boot/heading stage.",
        "organicAlternative": "FYM 5t/acre + Vermicompost 1.5t/acre + Azotobacter seed treatment",
        "micronutrientTips": "Zinc Sulphate 10kg/acre. For manganese deficiency: MnSO4 5kg/acre spray."
    },
    {
        "id": "cotton_kharif", "cropId": "cotton", "season": "Kharif",
        "idealNitrogenMin": 280, "idealNitrogenMax": 450,
        "idealPhosphorusMin": 15, "idealPhosphorusMax": 25,
        "idealPotassiumMin": 150, "idealPotassiumMax": 300,
        "idealPhMin": 6.0, "idealPhMax": 8.0,
        "ureaPerAcre": 100, "dapPerAcre": 60, "mopPerAcre": 40, "sspPerAcre": 120,
        "npkRatio": "3:2:1",
        "applicationSchedule": "Basal: Full P + Full K + 20% N at sowing. Top dress 1: 30% N at squaring (40 days). Top dress 2: 30% N at flowering (60 days). Top dress 3: 20% N at boll development.",
        "organicAlternative": "Castor cake 500kg/acre + Vermicompost 2t/acre + Neem cake 200kg/acre",
        "micronutrientTips": "Boron (Borax 5kg/acre) critical for boll formation. MgSO4 10kg/acre for Magnesium."
    },
    {
        "id": "tomato_kharif", "cropId": "tomato", "season": "Kharif",
        "idealNitrogenMin": 300, "idealNitrogenMax": 500,
        "idealPhosphorusMin": 20, "idealPhosphorusMax": 40,
        "idealPotassiumMin": 200, "idealPotassiumMax": 350,
        "idealPhMin": 6.0, "idealPhMax": 7.0,
        "ureaPerAcre": 90, "dapPerAcre": 65, "mopPerAcre": 50, "sspPerAcre": 130,
        "npkRatio": "2:1:2",
        "applicationSchedule": "Basal: Full P + 50% K + 25% N at transplanting. Top dress 1: 25% N at 30 days. Top dress 2: 25% N + 25% K at flowering. Top dress 3: 25% N + 25% K at fruiting.",
        "organicAlternative": "Vermicompost 3t/acre + Neem cake 250kg/acre + Trichoderma soil application",
        "micronutrientTips": "Calcium (CaCl2 spray 0.5%) to prevent blossom end rot. Boron (Borax 2kg/acre)."
    },
    {
        "id": "potato_rabi", "cropId": "potato", "season": "Rabi",
        "idealNitrogenMin": 280, "idealNitrogenMax": 500,
        "idealPhosphorusMin": 25, "idealPhosphorusMax": 50,
        "idealPotassiumMin": 200, "idealPotassiumMax": 350,
        "idealPhMin": 5.5, "idealPhMax": 6.5,
        "ureaPerAcre": 105, "dapPerAcre": 75, "mopPerAcre": 55, "sspPerAcre": 150,
        "npkRatio": "3:2:2.5",
        "applicationSchedule": "Basal: Full P + Full K + 50% N at planting. Top dress: 50% N at earthing up (30-35 days after planting).",
        "organicAlternative": "FYM 10t/acre + Vermicompost 2t/acre + PSB + Azotobacter",
        "micronutrientTips": "Zinc Sulphate 10kg/acre. Boron (Borax 5kg/acre). Avoid excess lime (lowers Zn availability)."
    },
    # Add more crops: maize, sugarcane, onion, soybean, chickpea, groundnut, mustard, etc.
    # Source: ICAR Crop Production guides, State Agriculture University recommendations
]

for rule in fertilizer_rules:
    columns = ", ".join(rule.keys())
    placeholders = ", ".join(["?"] * len(rule))
    cursor.execute(f"INSERT INTO fertilizer_rules ({columns}) VALUES ({placeholders})", list(rule.values()))
```

### 10A.4 SoilViewModel.kt

```kotlin
package com.aikosh.krishidrishti.ui.screens.soil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.data.soil.FertilizerCalculator
import com.aikosh.krishidrishti.data.soil.FertilizerDosage
import com.aikosh.krishidrishti.data.soil.SoilHealthAnalyzer
import com.aikosh.krishidrishti.data.soil.SoilHealthResult
import com.aikosh.krishidrishti.data.repository.SoilRepository
import com.aikosh.krishidrishti.data.remote.api.WeatherApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SoilDashboardState(
    val recentTests: List<SoilTestUiModel> = emptyList(),
    val currentMoisture: SoilMoistureUiModel? = null,
    val isLoadingMoisture: Boolean = false,
    val testCount: Int = 0
)

data class SoilTestInputState(
    val nitrogen: String = "",
    val phosphorus: String = "",
    val potassium: String = "",
    val ph: String = "",
    val ec: String = "",
    val organicCarbon: String = "",
    val soilType: String = "Loamy",
    val fieldName: String = "",
    val fieldSizeAcres: String = "1",
    val isAnalyzing: Boolean = false,
    val result: SoilHealthResult? = null,
    val error: String? = null
)

data class FertilizerCalcState(
    val selectedCrop: String = "",
    val season: String = "Kharif",
    val fieldSizeAcres: String = "1",
    val useSoilTestData: Boolean = false,  // Use latest soil test values to adjust
    val isCalculating: Boolean = false,
    val result: FertilizerDosage? = null,
    val availableCrops: List<String> = emptyList()
)

data class SoilMoistureUiModel(
    val surfaceMoisture: Double,        // 0-1cm depth
    val rootZoneMoisture: Double,       // 1-3cm depth
    val deepMoisture: Double,           // 3-9cm depth
    val soilTemperature: Double,        // Surface temp
    val irrigationAdvice: String,       // "No irrigation needed" / "Irrigate soon"
    val lastUpdated: String
)

@HiltViewModel
class SoilViewModel @Inject constructor(
    private val soilAnalyzer: SoilHealthAnalyzer,
    private val fertilizerCalculator: FertilizerCalculator,
    private val soilRepository: SoilRepository,
    private val weatherApi: WeatherApi   // Open-Meteo soil moisture (FREE)
) : ViewModel() {

    private val _dashboardState = MutableStateFlow(SoilDashboardState())
    val dashboardState = _dashboardState.asStateFlow()

    private val _testInputState = MutableStateFlow(SoilTestInputState())
    val testInputState = _testInputState.asStateFlow()

    private val _fertilizerState = MutableStateFlow(FertilizerCalcState())
    val fertilizerState = _fertilizerState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            soilRepository.getAllTests().collect { tests ->
                _dashboardState.update {
                    it.copy(
                        recentTests = tests.map { t -> t.toUiModel() },
                        testCount = tests.size
                    )
                }
            }
        }
    }

    // === SOIL HEALTH ANALYSIS ===

    fun analyzeSoil() {
        val state = _testInputState.value
        _testInputState.update { it.copy(isAnalyzing = true, error = null) }

        viewModelScope.launch {
            try {
                val result = soilAnalyzer.analyze(
                    nitrogen = state.nitrogen.toFloatOrNull() ?: 0f,
                    phosphorus = state.phosphorus.toFloatOrNull() ?: 0f,
                    potassium = state.potassium.toFloatOrNull() ?: 0f,
                    ph = state.ph.toFloatOrNull() ?: 7f,
                    ec = state.ec.toFloatOrNull() ?: 0f,
                    organicCarbon = state.organicCarbon.toFloatOrNull() ?: 0f,
                    soilType = state.soilType
                )

                // Save test to DB
                soilRepository.saveSoilTest(
                    nitrogen = state.nitrogen.toFloatOrNull() ?: 0f,
                    phosphorus = state.phosphorus.toFloatOrNull() ?: 0f,
                    potassium = state.potassium.toFloatOrNull() ?: 0f,
                    ph = state.ph.toFloatOrNull() ?: 7f,
                    ec = state.ec.toFloatOrNull() ?: 0f,
                    organicCarbon = state.organicCarbon.toFloatOrNull() ?: 0f,
                    soilType = state.soilType,
                    healthScore = result.overallScore,
                    healthGrade = result.grade,
                    fieldName = state.fieldName,
                    fieldSizeAcres = state.fieldSizeAcres.toFloatOrNull() ?: 1f
                )

                _testInputState.update {
                    it.copy(isAnalyzing = false, result = result)
                }
            } catch (e: Exception) {
                _testInputState.update {
                    it.copy(isAnalyzing = false, error = e.message)
                }
            }
        }
    }

    // === FERTILIZER CALCULATOR ===

    fun calculateFertilizer() {
        val state = _fertilizerState.value
        _fertilizerState.update { it.copy(isCalculating = true) }

        viewModelScope.launch {
            // Optionally get latest soil test values
            var soilN: Float? = null
            var soilP: Float? = null
            var soilK: Float? = null

            if (state.useSoilTestData) {
                val latestTest = soilRepository.getLatestTest()
                soilN = latestTest?.nitrogen
                soilP = latestTest?.phosphorus
                soilK = latestTest?.potassium
            }

            val result = fertilizerCalculator.calculate(
                cropId = state.selectedCrop,
                season = state.season,
                fieldSizeAcres = state.fieldSizeAcres.toFloatOrNull() ?: 1f,
                soilNitrogen = soilN,
                soilPhosphorus = soilP,
                soilPotassium = soilK
            )

            _fertilizerState.update {
                it.copy(isCalculating = false, result = result)
            }
        }
    }

    // === SOIL MOISTURE (Open-Meteo FREE API) ===

    fun loadSoilMoisture(latitude: Double, longitude: Double) {
        _dashboardState.update { it.copy(isLoadingMoisture = true) }

        viewModelScope.launch {
            try {
                val weather = weatherApi.getWeather(latitude, longitude)
                val hourly = weather.hourly

                // Get latest readings
                val surfaceMoisture = hourly?.soilMoisture0to1?.lastOrNull() ?: 0.0
                val rootZone = hourly?.soilMoisture1to3?.lastOrNull() ?: 0.0
                val deepMoisture = hourly?.soilMoisture3to9?.lastOrNull() ?: 0.0
                val soilTemp = hourly?.soilTemp?.lastOrNull() ?: 0.0

                // Simple irrigation advice
                val advice = when {
                    surfaceMoisture < 0.1 -> "Soil is very dry. Irrigate immediately!"
                    surfaceMoisture < 0.2 -> "Soil moisture is low. Plan irrigation within 1-2 days."
                    surfaceMoisture < 0.3 -> "Soil moisture is adequate. No irrigation needed now."
                    else -> "Soil is well moisturized. Avoid over-watering."
                }

                _dashboardState.update {
                    it.copy(
                        isLoadingMoisture = false,
                        currentMoisture = SoilMoistureUiModel(
                            surfaceMoisture = surfaceMoisture,
                            rootZoneMoisture = rootZone,
                            deepMoisture = deepMoisture,
                            soilTemperature = soilTemp,
                            irrigationAdvice = advice,
                            lastUpdated = "Just now"
                        )
                    )
                }
            } catch (e: Exception) {
                _dashboardState.update { it.copy(isLoadingMoisture = false) }
            }
        }
    }

    // Update input fields
    fun updateNitrogen(value: String) { _testInputState.update { it.copy(nitrogen = value) } }
    fun updatePhosphorus(value: String) { _testInputState.update { it.copy(phosphorus = value) } }
    fun updatePotassium(value: String) { _testInputState.update { it.copy(potassium = value) } }
    fun updatePh(value: String) { _testInputState.update { it.copy(ph = value) } }
    fun updateEc(value: String) { _testInputState.update { it.copy(ec = value) } }
    fun updateOC(value: String) { _testInputState.update { it.copy(organicCarbon = value) } }
    fun updateSoilType(value: String) { _testInputState.update { it.copy(soilType = value) } }
    fun updateFieldName(value: String) { _testInputState.update { it.copy(fieldName = value) } }
    fun updateSelectedCrop(value: String) { _fertilizerState.update { it.copy(selectedCrop = value) } }
    fun updateSeason(value: String) { _fertilizerState.update { it.copy(season = value) } }
    fun updateFertFieldSize(value: String) { _fertilizerState.update { it.copy(fieldSizeAcres = value) } }
    fun toggleUseSoilTestData() { _fertilizerState.update { it.copy(useSoilTestData = !it.useSoilTestData) } }
}
```

### 10A.5 Soil Dashboard Screen Design

```
=====================================
SOIL HEALTH HUB (SoilSathi Tab)
=====================================
┌─────────────────────────────────┐
│  ← Soil Health (मिट्टी स्वास्थ्य) │
├─────────────────────────────────┤
│                                 │
│  ┌────────────┐ ┌────────────┐  │
│  │ 🧪 TEST    │ │ 🌱 FERT.  │  │
│  │ Soil       │ │ Calculator │  │
│  │ Analysis   │ │            │  │
│  └────────────┘ └────────────┘  │
│                                 │
│  ┌─ Soil Moisture (Live) ────┐  │
│  │ Surface (0-1cm):  ███░ 28%│  │
│  │ Root (1-3cm):     ████ 35%│  │
│  │ Deep (3-9cm):     █████ 42│  │
│  │ Temp: 24°C                │  │
│  │ 💧 Moisture adequate.     │  │
│  │    No irrigation needed.  │  │
│  └───────────────────────────┘  │
│                                 │
│  Recent Tests ──────────────    │
│  ┌──┐ North Field  Score: 72  │
│  │🧪│ Good | Loamy | 3 days   │
│  └──┘                           │
│  ┌──┐ South Field  Score: 45  │
│  │🧪│ Fair | Clayey | 1 week  │
│  └──┘                           │
│                                 │
└─────────────────────────────────┘


=====================================
SOIL TEST RESULT SCREEN
=====================================
┌─────────────────────────────────┐
│  ← Soil Test Result             │
├─────────────────────────────────┤
│                                 │
│  ┌───────────────────────────┐  │
│  │      HEALTH SCORE         │  │
│  │                           │  │
│  │     ┌───────────┐        │  │
│  │     │    72      │        │  │
│  │     │   GOOD     │        │  │
│  │     └───────────┘        │  │
│  │   (circular gauge)        │  │
│  └───────────────────────────┘  │
│                                 │
│  NPK Analysis                   │
│  ┌───────────────────────────┐  │
│  │ N (Nitrogen):  240 kg/ha  │  │
│  │ ██████░░░░  LOW           │  │
│  │ Ideal: 280-560 kg/ha      │  │
│  │                           │  │
│  │ P (Phosphorus): 18 kg/ha  │  │
│  │ ████████░░  MEDIUM        │  │
│  │ Ideal: 10-25 kg/ha        │  │
│  │                           │  │
│  │ K (Potassium): 320 kg/ha  │  │
│  │ ██████████  HIGH          │  │
│  │ Ideal: 110-280 kg/ha      │  │
│  └───────────────────────────┘  │
│                                 │
│  pH: 6.8 (Neutral) ✅           │
│  EC: 0.8 dS/m (Normal) ✅       │
│  OC: 0.35% (Low) ⚠️            │
│                                 │
│  Recommendations                │
│  ┌───────────────────────────┐  │
│  │ 1. Nitrogen is low. Apply │  │
│  │    Urea @ 50-60 kg/acre   │  │
│  │                           │  │
│  │ 2. Organic carbon is low. │  │
│  │    Add FYM @ 5 tonnes/acre│  │
│  └───────────────────────────┘  │
│                                 │
│  Suitable Crops                 │
│  [Wheat] [Rice] [Maize] [Onion] │
│                                 │
│  [📊 View Fertilizer Calc]      │
│  [💾 Save Test]                 │
│                                 │
└─────────────────────────────────┘


=====================================
FERTILIZER CALCULATOR SCREEN
=====================================
┌─────────────────────────────────┐
│  ← Fertilizer Calculator        │
├─────────────────────────────────┤
│                                 │
│  Select Crop:                   │
│  ┌───────────────────────────┐  │
│  │ [Rice ▼]                  │  │
│  └───────────────────────────┘  │
│                                 │
│  Season:                        │
│  [Kharif] [Rabi] [Zaid]         │
│                                 │
│  Field Size:                    │
│  ┌──────────┐                   │
│  │ 2.5 acres│                   │
│  └──────────┘                   │
│                                 │
│  ☑ Use my soil test data        │
│    (adjusts dosage for your     │
│     soil's current NPK levels)  │
│                                 │
│  [CALCULATE]                    │
│                                 │
│  ┌─ Result ──────────────────┐  │
│  │ For: Rice (Kharif)        │  │
│  │ Field: 2.5 acres          │  │
│  │ NPK Ratio: 4:2:1          │  │
│  │ * Adjusted for your soil  │  │
│  │                           │  │
│  │ Urea:  206 kg  (₹1,236)  │  │
│  │ DAP:   94 kg   (₹2,538)  │  │
│  │ MOP:   66 kg   (₹1,122)  │  │
│  │ ─────────────────────     │  │
│  │ Est. Cost: ₹4,896         │  │
│  │                           │  │
│  │ Application Schedule:     │  │
│  │ Basal: 50% N + full P +   │  │
│  │ 50% K at transplanting.   │  │
│  │ Top dress 1: 25% N at     │  │
│  │ tillering (21 days)...    │  │
│  │                           │  │
│  │ 🌿 Organic Alternative:   │  │
│  │ Vermicompost 5t + Azolla  │  │
│  │ + Neem cake 500kg         │  │
│  └───────────────────────────┘  │
│                                 │
└─────────────────────────────────┘
```

### 10A.6 SoilSathi APIs Used (All FREE)

| API | URL | Data | Cost |
|-----|-----|------|------|
| **Open-Meteo Soil Moisture** | `https://api.open-meteo.com/v1/forecast?hourly=soil_moisture_0_to_1cm,soil_moisture_1_to_3cm,soil_moisture_3_to_9cm,soil_temperature_0cm` | Real-time soil moisture at multiple depths + temperature | FREE, no key, unlimited |
| **Soil Health Card Portal** | `https://soilhealth.dac.gov.in/` | Govt soil test data by farm | FREE (web scraping for reference data) |
| **ICAR Standards** | Pre-bundled in app as rules | NPK ranges, pH ranges, fertilizer dosages | Bundled offline (FREE) |
| **Fertilizer Prices** | Firebase Remote Config | Updated fertilizer prices | Firebase free tier |

### 10A.7 SoilSathi — What's Free, What's Not

| Feature | Server/API Needed? | Cost | Status |
|---------|-------------------|------|--------|
| Soil Health Analysis (NPK/pH scoring) | NO — rule-based on-device | FREE | Fully Offline |
| Fertilizer Calculator | NO — lookup from local DB | FREE | Fully Offline |
| Crop-Soil Compatibility | NO — rule-based on-device | FREE | Fully Offline |
| Soil Moisture (real-time) | Open-Meteo API | FREE, no key | Online |
| Soil Test History | Room/SQLite | FREE | Fully Offline |
| Fertilizer Prices Update | Firebase Remote Config | FREE tier | Online (optional) |

**Verdict**: All SoilSathi features pass your constraints. Zero paid APIs, zero server, zero ML model needed. 100% rule-based + free APIs.

---

## 12. build.gradle.kts (App Level)

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")  // Firebase
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.aikosh.krishidrishti"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aikosh.krishidrishti"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildFeatures {
        compose = true
    }

    // Don't compress tflite model
    aaptOptions {
        noCompress("tflite")
    }
}

dependencies {
    // === Core ===
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    // === Compose ===
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // === Hilt DI ===
    implementation("com.google.dagger:hilt-android:2.53.1")
    ksp("com.google.dagger:hilt-compiler:2.53.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // === Room Database ===
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // === TensorFlow Lite (ML) ===
    implementation("org.tensorflow:tensorflow-lite:2.16.1")
    implementation("org.tensorflow:tensorflow-lite-support:0.4.4")
    // Optional: GPU delegate for faster inference on supported devices
    implementation("org.tensorflow:tensorflow-lite-gpu:2.16.1")

    // === CameraX ===
    val cameraVersion = "1.4.1"
    implementation("androidx.camera:camera-core:$cameraVersion")
    implementation("androidx.camera:camera-camera2:$cameraVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraVersion")
    implementation("androidx.camera:camera-view:$cameraVersion")

    // === Networking (Ktor) ===
    val ktorVersion = "3.0.3"
    implementation("io.ktor:ktor-client-android:$ktorVersion")
    implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")

    // === Kotlinx Serialization ===
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // === Image Loading ===
    implementation("io.coil-kt:coil-compose:2.7.0")

    // === Charts ===
    implementation("com.patrykandpatrick.vico:compose-m3:2.0.1")

    // === Location ===
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // === DataStore (Preferences) ===
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // === Firebase (FREE tier) ===
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")

    // === Ads (Revenue) ===
    implementation("com.google.android.gms:play-services-ads:23.6.0")

    // === Testing ===
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("io.mockk:mockk:1.13.13")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
```

---

## 13. UI/UX DESIGN SPECIFICATIONS

### 13.1 Color Palette (Agriculture / Earth Theme)

```kotlin
// Color.kt
// Primary: Fresh Green (crops, health)
val Green50 = Color(0xFFE8F5E9)
val Green100 = Color(0xFFC8E6C9)
val Green500 = Color(0xFF4CAF50)   // Primary
val Green700 = Color(0xFF388E3C)   // Primary Dark
val Green900 = Color(0xFF1B5E20)

// Secondary: Earth Brown (soil, organic)
val Brown50 = Color(0xFFEFEBE9)
val Brown500 = Color(0xFF795548)   // Secondary
val Brown700 = Color(0xFF5D4037)

// Accent: Sunflower Yellow (alerts, highlights)
val Yellow500 = Color(0xFFFFC107)
val Yellow700 = Color(0xFFFFA000)

// Semantic
val DiseaseRed = Color(0xFFE53935)     // Disease detected
val HealthyGreen = Color(0xFF43A047)   // Healthy plant
val WarningOrange = Color(0xFFFB8C00)  // Low confidence

// Background
val Cream = Color(0xFFFFFDE7)          // Light mode background
val DarkSoil = Color(0xFF1A1A1A)       // Dark mode background
```

### 12.2 Typography

```kotlin
// Type.kt — Use Noto Sans for Indian language support
// Download: https://fonts.google.com/noto
// Noto Sans Devanagari, Noto Sans Tamil, Noto Sans Telugu, etc.

val KrishiTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.noto_sans_bold)),
        fontSize = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.noto_sans_semibold)),
        fontSize = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.noto_sans_regular)),
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily(Font(R.font.noto_sans_regular)),
        fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily(Font(R.font.noto_sans_medium)),
        fontSize = 14.sp
    )
)
```

### 12.3 Screen Designs

```
=====================================
HOME SCREEN
=====================================
┌─────────────────────────────────┐
│  KrishiDrishti          [Lang] [⚙]│
│  कृषि दृष्टि                     │
├─────────────────────────────────┤
│                                 │
│  ┌───────────────────────────┐  │
│  │  🌡️ Weather Widget        │  │
│  │  28°C  Sunny              │  │
│  │  Humidity: 65%  Wind: 12  │  │
│  │  📍 Pune, Maharashtra     │  │
│  └───────────────────────────┘  │
│                                 │
│  ┌────────────┐ ┌────────────┐  │
│  │  📷 SCAN   │ │  📚 CROPS  │  │
│  │  Detect    │ │  Browse    │  │
│  │  Disease   │ │  Info      │  │
│  └────────────┘ └────────────┘  │
│                                 │
│  ┌────────────┐ ┌────────────┐  │
│  │  📋 HISTORY│ │  ❓ FAQ    │  │
│  │  Past      │ │  KCC       │  │
│  │  Scans     │ │  Answers   │  │
│  └────────────┘ └────────────┘  │
│                                 │
│  Recent Scans ──────────────    │
│  ┌──┐ Tomato Early Blight 96%  │
│  │📸│ 2 hours ago              │
│  └──┘                           │
│  ┌──┐ Potato - Healthy 99%     │
│  │📸│ Yesterday                 │
│  └──┘                           │
│                                 │
├─────────────────────────────────┤
│  [Home]  [Scan]  [History] [More]│
└─────────────────────────────────┘


=====================================
SCAN RESULT SCREEN
=====================================
┌─────────────────────────────────┐
│  ← Detection Result             │
├─────────────────────────────────┤
│                                 │
│  ┌───────────────────────────┐  │
│  │                           │  │
│  │     [Captured Leaf Image] │  │
│  │                           │  │
│  └───────────────────────────┘  │
│                                 │
│  ┌───────────────────────────┐  │
│  │  🔴 DISEASE DETECTED      │  │
│  │                           │  │
│  │  Early Blight             │  │
│  │  अगेती अंगमारी              │  │
│  │                           │  │
│  │  Crop: Tomato (टमाटर)     │  │
│  │  Confidence: ████████░ 96%│  │
│  │  Severity: ⚠️ Medium      │  │
│  │  Caused by: A. solani     │  │
│  └───────────────────────────┘  │
│                                 │
│  SYMPTOMS                       │
│  ┌───────────────────────────┐  │
│  │ Dark brown circular spots │  │
│  │ with concentric rings on  │  │
│  │ lower leaves...           │  │
│  └───────────────────────────┘  │
│                                 │
│  TREATMENT                      │
│  ┌───────────────────────────┐  │
│  │ 💊 Chemical:              │  │
│  │ Mancozeb 75% WP @ 2g/L   │  │
│  │                           │  │
│  │ 🌿 Organic:               │  │
│  │ Neem oil (5ml/L),         │  │
│  │ Trichoderma viride        │  │
│  └───────────────────────────┘  │
│                                 │
│  PREVENTION                     │
│  ┌───────────────────────────┐  │
│  │ • Crop rotation           │  │
│  │ • Remove infected debris  │  │
│  │ • Avoid overhead watering │  │
│  └───────────────────────────┘  │
│                                 │
│  [📷 Scan Again] [💾 Save Note] │
│                                 │
└─────────────────────────────────┘
```

---

## 14. AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Camera for scanning -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-feature android:name="android.hardware.camera" android:required="false" />

    <!-- Internet for weather API only -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <!-- Location for weather -->
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

    <application
        android:name=".KrishiDrishtiApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.KrishiDrishti"
        android:localeConfig="@xml/locales_config">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- AdMob App ID -->
        <meta-data
            android:name="com.google.android.gms.ads.APPLICATION_ID"
            android:value="ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY" />

        <!-- FileProvider for camera images -->
        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.fileprovider"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/file_paths" />
        </provider>

    </application>
</manifest>
```

---

## 15. MULTI-LANGUAGE SUPPORT

### String Resources Structure

```xml
<!-- res/values/strings.xml (English - default) -->
<resources>
    <string name="app_name">KrishiDrishti</string>
    <string name="scan_crop">Scan Crop</string>
    <string name="point_camera_at_leaf">Point camera at the affected leaf</string>
    <string name="analyzing_leaf">Analyzing leaf...</string>
    <string name="disease_detected">Disease Detected</string>
    <string name="healthy_plant">Healthy Plant!</string>
    <string name="confidence">Confidence</string>
    <string name="symptoms">Symptoms</string>
    <string name="treatment">Treatment</string>
    <string name="chemical_treatment">Chemical Treatment</string>
    <string name="organic_treatment">Organic Treatment</string>
    <string name="prevention">Prevention Tips</string>
    <string name="scan_history">Scan History</string>
    <string name="weather">Weather</string>
    <string name="crop_encyclopedia">Crop Encyclopedia</string>
    <string name="ask_kcc">Ask KCC</string>
    <string name="settings">Settings</string>
    <string name="language">Language</string>
    <string name="scan_again">Scan Again</string>
    <string name="no_disease">No disease detected. Your crop looks healthy!</string>
</resources>

<!-- res/values-hi/strings.xml (Hindi) -->
<resources>
    <string name="app_name">कृषि दृष्टि</string>
    <string name="scan_crop">फसल स्कैन करें</string>
    <string name="point_camera_at_leaf">प्रभावित पत्ती पर कैमरा लगाएं</string>
    <string name="analyzing_leaf">पत्ती का विश्लेषण हो रहा है...</string>
    <string name="disease_detected">रोग पाया गया</string>
    <string name="healthy_plant">स्वस्थ पौधा!</string>
    <string name="confidence">विश्वास</string>
    <string name="symptoms">लक्षण</string>
    <string name="treatment">उपचार</string>
    <string name="chemical_treatment">रासायनिक उपचार</string>
    <string name="organic_treatment">जैविक उपचार</string>
    <string name="prevention">रोकथाम के उपाय</string>
    <string name="scan_history">स्कैन इतिहास</string>
    <string name="weather">मौसम</string>
    <string name="crop_encyclopedia">फसल विश्वकोश</string>
    <string name="ask_kcc">KCC से पूछें</string>
    <string name="settings">सेटिंग्स</string>
    <string name="language">भाषा</string>
    <string name="scan_again">फिर से स्कैन करें</string>
    <string name="no_disease">कोई रोग नहीं पाया गया। आपकी फसल स्वस्थ है!</string>
</resources>
```

**Fonts needed** (all free from Google Fonts):
- `Noto Sans` — English, base
- `Noto Sans Devanagari` — Hindi, Marathi
- `Noto Sans Tamil` — Tamil
- `Noto Sans Telugu` — Telugu
- `Noto Sans Kannada` — Kannada
- `Noto Sans Bengali` — Bengali
- `Noto Sans Gujarati` — Gujarati

Download: https://fonts.google.com/noto

---

## 16. MONETIZATION SETUP

| Method | Implementation | Expected Revenue |
|--------|---------------|-----------------|
| **Banner Ad** | Bottom of Home screen, bottom of Result screen | $0.50-2 eCPM |
| **Interstitial Ad** | After every 3rd scan (non-intrusive) | $2-5 eCPM |
| **Rewarded Ad** | "Watch ad to unlock detailed treatment report" | $5-15 eCPM |
| **Premium (V2)** | Remove ads, unlimited scan history export, crop calendar | $1.99/month or $9.99/year |

**AdMob setup**: Free. Create account at https://admob.google.com. Create ad units. Add ad unit IDs to the app.

---

## 17. FIREBASE SETUP (FREE TIER)

| Service | Free Tier Limit | Our Usage |
|---------|----------------|-----------|
| Analytics | Unlimited events | Track scans, feature usage |
| Crashlytics | Unlimited | Crash reports |
| Remote Config | Unlimited | Feature flags, disease DB version |
| Firestore (V2) | 1 GB storage, 50K reads/day | Community tips (future) |

**No billing required** for Spark (free) plan.

---

## 18. BUILD & RELEASE CHECKLIST

### Phase 1: Model Training (Week 1)
- [ ] Download PlantVillage dataset from Kaggle
- [ ] Download Indian crop disease datasets (rice, wheat, cotton)
- [ ] Train MobileNetV2 model on Google Colab (free GPU)
- [ ] Convert to TFLite with quantization
- [ ] Test model accuracy on held-out test set (target: >95%)
- [ ] Export labels.txt and model.tflite

### Phase 2: Database Preparation (Week 1)
- [ ] Create disease treatment database (38 diseases, all 8 languages)
- [ ] Create crop encyclopedia data (50+ crops)
- [ ] Download and process KCC FAQ data from data.gov.in
- [ ] Create fertilizer rules database (15+ crops x seasons, ICAR standards)
- [ ] Create soil-crop compatibility rules (pH ranges, soil types)
- [ ] Generate pre-populated SQLite DB file (diseases + crops + FAQ + fertilizer rules)
- [ ] Validate all Hindi/regional language translations

### Phase 3: Core App Development (Weeks 2-3)
- [ ] Setup Android project with Compose + Hilt + Room
- [ ] Implement TFLite classifier wrapper
- [ ] Build camera screen with CameraX
- [ ] Build result screen with disease info + treatment
- [ ] Build scan history screen
- [ ] Implement weather API integration (Open-Meteo)
- [ ] Build weather dashboard screen
- [ ] Build crop encyclopedia browsing
- [ ] Build FAQ search screen
- [ ] Implement SoilHealthAnalyzer (rule-based NPK/pH scoring engine)
- [ ] Implement FertilizerCalculator (crop-wise dosage with soil-test adjustment)
- [ ] Build Soil Dashboard screen (hub for all soil features)
- [ ] Build Soil Test Input screen (NPK, pH, EC, OC form)
- [ ] Build Soil Test Result screen (health score gauge + recommendations)
- [ ] Build Fertilizer Calculator screen (crop picker, field size, dosage result)
- [ ] Build Soil Moisture screen (Open-Meteo real-time data + irrigation advice)
- [ ] Build Soil Test History screen (past tests with trend)
- [ ] Add multi-language support (8 languages)
- [ ] Add settings screen (language, location)

### Phase 4: Polish & Testing (Week 4)
- [ ] Test on 5+ different Android devices
- [ ] Test all 8 languages display correctly
- [ ] Test offline functionality (airplane mode)
- [ ] Performance testing (model inference time)
- [ ] Add AdMob ads (banner, interstitial, rewarded)
- [ ] Setup Firebase Analytics + Crashlytics
- [ ] Create app icon and splash screen
- [ ] Write Play Store description in English + Hindi
- [ ] Create screenshots for Play Store listing
- [ ] Privacy policy page (required for Play Store)
- [ ] Release to Google Play Store

---

## 19. PLAY STORE LISTING

**App Name**: KrishiDrishti - Crop Disease & Soil Health
**Short Description**: Snap crop leaf for disease diagnosis. Analyze soil health, get fertilizer dosage. Works offline in 8 Indian languages.
**Category**: Agriculture (Primary), Education (Secondary)
**Content Rating**: Everyone
**Price**: Free (with ads)
**Target Countries**: India (primary), Bangladesh, Nepal, Sri Lanka

**Keywords**: crop disease detection, plant disease, farming app, kisan app, agriculture, fasal rog, crop doctor, plant identifier, leaf disease, farming assistant, soil health, soil test, fertilizer calculator, NPK, mitti parikshan, khad calculator

---

## 20. LINKS & RESOURCES SUMMARY

| Resource | URL |
|----------|-----|
| PlantVillage Dataset | https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset |
| Rice Leaf Disease Dataset | https://www.kaggle.com/datasets/vbookshelf/rice-leaf-diseases |
| Cotton Disease Dataset | https://www.kaggle.com/datasets/janmejaybhoi/cotton-disease-dataset |
| Indian Crop Disease | https://www.kaggle.com/datasets/aman2000jaiswal/indian-crop-disease-dataset |
| AI Kosh Portal | https://aikosh.indiaai.gov.in |
| Open-Meteo API Docs | https://open-meteo.com/en/docs |
| TFLite Android Guide | https://www.tensorflow.org/lite/guide/android |
| CameraX Docs | https://developer.android.com/media/camera/camerax |
| Noto Fonts | https://fonts.google.com/noto |
| KCC Data (data.gov.in) | https://data.gov.in (search "Kisan Call Centre") |
| Google Colab (Free GPU) | https://colab.research.google.com |
| AdMob | https://admob.google.com |
| Firebase Console | https://console.firebase.google.com |
| Play Console | https://play.google.com/console |

---

## 21. COST BREAKDOWN

| Item | Cost |
|------|------|
| Model training (Google Colab) | FREE |
| Open-Meteo API | FREE (no key, no limits) |
| Firebase Spark plan | FREE |
| TFLite runtime | FREE |
| All libraries | FREE (open source) |
| Google Play Developer account | $25 one-time |
| AdMob | FREE (earns money) |
| **TOTAL** | **$25 one-time** |

---

*This document is self-contained. Any developer or AI model can build the complete KrishiDrishti app by following this plan step by step.*
