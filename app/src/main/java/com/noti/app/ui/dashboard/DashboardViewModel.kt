package com.noti.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noti.app.domain.model.Priority
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    notificationRepository: NotificationRepository,
    taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                notificationRepository.observeAll(),
                taskRepository.observeAll()
            ) { notifications, tasks ->
                DashboardUiState(
                    totalNotifications = notifications.size,
                    criticalCount = notifications.count { it.priority == Priority.CRITICAL },
                    highCount = notifications.count { it.priority == Priority.HIGH },
                    mediumCount = notifications.count { it.priority == Priority.MEDIUM },
                    lowCount = notifications.count { it.priority == Priority.LOW },
                    pendingTaskCount = tasks.count { !it.isCompleted },
                    completedTaskCount = tasks.count { it.isCompleted },
                    topItems = notifications
                        .filter { it.priority in setOf(Priority.CRITICAL, Priority.HIGH) }
                        .take(5),
                    isLoading = false
                )
            }.collect { state -> _uiState.update { state } }
        }
    }
}