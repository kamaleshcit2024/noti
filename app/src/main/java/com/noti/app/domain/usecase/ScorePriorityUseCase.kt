package com.noti.app.domain.usecase

import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import com.noti.app.domain.model.Task
import javax.inject.Inject

class ScorePriorityUseCase @Inject constructor() {

    operator fun invoke(notification: NotificationItem, tasks: List<Task>): NotificationItem {
        val priority = when {
            tasks.any { it.priority == Priority.CRITICAL } -> Priority.CRITICAL
            tasks.any { it.priority == Priority.HIGH } -> Priority.HIGH
            tasks.isNotEmpty() && tasks.any { it.priority == Priority.MEDIUM } -> Priority.MEDIUM
            tasks.isNotEmpty() -> Priority.LOW
            isUrgentKeyword(notification.title) || isUrgentKeyword(notification.text) -> Priority.HIGH
            else -> Priority.NONE
        }
        return notification.copy(priority = priority, processedByLlm = true)
    }

    private fun isUrgentKeyword(text: String): Boolean {
        val lower = text.lowercase()
        return URGENT_KEYWORDS.any { lower.contains(it) }
    }

    companion object {
        private val URGENT_KEYWORDS = listOf(
            "urgent", "asap", "immediately", "critical", "emergency",
            "deadline", "overdue", "alert", "action required", "important"
        )
    }
}