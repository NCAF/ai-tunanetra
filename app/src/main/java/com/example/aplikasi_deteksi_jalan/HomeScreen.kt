package com.example.aplikasi_deteksi_jalan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToImageDetection: () -> Unit,
    onNavigateToRealtimeDetection: () -> Unit,
    onNavigateToTracking: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .verticalScroll(rememberScrollState())
    ) {
        // ── Hero Header ──────────────────────────────────────────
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
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                // Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = YellowPrimary.copy(alpha = 0.15f),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "  AI-Powered  ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = YellowPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.logo_aitunanetra),
                    contentDescription = "Logo AI Tunanetra",
                    modifier = Modifier
                        .size(60.dp)
                        .padding(bottom = 16.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "Road Detection",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    lineHeight = 38.sp
                )
                Text(
                    text = "Deteksi jalan berlubang secara cerdas",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // ── Section: Pilih Metode ────────────────────────────────
        Column(
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Pilih Metode Deteksi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkSecondary
            )
            Text(
                text = "Gunakan kamera langsung atau upload foto dari galeri",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
            )

            // Card: Real-time Detection (primary)
            FeatureCard(
                title = "Deteksi Real-time",
                description = "Scan jalan berlubang langsung\nmenggunakan kamera perangkat",
                icon = Icons.Filled.Camera,
                isPrimary = true,
                onClick = onNavigateToRealtimeDetection
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Card: Upload Gambar
            FeatureCard(
                title = "Upload Gambar",
                description = "Analisis foto dari galeri\natau file manager",
                icon = Icons.Filled.Image,
                isPrimary = false,
                onClick = onNavigateToImageDetection
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Fitur Lainnya",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Card: Tracking Lokasi
            TrackingCard(onClick = onNavigateToTracking)

            Spacer(modifier = Modifier.height(32.dp))
        }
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
                    text = "Tracking Lokasi",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Pantau lokasi untuk keamanan\npenggguna tunanetra",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}
