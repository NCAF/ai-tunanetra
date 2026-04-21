package com.example.aplikasi_deteksi_jalan.tracking

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingLocationManager
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import com.example.aplikasi_deteksi_jalan.tracking.presentation.GuardianMonitorScreenWithOSM
import com.example.aplikasi_deteksi_jalan.tracking.presentation.GuardianMapDetailScreen
import com.example.aplikasi_deteksi_jalan.tracking.ui.UserTrackingScreen

@Composable
fun TrackingNavigationScreen(
    profile: Profile?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val trackingPreferences = remember { TrackingPreferences(context) }
    val trackingLocationManager = remember { TrackingLocationManager(context) }

    var showMapDetail by remember { mutableStateOf(false) }
    var mapDetailUserId by remember { mutableStateOf<String?>(null) }
    var mapDetailUserName by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {

        when (profile?.role) {

            // =========================
            // 👨‍👩‍👧 GUARDIAN FLOW
            // =========================
            "guardian" -> {

                if (showMapDetail && mapDetailUserId != null) {
                    GuardianMapDetailScreen(
                        userId = mapDetailUserId!!,
                        userName = mapDetailUserName ?: "User",
                        onNavigateBack = {
                            showMapDetail = false
                            mapDetailUserId = null
                            mapDetailUserName = null
                        }
                    )
                } else {
                    GuardianMonitorScreenWithOSM(
                        profile = profile,
                        onNavigateBack = onBack,
                        onNavigateToMapDetail = { userId, userEmail ->
                            showMapDetail = true
                            mapDetailUserId = userId
                            mapDetailUserName = userEmail
                        },
                        onLogout = {
                            onBack() // logout di AppNavigation
                        }
                    )
                }
            }

            // =========================
            // 👨 USER FLOW (TUNANETRA)
            // =========================
            else -> {
                UserTrackingScreen(
                    profile = profile,
                    trackingPreferences = trackingPreferences,
                    trackingLocationManager = trackingLocationManager,
                    onNavigateBack = onBack,
                    onLogout = {
                        onBack()
                    }
                )
            }
        }
    }
}