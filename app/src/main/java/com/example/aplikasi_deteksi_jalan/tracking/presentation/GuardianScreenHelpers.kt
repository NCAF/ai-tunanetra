package com.example.aplikasi_deteksi_jalan.tracking.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplikasi_deteksi_jalan.tracking.data.models.UserLocation
import java.text.SimpleDateFormat
import java.util.*

/**
 * INFO CHIP for latitude/longitude display
 */
@Composable
fun InfoChip(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(60.dp)
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * LOCATION LIST ITEM (for list view)
 */
@Composable
fun LocationListItem(
    userLocation: UserLocation,
    onItemClick: (userId: String, userEmail: String) -> Unit = { _, _ -> }
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                println("[LocationListItem] 🗺️ Click user ${userLocation.userId}")
                onItemClick(userLocation.userId, userLocation.userEmail)
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            // 🔥 HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userLocation.userName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black // 🔥 FIX
                    )

                    Text(
                        text = "User aktif",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                // 📍 ICON
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4CAF50)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📍", fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = Color.LightGray)

            Spacer(modifier = Modifier.height(12.dp))

            // 📍 KOORDINAT
            Text(
                "Koordinat",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Lat: ${"%.5f".format(userLocation.latitude)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )

            Text(
                "Lng: ${"%.5f".format(userLocation.longitude)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 🔥 INFO BAWAH
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "±${userLocation.accuracy?.toInt() ?: 0}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )

                Text(
                    formatTimestamp(userLocation.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔘 BUTTON
            Button(
                onClick = {
                    onItemClick(userLocation.userId, userLocation.userEmail)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text("Lihat di Peta", color = Color.White)
            }
        }
    }
}
/**
 * FORMAT TIMESTAMP to relative time
 */
fun formatTimestamp(timestamp: String?): String {
    if (timestamp == null) return "Waktu tidak diketahui"
    
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val date = sdf.parse(timestamp) ?: return timestamp
        
        val now = System.currentTimeMillis()
        val diff = now - date.time
        
        when {
            diff < 60_000 -> "Baru saja"
            diff < 3600_000 -> "${diff / 60_000} menit yang lalu"
            diff < 86400_000 -> "${diff / 3600_000} jam yang lalu"
            else -> "${diff / 86400_000} hari yang lalu"
        }
    } catch (e: Exception) {
        timestamp
    }
}
