package com.example.aplikasi_deteksi_jalan.tracking.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.aplikasi_deteksi_jalan.tracking.data.models.LocationData
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import com.example.aplikasi_deteksi_jalan.tracking.data.repository.LocationRepository
import com.example.aplikasi_deteksi_jalan.tracking.data.repository.GuardianRepository
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * GUARDIAN MONITOR SCREEN
 * 
 * Halaman untuk GUARDIAN (Orang Tua/Keluarga) dengan fitur:
 * 1. Lihat lokasi real-time semua user yang memberi izin
 * 2. Subscribe realtime updates (on-demand)
 * 3. Lihat last update time
 * 4. Koordinat lat, lng
 * 
 * REAL-TIME:
 * - Subscribe saat screen aktif
 * - Unsubscribe saat screen ditutup (hemat battery)
 * - Update otomatis via Supabase Realtime
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardianMonitorScreen(
    profile : Profile?,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit = {},
    onSpeakText: (String) -> Unit = {},
    hideTopBar: Boolean = false // Untuk hide topbar kalau dipanggil dari MainTrackingScreen
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationRepository = remember { LocationRepository() }
    val guardianRepository = remember(profile) {
        profile?.let { GuardianRepository(it) }
    }
    val trackingPreferences = remember { TrackingPreferences(context) }
    
    // State
    var userLocations by remember { mutableStateOf<List<LocationData>>(emptyList()) }
    var userProfiles by remember { mutableStateOf<Map<String, Profile>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(false) }
    var isRealtimeActive by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastRefreshTime by remember { mutableStateOf<Long>(0L) }
    val repo = guardianRepository ?: return
    // Load initial data
    LaunchedEffect(Unit) {
        loadLocations(locationRepository, repo) { locations, profiles ->
            userLocations = locations
            userProfiles = profiles
            lastRefreshTime = System.currentTimeMillis()
        }
    }
    
    // Subscribe to realtime updates
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val flowResult = locationRepository.subscribeLocationUpdates()
                if (flowResult.isSuccess) {
                    isRealtimeActive = true
                    flowResult.getOrNull()?.collectLatest { newLocation ->
                        // Update specific location
                        userLocations = userLocations.map { loc ->
                            if (loc.userId == newLocation.userId) newLocation else loc
                        }.let { list ->
                            // Add if not exists
                            if (list.none { it.userId == newLocation.userId }) {
                                list + newLocation
                            } else {
                                list
                            }
                        }
                        lastRefreshTime = System.currentTimeMillis()
                        onSpeakText("Lokasi diperbarui")
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Realtime error: ${e.message}"
                isRealtimeActive = false
            }
        }
    }
    
    // Cleanup: unsubscribe on dispose
    DisposableEffect(Unit) {
        onDispose {
            scope.launch {
                locationRepository.unsubscribeLocationUpdates()
            }
        }
    }
    
    Scaffold(
        topBar = {
            if (!hideTopBar) {
                TopAppBar(
                title = { 
                    Column {
                        Text(
                            "Pantauan Lokasi",
                            modifier = Modifier.semantics {
                                contentDescription = "Halaman untuk memantau lokasi pengguna yang anda jaga"
                            }
                        )
                        if (isRealtimeActive) {
                            Text(
                                "● Real-time aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.semantics {
                            contentDescription = "Kembali ke halaman utama"
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, "Kembali")
                    }
                },
                actions = {
                    // Refresh button
                    IconButton(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                loadLocations(locationRepository, repo) { locations, profiles ->
                                    userLocations = locations
                                    userProfiles = profiles
                                    lastRefreshTime = System.currentTimeMillis()
                                }
                                isLoading = false
                                onSpeakText("Data disegarkan")
                            }
                        },
                        modifier = Modifier.semantics {
                            contentDescription = "Segarkan data lokasi"
                        }
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                    
                    // Logout button
                    IconButton(
                        onClick = {
                            // Clear preferences
                            trackingPreferences.clear()
                            
                            // Navigate to login
                            onLogout()
                            onSpeakText("Anda telah keluar dari aplikasi")
                        },
                        modifier = Modifier.semantics {
                            contentDescription = "Keluar dari akun"
                        }
                    ) {
                        Icon(Icons.Default.ExitToApp, "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // ============================================
            // 1. STATUS CARD
            // ============================================
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                text = "Memantau ${userLocations.size} Pengguna",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (lastRefreshTime > 0) {
                                    "Update: ${formatTime(lastRefreshTime)}"
                                } else {
                                    "Memuat data..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
            
            // ============================================
            // 2. INFO CARD
            // ============================================
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Column {
                            Text(
                                text = "Tentang Monitor",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Lokasi diperbarui otomatis real-time\n" +
                                       "• Anda hanya melihat pengguna yang memberi izin\n" +
                                       "• Lokasi adalah posisi terakhir pengguna\n" +
                                       "• Koordinat dapat dibuka di aplikasi peta",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
            
            // ============================================
            // 3. USERS LIST HEADER
            // ============================================
            if (userLocations.isNotEmpty()) {
                item {
                    Text(
                        text = "Daftar Pengguna (${userLocations.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics {
                            contentDescription = "Daftar ${userLocations.size} pengguna yang Anda pantau"
                        }
                    )
                }
            }
            
            // ============================================
            // 4. USER LOCATION CARDS
            // ============================================
            if (userLocations.isEmpty() && !isLoading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Tidak ada pengguna untuk dipantau",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Pengguna perlu menambahkan Anda sebagai guardian dan mengaktifkan pelacakan lokasi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            } else {
                items(userLocations) { location ->
                    UserLocationCard(
                        location = location,
                        userProfile = userProfiles[location.userId],
                        onOpenMap = { lat, lng ->
                            // TODO: Open Google Maps or other map app
                            // val uri = "geo:$lat,$lng?q=$lat,$lng"
                            // context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
                            onSpeakText("Membuka peta untuk lokasi $lat, $lng")
                        }
                    )
                }
            }
            
            // ============================================
            // 5. ERROR MESSAGE
            // ============================================
            errorMessage?.let { error ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
            
            // Bottom spacing
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
        
        // Loading indicator
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

/**
 * USER LOCATION CARD
 */
@Composable
private fun UserLocationCard(
    location: LocationData,
    userProfile: Profile?,
    onOpenMap: (Double, Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White // 🔥 WAJIB putih biar kontras
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // 🔥 HEADER
            Row(verticalAlignment = Alignment.CenterVertically) {

                // 🟢 Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF4CAF50), RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile?.name?.take(1)?.uppercase() ?: "?",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile?.name ?: "Pengguna",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black // 🔥 FIX KONTRAS
                    )

                    Text(
                        text = userProfile?.email ?: "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }

                // 🔥 STATUS ONLINE
                val isOnline = location.updatedAt?.let {
                    val last = System.currentTimeMillis() - parseTime(it)
                    last < 10000
                } ?: false

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (isOnline) Color(0xFF4CAF50) else Color.Gray,
                                shape = RoundedCornerShape(50)
                            )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (isOnline) "Online" else "Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = Color.LightGray)

            Spacer(modifier = Modifier.height(12.dp))

            // 📍 LOKASI
            Text(
                "Lokasi",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Text(
                "Lat: %.5f".format(location.latitude),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )

            Text(
                "Lng: %.5f".format(location.longitude),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ⏱️ INFO TAMBAHAN
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                location.accuracy?.let {
                    Text(
                        "±${it.toInt()}m",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }

                location.updatedAt?.let {
                    Text(
                        formatTimeShort(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🔘 BUTTON
            Button(
                onClick = { onOpenMap(location.latitude, location.longitude) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50) // 🔥 hijau biar kontras
                )
            ) {
                Icon(Icons.Default.Map, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lihat di Peta", color = Color.White)
            }
        }
    }
}

/**
 * HELPER: Load locations and profiles
 */
private suspend fun loadLocations(
    locationRepository: LocationRepository,
    guardianRepository: GuardianRepository,
    onLoaded: (locations: List<LocationData>, profiles: Map<String, Profile>) -> Unit
) {
    val locationsResult = locationRepository.getMonitoredUsersLocations()
    val locations = locationsResult.getOrNull() ?: emptyList()

    val profiles = mutableMapOf<String, Profile>()

    locations.forEach { location ->
        val profile: Profile? = guardianRepository.getProfileById(location.userId)
        profile?.let {
            profiles[location.userId] = it
        }

    }

    onLoaded(locations, profiles)
}

/**
 * HELPER: Format timestamp to readable time
 */
private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * HELPER: Format ISO timestamp to readable
 */
private fun formatTimeShort(isoTime: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = sdf.parse(isoTime.substring(0, 19))
        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        "N/A"
    }
}
private fun parseTime(iso: String): Long {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        sdf.parse(iso.substring(0, 19))?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}