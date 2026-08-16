package com.noti.app.ui.inbox

import com.noti.app.domain.model.NotificationItem

data class InboxUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val filtered: List<NotificationItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)
