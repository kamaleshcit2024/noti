package com.noti.app.ui.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.UserPreferenceRepository
import com.noti.app.domain.usecase.SemanticFilterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InboxViewModel @Inject constructor(
    private val repository: NotificationRepository,
    private val userPreferenceRepository: UserPreferenceRepository,
    private val semanticFilterUseCase: SemanticFilterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InboxUiState())
    val uiState: StateFlow<InboxUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll().collect { notifications ->
                val visible = notifications.filter { !it.isDigest }
                _uiState.update { it.copy(
                    notifications = visible,
                    filtered = semanticFilterUseCase(visible, it.searchQuery),
                    isLoading = false
                ) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(
            searchQuery = query,
            filtered = semanticFilterUseCase(it.notifications, query)
        ) }
    }

    fun markRead(id: Long) = viewModelScope.launch {
        val notification = repository.getById(id)
        if (notification != null && !notification.isRead) {
            val responseTime = System.currentTimeMillis() - notification.timestamp
            repository.update(
                notification.copy(
                    isRead = true,
                    userOpened = true,
                    responseTimeMs = responseTime
                )
            )
        }
    }

    fun delete(id: Long) = viewModelScope.launch {
        repository.delete(id)
    }

    fun togglePin(notification: NotificationItem) =
        viewModelScope.launch {
            repository.update(notification.copy(isPinned = !notification.isPinned))
        }

    fun giveFeedback(notification: NotificationItem, correct: Boolean) =
        viewModelScope.launch {
            repository.update(notification.copy(userFeedback = correct))
            val delta = if (correct) 0.05f else -0.1f
            userPreferenceRepository.updateAppWeight(notification.packageName, delta)
        }
}
