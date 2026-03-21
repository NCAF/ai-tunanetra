package com.example.aplikasi_deteksi_jalan

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // Animasi scale untuk logo
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )
    
    // Animasi fade in untuk teks
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )
    
    LaunchedEffect(Unit) {
        delay(3000) // 3 detik
        onTimeout()
    }
    
    // Warna baru sesuai palette
    val yellowBackground = Color(0xFFEAF207)  // Kuning terang
    val darkText = Color(0xFF0D0D0D)          // Hitam
    val blueAccent = Color(0xFF1565C0)        // Biru untuk loading
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(yellowBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // Logo dengan animasi
            // Pastikan Anda sudah memasukkan logo_aitunanetra.png ke folder drawable
            Image(
                painter = painterResource(id = R.drawable.logo_aitunanetra),
                contentDescription = "Logo AITUNANETRA",
                modifier = Modifier
                    .size(180.dp)
                    .scale(scale)
                    .padding(bottom = 24.dp)
            )
            
            // App name
            Text(
                text = "AITUNANETRA",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkText,
                letterSpacing = 1.sp,
                modifier = Modifier.alpha(alpha)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tagline
            Text(
                text = "AI-Powered Road Detection",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = darkText.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Loading indicator dengan warna biru
            CircularProgressIndicator(
                color = Color(0xFF1565C0),
                modifier = Modifier.size(40.dp),
                strokeWidth = 3.dp
            )
        }
        
        // Footer text
        Text(
            text = "Powered by TensorFlow Lite",
            fontSize = 11.sp,
            color = darkText.copy(alpha = 0.6f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        )
    }
}
