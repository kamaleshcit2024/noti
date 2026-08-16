package com.noti.app.domain.usecase

import com.noti.app.data.local.entity.CustomPriorityType
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import com.noti.app.domain.repository.CustomPriorityRepository
import com.noti.app.domain.repository.UserPreferenceRepository
import com.noti.app.service.ContextManager
import java.util.Calendar
import javax.inject.Inject

class PersonalizedPriorityUseCase @Inject constructor(
    private val userPreferenceRepository: UserPreferenceRepository,
    private val customPriorityRepository: CustomPriorityRepository,
    private val contextManager: ContextManager
) {
    suspend operator fun invoke(
        notification: NotificationItem,
        baseAiPriority: Priority,
        isQuietHours: Boolean,
        focusMode: String
    ): NotificationItem {
        val reasons = mutableListOf<String>()
        val userContext = contextManager.getCurrentUserContext()

        // 1. Check Custom Priority Rules (Highest Weight/Override)
        val customRules = customPriorityRepository.getAll()
        val matchedRule = customRules.find { rule ->
            when (rule.type) {
                CustomPriorityType.APP -> rule.value == notification.packageName
                CustomPriorityType.SENDER -> rule.value.equals(notification.senderName, ignoreCase = true)
                CustomPriorityType.KEYWORD -> {
                    notification.title.contains(rule.value, ignoreCase = true) ||
                    notification.text.contains(rule.value, ignoreCase = true)
                }
            }
        }

        if (matchedRule != null) {
            reasons.add("Custom ${matchedRule.type.name.lowercase()} match: '${matchedRule.value}'")
            return notification.copy(
                priority = matchedRule.priority,
                priorityScore = 100,
                priorityReason = reasons.joinToString(". "),
                processedByLlm = true
            )
        }

        // 2. Personalization Engine: 6-Factor Weighted Scoring
        val appWeight = userPreferenceRepository.getAppWeight(notification.packageName)
        
        val contentImportance = when (baseAiPriority) {
            Priority.CRITICAL -> 100f
            Priority.HIGH -> 80f
            Priority.MEDIUM -> 50f
            Priority.LOW -> 20f
            else -> 0f
        }

        // Factors:
        // 35% Content Importance (from AI)
        // 20% App Importance (pre-selected or learned)
        // 15% Urgency Keywords (hardcoded local check)
        // 10% Interaction History (simulated with appWeight delta)
        // 10% Time Context (Quiet hours / Focus hours)
        // 10% Direct Feedback (if user corrected previous ones - future enhancement)
        
        var totalScore = (contentImportance * 0.35f) + (appWeight * 100 * 0.30f)
        
        reasons.add("AI analyzed content as ${baseAiPriority.name.lowercase()}")
        if (appWeight > 0.7f) reasons.add("High interaction with ${notification.appName}")

        // Urgency Keywords (+15%)
        if (hasUrgencyKeywords(notification)) {
            totalScore += 15f
            reasons.add("Detected urgent keywords (deadline/asap)")
        }

        // Time Context (10%)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (isQuietHours && baseAiPriority != Priority.CRITICAL) {
            totalScore -= 20f
            reasons.add("Low priority during Quiet Hours")
        } else if (focusMode == "WORK" && isWorkApp(notification.packageName)) {
            totalScore += 10f
            reasons.add("Matches your Work focus")
        }

        // Location context boost
        if (userContext.locationType == "WORK" && isWorkApp(notification.packageName)) {
            totalScore += 15f
            reasons.add("You are currently at Work")
        } else if (userContext.locationType == "HOME" && !isWorkApp(notification.packageName)) {
            totalScore += 10f
            reasons.add("Personal time at Home")
        }

        // Activity context
        if (userContext.activityType == "DRIVING") {
            if (baseAiPriority == Priority.CRITICAL || baseAiPriority == Priority.HIGH) {
                totalScore += 10f
                reasons.add("Critical alert while Driving")
            } else {
                totalScore -= 30f
                reasons.add("Muting non-critical while Driving")
            }
        }

        val finalScore = totalScore.toInt().coerceIn(0, 100)
        val finalPriority = when {
            finalScore >= 90 -> Priority.CRITICAL
            finalScore >= 70 -> Priority.HIGH
            finalScore >= 40 -> Priority.MEDIUM
            else -> Priority.LOW
        }

        return notification.copy(
            priority = finalPriority,
            priorityScore = finalScore,
            priorityReason = reasons.joinToString(". "),
            hourOfDay = hour,
            processedByLlm = true
        )
    }

    private fun hasUrgencyKeywords(n: NotificationItem): Boolean {
        val keywords = listOf("urgent", "asap", "deadline", "immediately", "emergency", "critical")
        val combined = (n.title + " " + n.text).lowercase()
        return keywords.any { combined.contains(it) }
    }

    private fun isWorkApp(pkg: String): Boolean {
        return pkg.contains("slack") || pkg.contains("teams") || pkg.contains("outlook") || pkg.contains("zoom")
    }
}
