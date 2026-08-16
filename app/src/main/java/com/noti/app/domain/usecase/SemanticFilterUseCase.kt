package com.noti.app.domain.usecase

import com.noti.app.domain.model.NotificationItem
import javax.inject.Inject

class SemanticFilterUseCase @Inject constructor() {
    operator fun invoke(notifications: List<NotificationItem>, query: String): List<NotificationItem> {
        if (query.isBlank()) return notifications
        
        val associations = mapOf(
            "money" to listOf("bank", "pay", "bill", "transaction", "credited", "debited", "recharge", "subscription"),
            "work" to listOf("slack", "teams", "meeting", "pr", "review", "deadline", "report"),
            "social" to listOf("whatsapp", "sarah", "mom", "call", "message", "telegram", "discord")
        )

        val expandedQuery = associations[query.lowercase()] ?: listOf(query.lowercase())
        
        return notifications.filter { n ->
            val text = (n.title + " " + n.text + " " + n.appName).lowercase()
            expandedQuery.any { text.contains(it) }
        }
    }
}
