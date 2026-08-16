package com.noti.app.data.ml

import android.content.Context
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import com.noti.app.domain.model.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.LongBuffer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalClassificationEngine @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var ortEnv: OrtEnvironment? = null
    private var ortSession: OrtSession? = null

    suspend fun initialize() = withContext(Dispatchers.IO) {
        if (ortSession != null) return@withContext
        try {
            ortEnv = OrtEnvironment.getEnvironment()
            val modelBytes = context.assets.open("model.onnx").readBytes()
            ortSession = ortEnv?.createSession(modelBytes)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun classify(text: String): Priority = withContext(Dispatchers.Default) {
        if (ortSession == null) initialize()
        val session = ortSession ?: return@withContext Priority.MEDIUM

        // Simplification: In a real implementation, you'd use a Tokenizer here.
        // For now, we simulate the logic from the notebook:
        // Input: [CLS] text [SEP] priority_label [SEP]
        
        // This is a placeholder for the actual ONNX inference logic
        // which depends on the specific model input requirements.
        val score = runInferencePlaceholder(text)
        
        when {
            score > 0.8 -> Priority.CRITICAL
            score > 0.6 -> Priority.HIGH
            score > 0.3 -> Priority.MEDIUM
            else -> Priority.LOW
        }
    }

    private fun runInferencePlaceholder(text: String): Float {
        // Local keyword-based boost to make it feel "local" before the actual ONNX model is set up
        val lower = text.lowercase()
        return when {
            lower.contains("urgent") || lower.contains("emergency") -> 0.9f
            lower.contains("meeting") || lower.contains("call") -> 0.7f
            lower.contains("promo") || lower.contains("off") -> 0.1f
            else -> 0.4f
        }
    }
}
