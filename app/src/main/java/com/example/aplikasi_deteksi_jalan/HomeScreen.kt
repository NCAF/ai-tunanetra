package com.example.aplikasi_deteksi_jalan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplikasi_deteksi_jalan.R
import com.example.aplikasi_deteksi_jalan.ui.theme.*
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import androidx.compose.material.pullrefresh.*
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Visibility

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
    onNavigateToTextRecognition: () -> Unit,
    onNavigateToRoadConditionDetection: () -> Unit,
    onNavigateToObjectDetection: () -> Unit,
    onNavigateToTracking: () -> Unit = {},
    onNavigateToNavigasi: () -> Unit,
    onLogout: () -> Unit,
    profile: Profile?
) {

    var refreshing by remember { mutableStateOf(false) }
    println("PROFILE  DI UI: ${profile}")
    fun refresh() {
        refreshing = true
        refreshing = false
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing,
        { refresh() }
    )


    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceLight)
                .verticalScroll(rememberScrollState())
        ) {


            // ── HERO HEADER ─────────────────────────
            Box {
                Text(
                    "Logout",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clickable() { onLogout() }
                        .padding(16.dp),
                    color = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DarkPrimary, DarkSecondary)
                        )
                    )
                    .padding(horizontal = 28.dp, vertical = 32.dp)
            ) {

                Text(
                    text = "Logout",
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clickable { onLogout() }
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_aitunanetra),
                        contentDescription = "Logo AI Tunanetra",
                        modifier = Modifier
                            .size(80.dp)
                            .padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Road Detection",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Text(
                        text = "Deteksi hambatan secara cerdas",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            // INVITATION CODE
            //            if (profile?.role == "guardian") {
            //                println("ini guardian")
            //                Card(
            //                    modifier = Modifier
            //                        .fillMaxWidth()
            //                        .padding(20.dp),
            //                    shape = RoundedCornerShape(16.dp),
            //                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF207))
            //                ) {
            //                    Column(modifier = Modifier.padding(16.dp)) {
            //                        Text("Kode Anda", fontWeight = FontWeight.Bold)
            //                        Text(
            //                            text = profile.invitationCode ?: "-",
            //                            fontSize = 22.sp,
            //                            fontWeight = FontWeight.Bold,
            //                            color = DarkPrimary
            //                        )
            //                        Text(
            //                            text = "Bagikan ke user untuk terhubung",
            //                            fontSize = 12.sp
            //                        )
            //                    }
            //                }
            //            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {

                Spacer(modifier = Modifier.height(16.dp))

                if (profile?.role == "user") {
                    Text(
                        text = "Fitur Utama",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // DETEKSI LUBANG JALAN
                    FeatureCard(
                        title = "Deteksi Kondisi Jalan",
                        description = "Scan langsung dengan kamera",
                        icon = Icons.Filled.Camera,
                        isPrimary = true,
                        onClick = onNavigateToRoadConditionDetection
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // DETEKSI POSISI OBJEK
                    FeatureCard(
                        title = "Deteksi Posisi ObjeK",
                        description = "Deteksi Posisi Objek Secara Real Time",
                        icon = Icons.Filled.Visibility,
                        isPrimary = false,
                        onClick = onNavigateToObjectDetection
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // NAVIGASI PANDUAN JALAN
                    FeatureCard(
                        title = "Navigasi Panduan Jalan",
                        description = "Panduan arah tunanetra",
                        icon = Icons.Filled.Navigation,
                        isPrimary = false,
                        onClick = onNavigateToNavigasi
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "Fitur Lainnya",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                // TRACKING
                TrackingCard(onClick = onNavigateToTracking)
                Spacer(modifier = Modifier.height(32.dp))

                if (profile?.role == "user") {
                    // TEXT READER
                    FeatureCard(
                        title = "Text Reader",
                        description = "Arahkan kamera untuk dibacakan",
                        icon = Icons.Filled.RecordVoiceOver,
                        isPrimary = false,
                        onClick = onNavigateToTextRecognition
                    )
                }
            }
        }


        PullRefreshIndicator(
            refreshing,
            pullRefreshState,
            Modifier.align(Alignment.TopCenter)
        )
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isPrimary) DarkPrimary else SurfaceLight
    val textColor = if (isPrimary) Color.White else DarkSecondary
    val subTextColor = if (isPrimary) Color.White.copy(alpha = 0.65f) else TextSecondary
    val iconBg = if (isPrimary) YellowPrimary else SurfaceLight
    val iconTint = if (isPrimary) DarkPrimary else DarkSecondary

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .shadow(if (isPrimary) 10.dp else 4.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = subTextColor,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrackingCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .shadow(6.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AccentOlive)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pemantauan Lokasi",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Pantau lokasi untuk keamanan\npengguna tunanetra",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}
