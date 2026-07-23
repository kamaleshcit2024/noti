package com.noti.app.domain.usecase

import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import com.noti.app.domain.model.Task
import javax.inject.Inject

class RecommendActionUseCase @Inject constructor() {

    operator fun invoke(notification: NotificationItem, tasks: List<Task>): String {
        if (tasks.isEmpty()) return defaultRecommendation(notification)
        val topTask = tasks.minByOrNull { it.priority.ordinal } ?: return defaultRecommendation(notification)
        if (topTask.recommendation.isNotBlank()) return topTask.recommendation
        return when (topTask.priority) {
            Priority.CRITICAL -> "Act now: ${topTask.title}"
            Priority.HIGH -> "Handle soon: ${topTask.title}"
            Priority.MEDIUM -> "Schedule time for: ${topTask.title}"
            Priority.LOW -> "Review when convenient: ${topTask.title}"
            Priority.NONE -> defaultRecommendation(notification)
        }
    }

    private fun defaultRecommendation(notification: NotificationItem) =
        when (notification.priority) {
            Priority.CRITICAL, Priority.HIGH -> "Review this notification promptly"
            Priority.MEDIUM -> "Review when you have a moment"
            else -> "No action required"
        }
}