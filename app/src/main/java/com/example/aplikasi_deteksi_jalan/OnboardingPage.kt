package com.example.aplikasi_deteksi_jalan

import androidx.annotation.DrawableRes

data class OnboardingPage(
    val title: String,
    val subtitle: String = "",
    val description: String = "",
    @DrawableRes val imageRes: Int? = null,
    val isFirstPage: Boolean = false,
    val isLastPage: Boolean = false
)

fun getOnboardingPages(): List<OnboardingPage> {
    return listOf(
        // Screen 1: Logo + AITUNANETRA
        OnboardingPage(
            title = "AITUNANETRA",
            imageRes = R.drawable.logo_aitunanetra,
            isFirstPage = true
        ),
        // Screen 2: Welcome
        OnboardingPage(
            title = "Welcome",
            subtitle = "to AITunanetra!",
            description = "This App Continuously\nScan Objects Around You!",
            imageRes = R.drawable.onboarding_welcome
        ),
        // Screen 3: Point Camera
        OnboardingPage(
            title = "Point your Camera",
            subtitle = "at Any Object.",
            description = "Detection Happens\nAutomatically!",
            imageRes = R.drawable.onboarding_camera
        ),
        // Screen 4: Need Light
        OnboardingPage(
            title = "Need Light?",
            subtitle = "Double-Tap Anywhere\non The Screen!",
            description = "Long Press\nto Activate Voice Control!",
            imageRes = R.drawable.onboarding_light
        ),
        // Screen 5: Detection Starts
        OnboardingPage(
            title = "Detection Starts",
            subtitle = "Automatically When You\nEnter the Camera View.",
            imageRes = R.drawable.logo_aitunanetra,
            isLastPage = true
        )
    )
}
