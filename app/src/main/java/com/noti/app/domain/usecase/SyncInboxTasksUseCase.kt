package com.noti.app.domain.usecase

import android.content.Context
import android.util.Log
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.TaskRepository
import java.util.Calendar
import javax.inject.Inject

class SyncInboxTasksUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val taskRepository: TaskRepository,
    private val summarizeUseCase: SummarizeNotificationUseCase,
    private val classifyPriorityUseCase: ClassifyPriorityUseCase,
    private val extractTasksUseCase: ExtractTasksUseCase,
    private val ruleBasedTaskExtractorUseCase: RuleBasedTaskExtractorUseCase,
    private val personalizedPriorityUseCase: PersonalizedPriorityUseCase
) {
    suspend operator fun invoke(context: Context, apiKey: String, baseUrl: String) {
        Log.d("SyncTasks", "Sync started")
        val allNotifications = notificationRepository.getAll()
        Log.d("SyncTasks", "Total notifications to check: ${allNotifications.size}")
        
        val prefs = context.getSharedPreferences("noti_settings", Context.MODE_PRIVATE)
        val focusMode = prefs.getString("focus_mode", "BALANCED") ?: "BALANCED"
        val quietStart = prefs.getInt("quiet_start", 22)
        val quietEnd = prefs.getInt("quiet_end", 7)
        
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isQuietHours = if (quietStart > quietEnd) {
            currentHour >= quietStart || currentHour < quietEnd
        } else {
            currentHour in quietStart until quietEnd
        }

        allNotifications.forEach { notification ->
            Log.d("SyncTasks", "Checking notification: ${notification.title}")
            // Skip if it already has tasks
            val taskCount = taskRepository.countTasksForNotification(notification.id)
            if (taskCount > 0) {
                Log.d("SyncTasks", "Skipping: already has tasks")
                return@forEach
            }

            try {
                Log.d("SyncTasks", "Processing: ${notification.title}")
                // Run the same pipeline as the worker
                // Use snippets/fallbacks if no API key
                val summary = summarizeUseCase(notification, apiKey, baseUrl)
                val basePriority = classifyPriorityUseCase(notification, apiKey, baseUrl)
                val taskResult = extractTasksUseCase(notification, apiKey, "gpt-4o-mini", baseUrl)
                
                val finalTasks = if (taskResult.tasks.isEmpty()) {
                    val fallback = ruleBasedTaskExtractorUseCase(notification)
                    Log.d("SyncTasks", "Rule-based tasks found: ${fallback.size}")
                    fallback
                } else {
                    Log.d("SyncTasks", "AI tasks found: ${taskResult.tasks.size}")
                    taskResult.tasks
                }
                
                finalTasks.forEach { taskRepository.insert(it) }

                val personalizedNotification = personalizedPriorityUseCase(
                    notification = notification,
                    baseAiPriority = basePriority,
                    isQuietHours = isQuietHours,
                    focusMode = focusMode
                )
                Log.d("SyncTasks", "Final Priority: ${personalizedNotification.priority}")

                notificationRepository.update(
                    personalizedNotification.copy(
                        summary = summary,
                        processedByLlm = true
                    )
                )
            } catch (e: Exception) {
                Log.e("SyncTasks", "Error syncing notification", e)
            }
        }
        Log.d("SyncTasks", "Sync completed")
    }
}
