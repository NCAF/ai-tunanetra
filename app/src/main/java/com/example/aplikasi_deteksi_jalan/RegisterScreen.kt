package com.example.aplikasi_deteksi_jalan

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplikasi_deteksi_jalan.R
import com.example.aplikasi_deteksi_jalan.tracking.data.models.Profile
import com.example.aplikasi_deteksi_jalan.ui.theme.YellowPrimary
import com.example.aplikasi_deteksi_jalan.ui.theme.YellowSecondary
import com.example.aplikasi_deteksi_jalan.ui.theme.DarkPrimary
import com.example.aplikasi_deteksi_jalan.tracking.data.repository.AuthRepository
import com.example.aplikasi_deteksi_jalan.tracking.manager.TrackingPreferences
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onRegisterSuccess: (Profile) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }
    val trackingPreferences = remember { TrackingPreferences(context) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var agreeToTerms by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("user") }
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(YellowSecondary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Hero / Brand Area ────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .padding(top = 56.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_aitunanetra),
                    contentDescription = "Logo AI Tunanetra",
                    modifier = Modifier.size(72.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Road Detection",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkPrimary
                )
                Text(
                    text = "Buat akun baru",
                    fontSize = 14.sp,
                    color = DarkPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // ── Form Card ────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = Color(0xFFFAFAFA)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Sign Up",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )

                    // Full Name
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Nama Lengkap") },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null,
                                tint = Color(0xFF757575))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                        singleLine = true,
                        enabled = !isLoading
                    )

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = {
                            Icon(Icons.Filled.Email, contentDescription = null,
                                tint = Color(0xFF757575))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                        singleLine = true,
                        enabled = !isLoading
                    )

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null,
                                tint = Color(0xFF757575))
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.Visibility
                                                  else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color(0xFF9E9E9E)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                                               else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                        singleLine = true,
                        enabled = !isLoading
                    )

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Konfirmasi Password") },
                        leadingIcon = {
                            Icon(Icons.Filled.Lock, contentDescription = null,
                                tint = Color(0xFF757575))
                        },
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible) Icons.Filled.Visibility
                                                  else Icons.Filled.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color(0xFF9E9E9E)
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None
                                               else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                        singleLine = true,
                        enabled = !isLoading
                    )

                    // Role Dropdown
                    Box {
                        OutlinedTextField(
                            value = if (selectedRole == "user") "User (Tunanetra)" else "Wali",
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text("Pilih Peran") },
                            modifier = Modifier
                                .fillMaxWidth()
                                // Klik ditaruh di sini
                                .clickable { expanded = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledBorderColor = Color.Gray,
                                disabledLabelColor = Color.Gray,
                                disabledTrailingIconColor = Color.Black,
                                disabledContainerColor = Color.Transparent
                            ),
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        )

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("User (Tunanetra)") },
                                onClick = {
                                    selectedRole = "user"
                                    expanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Wali") },
                                onClick = {
                                    selectedRole = "guardian"
                                    expanded = false
                                }
                            )
                        }
                    }

                    // Terms checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { agreeToTerms = !agreeToTerms }
                    ) {
                        Checkbox(
                            checked = agreeToTerms,
                            onCheckedChange = { agreeToTerms = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = DarkPrimary,
                                checkmarkColor = YellowPrimary
                            )
                        )
                        Text(
                            text = "Saya setuju dengan Syarat & Ketentuan",
                            fontSize = 13.sp,
                            color = Color(0xFF555555)
                        )
                    }

                    // Error message
                    if (errorMessage.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFEBEE)
                        ) {
                            Text(
                                text = errorMessage,
                                color = Color(0xFFD32F2F),
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Sign Up button
                    Button(
                        onClick = {
                            when {
                                fullName.isEmpty() || email.isEmpty() || password.isEmpty() ->
                                    errorMessage = "Semua kolom harus diisi"
                                !email.contains("@") ->
                                    errorMessage = "Format email tidak valid"
                                password.length < 6 ->
                                    errorMessage = "Password minimal 6 karakter"
                                password != confirmPassword ->
                                    errorMessage = "Password tidak cocok"
                                !agreeToTerms ->
                                    errorMessage = "Setujui Syarat & Ketentuan terlebih dahulu"
                                else -> {
                                    isLoading = true
                                    errorMessage = ""
                                    scope.launch {
                                        val result = authRepository.signup(email,password,fullName,selectedRole)
                                        result.fold(
                                            onSuccess = { profile ->

                                                isLoading = false

                                                Toast.makeText(
                                                    context,
                                                    "Pendaftaran berhasil, silakan login",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                onNavigateToLogin()
                                            },
                                            onFailure = { error ->
                                                error.printStackTrace()
                                                errorMessage = error.message ?: "Registrasi gagal"
                                                isLoading = false
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YellowPrimary,
                            contentColor = DarkPrimary,
                            disabledContainerColor = YellowPrimary.copy(alpha = 0.5f)
                        ),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = DarkPrimary,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                "Daftar Sekarang",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Login link
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sudah punya akun? ",
                            fontSize = 14.sp,
                            color = Color(0xFF757575)
                        )
                        Text(
                            text = "Masuk",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPrimary,
                            modifier = Modifier.clickable { onNavigateToLogin() }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DarkPrimary,
    focusedLabelColor = DarkPrimary,
    unfocusedBorderColor = Color(0xFFDDDDDD),
    unfocusedLabelColor = Color(0xFF9E9E9E),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)
