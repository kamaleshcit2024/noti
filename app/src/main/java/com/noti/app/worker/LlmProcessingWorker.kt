package com.noti.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.TaskRepository
import com.noti.app.domain.usecase.CheapFilterUseCase
import com.noti.app.domain.usecase.ClassifyPriorityUseCase
import android.util.Log
import com.noti.app.domain.usecase.ExtractTasksUseCase
import com.noti.app.domain.usecase.GenerateSmartRepliesUseCase
import com.noti.app.domain.usecase.PersonalizedPriorityUseCase
import com.noti.app.domain.usecase.RuleBasedTaskExtractorUseCase
import com.noti.app.domain.usecase.SummarizeNotificationUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import com.noti.app.domain.model.Priority
import com.noti.app.domain.model.Task
import java.util.Calendar

@HiltWorker
class LlmProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notificationRepository: NotificationRepository,
    private val taskRepository: TaskRepository,
    private val cheapFilterUseCase: CheapFilterUseCase,
    private val summarizeUseCase: SummarizeNotificationUseCase,
    private val classifyPriorityUseCase: ClassifyPriorityUseCase,
    private val extractTasksUseCase: ExtractTasksUseCase,
    private val ruleBasedTaskExtractorUseCase: RuleBasedTaskExtractorUseCase,
    private val generateSmartRepliesUseCase: GenerateSmartRepliesUseCase,
    private val personalizedPriorityUseCase: PersonalizedPriorityUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("LlmWorker", "Worker started")
        val prefs = applicationContext.getSharedPreferences("noti_settings", Context.MODE_PRIVATE)
        val apiKey = prefs.getString("api_key", "") ?: ""
        val llmEnabled = prefs.getBoolean("llm_enabled", true)
        val providerName = prefs.getString("ai_provider", "OPENAI") ?: "OPENAI"
        val focusMode = prefs.getString("focus_mode", "BALANCED") ?: "BALANCED"
        val quietStart = prefs.getInt("quiet_start", 22)
        val quietEnd = prefs.getInt("quiet_end", 7)
        val digestsEnabled = prefs.getBoolean("digests_enabled", true)
        
        val baseUrl = when (providerName) {
            "HUGGING_FACE" -> "https://api-inference.huggingface.co/v1/chat/completions"
            else -> "https://api.openai.com/v1/chat/completions"
        }

        if (!llmEnabled) return Result.success()

        val unprocessed = notificationRepository.getUnprocessed()
        if (unprocessed.isEmpty()) return Result.success()

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isQuietHours = if (quietStart > quietEnd) {
            currentHour >= quietStart || currentHour < quietEnd
        } else {
            currentHour in quietStart until quietEnd
        }

        Log.d("LlmWorker", "Processing ${unprocessed.size} notifications")
        var anyFailure = false
        for (notification in unprocessed) {
            try {
                Log.d("LlmWorker", "Processing notification: ${notification.title}")
                // Phase 1: Cheap Filtering
                if (cheapFilterUseCase(notification)) {
                    Log.d("LlmWorker", "Notification filtered as noise")
                    notificationRepository.update(notification.copy(processedByLlm = true, summary = "Filtered as noise"))
                    continue
                }

                // Phase 2: Summarization (FLAN-T5)
                val summary = summarizeUseCase(notification, apiKey, baseUrl)
                Log.d("LlmWorker", "Summary generated: $summary")

                // Phase 3: Classification (DeBERTa-v3)
                val basePriority = classifyPriorityUseCase(notification, apiKey, baseUrl)
                Log.d("LlmWorker", "Base priority: $basePriority")

                // Phase 4: Task Extraction (GPT/Llama)
                val taskResult = extractTasksUseCase(notification, apiKey, "gpt-4o-mini", baseUrl)
                Log.d("LlmWorker", "AI tasks found: ${taskResult.tasks.size}")
                
                // Optimized logic: If AI fails to find tasks, use rule-based fallback
                val finalTasks = if (taskResult.tasks.isEmpty()) {
                    val fallback = ruleBasedTaskExtractorUseCase(notification)
                    Log.d("LlmWorker", "Rule-based tasks found: ${fallback.size}")
                    fallback
                } else {
                    taskResult.tasks
                }
                
                finalTasks.forEach { taskRepository.insert(it) }

                // Phase 5: Smart Replies
                val replies = generateSmartRepliesUseCase(notification, apiKey, baseUrl)
                Log.d("LlmWorker", "Smart replies found: ${replies.size}")

                // Phase 6: Personalization Engine
                val personalizedNotification = personalizedPriorityUseCase(
                    notification = notification,
                    baseAiPriority = basePriority,
                    isQuietHours = isQuietHours,
                    focusMode = focusMode
                )
                Log.d("LlmWorker", "Personalized priority: ${personalizedNotification.priority} (${personalizedNotification.priorityScore}%)")

                notificationRepository.update(
                    personalizedNotification.copy(
                        summary = summary,
                        suggestedReplies = replies,
                        isDigest = digestsEnabled && personalizedNotification.priority == Priority.LOW,
                        processedByLlm = true
                    )
                )
            } catch (e: Exception) {
                Log.e("LlmWorker", "Error processing notification", e)
                anyFailure = true
            }
        }

        return if (anyFailure) Result.retry() else Result.success()
    }
}
