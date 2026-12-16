package com.example.applicationprasarana.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.applicationprasarana.data.local.UserPreferences
import com.example.applicationprasarana.data.model.Aspirasi
import com.example.applicationprasarana.data.model.DashboardSiswaData
import com.example.applicationprasarana.data.model.Kategori
import com.example.applicationprasarana.data.model.RiwayatStatus
import com.example.applicationprasarana.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class SiswaViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)

    private val _dashboardState = MutableStateFlow<DashboardSiswaData?>(null)
    val dashboardState: StateFlow<DashboardSiswaData?> = _dashboardState.asStateFlow()

    private val _pengaduanList = MutableStateFlow<List<Aspirasi>>(emptyList())
    val pengaduanList: StateFlow<List<Aspirasi>> = _pengaduanList.asStateFlow()

    private val _historiList = MutableStateFlow<List<Aspirasi>>(emptyList())
    val historiList: StateFlow<List<Aspirasi>> = _historiList.asStateFlow()

    private val _kategoriList = MutableStateFlow<List<Kategori>>(emptyList())
    val kategoriList: StateFlow<List<Kategori>> = _kategoriList.asStateFlow()

    private val _detailPengaduan = MutableStateFlow<Aspirasi?>(null)
    val detailPengaduan: StateFlow<Aspirasi?> = _detailPengaduan.asStateFlow()

    private val _riwayatDetail = MutableStateFlow<List<RiwayatStatus>>(emptyList())
    val riwayatDetail: StateFlow<List<RiwayatStatus>> = _riwayatDetail.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    private suspend fun getAuthToken(): String {
        val token = userPreferences.tokenFlow.first() ?: ""
        return "Bearer $token"
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getDashboardSiswa(token)
                if (response.isSuccessful && response.body()?.status == true) {
                    _dashboardState.value = response.body()?.data
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal memuat dashboard"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadKategori() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getKategori()
                if (response.isSuccessful && response.body()?.status == true) {
                    _kategoriList.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun loadPengaduanSiswa() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getPengaduanSiswa(token)
                if (response.isSuccessful && response.body()?.status == true) {
                    _pengaduanList.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadHistori() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getHistoriSiswa(token)
                if (response.isSuccessful && response.body()?.status == true) {
                    _historiList.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadDetail(idAspirasi: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getDetailPengaduanSiswa(token, idAspirasi)
                if (response.isSuccessful && response.body()?.status == true) {
                    val detail = response.body()?.data
                    _detailPengaduan.value = detail?.pengaduan
                    _riwayatDetail.value = detail?.riwayat ?: emptyList()
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal memuat detail"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createPengaduan(idKategori: String, lokasi: String, keterangan: String, imageFile: File?) {
        if (idKategori.isBlank() || lokasi.isBlank() || keterangan.isBlank()) {
            _errorMessage.value = "Kategori, lokasi, dan keterangan wajib diisi"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _submitSuccess.value = false
            try {
                val token = getAuthToken()
                val catBody = idKategori.toRequestBody("text/plain".toMediaTypeOrNull())
                val lokBody = lokasi.toRequestBody("text/plain".toMediaTypeOrNull())
                val ketBody = keterangan.toRequestBody("text/plain".toMediaTypeOrNull())

                var fotoPart: MultipartBody.Part? = null
                if (imageFile != null && imageFile.exists()) {
                    val reqFile = imageFile.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
                    fotoPart = MultipartBody.Part.createFormData("foto", imageFile.name, reqFile)
                }

                val response = RetrofitClient.apiService.createPengaduan(token, catBody, lokBody, ketBody, fotoPart)
                if (response.isSuccessful && response.body()?.status == true) {
                    _submitSuccess.value = true
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal mengirim pengaduan"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetSubmitState() {
        _submitSuccess.value = false
        _errorMessage.value = null
    }

    fun submitFeedback(idAspirasi: Int, feedback: String) {
        if (feedback.isBlank()) {
            _errorMessage.value = "Umpan balik wajib diisi"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val body = mapOf("id_aspirasi" to idAspirasi.toString(), "feedback" to feedback)
                val response = RetrofitClient.apiService.submitSiswaFeedback(token, body)
                if (response.isSuccessful && response.body()?.status == true) {
                    loadDetail(idAspirasi)
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal mengirim umpan balik"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
