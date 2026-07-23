package com.noti.app.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.worker.LlmProcessingWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class NotiListenerService : NotificationListenerService() {

    @Inject lateinit var notificationRepository: NotificationRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        val title = extras.getCharSequence("android.title")?.toString() ?: return
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val appName = runCatching {
            packageManager
                .getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0))
                .toString()
        }.getOrDefault(sbn.packageName)

        val item = NotificationItem(
            packageName = sbn.packageName,
            appName = appName,
            title = title,
            text = text,
            timestamp = sbn.postTime
        )

        scope.launch {
            try {
                notificationRepository.insert(item)
                enqueueLlmWork()
            } catch (_: Exception) {
            }
        }
    }

    private fun enqueueLlmWork() {
        val request = OneTimeWorkRequestBuilder<LlmProcessingWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(applicationContext).enqueue(request)
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}