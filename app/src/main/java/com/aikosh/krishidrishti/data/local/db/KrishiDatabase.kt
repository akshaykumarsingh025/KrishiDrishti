package com.aikosh.krishidrishti.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aikosh.krishidrishti.data.local.db.dao.CropDao
import com.aikosh.krishidrishti.data.local.db.dao.DiseaseDao
import com.aikosh.krishidrishti.data.local.db.dao.FaqDao
import com.aikosh.krishidrishti.data.local.db.dao.FertilizerDao
import com.aikosh.krishidrishti.data.local.db.dao.ScanHistoryDao
import com.aikosh.krishidrishti.data.local.db.dao.SoilTestDao
import com.aikosh.krishidrishti.data.local.db.entity.CropEntity
import com.aikosh.krishidrishti.data.local.db.entity.DiseaseEntity
import com.aikosh.krishidrishti.data.local.db.entity.FaqEntity
import com.aikosh.krishidrishti.data.local.db.entity.FertilizerRuleEntity
import com.aikosh.krishidrishti.data.local.db.entity.ScanHistoryEntity
import com.aikosh.krishidrishti.data.local.db.entity.SoilTestEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
                                prepopulateDatabase(database)
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
        }

        private suspend fun prepopulateDatabase(db: KrishiDatabase) {
            db.cropDao().insertAll(getDefaultCrops())
            db.diseaseDao().insertAll(getDefaultDiseases())
            db.faqDao().insertAll(getDefaultFaqs())
            db.fertilizerDao().insertAll(getDefaultFertilizerRules())
        }

        private fun getDefaultCrops(): List<CropEntity> = listOf(
            CropEntity("apple", "Apple", "सेब", "ஆப்பிள்", "ఆపిల్", "ಸೇಬು", "सफरचंद", "আপেল", "સફરજન", "Popular fruit requiring temperate climate", "Winter", "Nov-Dec", "Aug-Oct", "Well-drained loamy", "Moderate", "ic_apple"),
            CropEntity("tomato", "Tomato", "टमाटर", "தக்காளி", "టామాటో", "ಟೊಮೆಟೊ", "टोमॅटो", "টমাটো", "ટમાટર", "Most widely cultivated vegetable", "Summer/Rainy", "Jun-Jul", "Sep-Nov", "Well-drained", "High", "ic_tomato"),
            CropEntity("potato", "Potato", "आलू", "உருளைக்கிழங்கு", "బంగాళాదుంప", "ಬಂಗಾಳ ದ ಬಟಾಟೆ", "बटाटा", "আলু", "બટાકા", "Staple food crop", "Winter", "Oct-Nov", "Feb-Apr", "Sandy loam", "Moderate", "ic_potato"),
            CropEntity("rice", "Rice", "चावल", "அரிசி", "బియ్యం", "ಅಕ್ಕಿ", "भात", "ধান", "ચોખા", "Major staple food", "Kharif", "Jun-Jul", "Oct-Nov", "Clayey", "High", "ic_rice"),
            CropEntity("wheat", "Wheat", "गेहूं", "கோதுமை", "గోధుమ", "ಗೋಧಿ", "गहू", "গম", "ઘઉં", "Major rabi cereal", "Rabi", "Oct-Nov", "Apr-May", "Loamy", "Moderate", "ic_wheat"),
            CropEntity("corn", "Corn/Maize", "मक्का", "மக்காச்சோளம்", "మక్కా", "ಮೆಕ್ಕೆಲಿ", "मका", "ভুট্টা", "મકાઇ", "Versatile cereal crop", "Kharif/Rabi", "Jun-Jul/Oct-Nov", "Sep-Oct/Feb-Mar", "Well-drained", "High", "ic_corn"),
            CropEntity("grape", "Grape", "अंगूर", "திராட்சை", "ద్రాక్ష", "ದ್ರಾಕ್ಷಿ", "द्राक्ष", "আঙ্গুর", "અંગૂર", "Commercial fruit crop", "Summer", "Feb-Mar", "May-Jul", "Well-drained", "Moderate", "ic_grape"),
            CropEntity("peach", "Peach", "आड़ू", "பீச்", "పెశ్", "ಪೀಚ್", "पीच", "পিচ", "પીચ", "Temperate fruit", "Winter", "Dec-Jan", "May-Jul", "Well-drained", "Moderate", "ic_peach")
        )

        private fun getDefaultDiseases(): List<DiseaseEntity> = listOf(
            DiseaseEntity("apple_scab", "apple", "Apple Scab", "सेब का स्कैब", "Apple Scab", "Apple Scab", "Apple Scab", "Apple Scab", "Apple Scab", "Apple Scab", "Dark olive-green lesions on leaves and fruit", "पत्तियों और फलों पर गहरे जैतून-हरे रंग के धब्बे", "Venturia inaequalis", "Apply fungicide containing captan or myclobutanil", "Remove infected leaves, prune infected branches", "Remove infected plant parts, avoid overhead irrigation", "High", "Spread through airborne spores"),
            DiseaseEntity("apple_black_rot", "apple", "Black Rot", "काला सड़न", "Black Rot", "Black Rot", "Black Rot", "Black Rot", "Black Rot", "Black Rot", "Circular brown spots on leaves, fruit rot", "पत्तियों पर गोल भूरे धब्बे, फल सड़न", "Botryosphaeria obtusa", "Apply copper-based fungicide", "Remove infected fruit and branches", "Remove fallen debris, proper pruning", "Medium", "Spread through infected plant material"),
            DiseaseEntity("apple_cedar_rust", "apple", "Cedar Apple Rust", "सीडर सेब रस्ट", "Cedar Apple Rust", "Cedar Apple Rust", "Cedar Apple Rust", "Cedar Apple Rust", "Cedar Apple Rust", "Cedar Apple Rust", "Orange-yellow spots on leaves", "पत्तियों पर नारंगी-पीले धब्बे", "Gymnosporangium juniperi-virginianae", "Apply myclobutanil or sulfur fungicide", "Remove nearby juniper hosts", "Plant resistant varieties", "Medium", "Requires alternate host (juniper)"),
            DiseaseEntity("tomato_early_blight", "tomato", "Early Blight", "अगेती झुलसा", "Early Blight", "Early Blight", "Early Blight", "Early Blight", "Early Blight", "Early Blight", "Dark spots with concentric rings on lower leaves", "निचली पत्तियों पर गोल दानों वाले गहरे धब्बे", "Alternaria solani", "Apply chlorothalonil or copper fungicide", "Remove lower infected leaves, mulching", "Rotate crops, avoid overhead watering", "High", "Spread through soil and plant debris"),
            DiseaseEntity("tomato_late_blight", "tomato", "Late Blight", "पछेती झुलसा", "Late Blight", "Late Blight", "Late Blight", "Late Blight", "Late Blight", "Late Blight", "Water-soaked lesions turning gray-brown", "पानी जैसी क्षति जो धूसर-भूरी हो जाती है", "Phytophthora infestans", "Apply metalaxyl or mancozeb", "Remove infected plants immediately", "Good air circulation, avoid overhead irrigation", "Very High", "Spread rapidly in cool wet conditions"),
            DiseaseEntity("tomato_leaf_mold", "tomato", "Leaf Mold", "पत्ती का फफूंद", "Leaf Mold", "Leaf Mold", "Leaf Mold", "Leaf Mold", "Leaf Mold", "Leaf Mold", "Yellow spots on upper leaf surface, fuzzy growth below", "ऊपरी सतह पर पीले धब्बे, नीचे रुई जैसी वृद्धि", "Passalora fulva", "Apply copper fungicide or sulfur", "Improve ventilation, reduce humidity", "Avoid overhead irrigation, space plants properly", "Medium", "Spread through airborne spores"),
            DiseaseEntity("potato_early_blight", "potato", "Early Blight", "आलू की अगेती झुलसा", "Early Blight", "Early Blight", "Early Blight", "Early Blight", "Early Blight", "Early Blight", "Dark concentric spots on older leaves", "पुरानी पत्तियों पर गोल गहरे धब्बे", "Alternaria solani", "Apply chlorothalonil or mancozeb", "Remove infected leaves", "Rotate crops, proper fertilization", "Medium", "Spread through soil"),
            DiseaseEntity("potato_late_blight", "potato", "Late Blight", "आलू की पछेती झुलसा", "Late Blight", "Late Blight", "Late Blight", "Late Blight", "Late Blight", "Late Blight", "Water-soaked lesions, white mold in humid weather", "पानी जैसी क्षति, आर्द्र मौसम में सफेद फफूंद", "Phytophthora infestans", "Apply metalaxyl or mancozeb", "Destroy infected plants", "Use certified seed, proper storage", "Very High", "Highly contagious, spreads rapidly")
        )

        private fun getDefaultFaqs(): List<FaqEntity> = listOf(
            FaqEntity(1, "What is the best time to plant tomatoes?", "टमाटर लगाने का सबसे अच्छा समय क्या है?", "Tomatoes should be planted after last frost - typically June-July for kharif and October-November for rabi season in India.", "भारत में खरीफ के लिए जून-जुलाई और रबी के लिए अक्टूबर-नवंबर में लगाना चाहिए।", "Planting", null, "KCC"),
            FaqEntity(2, "How often should I water my crops?", "मुझे अपनी फसलों को कितनी बार पानी देना चाहिए?", "Watering frequency depends on crop type, soil, and weather. Generally, vegetables need water every 2-3 days in summer.", "पानी देने की आवृत्ति फसल के प्रकार, मिट्टी और मौसम पर निर्भर करती है।", "Irrigation", null, "KCC"),
            FaqEntity(3, "What is organic farming?", "जैविक खेती क्या है?", "Organic farming avoids synthetic pesticides and fertilizers, using natural methods for pest control and soil fertility.", "जैविक खेती में संश्लेषित कीटनाशकों और उर्वरकों से बचा जाता है, कीट नियंत्रण और मिट्टी की उर्वरता के लिए प्राकृतिक विधियों का उपयोग किया जाता है।", "General", null, "KCC"),
            FaqEntity(4, "How do I test my soil?", "मैं अपनी मिट्टी का परीक्षण कैसे करू?", "Take soil samples from different parts of your field at 6-8 inch depth and send to soil testing laboratory.", "अपने खेत के विभिन्न भागों से 6-8 इंच की गहराई पर मिट्टी के नमूने लें और मिट्टी परीक्षण प्रयोगशाला में भेजें।", "Soil", null, "KCC"),
            FaqEntity(5, "What is NPK in fertilizers?", "उर्वरक में NPK का क्या मतलब है?", "NPK stands for Nitrogen, Phosphorus, and Potassium - the three primary nutrients needed by plants.", "NPK का अर्थ है नाइट्रोजन, फॉस्फोरस और पोटेशियम - पौधों को चाहिए तीन प्राथमिक पोषक तत्व।", "Fertilizer", null, "KCC")
        )

        private fun getDefaultFertilizerRules(): List<FertilizerRuleEntity> = listOf(
            FertilizerRuleEntity("apple_rabi", "apple", "Winter", 80f, 120f, 40f, 60f, 80f, 120f, 6.0f, 7.0f, 150f, 100f, 100f, 50f, "10:10:10", "Split into 3 doses - at dormancy, after flowering, and fruit development", "Apply well-decomposed farm yard manure 10-15 tons/acre", "Zinc and Iron deficiency common in alkaline soils"),
            FertilizerRuleEntity("tomato_kharif", "tomato", "Kharif", 100f, 150f, 50f, 80f, 80f, 120f, 6.0f, 7.0f, 200f, 100f, 100f, 60f, "100:50:50", "Apply in splits - 50% basal, 25% at 30 days, 25% at 50 days", "Use neem cake or vermicompost", "Calcium nitrate for blossom end rot prevention"),
            FertilizerRuleEntity("potato_rabi", "potato", "Rabi", 100f, 150f, 60f, 80f, 100f, 150f, 5.5f, 6.5f, 180f, 100f, 120f, 40f, "100:60:100", "Full basal application before planting", "Use farmyard manure 15-20 tons/acre", "Sulfur important for potato quality"),
            FertilizerRuleEntity("rice_kharif", "rice", "Kharif", 100f, 120f, 40f, 60f, 40f, 60f, 5.5f, 7.0f, 100f, 50f, 40f, 30f, "100:30:30", "Split application - 50% basal, 25% at tillering, 25% at panicle initiation", "Use green manure crops", "Zinc deficiency common in paddy soils"),
            FertilizerRuleEntity("wheat_rabi", "wheat", "Rabi", 120f, 150f, 60f, 80f, 40f, 60f, 6.5f, 8.0f, 150f, 60f, 40f, 25f, "120:60:40", "Apply at sowing time", "Use farmyard manure 10 tons/acre", "Sulfur deficiency in alkaline soils"),
            FertilizerRuleEntity("corn_kharif", "corn", "Kharif", 100f, 150f, 50f, 80f, 50f, 80f, 5.5f, 7.0f, 150f, 75f, 60f, 25f, "100:50:50", "Split into 2 doses - 70% basal, 30% at knee high stage", "Use farmyard manure", "Zinc deficiency common")
        )
    }
}
