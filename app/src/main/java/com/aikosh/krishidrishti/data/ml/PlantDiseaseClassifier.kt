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
    val diseaseId: String,
    val confidence: Float,
    val isHealthy: Boolean,
    val cropName: String,
    val top3: List<Pair<String, Float>>
)

@Singleton
class PlantDiseaseClassifier @Inject constructor(
    private val context: Context
) {
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()

    private val modelFileName = "plant_disease_model.tflite"
    private val labelsFileName = "labels.txt"
    private val inputImageSize = 224
    private val pixelSize = 3
    private val numClasses = 38

    init {
        setupModel()
    }

    private fun setupModel() {
        try {
            val modelFile = FileUtil.loadMappedFile(context, modelFileName)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(modelFile, options)

            labels = try {
                context.assets.open(labelsFileName).bufferedReader().useLines { it.toList() }
            } catch (e: Exception) {
                getDefaultLabels()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            labels = getDefaultLabels()
        }
    }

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

        val probabilities = outputArray[0]

        val indexedProbs = probabilities.mapIndexed { index, prob -> index to prob }
            .sortedByDescending { it.second }

        val top3 = indexedProbs.take(3).map { (index, prob) ->
            labels.getOrElse(index) { "Unknown" } to prob
        }

        val topIndex = indexedProbs.firstOrNull()?.first ?: 0
        val topLabel = labels.getOrElse(topIndex) { "Unknown" }
        val topConfidence = indexedProbs.firstOrNull()?.second ?: 0f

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
            4 * inputImageSize * inputImageSize * pixelSize
        )
        byteBuffer.order(ByteOrder.nativeOrder())

        val pixels = IntArray(inputImageSize * inputImageSize)
        bitmap.getPixels(pixels, 0, inputImageSize, 0, 0, inputImageSize, inputImageSize)

        // EfficientNetV2S has built-in preprocessing (include_preprocessing=True)
        // It expects RAW [0, 255] pixel values and internally maps to [-1, 1]
        for (pixel in pixels) {
            val r = ((pixel shr 16) and 0xFF).toFloat()
            val g = ((pixel shr 8) and 0xFF).toFloat()
            val b = (pixel and 0xFF).toFloat()

            byteBuffer.putFloat(r)
            byteBuffer.putFloat(g)
            byteBuffer.putFloat(b)
        }

        return byteBuffer
    }

    private fun getDefaultLabels(): List<String> {
        return listOf(
            "Apple___Apple_scab", "Apple___Black_rot", "Apple___Cedar_apple_rust", "Apple___healthy",
            "Blueberry___healthy", "Cherry_(including_sour)___Powdery_mildew", "Cherry_(including_sour)___healthy",
            "Corn_(maize)___Cercospora_leaf_spot_Gray_leaf_spot", "Corn_(maize)___Common_rust_",
            "Corn_(maize)___Northern_Leaf_Blight", "Corn_(maize)___healthy",
            "Grape___Black_rot", "Grape___Esca_(Black_Measles)", "Grape___Leaf_blight_(Isariopsis_Leaf_Spot)", "Grape___healthy",
            "Orange___Haunglongbing_(Citrus_greening)", "Peach___Bacterial_spot", "Peach___healthy",
            "Pepper,_bell___Bacterial_spot", "Pepper,_bell___healthy",
            "Potato___Early_blight", "Potato___Late_blight", "Potato___healthy",
            "Raspberry___healthy", "Soybean___healthy", "Squash___Powdery_mildew",
            "Strawberry___Leaf_scorch", "Strawberry___healthy",
            "Tomato___Bacterial_spot", "Tomato___Early_blight", "Tomato___Late_blight",
            "Tomato___Leaf_Mold", "Tomato___Septoria_leaf_spot",
            "Tomato___Spider_mites_Two-spotted_spider_mite", "Tomato___Target_Spot",
            "Tomato___Tomato_Yellow_Leaf_Curl_Virus", "Tomato___Tomato_mosaic_virus", "Tomato___healthy"
        )
    }

    fun close() {
        interpreter?.close()
    }
}
