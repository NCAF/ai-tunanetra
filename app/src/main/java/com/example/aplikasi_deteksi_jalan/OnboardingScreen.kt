package com.example.aplikasi_deteksi_jalan

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = remember { getOnboardingPages() }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    
    // Warna baru sesuai palette
    val yellowBackground = Color(0xFFEEF26B)  // YellowSecondary - soft kuning
    val darkText = Color(0xFF0D0D0D)          // DarkPrimary - hitam
    val accentColor = Color(0xFF818C2E)       // AccentOlive - hijau olive
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(yellowBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            
            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(
                    page = pages[page],
                    darkText = darkText
                )
            }
            
            // Dot indicators
            Row(
                modifier = Modifier.padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (isSelected) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) darkText
                                else darkText.copy(alpha = 0.3f)
                            )
                    )
                }
            }
            
            // Button - only on last page
            if (pagerState.currentPage == pages.size - 1) {
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .padding(horizontal = 40.dp)
                        .padding(bottom = 50.dp)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = darkText
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "You Ready?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = yellowBackground
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun OnboardingPageContent(
    page: OnboardingPage,
    darkText: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        
        if (page.isFirstPage) {
            // Screen 1: Logo + AITUNANETRA
            page.imageRes?.let {
                Image(
                    painter = painterResource(id = it),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(160.dp)
                        .padding(bottom = 40.dp)
                )
            }
            
            Text(
                text = page.title,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = darkText,
                textAlign = TextAlign.Center,
                letterSpacing = 1.sp
            )
        } else {
            // Other screens: Title → Subtitle → Image → Description
            
            // Title
            Text(
                text = page.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = darkText,
                textAlign = TextAlign.Center
            )
            
            // Subtitle
            if (page.subtitle.isNotEmpty()) {
                Text(
                    text = page.subtitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = darkText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Illustration Image
            page.imageRes?.let {
                Image(
                    painter = painterResource(id = it),
                    contentDescription = page.title,
                    modifier = Modifier
                        .size(200.dp)
                        .padding(bottom = 40.dp)
                )
            }
            
            // Description
            if (page.description.isNotEmpty()) {
                Text(
                    text = page.description,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = darkText,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
