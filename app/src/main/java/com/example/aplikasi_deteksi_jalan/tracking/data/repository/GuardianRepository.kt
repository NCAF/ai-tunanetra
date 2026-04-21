package com.example.aplikasi_deteksi_jalan.tracking.data.repository

import com.example.aplikasi_deteksi_jalan.tracking.data.SupabaseClientManager
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Guardian
import com.example.aplikasi_deteksi_jalan.tracking.data.models.GuardianWithProfile
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import io.github.jan.supabase.postgrest.from

class GuardianRepository(
    private val profile: Profile
) {

    private val client = SupabaseClientManager.client

    private val currentUserId: String
        get() = profile.id

    // ✅ GET ACCEPTED
    suspend fun getAcceptedGuardians(): Result<List<GuardianWithProfile>> {
        return try {
            val guardians = client.from("guardians")
                .select {
                    filter {
                        eq("user_id", currentUserId)
                        eq("status", "accepted")
                    }
                }
                .decodeList<Guardian>()

            println("CURRENT USER ID: $currentUserId")
            println("RAW GUARDIANS: $guardians")

            val result = guardians.mapNotNull { g ->
                val p = getProfileById(g.guardianId)
                println("PROFILE FOR ${g.guardianId}: $p")

                p?.let { GuardianWithProfile(g, it) }
            }

            Result.success(result)

        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    // ✅ GET PENDING

    suspend fun getPendingRequestsForGuardian(guardianId: String): Result<List<Guardian>> {
        return try {
            val result = client.from("guardians")
                .select {
                    filter {
                        eq("guardian_id", guardianId)
                        eq("status", "pending")
                    }
                }
                .decodeList<Guardian>()

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getApprovedUsers(guardianId: String): List<Guardian> {
        return try {
            client.from("guardians")
                .select {
                    filter {
                        eq("guardian_id", guardianId)
                        eq("status", "accepted")
                    }
                }
                .decodeList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    // ✅ ADD GUARDIAN
    suspend fun addGuardian(code: String): Result<Guardian> {
            return try {
                 val guardianProfile = client.from("users")
                .select {
                    filter {
                        eq("invitation_code", code.lowercase())
                    }
                    limit(1)
                }
                .decodeList<Profile>()
                .firstOrNull()
                ?: return Result.failure(Exception("Kode tidak ditemukan"))
            val existing = client.from("guardians")
                .select {
                    filter {
                        eq("user_id", profile.id)
                        eq("guardian_id", guardianProfile.id)
                    }
                }
                .decodeList<Guardian>()

            if (existing.isNotEmpty()) {
                return Result.failure(Exception("Guardian sudah ditambahkan"))
            }
            val newGuardian = Guardian(
                userId = profile.id,
                guardianId = guardianProfile.id,
                status = "pending"
            )

            client.from("guardians").insert(newGuardian)

            Result.success(newGuardian)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ REMOVE
    suspend fun removeGuardian(guardianId: String): Result<Unit> {
        return try {
            client.from("guardians")
                .delete {
                    filter {
                        eq("id", guardianId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ ACCEPT
    suspend fun acceptGuardian(id: String): Result<Unit> {
        return try {
            client.from("guardians")
                .update(mapOf("status" to "accepted")) {
                    filter { eq("id", id) }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ REJECT
    suspend fun rejectGuardian(id: String): Result<Unit> {
        return try {
            client.from("guardians")
                .update(mapOf("status" to "rejected")) {
                    filter { eq("id", id) }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ GET PROFILE BY ID
    suspend fun getProfileById(userId: String): Profile? {
        return try {
            client.from("users")
                .select {
                    filter { eq("id", userId) }
                }
                .decodeList<Profile>()
                .firstOrNull()
        } catch (e: Exception) {
            null
        }
    }
}