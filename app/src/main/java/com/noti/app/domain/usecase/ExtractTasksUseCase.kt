package com.noti.app.domain.usecase

import com.noti.app.data.remote.LlmApiService
import com.noti.app.data.remote.dto.ExtractionResult
import com.noti.app.data.remote.dto.LlmRequest
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import com.noti.app.domain.model.Task
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class LlmProcessingResult(
    val tasks: List<Task>,
    val summary: String,
    val overallUrgency: String,
    val recommendation: String
)

class ExtractTasksUseCase @Inject constructor(
    private val llmApiService: LlmApiService
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend operator fun invoke(
        notification: NotificationItem,
        apiKey: String,
        model: String,
        baseUrl: String
    ): LlmProcessingResult {
        if (apiKey.isBlank()) {
            return LlmProcessingResult(emptyList(), "", "NONE", "")
        }
        val prompt = buildPrompt(notification)
        val request = LlmRequest(
            model = model,
            messages = listOf(
                LlmRequest.Message(role = "system", content = SYSTEM_PROMPT),
                LlmRequest.Message(role = "user", content = prompt)
            )
        )
        val response = llmApiService.complete(
            url = baseUrl,
            authorization = "Bearer $apiKey",
            request = request
        )
        return parseResponse(response.getContent(), notification.id)
    }

    private fun buildPrompt(n: NotificationItem) = """
        Analyze this notification and provide:
        1. Actionable tasks. Be especially alert for keywords like 'urgent', 'emergency', 'deadline', 'last date', 'meeting', 'pay', or 'submit'.
        2. A concise, one-sentence summary of the content.
        3. Overall urgency assessment.

        App: ${n.appName}
        Title: ${n.title}
        Text: ${n.text}

        Return ONLY valid JSON matching this schema:
        {"tasks":[{"title":"...","description":"...","deadline":"ISO date or empty","urgency":"CRITICAL|HIGH|MEDIUM|LOW|NONE"}],"summary":"concise one sentence summary","overall_urgency":"CRITICAL|HIGH|MEDIUM|LOW|NONE","recommendation":"one sentence action"}
    """.trimIndent()

    private fun parseResponse(content: String, notificationId: Long): LlmProcessingResult {
        val jsonText = content
            .substringAfter("```json").substringAfter("```")
            .substringBefore("```").trim()
            .ifEmpty { content.trim() }
        
        val result = runCatching { json.decodeFromString<ExtractionResult>(jsonText) }
            .getOrDefault(ExtractionResult())

        val tasks = result.tasks.map { extracted ->
            Task(
                notificationId = notificationId,
                title = extracted.title,
                description = extracted.description,
                priority = runCatching { Priority.valueOf(extracted.urgency) }.getOrDefault(Priority.NONE),
                recommendation = result.recommendation
            )
        }

        return LlmProcessingResult(
            tasks = tasks,
            summary = result.summary,
            overallUrgency = result.overallUrgency,
            recommendation = result.recommendation
        )
    }

    companion object {
        private const val SYSTEM_PROMPT =
            "You are a notification analysis assistant. Extract actionable tasks, provide a concise summary, and assess urgency. Return ONLY valid JSON with no markdown or explanation."
    }
}