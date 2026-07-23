package com.noti.app.ui.settings

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class SettingsUiState(
    val userName: String = "",
    val userEmail: String = "",
    val apiKey: String = "",
    val selectedModel: String = "gpt-4o-mini",
    val llmEnabled: Boolean = false,
    val ttsEnabled: Boolean = false,
    val hasNotificationAccess: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val prefs = context.getSharedPreferences("noti_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            userName = prefs.getString("user_name", "") ?: "",
            userEmail = prefs.getString("user_email", "") ?: "",
            apiKey = prefs.getString("api_key", "") ?: "",
            selectedModel = prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini",
            llmEnabled = prefs.getBoolean("llm_enabled", false),
            ttsEnabled = prefs.getBoolean("tts_enabled", false),
            hasNotificationAccess = checkNotificationAccess()
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun refreshNotificationAccess() {
        _uiState.update { it.copy(hasNotificationAccess = checkNotificationAccess()) }
    }

    fun saveProfile(name: String, email: String) {
        prefs.edit()
            .putString("user_name", name)
            .putString("user_email", email)
            .apply()
        _uiState.update { it.copy(userName = name, userEmail = email) }
    }

    fun saveApiKey(key: String) {
        prefs.edit().putString("api_key", key).apply()
        _uiState.update { it.copy(apiKey = key) }
    }

    fun setLlmEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("llm_enabled", enabled).apply()
        _uiState.update { it.copy(llmEnabled = enabled) }
    }

    fun setTtsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("tts_enabled", enabled).apply()
        _uiState.update { it.copy(ttsEnabled = enabled) }
    }

    fun selectModel(model: String) {
        prefs.edit().putString("model", model).apply()
        _uiState.update { it.copy(selectedModel = model) }
    }

    private fun checkNotificationAccess(): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return flat.contains(context.packageName)
    }

    companion object {
        val AVAILABLE_MODELS = listOf("gpt-4o-mini", "gpt-4o", "gemini-1.5-flash", "gemini-1.5-pro")
    }
}