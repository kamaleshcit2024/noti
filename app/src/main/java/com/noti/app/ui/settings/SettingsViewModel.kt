package com.noti.app.ui.settings

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noti.app.BuildConfig
import com.noti.app.data.local.entity.CustomPriorityEntity
import com.noti.app.data.local.entity.CustomPriorityType
import com.noti.app.domain.model.Priority
import com.noti.app.domain.repository.CustomPriorityRepository
import com.noti.app.domain.repository.UserPreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AiProvider(val label: String, val baseUrl: String) {
    OPENAI("OpenAI", "https://api.openai.com/v1/chat/completions"),
    HUGGING_FACE("Hugging Face", "https://api-inference.huggingface.co/v1/chat/completions")
}

enum class FocusMode(val label: String) {
    BALANCED("Balanced"), WORK("Work-Focused"), PERSONAL("Personal-Focused")
}

data class AppInfo(val name: String, val packageName: String)

data class SettingsUiState(
    val userName: String = "",
    val userEmail: String = "",
    val userRole: String = "",
    val apiKey: String = "",
    val selectedProvider: AiProvider = AiProvider.OPENAI,
    val selectedModel: String = "gpt-4o-mini",
    val llmEnabled: Boolean = false,
    val ttsEnabled: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val isOnboarded: Boolean = false,
    val isDarkMode: Boolean? = null, // null = System, true = Dark, false = Light
    val focusMode: FocusMode = FocusMode.BALANCED,
    val quietHoursStart: Int = 22, // 10 PM
    val quietHoursEnd: Int = 7,     // 7 AM
    val digestTimes: List<Int> = listOf(8, 13, 19), // 8 AM, 1 PM, 7 PM
    val locations: List<com.noti.app.data.local.entity.LocationPreferenceEntity> = emptyList(),
    val installedApps: List<AppInfo> = emptyList(),
    val customPriorities: List<CustomPriorityEntity> = emptyList()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferenceRepository: UserPreferenceRepository,
    private val customPriorityRepository: CustomPriorityRepository
) : ViewModel() {

    private val prefs = context.getSharedPreferences("noti_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            userName = prefs.getString("user_name", "") ?: "",
            userEmail = prefs.getString("user_email", "") ?: "",
            userRole = prefs.getString("user_role", "") ?: "",
            apiKey = prefs.getString("api_key", "") ?: BuildConfig.LLM_API_KEY,
            selectedProvider = AiProvider.valueOf(
                prefs.getString("ai_provider", AiProvider.OPENAI.name) ?: AiProvider.OPENAI.name
            ),
            selectedModel = prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini",
            llmEnabled = prefs.getBoolean("llm_enabled", true),
            ttsEnabled = prefs.getBoolean("tts_enabled", false),
            hasNotificationAccess = checkNotificationAccess(),
            isOnboarded = prefs.getBoolean("is_onboarded", false),
            isDarkMode = if (prefs.contains("dark_mode")) prefs.getBoolean("dark_mode", false) else null,
            focusMode = FocusMode.valueOf(
                prefs.getString("focus_mode", FocusMode.BALANCED.name) ?: FocusMode.BALANCED.name
            ),
            quietHoursStart = prefs.getInt("quiet_start", 22),
            quietHoursEnd = prefs.getInt("quiet_end", 7)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        scanInstalledApps()
        viewModelScope.launch {
            customPriorityRepository.observeAll().collect { rules ->
                _uiState.update { it.copy(customPriorities = rules) }
            }
        }
        viewModelScope.launch {
            userPreferenceRepository.observeLocations().collect { locs ->
                _uiState.update { it.copy(locations = locs) }
            }
        }
    }

    private fun scanInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = context.packageManager
            val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
                .map { AppInfo(name = pm.getApplicationLabel(it).toString(), packageName = it.packageName) }
                .sortedBy { it.name }
            _uiState.update { it.copy(installedApps = apps) }
        }
    }

    fun completeOnboarding(
        name: String,
        role: String,
        focusMode: FocusMode,
        priorityApps: List<String>
    ) {
        viewModelScope.launch {
            prefs.edit()
                .putString("user_name", name)
                .putString("user_role", role)
                .putString("focus_mode", focusMode.name)
                .putBoolean("is_onboarded", true)
                .apply()
            
            userPreferenceRepository.setInitialWeights(priorityApps)
            
            _uiState.update { 
                it.copy(
                    userName = name,
                    userRole = role,
                    focusMode = focusMode,
                    isOnboarded = true
                )
            }
        }
    }

    fun addCustomPriority(type: CustomPriorityType, value: String, priority: Priority) {
        viewModelScope.launch {
            customPriorityRepository.insert(CustomPriorityEntity(type = type, value = value, priority = priority))
        }
    }

    fun deleteCustomPriority(id: Long) {
        viewModelScope.launch {
            customPriorityRepository.deleteById(id)
        }
    }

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

    fun setFocusMode(mode: FocusMode) {
        prefs.edit().putString("focus_mode", mode.name).apply()
        _uiState.update { it.copy(focusMode = mode) }
    }

    fun resetOnboarding() {
        prefs.edit().putBoolean("is_onboarded", false).apply()
        _uiState.update { it.copy(isOnboarded = false) }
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

    fun setAiProvider(provider: AiProvider) {
        val defaultModel = if (provider == AiProvider.OPENAI) "gpt-4o-mini" else HUGGING_FACE_MODELS.first()
        prefs.edit()
            .putString("ai_provider", provider.name)
            .putString("model", defaultModel)
            .apply()
        _uiState.update { it.copy(selectedProvider = provider, selectedModel = defaultModel) }
    }

    fun selectModel(model: String) {
        prefs.edit().putString("model", model).apply()
        _uiState.update { it.copy(selectedModel = model) }
    }

    fun setDarkMode(darkMode: Boolean?) {
        val editor = prefs.edit()
        if (darkMode == null) editor.remove("dark_mode")
        else editor.putBoolean("dark_mode", darkMode)
        editor.apply()
        _uiState.update { it.copy(isDarkMode = darkMode) }
    }

    fun toggleDarkMode() {
        val current = _uiState.value.isDarkMode ?: false
        setDarkMode(!current)
    }

    fun setLocation(id: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            userPreferenceRepository.setLocation(id, lat, lon)
        }
    }

    private fun checkNotificationAccess(): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return flat.contains(context.packageName)
    }

    companion object {
        val OPENAI_MODELS = listOf("gpt-4o-mini", "gpt-4o", "gpt-3.5-turbo")
        val HUGGING_FACE_MODELS = listOf(
            "meta-llama/Llama-3.1-8B-Instruct",
            "mistralai/Mistral-7B-Instruct-v0.3",
            "microsoft/Phi-3-mini-4k-instruct",
            "google/gemma-2-9b-it"
        )
    }
}
