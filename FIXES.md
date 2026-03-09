# KrishiDrishti — All Fixes Required

> Complete list of issues found during code review + exact fix code for each.

---

## Fix 1: 🔴 Create `assets/` Directory & `labels.txt`

The `app/src/main/assets/` directory is **completely missing**. Without it, `PlantDiseaseClassifier` will crash on launch.

### Steps:

**1a. Create the directory:**
```powershell
mkdir app\src\main\assets
```

**1b. Create `labels.txt`** — Save as `app/src/main/assets/labels.txt`:
```text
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

**1c. Download the TFLite model** — Place as `app/src/main/assets/plant_disease_model.tflite`

Options to get the model:
1. **Google Colab** (recommended): Use the training script in `impl_krishidrishti.md` Section 4.3
2. **Kaggle**: Search "PlantVillage TFLite" in Models tab
3. **ModelNova**: https://modelnova.ai — search "plant disease TFLite"
4. **GitHub**: https://github.com/e9t/plant-disease-classification-tflite

---

## Fix 2: 🔴 Gallery Image Not Classified

**File:** `app/src/main/java/com/aikosh/krishidrishti/ui/screens/scan/ScanScreen.kt`

**Problem:** When user picks an image from gallery, it's decoded but `classifyImage()` is never called.

**Current code (line 70-78):**
```kotlin
val galleryLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
) { uri: Uri? ->
    uri?.let {
        val inputStream = context.contentResolver.openInputStream(uri)
        bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
    }
}
```

**Fixed code:**
```kotlin
val galleryLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
) { uri: Uri? ->
    uri?.let {
        val inputStream = context.contentResolver.openInputStream(uri)
        val selectedBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()
        selectedBitmap?.let { bmp ->
            bitmap = bmp
            // Save to cache for history
            val photoFile = File(context.cacheDir, "gallery_${System.currentTimeMillis()}.jpg")
            photoFile.outputStream().use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            viewModel.classifyImage(bmp, photoFile.absolutePath)
        }
    }
}
```

---

## Fix 3: 🔴 Database Pre-population Missing

**File:** `app/src/main/java/com/aikosh/krishidrishti/data/local/db/KrishiDatabase.kt`

**Problem:** Database starts empty — no crops, diseases, FAQ, or fertilizer rules are ever inserted.

**Fix — Add a Room Callback to pre-populate:**

```kotlin
package com.aikosh.krishidrishti.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aikosh.krishidrishti.data.local.db.dao.*
import com.aikosh.krishidrishti.data.local.db.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@Database(
    entities = [
        ScanHistoryEntity::class,
        CropEntity::class,
        DiseaseEntity::class,
        FaqEntity::class,
        SoilTestEntity::class,
        FertilizerRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KrishiDatabase : RoomDatabase() {
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun cropDao(): CropDao
    abstract fun diseaseDao(): DiseaseDao
    abstract fun faqDao(): FaqDao
    abstract fun soilTestDao(): SoilTestDao
    abstract fun fertilizerDao(): FertilizerDao

    companion object {
        private const val DATABASE_NAME = "krishi_db"

        @Volatile
        private var INSTANCE: KrishiDatabase? = null

        fun getInstance(context: Context): KrishiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): KrishiDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                KrishiDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.let { database ->
                                prepopulateDatabase(context, database)
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private suspend fun prepopulateDatabase(context: Context, db: KrishiDatabase) {
            try {
                // Load diseases from assets JSON
                val diseasesJson = context.assets.open("disease_treatments.json")
                    .bufferedReader().use { it.readText() }
                // Parse and insert (you'll need a JSON parser here)

                // Load crops from assets JSON
                val cropsJson = context.assets.open("crop_encyclopedia.json")
                    .bufferedReader().use { it.readText() }
                // Parse and insert

                // Load FAQ from assets JSON
                val faqJson = context.assets.open("kcc_faq.json")
                    .bufferedReader().use { it.readText() }
                // Parse and insert
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
```

**Also needed:** Create the JSON data files in `app/src/main/assets/`:

- `disease_treatments.json` — Array of disease objects with treatments
- `crop_encyclopedia.json` — Array of crop objects
- `kcc_faq.json` — Array of FAQ Q&A pairs

> See `impl_krishidrishti.md` Section 7.3 for the exact data format.

---

## Fix 4: 🟡 Bottom Navigation — Too Many Items (8)

**File:** `app/src/main/java/com/aikosh/krishidrishti/ui/navigation/NavGraph.kt`

**Problem:** 8 bottom nav items is too crowded on mobile devices. Material Design recommends 3-5.

**Fix — Keep 5 primary tabs, move rest to sub-navigation:**

```kotlin
val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Scan.route, R.string.nav_scan, Icons.Filled.Grass, Icons.Outlined.Grass),
    BottomNavItem(Screen.Weather.route, R.string.nav_weather, Icons.Filled.Cloud, Icons.Outlined.Cloud),
    BottomNavItem(Screen.Soil.route, R.string.nav_soil, Icons.Filled.Terrain, Icons.Outlined.Terrain),
    BottomNavItem(Screen.Settings.route, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
)
```

Then add History, Encyclopedia, and FAQ as buttons/cards on the Home screen or in Settings.

---

## Fix 5: 🟡 Add Localized Strings

**Problem:** Only English `values/strings.xml` exists but the app targets 8 languages.

**Fix:** Create the following directories with translated `strings.xml` files:

```
app/src/main/res/
├── values/strings.xml          ← ✅ Already exists (English)
├── values-hi/strings.xml       ← ❌ Create (Hindi)
├── values-ta/strings.xml       ← ❌ Create (Tamil)
├── values-te/strings.xml       ← ❌ Create (Telugu)
├── values-kn/strings.xml       ← ❌ Create (Kannada)
├── values-mr/strings.xml       ← ❌ Create (Marathi)
├── values-bn/strings.xml       ← ❌ Create (Bengali)
└── values-gu/strings.xml       ← ❌ Create (Gujarati)
```

**Example `values-hi/strings.xml`:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">कृषि दृष्टि</string>
    <string name="app_tagline">खींचो। पहचानो। इलाज करो।</string>
    <string name="nav_home">होम</string>
    <string name="nav_scan">स्कैन</string>
    <string name="nav_history">इतिहास</string>
    <string name="nav_weather">मौसम</string>
    <string name="nav_encyclopedia">फसल विश्वकोश</string>
    <string name="nav_faq">प्रश्न-उत्तर</string>
    <string name="nav_soil">मिट्टी</string>
    <string name="nav_settings">सेटिंग्स</string>
    <string name="quick_scan">त्वरित स्कैन</string>
    <string name="recent_scans">हाल के स्कैन</string>
    <string name="point_camera_at_leaf">कैमरा पत्ती की ओर करें</string>
    <string name="analyzing">विश्लेषण हो रहा है…</string>
    <string name="detection_result">पहचान का परिणाम</string>
    <string name="disease_detected">बीमारी पाई गई</string>
    <string name="plant_healthy">पौधा स्वस्थ है</string>
    <string name="confidence">विश्वसनीयता</string>
    <string name="chemical_treatment">रासायनिक उपचार</string>
    <string name="organic_treatment">जैविक उपचार</string>
    <string name="prevention">रोकथाम के उपाय</string>
    <string name="symptoms">लक्षण</string>
    <string name="scan_history">स्कैन इतिहास</string>
    <string name="no_history">अभी तक कोई स्कैन नहीं</string>
    <string name="current_weather">वर्तमान मौसम</string>
    <string name="forecast">7 दिन का पूर्वानुमान</string>
    <string name="temperature">तापमान</string>
    <string name="humidity">नमी</string>
    <string name="soil_dashboard">मिट्टी डैशबोर्ड</string>
    <string name="soil_test">मिट्टी परीक्षण</string>
    <string name="fertilizer_calculator">उर्वरक कैलकुलेटर</string>
    <string name="nitrogen">नाइट्रोजन (N)</string>
    <string name="phosphorus">फॉस्फोरस (P)</string>
    <string name="potassium">पोटैशियम (K)</string>
    <string name="ph_level">pH स्तर</string>
    <string name="health_score">स्वास्थ्य स्कोर</string>
    <string name="loading">लोड हो रहा है…</string>
    <string name="error">त्रुटि</string>
    <string name="retry">पुनः प्रयास</string>
    <string name="ok">ठीक है</string>
    <string name="cancel">रद्द करें</string>
    <string name="save">सहेजें</string>
    <string name="search">खोजें</string>
    <string name="select_from_gallery">गैलरी से चुनें</string>
    <string name="take_photo">फोटो लें</string>
</resources>
```

> **Tip:** You can use Google Translate API or manually translate for Tamil, Telugu, Kannada, Marathi, Bengali, and Gujarati following the same pattern.

---

## Fix 6: 🟡 PlantDiseaseClassifier — Graceful Handling When Model Missing

**File:** `app/src/main/java/com/aikosh/krishidrishti/data/ml/PlantDiseaseClassifier.kt`

**Problem:** If `plant_disease_model.tflite` is missing from assets, the init block crashes.

**Current code catches the exception** but `interpreter` remains null, and `classify()` will throw NPE on `interpreter?.run()` since it returns null and the code proceeds to read `outputArray`.

**Fix — Add null check in `classify()`:**

```kotlin
fun classify(bitmap: Bitmap): ClassificationResult {
    if (interpreter == null) {
        return ClassificationResult(
            diseaseId = "model_not_loaded",
            confidence = 0f,
            isHealthy = false,
            cropName = "Unknown",
            top3 = emptyList()
        )
    }

    val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputImageSize, inputImageSize, true)
    val inputBuffer = convertBitmapToByteBuffer(resizedBitmap)

    val outputArray = Array(1) { FloatArray(numClasses) }
    interpreter?.run(inputBuffer, outputArray)

    // ... rest of existing code
}
```

---

## Fix 7: 🟡 `ScanScreen` — Missing Camera Permission Request

**File:** `app/src/main/java/com/aikosh/krishidrishti/ui/screens/scan/ScanScreen.kt`

**Problem:** The screen directly opens the camera without requesting `CAMERA` permission first. On Android 6.0+, this will crash.

**Fix — Add permission request at the top of `ScanScreen`:**

```kotlin
@Composable
fun ScanScreen(
    onNavigateToResult: (Long) -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
                == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    // ... rest of the composable, but wrap camera preview in:
    if (hasCameraPermission) {
        // camera preview + capture UI
    } else {
        // show "Camera permission required" message with a button to grant
    }
}
```

---

## Priority Order

| # | Fix | Severity | Required to Build? |
|---|-----|----------|-------------------|
| 1 | Create assets dir + labels.txt + download model | 🔴 Critical | YES |
| 2 | Gallery classify bug | 🔴 Critical | No, but gallery won't work |
| 6 | Classifier null safety | 🔴 Critical | No, but will crash without model |
| 7 | Camera permission request | 🔴 Critical | No, but will crash on open |
| 3 | Database pre-population | 🟡 Important | No, but no data to show |
| 4 | Bottom nav cleanup | 🟡 UX | No |
| 5 | Localized strings | 🟡 Feature | No |

---

## Model Download Quick Guide

**Fastest method — Google Colab:**

1. Go to https://colab.research.google.com
2. Create a new notebook
3. Copy the training script from `impl_krishidrishti.md` Section 4.3 (Option B)
4. Upload PlantVillage dataset from: https://www.kaggle.com/datasets/abdallahalidev/plantvillage-dataset
5. Run all cells (~30 min on free GPU)
6. Download `plant_disease_model.tflite` and `labels.txt`
7. Place in `app/src/main/assets/`

**Alternative — Pre-trained download:**
- Search Kaggle Models: https://www.kaggle.com/models?query=plant+disease+tflite
- GitHub: https://github.com/e9t/plant-disease-classification-tflite
