package com.noti.app.ui.dashboard

import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority

data class DashboardUiState(
    val totalNotifications: Int = 0,
    val criticalCount: Int = 0,
    val highCount: Int = 0,
    val mediumCount: Int = 0,
    val lowCount: Int = 0,
    val pendingTaskCount: Int = 0,
    val completedTaskCount: Int = 0,
    val topItems: List<NotificationItem> = emptyList(),
    val timeSavedMinutes: Int = 0,
    val topApps: List<Pair<String, Int>> = emptyList(),
    val isLoading: Boolean = true
)