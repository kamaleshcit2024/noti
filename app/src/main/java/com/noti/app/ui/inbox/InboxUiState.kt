package com.noti.app.ui.inbox

import com.noti.app.domain.model.NotificationItem

data class InboxUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val filtered: List<NotificationItem>
        get() = if (searchQuery.isBlank()) notifications
                else notifications.filter { n ->
                    n.title.contains(searchQuery, ignoreCase = true) ||
                    n.text.contains(searchQuery, ignoreCase = true) ||
                    n.appName.contains(searchQuery, ignoreCase = true)
                }
}