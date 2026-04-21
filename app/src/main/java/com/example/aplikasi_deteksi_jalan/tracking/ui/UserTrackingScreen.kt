package com.example.aplikasi_deteksi_jalan.tracking.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Guardian
import com.example.aplikasi_deteksi_jalan.tracking.data.models.GuardianWithProfile
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import com.example.aplikasi_deteksi_jalan.tracking.data.repository.GuardianRepository
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingLocationManager
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import com.example.aplikasi_deteksi_jalan.tracking.service.LocationForegroundService
import kotlinx.coroutines.launch
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

val yellowBackground = Color(0xFFEAF207)
val darkText = Color(0xFF0D0D0D)
val blueAccent = Color(0xFF1565C0)
val cardWhite = Color(0xFFFFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun UserTrackingScreen(
    profile: Profile?,
    trackingPreferences: TrackingPreferences,
    trackingLocationManager: TrackingLocationManager,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val guardianRepository = remember(profile) {
        profile?.let { GuardianRepository(it) }
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current
    if (profile == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(yellowBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = blueAccent)
        }
        return
    }
    val repo = guardianRepository ?: return

    var isTrackingEnabled by remember { mutableStateOf(trackingPreferences.isTrackingEnabled) }
    var guardians by remember { mutableStateOf<List<GuardianWithProfile>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var guardianCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            LocationForegroundService.startService(context)
            trackingLocationManager.startTracking()
        } else {
            println("❌ Permission ditolak")
        }
    }
    LaunchedEffect(profile) {
        if (profile != null) {
            println("🔥 LOAD GUARDIANS DIPANGGIL")
            guardians = repo.getAcceptedGuardians().getOrNull() ?: emptyList()
        }
    }

    Scaffold(

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = yellowBackground,
        topBar = {
            TopAppBar(
                title = { Text("Tracking Lokasi", color = darkText) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
//                actions = {
//                    IconButton(onClick = {
//                        trackingLocationManager.stopTracking()
//                        LocationForegroundService.stopService(context)
//                        trackingPreferences.clear()
//                        onLogout()
//                    }) {
//                        Icon(Icons.AutoMirrored.Filled.ExitToApp, null)
//                    }
//                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = yellowBackground
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = blueAccent)
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 🔥 TRACKING CARD
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardWhite),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column {
                            Text(
                                "Pelacakan Lokasi",
                                style = MaterialTheme.typography.titleMedium,
                                color = darkText
                            )
                            Text(
                                if (isTrackingEnabled) "Aktif" else "Tidak aktif",
                                color = Color.Gray
                            )
                        }

                        Switch(
                            checked = isTrackingEnabled,
                            onCheckedChange = { isChecked ->

                                if (isChecked) {

                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )

                                } else {
                                    LocationForegroundService.stopService(context)
                                    trackingLocationManager.stopTracking()
                                }

                                isTrackingEnabled = isChecked
                                trackingPreferences.isTrackingEnabled = isChecked
                            }
                        )
                    }
                }
            }

            // 🔥 HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Guardian Saya", color = darkText)

                    IconButton(onClick = { showDialog = true }) {
                        Icon(Icons.Default.Add, null, tint = blueAccent)
                    }
                }
            }

            // 🔥 EMPTY STATE
            if (guardians.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Person, null, tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada guardian", color = darkText)
                        Text(
                            "Tambahkan guardian untuk mulai tracking",
                            color = Color.Gray
                        )
                    }
                }
            }

            // 🔥 LIST GUARDIAN
            items(guardians) { guardian ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // 🔵 AVATAR
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(blueAccent, shape = RoundedCornerShape(50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = guardian.profile.name?.take(1)?.uppercase() ?: "?",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // INFO
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                guardian.profile.name ?: "-",
                                style = MaterialTheme.typography.titleMedium,
                                color = darkText
                            )

                            Text(
                                "Guardian aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        // DELETE BUTTON
                        IconButton(
                            onClick = {
                                scope.launch {
                                    repo.removeGuardian(guardian.guardian.id ?: "")
                                    guardians = repo.getAcceptedGuardians().getOrNull() ?: emptyList()
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus",
                                tint = Color.Red
                            )
                        }
                    }
                }
            }
        }

        // 🔥 DIALOG
        if (showDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDialog = false
                    guardianCode = ""
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White,

                title = {
                    Text(
                        "Tambah Guardian",
                        style = MaterialTheme.typography.titleLarge,
                        color = darkText
                    )
                },

                text = {
                    Column {
                        Text(
                            "Masukkan kode dari guardian",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = guardianCode,
                            onValueChange = { guardianCode = it.uppercase() },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            label = { Text("Kode Guardian") },

                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = blueAccent,
                                focusedLabelColor = blueAccent,
                                unfocusedBorderColor = Color.LightGray,
                                cursorColor = blueAccent
                            )
                        )
                    }
                },

                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                keyboardController?.hide()
                                showDialog = false
                                isLoading = true
                                val result = repo.addGuardian(guardianCode)
                                if (result.isSuccess) {
                                    guardians = repo.getAcceptedGuardians().getOrNull() ?: emptyList()
                                    guardianCode = ""
                                    snackbarHostState.showSnackbar("Guardian berhasil ditambahkan")
                                } else {
                                    val error = result.exceptionOrNull()?.message
                                    snackbarHostState.showSnackbar(
                                        error ?: "Gagal menambahkan guardian"
                                    )
                                    println("ERROR TAMBAH GUARDIAN: $error")
                                }
                                isLoading = false
                            }
                        },
                        enabled = guardianCode.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = blueAccent,
                            disabledContainerColor = Color.LightGray
                        )
                    ) {
                        Text("Simpan", color = Color.White)
                    }
                },

                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                            guardianCode = ""
                        }
                    ) {
                        Text("Batal", color = Color.Gray)
                    }
                }
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = blueAccent)
            }
        }
    }
}