package com.noti.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.noti.app.domain.repository.UserPreferenceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContextManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferenceRepository: UserPreferenceRepository
) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentUserContext(): UserContext {
        val location = runCatching {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
        }.getOrNull()

        val locationType = location?.let { loc ->
            determineLocationType(loc)
        } ?: "UNKNOWN"

        return UserContext(
            locationType = locationType,
            activityType = if (location != null && location.speed > 5f) "DRIVING" else "STILL"
        )
    }

    private suspend fun determineLocationType(location: Location): String {
        val home = userPreferenceRepository.getLocation("HOME")
        val work = userPreferenceRepository.getLocation("WORK")

        return when {
            home != null && distanceBetween(location, home) < home.radius -> "HOME"
            work != null && distanceBetween(location, work) < work.radius -> "WORK"
            else -> "OUTSIDE"
        }
    }

    private fun distanceBetween(loc: Location, pref: com.noti.app.data.local.entity.LocationPreferenceEntity): Float {
        val results = FloatArray(1)
        Location.distanceBetween(loc.latitude, loc.longitude, pref.latitude, pref.longitude, results)
        return results[0]
    }
}

data class UserContext(
    val locationType: String,
    val activityType: String
)
