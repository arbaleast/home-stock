package com.homestock.ml

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await
import androidx.camera.core.ImageProxy

data class ClassificationResult(
    val label: String,
    val confidence: Float
)

class TfliteClassifier {

    private var imageLabeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.3f)
            .build()
    )

    suspend fun classify(imageProxy: ImageProxy): List<ClassificationResult> {
        val mediaImage = imageProxy.image ?: return emptyList()
        
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        
        return try {
            val results = imageLabeler.process(image).await()
            results.map { label ->
                ClassificationResult(
                    label = label.text,
                    confidence = label.confidence
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun close() {
        imageLabeler.close()
    }
}