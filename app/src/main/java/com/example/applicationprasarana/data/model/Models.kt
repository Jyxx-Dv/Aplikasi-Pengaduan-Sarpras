package com.example.applicationprasarana.data.model

data class ApiResponse<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)

data class LoginData(
    val token: String,
    val role: String,
    val nis: String?,
    val nama_siswa: String?,
    val kelas: String?,
    val id_admin: Int?,
    val username: String?
)

data class Kategori(
    val id_kategori: Int,
    val ket_kategori: String
)

data class Aspirasi(
    val id_aspirasi: Int,
    val nis: String,
    val id_kategori: Int,
    val lokasi: String,
    val keterangan: String,
    val foto: String?,
    val status: String,
    val feedback: String?,
    val tanggal: String,
    val updated_at: String?,
    val ket_kategori: String?,
    val nama_siswa: String?,
    val kelas: String?
)

data class RiwayatStatus(
    val id_riwayat: Int,
    val id_aspirasi: Int,
    val status: String,
    val catatan: String?,
    val id_admin: Int?,
    val tanggal: String,
    val admin_username: String?
)

data class DashboardSiswaData(
    val siswa: SiswaInfo,
    val statistik: StatistikSiswa,
    val pengaduan_terbaru: List<Aspirasi>
)

data class SiswaInfo(
    val nis: String,
    val nama_siswa: String,
    val kelas: String,
    val role: String
)

data class StatistikSiswa(
    val total: Int,
    val menunggu: Int,
    val diproses: Int,
    val selesai: Int
)

data class DashboardAdminData(
    val admin: AdminInfo,
    val statistik: StatistikAdmin,
    val pengaduan_terbaru: List<Aspirasi>
)

data class AdminInfo(
    val id_admin: Int,
    val username: String,
    val role: String
)

data class StatistikAdmin(
    val total_aspirasi: Int,
    val menunggu: Int,
    val diproses: Int,
    val selesai: Int,
    val total_siswa: Int,
    val total_kategori: Int
)

data class DetailPengaduanResponse(
    val pengaduan: Aspirasi,
    val riwayat: List<RiwayatStatus>
)
