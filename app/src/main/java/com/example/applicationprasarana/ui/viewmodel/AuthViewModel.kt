package com.example.applicationprasarana.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.applicationprasarana.data.local.UserPreferences
import com.example.applicationprasarana.data.model.ApiResponse
import com.example.applicationprasarana.data.model.LoginData
import com.example.applicationprasarana.data.network.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val role: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)
    private val gson = Gson()

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    val tokenFlow = userPreferences.tokenFlow
    val roleFlow = userPreferences.roleFlow
    val namaFlow = userPreferences.namaFlow
    val usernameFlow = userPreferences.usernameFlow

    fun getAndroidId(): String {
        return try {
            Settings.Secure.getString(
                getApplication<Application>().contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: "UNKNOWN_DEVICE"
        } catch (e: Exception) {
            "UNKNOWN_DEVICE"
        }
    }

    fun login(identifier: String, password: String) {
        if (_loginState.value is LoginState.Loading) return

        if (identifier.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Username/NIS dan password wajib diisi")
            return
        }

        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                val body = mapOf(
                    "identifier" to identifier.trim(),
                    "password" to password,
                    "android_id" to getAndroidId()
                )

                val response = RetrofitClient.apiService.login(body)
                val payload = response.body()

                if (response.isSuccessful && payload?.status == true) {
                    val data = payload.data
                    if (data == null || data.token.isBlank()) {
                        _loginState.value = LoginState.Error(
                            "Respons login tidak valid. Silakan coba kembali."
                        )
                        return@launch
                    }

                    userPreferences.saveSession(
                        token = data.token,
                        role = data.role,
                        nis = data.nis,
                        nama = data.nama_siswa,
                        kelas = data.kelas,
                        username = data.username
                    )
                    _loginState.value = LoginState.Success(data.role)
                } else {
                    _loginState.value = LoginState.Error(extractErrorMessage(response))
                }
            } catch (e: SocketTimeoutException) {
                _loginState.value = LoginState.Error(
                    if (hasNetworkConnection()) {
                        "Server tidak merespons. Silakan coba beberapa saat lagi."
                    } else {
                        "Koneksi internet terputus. Sambungkan perangkat ke internet lalu coba lagi."
                    }
                )
            } catch (e: UnknownHostException) {
                _loginState.value = LoginState.Error(
                    if (hasNetworkConnection()) {
                        "Server tidak dapat dihubungi. Periksa alamat server atau jaringan Anda."
                    } else {
                        "Koneksi internet terputus. Sambungkan perangkat ke internet lalu coba lagi."
                    }
                )
            } catch (e: ConnectException) {
                _loginState.value = LoginState.Error(
                    if (hasNetworkConnection()) {
                        "Server tidak dapat dihubungi. Pastikan server sedang aktif lalu coba lagi."
                    } else {
                        "Koneksi internet terputus. Sambungkan perangkat ke internet lalu coba lagi."
                    }
                )
            } catch (e: IOException) {
                _loginState.value = LoginState.Error(
                    if (hasNetworkConnection()) {
                        "Server tidak dapat dihubungi. Silakan coba lagi."
                    } else {
                        "Koneksi internet terputus. Sambungkan perangkat ke internet lalu coba lagi."
                    }
                )
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(
                    "Terjadi kesalahan. Silakan coba kembali."
                )
            }
        }
    }

    fun register(nis: String, nama: String, kelas: String, password: String) {
        if (_registerState.value is RegisterState.Loading) return

        if (nis.isBlank() || nama.isBlank() || kelas.isBlank() || password.isBlank()) {
            _registerState.value = RegisterState.Error("Semua kolom pendaftaran wajib diisi")
            return
        }

        _registerState.value = RegisterState.Loading

        viewModelScope.launch {
            try {
                val body = mapOf(
                    "nis" to nis.trim(),
                    "nama_siswa" to nama.trim(),
                    "kelas" to kelas.trim(),
                    "password" to password,
                    "android_id" to getAndroidId()
                )

                val response = RetrofitClient.apiService.registerSiswa(body)
                val payload = response.body()

                if (response.isSuccessful && payload?.status == true) {
                    val msg = payload?.message?.ifBlank {
                        "Registrasi berhasil dikirim. Silakan tunggu persetujuan admin sebelum login."
                    } ?: "Registrasi berhasil dikirim. Silakan tunggu persetujuan admin sebelum login."
                    _registerState.value = RegisterState.Success(msg)
                } else {
                    val rawErr = try {
                        response.errorBody()?.string()?.let { raw ->
                            gson.fromJson(raw, ApiResponse::class.java)?.message
                        }
                    } catch (e: Exception) { null }
                    _registerState.value = RegisterState.Error(rawErr ?: payload?.message ?: "Gagal mendaftar")
                }
            } catch (e: Exception) {
                _registerState.value = RegisterState.Error("Gagal mengirim registrasi. Periksa koneksi internet Anda.")
            }
        }
    }

    fun resetRegisterState() {
        _registerState.value = RegisterState.Idle
    }

    private fun hasNetworkConnection(): Boolean {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun extractErrorMessage(response: Response<ApiResponse<LoginData>>): String {
        val bodyMessage = response.body()?.message?.takeIf { it.isNotBlank() }

        val errorBodyMessage = try {
            response.errorBody()?.string()?.let { raw ->
                gson.fromJson(raw, ApiResponse::class.java)?.message?.takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            null
        }

        return errorBodyMessage ?: bodyMessage ?: defaultMessageFor(response.code())
    }

    private fun defaultMessageFor(code: Int): String {
        return when (code) {
            400 -> "Data login tidak valid. Silakan coba kembali."
            401 -> "Password yang Anda masukkan salah. Silakan coba kembali."
            403 -> "Akun Anda tidak aktif atau dibatasi. Hubungi administrator sekolah."
            404 -> "Akun tidak ditemukan. Periksa kembali username atau NIS Anda."
            in 500..599 -> "Terjadi kesalahan pada server. Silakan coba beberapa saat lagi."
            else -> "Login gagal. Silakan coba kembali."
        }
    }

    fun clearError() {
        if (_loginState.value is LoginState.Error) {
            _loginState.value = LoginState.Idle
        }
    }

    fun logout() {
        viewModelScope.launch {
            userPreferences.clearSession()
            _loginState.value = LoginState.Idle
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}
