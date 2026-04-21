package com.example.aplikasi_deteksi_jalan.tracking

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import com.example.aplikasi_deteksi_jalan.tracking.data.repository.AuthRepository
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingLocationManager
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import com.example.aplikasi_deteksi_jalan.tracking.presentation.GuardianMapDetailScreen
import com.example.aplikasi_deteksi_jalan.tracking.ui.GuardianMonitorScreen
import com.example.aplikasi_deteksi_jalan.tracking.ui.UserTrackingScreen
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import com.example.aplikasi_deteksi_jalan.ProfilePreferences
sealed class TrackingRoute(val route: String) {
    object Login : TrackingRoute("login")
    object UserTracking : TrackingRoute("user_tracking")
    object GuardianMonitor : TrackingRoute("guardian_monitor")
    object MapDetail : TrackingRoute("map_detail/{userId}/{userName}") {
        fun createRoute(userId: String, userName: String) =
            "map_detail/$userId/$userName"
    }
}

@Composable
fun TrackingNavigation(
    trackingPreferences: TrackingPreferences,
    trackingLocationManager: TrackingLocationManager,
    onNavigateBack: () -> Unit
) {
    val navController = rememberNavController()
    val authRepository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    var currentProfile by remember {
        mutableStateOf(ProfilePreferences.getProfile(context))
    }

    LaunchedEffect(Unit) {
        scope.launch {
            val isLoggedIn = authRepository.isLoggedIn()

            if (!isLoggedIn) {
                startDestination = TrackingRoute.Login.route
                return@launch
            }
            val localProfile = ProfilePreferences.getProfile(context)
            currentProfile = localProfile

            val role = localProfile?.role ?: "user"

            trackingPreferences.userRole = role
            trackingPreferences.userId = localProfile?.id
            trackingPreferences.userEmail = localProfile?.email

            startDestination = when (role) {
                "guardian" -> TrackingRoute.GuardianMonitor.route
                else -> TrackingRoute.UserTracking.route
            }
        }
    }

    // Loading
    if (startDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!
    ) {

        // ================= USER =================
        composable(TrackingRoute.UserTracking.route) {
            UserTrackingScreen(
                profile = currentProfile, // 🔥 FIX
                trackingPreferences = trackingPreferences,
                trackingLocationManager = trackingLocationManager,
                onNavigateBack = onNavigateBack,
                onLogout = {
                    onNavigateBack()
                }
            )
        }

        // ================= GUARDIAN =================
        composable(TrackingRoute.GuardianMonitor.route) {
            GuardianMonitorScreen(
                profile = currentProfile,
                onNavigateBack = onNavigateBack
            )
        }

        // ================= MAP DETAIL =================
        composable(
            route = TrackingRoute.MapDetail.route,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType },
                navArgument("userName") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val userName = backStackEntry.arguments?.getString("userName") ?: "User"

            GuardianMapDetailScreen(
                userId = userId,
                userName = userName,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ================= LOGIN =================
        composable(TrackingRoute.Login.route) {
            LaunchedEffect(Unit) {
                onNavigateBack()
            }
        }
    }
}