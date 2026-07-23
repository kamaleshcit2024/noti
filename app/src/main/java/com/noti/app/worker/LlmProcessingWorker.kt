package com.noti.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.TaskRepository
import com.noti.app.domain.usecase.ExtractTasksUseCase
import com.noti.app.domain.usecase.ScorePriorityUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class LlmProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notificationRepository: NotificationRepository,
    private val taskRepository: TaskRepository,
    private val extractTasksUseCase: ExtractTasksUseCase,
    private val scorePriorityUseCase: ScorePriorityUseCase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("noti_settings", Context.MODE_PRIVATE)
        val apiKey = prefs.getString("api_key", "") ?: ""
        val model = prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini"
        val llmEnabled = prefs.getBoolean("llm_enabled", false)

        if (!llmEnabled || apiKey.isBlank()) return Result.success()

        val unprocessed = notificationRepository.getUnprocessed()
        if (unprocessed.isEmpty()) return Result.success()

        var anyFailure = false
        for (notification in unprocessed) {
            try {
                val tasks = extractTasksUseCase(notification, apiKey, model)
                tasks.forEach { taskRepository.insert(it) }
                val scored = scorePriorityUseCase(notification, tasks)
                notificationRepository.update(scored)
            } catch (_: Exception) {
                anyFailure = true
            }
        }

        return if (anyFailure) Result.retry() else Result.success()
    }
}