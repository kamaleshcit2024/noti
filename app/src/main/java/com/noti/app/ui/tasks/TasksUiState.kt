package com.noti.app.ui.tasks

import com.noti.app.domain.model.Task

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val pending: List<Task> get() = tasks.filter { !it.isCompleted }
    val completed: List<Task> get() = tasks.filter { it.isCompleted }
}