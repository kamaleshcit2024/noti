package com.noti.app.domain.usecase

import com.noti.app.data.ml.LocalClassificationEngine
import com.noti.app.data.remote.LlmApiService
import com.noti.app.data.remote.dto.LlmRequest
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import javax.inject.Inject

class ClassifyPriorityUseCase @Inject constructor(
    private val llmApiService: LlmApiService,
    private val localEngine: LocalClassificationEngine
) {
    suspend operator fun invoke(
        notification: NotificationItem,
        apiKey: String,
        baseUrl: String
    ): Priority {
        // 1. Try local inference first
        val localPriority = localEngine.classify("${notification.title} ${notification.text}")
        if (localPriority != Priority.MEDIUM) {
            return localPriority
        }

        // 2. Fallback to API if local is uncertain
        val model = if (baseUrl.contains("huggingface")) 
            "MoritzLaurer/DeBERTa-v3-xsmall-mnli-fever-anli-ling-binary" else "gpt-4o-mini"
        
        val prompt = """
            Classify the priority of this notification into exactly one of these labels: CRITICAL, HIGH, MEDIUM, LOW.
            Notification: ${notification.title}: ${notification.text}
            Return ONLY the label.
        """.trimIndent()
        
        val request = LlmRequest(
            model = model,
            messages = listOf(LlmRequest.Message(role = "user", content = prompt)),
            maxTokens = 10
        )
        
        return try {
            val response = llmApiService.complete(baseUrl, "Bearer $apiKey", request)
            val label = response.getContent().trim().uppercase()
            runCatching { Priority.valueOf(label) }.getOrDefault(Priority.MEDIUM)
        } catch (e: Exception) {
            Priority.MEDIUM
        }
    }
}
