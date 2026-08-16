package com.noti.app.domain.usecase

import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import com.noti.app.domain.model.Task
import javax.inject.Inject

class RuleBasedTaskExtractorUseCase @Inject constructor() {

    operator fun invoke(notification: NotificationItem): List<Task> {
        val text = (notification.title + " " + notification.text).lowercase()
        val tasks = mutableListOf<Task>()

        // 1. Check for high-urgency triggers
        val urgencyMatch = URGENCY_TRIGGERS.find { text.contains(it) }
        if (urgencyMatch != null) {
            tasks.add(
                Task(
                    notificationId = notification.id,
                    title = "Action Required: ${notification.title}",
                    description = "Detected urgent keyword: '$urgencyMatch'",
                    priority = Priority.HIGH,
                    recommendation = "Check this notification immediately."
                )
            )
        }

        // 2. Check for deadline triggers (if no urgency task added yet)
        if (tasks.isEmpty()) {
            val deadlineMatch = DEADLINE_TRIGGERS.find { text.contains(it) }
            if (deadlineMatch != null) {
                tasks.add(
                    Task(
                        notificationId = notification.id,
                        title = "Upcoming Deadline: ${notification.title}",
                        description = "Detected timing keyword: '$deadlineMatch'",
                        priority = Priority.MEDIUM,
                        recommendation = "Review the timeline for this request."
                    )
                )
            }
        }

        // 3. Check for specific action triggers
        if (tasks.isEmpty()) {
            val actionMatch = ACTION_TRIGGERS.find { text.contains(it) }
            if (actionMatch != null) {
                tasks.add(
                    Task(
                        notificationId = notification.id,
                        title = "${actionMatch.replaceFirstChar { it.uppercase() }} Request: ${notification.title}",
                        description = "Notification implies an action: '$actionMatch'",
                        priority = Priority.MEDIUM,
                        recommendation = "Decide if a response or follow-up is needed."
                    )
                )
            }
        }

        return tasks
    }

    companion object {
        private val URGENCY_TRIGGERS = listOf(
            "emergency", "urgent", "asap", "immediately", "critical", "important"
        )
        
        private val DEADLINE_TRIGGERS = listOf(
            "last date", "deadline", "due today", "expiry", "expiration", "ends in", "today only"
        )
        
        private val ACTION_TRIGGERS = listOf(
            "call", "meeting", "pay", "submit", "reply", "bring", "join", "confirm", "verify"
        )
    }
}
