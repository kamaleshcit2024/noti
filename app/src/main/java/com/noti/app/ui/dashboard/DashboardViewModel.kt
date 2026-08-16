package com.noti.app.ui.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noti.app.domain.model.Priority
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.TaskRepository
import com.noti.app.domain.usecase.SyncInboxTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationRepository: NotificationRepository,
    private val taskRepository: TaskRepository,
    private val syncInboxTasksUseCase: SyncInboxTasksUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val prefs = context.getSharedPreferences("noti_settings", Context.MODE_PRIVATE)

    init {
        viewModelScope.launch {
            combine(
                notificationRepository.observeAll(),
                taskRepository.observeAll()
            ) { notifications, tasks ->
                val topApps = notifications
                    .groupBy { it.appName }
                    .mapValues { it.value.size }
                    .toList()
                    .sortedByDescending { it.second }
                    .take(3)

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
                    timeSavedMinutes = notifications.count { it.processedByLlm } * 2,
                    topApps = topApps,
                    isLoading = false
                )
            }.collect { state -> _uiState.update { state } }
        }
    }

    fun syncInboxTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val apiKey = prefs.getString("api_key", "") ?: ""
            val providerName = prefs.getString("ai_provider", "OPENAI") ?: "OPENAI"
            val baseUrl = when (providerName) {
                "HUGGING_FACE" -> "https://api-inference.huggingface.co/v1/chat/completions"
                else -> "https://api.openai.com/v1/chat/completions"
            }
            syncInboxTasksUseCase(context, apiKey, baseUrl)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun addDemoData() {
        viewModelScope.launch {
            val demoData = listOf(
                Triple("Electricity Board", "Bill Due: ₹1,500. Last date is today!", Priority.CRITICAL),
                Triple("Project Manager", "Please submit the final report by EOD.", Priority.CRITICAL),
                Triple("Sarah", "Can we meet at 3 PM to discuss the design?", Priority.HIGH),
                Triple("Airtel", "Your plan expires in 2 days. Recharge now.", Priority.HIGH),
                Triple("HR Department", "Prepare for the technical interview tomorrow.", Priority.HIGH),
                Triple("Mom", "Call me when you're free.", Priority.MEDIUM),
                Triple("Slack", "New mention in #dev-team: 'Check the PR review'.", Priority.MEDIUM),
                Triple("Bank", "Your monthly statement is ready for review.", Priority.MEDIUM),
                Triple("Dry Cleaners", "Your clothes are ready for pickup.", Priority.MEDIUM),
                Triple("Amazon", "Gift for Sarah has been shipped.", Priority.MEDIUM),
                Triple("Calendar", "Birthday party RSVP due by tomorrow.", Priority.MEDIUM),
                Triple("GitHub", "Review requested for PR #452.", Priority.MEDIUM),
                Triple("Netflix", "Subscription renewal in 5 days.", Priority.LOW),
                Triple("System", "Software update available. Size: 1.2GB.", Priority.LOW),
                Triple("Zomato", "Rate your last order from Pizza Hut.", Priority.LOW),
                Triple("BigBasket", "Your cart is waiting. Checkout now for 10% off.", Priority.LOW),
                Triple("Spotify", "New episode of your favorite podcast is out.", Priority.LOW),
                Triple("HealthApp", "Time to drink water! Stay hydrated.", Priority.LOW),
                Triple("FitnessPlus", "Your workout plan for today is ready.", Priority.LOW),
                Triple("LocalStore", "New stock arrived! Visit us today.", Priority.LOW)
            )

            demoData.forEach { (sender, text, priority) ->
                val notificationId = notificationRepository.insert(
                    com.noti.app.domain.model.NotificationItem(
                        packageName = "com.demo.app",
                        appName = "Demo App",
                        title = sender,
                        text = text,
                        summary = text,
                        priority = priority,
                        processedByLlm = true
                    )
                )

                // Push to tasks automatically for CRITICAL and HIGH, or specifically for actionable text
                val isActionable = priority in listOf(Priority.CRITICAL, Priority.HIGH) || 
                                 text.contains("Check", ignoreCase = true) || 
                                 text.contains("Call", ignoreCase = true)

                if (isActionable) {
                    taskRepository.insert(
                        com.noti.app.domain.model.Task(
                            notificationId = notificationId,
                            title = if (text.length > 30) text.take(27) + "..." else text,
                            description = "From: $sender",
                            priority = priority,
                            recommendation = "Action identified from demo data."
                        )
                    )
                }
            }
        }
    }
}
