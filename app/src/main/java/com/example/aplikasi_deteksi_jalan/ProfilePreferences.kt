package com.example.aplikasi_deteksi_jalan

import android.content.Context
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile

object ProfilePreferences {

    private const val PREF_NAME = "user_prefs"

    fun saveProfile(context: Context, profile: Profile) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("id", profile.id)
            .putString("name", profile.name)
            .putString("email", profile.email)
            .putString("role", profile.role)
            .putString("code", profile.invitationCode)
            .apply()
    }

    fun getProfile(context: Context): Profile? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        val name = prefs.getString("name", null) ?: return null
        val email = prefs.getString("email", null) ?: return null

        return Profile(
            id = prefs.getString("id", "") ?: "",
            name = name,
            email = email,
            role = prefs.getString("role", "") ?: "",
            invitationCode = prefs.getString("code", "")
        )
    }

    fun clearProfile(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}