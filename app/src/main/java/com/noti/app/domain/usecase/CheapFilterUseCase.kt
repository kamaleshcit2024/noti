package com.noti.app.domain.usecase

import com.noti.app.domain.model.NotificationItem
import javax.inject.Inject

class CheapFilterUseCase @Inject constructor() {
    operator fun invoke(notification: NotificationItem): Boolean {
        val text = (notification.title + " " + notification.text).lowercase()
        
        // Filter out common noise
        if (NOISE_KEYWORDS.any { text.contains(it) }) return true
        
        // Filter out system apps that are usually not important for tasks
        if (SYSTEM_PACKAGES.any { notification.packageName.contains(it) }) return true
        
        return false
    }

    companion object {
        private val NOISE_KEYWORDS = listOf(
            "off on your next order", "discount", "promo", "limited time offer",
            "weather update", "battery low", "charging started", "screenshot saved"
        )
        
        private val SYSTEM_PACKAGES = listOf(
            "android.system", "com.android.settings", "com.android.systemui"
        )
    }
}
