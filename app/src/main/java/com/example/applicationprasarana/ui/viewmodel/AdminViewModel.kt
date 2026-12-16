package com.example.applicationprasarana.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.applicationprasarana.data.local.UserPreferences
import com.example.applicationprasarana.data.model.Aspirasi
import com.example.applicationprasarana.data.model.DashboardAdminData
import com.example.applicationprasarana.data.model.Kategori
import com.example.applicationprasarana.data.model.RiwayatStatus
import com.example.applicationprasarana.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {
    private val userPreferences = UserPreferences(application)

    private val _dashboardState = MutableStateFlow<DashboardAdminData?>(null)
    val dashboardState: StateFlow<DashboardAdminData?> = _dashboardState.asStateFlow()

    private val _pengaduanList = MutableStateFlow<List<Aspirasi>>(emptyList())
    val pengaduanList: StateFlow<List<Aspirasi>> = _pengaduanList.asStateFlow()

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

    private val _actionSuccess = MutableStateFlow(false)
    val actionSuccess: StateFlow<Boolean> = _actionSuccess.asStateFlow()

    private suspend fun getAuthToken(): String {
        val token = userPreferences.tokenFlow.first() ?: ""
        return "Bearer $token"
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getDashboardAdmin(token)
                if (response.isSuccessful && response.body()?.status == true) {
                    _dashboardState.value = response.body()?.data
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal memuat dashboard admin"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadPengaduan(status: String? = null, nis: String? = null, idKategori: Int? = null, tanggal: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getPengaduanAdmin(token, status, nis, idKategori, tanggal)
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

    fun loadDetail(idAspirasi: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getDetailPengaduanAdmin(token, idAspirasi)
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

    fun updateStatus(idAspirasi: Int, status: String, catatan: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _actionSuccess.value = false
            try {
                val token = getAuthToken()
                val body = mapOf("id_aspirasi" to idAspirasi, "status" to status, "catatan" to catatan)
                val response = RetrofitClient.apiService.updateStatus(token, body)
                if (response.isSuccessful && response.body()?.status == true) {
                    _actionSuccess.value = true
                    loadDetail(idAspirasi)
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal memperbarui status"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateFeedback(idAspirasi: Int, feedback: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _actionSuccess.value = false
            try {
                val token = getAuthToken()
                val body = mapOf("id_aspirasi" to idAspirasi.toString(), "feedback" to feedback)
                val response = RetrofitClient.apiService.updateFeedback(token, body)
                if (response.isSuccessful && response.body()?.status == true) {
                    _actionSuccess.value = true
                    loadDetail(idAspirasi)
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal mengirim feedback"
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
                val token = getAuthToken()
                val response = RetrofitClient.apiService.getKategoriAdmin(token)
                if (response.isSuccessful && response.body()?.status == true) {
                    _kategoriList.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun addKategori(nama: String) {
        viewModelScope.launch {
            _actionSuccess.value = false
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.addKategori(token, mapOf("ket_kategori" to nama))
                if (response.isSuccessful && response.body()?.status == true) {
                    _actionSuccess.value = true
                    loadKategori()
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal menambah kategori"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun updateKategori(id: Int, nama: String) {
        viewModelScope.launch {
            _actionSuccess.value = false
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.updateKategori(token, mapOf("id_kategori" to id, "ket_kategori" to nama))
                if (response.isSuccessful && response.body()?.status == true) {
                    _actionSuccess.value = true
                    loadKategori()
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal memperbarui kategori"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun deleteKategori(id: Int) {
        viewModelScope.launch {
            _actionSuccess.value = false
            try {
                val token = getAuthToken()
                val response = RetrofitClient.apiService.deleteKategori(token, id)
                if (response.isSuccessful && response.body()?.status == true) {
                    _actionSuccess.value = true
                    loadKategori()
                } else {
                    _errorMessage.value = response.body()?.message ?: "Gagal menghapus kategori"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
            }
        }
    }

    fun resetActionState() {
        _actionSuccess.value = false
        _errorMessage.value = null
    }
}
