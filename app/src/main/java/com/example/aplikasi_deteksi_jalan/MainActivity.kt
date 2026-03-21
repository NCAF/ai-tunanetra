package com.example.aplikasi_deteksi_jalan

import android.Manifest
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aplikasi_deteksi_jalan.tracking.TrackingNavigationScreen
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingLocationManager
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import com.example.aplikasi_deteksi_jalan.tracking.service.LocationForegroundService
import com.example.aplikasi_deteksi_jalan.ui.theme.Aplikasi_deteksi_jalanTheme
import kotlinx.coroutines.launch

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
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    var showSplash by remember { mutableStateOf(true) }
    var showOnboarding by remember { mutableStateOf(!MainActivity.isOnboardingCompleted(context)) }
    var isLoggedIn by remember { mutableStateOf(MainActivity.isLoggedIn(context)) }
    var currentAuthScreen by remember { mutableStateOf("login") }
    
    if (showSplash) {
        SplashScreen(
            onTimeout = { showSplash = false }
        )
    } else if (showOnboarding) {
        OnboardingScreen(
            onFinish = {
                MainActivity.setOnboardingCompleted(context)
                showOnboarding = false
            }
        )
    } else if (!isLoggedIn) {
        when (currentAuthScreen) {
            "login" -> {
                LoginScreen(
                    onLoginSuccess = {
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
                    onRegisterSuccess = {
                        MainActivity.setLoggedIn(context, true)
                        isLoggedIn = true
                    },
                    onNavigateToLogin = {
                        currentAuthScreen = "login"
                    }
                )
            }
        }
    } else {
        NavHost(
            navController = navController,
            startDestination = "home"
        ) {
            composable("home") {
                HomeScreen(
                    onNavigateToImageDetection = {
                        navController.navigate("image_detection")
                    },
                    onNavigateToRealtimeDetection = {
                        navController.navigate("realtime_detection")
                    },
                    onNavigateToTracking = {
                        navController.navigate("tracking")
                    }
                )
            }
            
            composable("image_detection") {
                ImageDetectionScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable("realtime_detection") {
                RealtimeDetectionScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable("tracking") {
                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                                 permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    // Permission handling sudah diatur di tracking screens
                }
                
                LaunchedEffect(Unit) {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
                
                TrackingNavigationScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
