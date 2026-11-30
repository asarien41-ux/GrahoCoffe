package com.example.grahocoffe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grahocoffe.data.RetrofitClient
import kotlinx.coroutines.launch

class ViewModelLogin : ViewModel() {
    // State untuk Input Form Login
    var uname by mutableStateOf("")
    var pword by mutableStateOf("")

    // State nama tampilan & role pengguna ("admin" atau "pelanggan")
    var namaLengkap by mutableStateOf("")
        private set
    var role by mutableStateOf("")
        private set

    // State untuk Pesan Error / Info Login
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    // State untuk Input & Status Form Register
    var regNamaLengkap by mutableStateOf("")
    var regUsername by mutableStateOf("")
    var regPassword by mutableStateOf("")
    var regKonfirmasiPassword by mutableStateOf("")
    var registerError by mutableStateOf<String?>(null)
        private set
    var registerSuccessMessage by mutableStateOf<String?>(null)
        private set
    var isRegistering by mutableStateOf(false)
        private set

    fun onUsernameChange(value: String) {
        uname = value
        if (errorMessage != null) errorMessage = null
    }

    fun onPasswordChange(value: String) {
        pword = value
        if (errorMessage != null) errorMessage = null
    }

    fun clearRegisterFeedback() {
        registerError = null
        registerSuccessMessage = null
    }

    fun isAdminRole(roleValue: String): Boolean =
        roleValue.trim().lowercase() in ADMIN_ROLES

    fun resolveRole(serverRole: String?, username: String): String {
        val cleanedRole = serverRole?.trim()?.lowercase()
        return when {
            !cleanedRole.isNullOrEmpty() && isAdminRole(cleanedRole) -> "admin"
            !cleanedRole.isNullOrEmpty() -> cleanedRole
            username.trim().equals("admin", ignoreCase = true) -> "admin"
            else -> "pelanggan"
        }
    }

    fun loginAps(onSuccess: () -> Unit) {
        val trimmedUser = uname.trim()
        if (trimmedUser.isEmpty() || pword.isBlank()) {
            errorMessage = "Username dan Password Tidak Boleh Kosong"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.instance.loginUser(trimmedUser, pword)
                if (response.success) {
                    role = resolveRole(response.role, trimmedUser)
                    namaLengkap = response.nama_lengkap?.takeIf { it.isNotBlank() } ?: trimmedUser
                    onSuccess()
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Gagal terhubung ke server: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun cekValidasiRegister(onValid: () -> Unit) {
        val nama = regNamaLengkap.trim()
        val user = regUsername.trim()
        val pass = regPassword

        when {
            nama.isEmpty() || user.isEmpty() || pass.isEmpty() || regKonfirmasiPassword.isEmpty() -> {
                registerError = "Semua field register harus diisi"
            }
            pass.length < 4 -> {
                registerError = "Password minimal 4 karakter"
            }
            pass != regKonfirmasiPassword -> {
                registerError = "Konfirmasi password tidak cocok"
            }
            else -> {
                registerError = null
                onValid()
            }
        }
    }

    fun registerUser(onSuccess: () -> Unit) {
        cekValidasiRegister {
            val nama = regNamaLengkap.trim()
            val user = regUsername.trim()
            val pass = regPassword

            viewModelScope.launch {
                isRegistering = true
                registerError = null
                registerSuccessMessage = null
                try {
                    val response = RetrofitClient.instance.registerUser(nama, user, pass)
                    if (response.success) {
                        uname = user
                        pword = ""
                        regNamaLengkap = ""
                        regUsername = ""
                        regPassword = ""
                        regKonfirmasiPassword = ""
                        registerSuccessMessage = response.message
                        onSuccess()
                    } else {
                        registerError = response.message
                    }
                } catch (e: Exception) {
                    registerError = "Gagal terhubung ke server: ${e.localizedMessage}"
                } finally {
                    isRegistering = false
                }
            }
        }
    }

    companion object {
        private val ADMIN_ROLES = setOf("admin", "administrator", "superadmin")
    }
}
