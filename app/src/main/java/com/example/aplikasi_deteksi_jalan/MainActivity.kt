package com.example.aplikasi_deteksi_jalan

import android.Manifest
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aplikasi_deteksi_jalan.tracking.TrackingNavigationScreen
import com.example.aplikasi_deteksi_jalan.ObjectDetectionScreen
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingLocationManager
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import com.example.aplikasi_deteksi_jalan.tracking.service.LocationForegroundService
import com.example.aplikasi_deteksi_jalan.ui.theme.Aplikasi_deteksi_jalanTheme
import kotlinx.coroutines.launch
import com.example.aplikasi_deteksi_jalan.ProfilePreferences
class MainActivity : ComponentActivity() {
    private lateinit var trackingManager: TrackingLocationManager
    private lateinit var trackingPreferences: TrackingPreferences

    companion object {
        private const val PREFS_NAME = "onboarding_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        
        fun isOnboardingCompleted(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ONBOARDING_COMPLETED, false)
        }
        
        fun setOnboardingCompleted(context: Context) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ONBOARDING_COMPLETED, true)
                .apply()
        }
        
        fun isLoggedIn(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_IS_LOGGED_IN, false)
        }
        
        fun setLoggedIn(context: Context, isLoggedIn: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
                .apply()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize tracking module (non-blocking, tidak ganggu AI)
        initTrackingModule()

        setContent {
            Aplikasi_deteksi_jalanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
    
    private fun initTrackingModule() {
        trackingPreferences = TrackingPreferences(this)
        trackingManager = TrackingLocationManager(this)
        
        // Auto-start tracking jika user sudah login dan tracking enabled
        if (trackingPreferences.isLoggedIn() && trackingPreferences.isTrackingEnabled) {
            println("[MainActivity] ✅ Auto-restoring tracking on app launch")
            
            // Start foreground service
            LocationForegroundService.startService(this)
            
            // Start tracking manager
            lifecycleScope.launch {
                trackingManager.startTracking()
                println("[MainActivity] 📍 Tracking restored from preferences")
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Stop tracking saat app ditutup
        if (::trackingManager.isInitialized) {
            trackingManager.stopTracking()
        }
    }
}

@Composable
fun AppNavigation() {

    val context = LocalContext.current
    val navController = rememberNavController()

    var showSplash by remember { mutableStateOf(true) }
    var showOnboarding by remember { mutableStateOf(!MainActivity.isOnboardingCompleted(context)) }
    var isLoggedIn by remember { mutableStateOf(MainActivity.isLoggedIn(context)) }
    var currentAuthScreen by remember { mutableStateOf("login") }

    var userProfile by remember { mutableStateOf<Profile?>(null) }

    LaunchedEffect(Unit) {
        userProfile = ProfilePreferences.getProfile(context)
    }

    Box(modifier = Modifier.fillMaxSize()) {

        when {
            showSplash -> {
                SplashScreen(
                    onTimeout = { showSplash = false }
                )
            }

            showOnboarding -> {
                OnboardingScreen(
                    onFinish = {
                        MainActivity.setOnboardingCompleted(context)
                        showOnboarding = false
                    }
                )
            }

            !isLoggedIn -> {
                when (currentAuthScreen) {

                    "login" -> {
                        LoginScreen(
                            onLoginSuccess = { profile ->
                                userProfile = profile
                                ProfilePreferences.saveProfile(context, profile)
                                MainActivity.setLoggedIn(context, true)
                                isLoggedIn = true
                            },
                            onNavigateToRegister = {
                                currentAuthScreen = "register"
                            }
                        )
                    }

                    "register" -> {
                        RegisterScreen(
                            onRegisterSuccess = { profile ->
                                userProfile = profile
                                MainActivity.setLoggedIn(context, true)
                                isLoggedIn = true
                            },
                            onNavigateToLogin = {
                                currentAuthScreen = "login"
                            }
                        )
                    }
                }
            }

            else -> {
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {

                    composable("home") {
                        HomeScreen(
                            onNavigateToTextRecognition = {
                                navController.navigate("text_recognition")
                            },
                            onNavigateToRoadConditionDetection  = {
                                navController.navigate("road_detection")
                            },
                            onNavigateToObjectDetection  = {
                                navController.navigate("object_detection")
                            },
                            onNavigateToTracking = {
                                navController.navigate("tracking")
                            },
                            onNavigateToNavigasi = {
                                navController.navigate("navigasi")
                            },
                            onLogout = {
                                ProfilePreferences.clearProfile(context)
                                userProfile = null
                                MainActivity.setLoggedIn(context, false)
                                isLoggedIn = false
                                currentAuthScreen = "login"
                            },
                            profile = userProfile
                        )
                    }

                    composable("text_recognition") {
                        TextRecognitionScreen { navController.popBackStack() }
                    }

                    composable("road_detection") {
                        RoadConditionDetectionScreen { navController.popBackStack() }
                    }
                    composable("object_detection") {
                        ObjectDetectionScreen { navController.popBackStack() }
                    }
                    composable("tracking") {
                        TrackingNavigationScreen(
                            onBack = { navController.popBackStack() },
                            profile = userProfile
                        )
                    }

                    composable("navigasi") {
                        NavigasiScreen {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}