package com.example.applicationprasarana.data.network

import com.example.applicationprasarana.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/auth/login.php")
    suspend fun login(
        @Body body: Map<String, String>
    ): Response<ApiResponse<LoginData>>

    @POST("api/auth/register.php")
    suspend fun registerSiswa(
        @Body body: Map<String, String>
    ): Response<ApiResponse<Map<String, String>>>

    @GET("api/auth/me.php")
    suspend fun getMe(
        @Header("Authorization") token: String
    ): Response<ApiResponse<Map<String, Any>>>

    @GET("api/kategori/index.php")
    suspend fun getKategori(): Response<ApiResponse<List<Kategori>>>

    // --- SISWA ---
    @GET("api/siswa/dashboard.php")
    suspend fun getDashboardSiswa(
        @Header("Authorization") token: String
    ): Response<ApiResponse<DashboardSiswaData>>

    @GET("api/siswa/pengaduan.php")
    suspend fun getPengaduanSiswa(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<Aspirasi>>>

    @Multipart
    @POST("api/siswa/pengaduan.php")
    suspend fun createPengaduan(
        @Header("Authorization") token: String,
        @Part("id_kategori") idKategori: RequestBody,
        @Part("lokasi") lokasi: RequestBody,
        @Part("keterangan") keterangan: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<ApiResponse<Map<String, Int>>>

    @GET("api/siswa/detail.php")
    suspend fun getDetailPengaduanSiswa(
        @Header("Authorization") token: String,
        @Query("id_aspirasi") idAspirasi: Int
    ): Response<ApiResponse<DetailPengaduanResponse>>

    @GET("api/siswa/histori.php")
    suspend fun getHistoriSiswa(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<Aspirasi>>>

    @POST("api/siswa/feedback.php")
    suspend fun submitSiswaFeedback(
        @Header("Authorization") token: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Any>>

    // --- ADMIN ---
    @GET("api/admin/dashboard.php")
    suspend fun getDashboardAdmin(
        @Header("Authorization") token: String
    ): Response<ApiResponse<DashboardAdminData>>

    @GET("api/admin/pengaduan.php")
    suspend fun getPengaduanAdmin(
        @Header("Authorization") token: String,
        @Query("status") status: String?,
        @Query("nis") nis: String?,
        @Query("id_kategori") idKategori: Int?,
        @Query("tanggal") tanggal: String?
    ): Response<ApiResponse<List<Aspirasi>>>

    @GET("api/admin/detail.php")
    suspend fun getDetailPengaduanAdmin(
        @Header("Authorization") token: String,
        @Query("id_aspirasi") idAspirasi: Int
    ): Response<ApiResponse<DetailPengaduanResponse>>

    @PUT("api/admin/status.php")
    suspend fun updateStatus(
        @Header("Authorization") token: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<Any>>

    @PUT("api/admin/feedback.php")
    suspend fun updateFeedback(
        @Header("Authorization") token: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Any>>

    @GET("api/admin/kategori.php")
    suspend fun getKategoriAdmin(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<Kategori>>>

    @POST("api/admin/kategori.php")
    suspend fun addKategori(
        @Header("Authorization") token: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Map<String, Int>>>

    @PUT("api/admin/kategori.php")
    suspend fun updateKategori(
        @Header("Authorization") token: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<Any>>

    @DELETE("api/admin/kategori.php")
    suspend fun deleteKategori(
        @Header("Authorization") token: String,
        @Query("id_kategori") idKategori: Int
    ): Response<ApiResponse<Any>>
}
