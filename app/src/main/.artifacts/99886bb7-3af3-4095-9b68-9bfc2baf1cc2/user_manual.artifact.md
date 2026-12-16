# Buku Panduan Penggunaan Aplikasi
**Aplikasi Pengaduan Sarana dan Prasarana Sekolah**

---

## 1. Pengenalan Aplikasi
**Aplikasi Pengaduan Sarana dan Prasarana Sekolah** adalah sistem layanan berbasis Android dan Backend PHP/MySQL yang dirancang untuk memudahkan siswa dalam melaporkan kerusakan fasilitas sekolah (seperti ruang kelas, laboratorium, sanitasi, kantin, dll.) secara transparan, serta memfasilitasi pihak admin dalam mengelola, memverifikasi, memperbarui status perbaikan, dan memberikan umpan balik (*feedback*).

---

## 2. Persyaratan Penggunaan (Prerequisites)
Sebelum menggunakan aplikasi, pastikan komponen berikut telah disiapkan:
1. **Server Backend & Database (XAMPP)**:
   - Apache dan MySQL berjalan di XAMPP.
   - Database `db_pengaduan_sekolah` telah diimpor menggunakan file `database.sql`.
   - Folder backend `pengaduan_api` berada di dalam direktori `htdocs` XAMPP (`C:\xampp\htdocs\pengaduan_api\`).
2. **Koneksi Jaringan**:
   - Perangkat Android (Emulator atau HP Fisik) terhubung ke jaringan server (menggunakan IP LAN server atau ADB Port Forwarding `adb reverse tcp:80 tcp:80`).
3. **Perangkat Android**:
   - Minimal Android 7.0 (API level 24) atau yang lebih tinggi.

---

## 3. Akun Default untuk Login
Aplikasi menyediakan akun uji coba yang sudah disiapkan di database:
* **Akun Siswa**:
  * **NIS**: `12345`
  * **Password**: `siswa123`
  * *(Nama: Budi Santoso / Siswa Test, Kelas: XII PPLG 1)*
* **Akun Admin**:
  * **Username**: `admin`
  * **Password**: `admin123`

---

## 4. Panduan Langkah Penggunaan

### A. Cara Login ke Aplikasi (Admin & Siswa)
1. Buka aplikasi **Pengaduan Sarpras**.
2. Anda akan melihat halaman **Splash Screen** sesaat, lalu diarahkan ke **Halaman Login**.
3. Masukkan kredensial Anda:
   - **Sebagai Siswa**: Masukkan NIS Anda (`12345`) dan Password (`siswa123`).
   - **Sebagai Admin**: Masukkan Username (`admin`) dan Password (`admin123`).
4. Tekan tombol **LOGIN**.
5. Jika berhasil, sistem akan mengarahkan Anda ke Dashboard utama sesuai peran (Siswa atau Admin).

---

### B. Cara Siswa Mengirim Aspirasi & Bukti Foto
1. Setelah login sebagai Siswa, pilih menu **"Buat"** pada bilah navigasi bawah (*Bottom Navigation*).
2. Anda akan melihat formulir **"Formulir Pengaduan Kerusakan"**:
   - **Kategori Sarpras**: Ketuk dropdown dan pilih kategori kerusakan (misal: *Laboratorium & Komputer*).
   - **Lokasi Kerusakan**: Ketik lokasi spesifik kerusakan (misal: *Ruang Komputer 2*).
   - **Deskripsi Kerusakan**: Tuliskan detail kerusakan fasilitas yang terjadi.
   - **Bukti Foto Kerusakan (Opsional)**: Ketuk tombol **"Pilih Foto dari Galeri"** untuk melampirkan foto bukti. Anda dapat melihat pratinjau (*preview*) foto atau menghapusnya jika ingin mengganti.
3. Tekan tombol **"Kirim Pengaduan"**.
4. Jika berhasil, pengaduan akan tersimpan dengan status awal **"Menunggu"** dan Anda akan diarahkan kembali ke Dashboard.

---

### C. Cara Siswa Melihat Histori & Progres Pengaduan
1. Pada Dashboard Siswa, daftar pengaduan terbaru dapat dilihat langsung pada bagian **"Pengaduan Terbaru"** atau ketuk **"Lihat Semua"**.
2. Ketuk salah satu item pengaduan untuk membuka **Halaman Detail Pengaduan**.
3. Pada halaman detail, Anda dapat melihat:
   - Status terkini (*Menunggu*, *Diproses*, atau *Selesai*).
   - Informasi lokasi, tanggal, dan deskripsi kerusakan.
   - **Bukti Foto**: Ketuk gambar bukti foto untuk memperbesar (*Zoom Preview*).
   - **Timeline Progres Perbaikan**: Riwayat perubahan status lengkap dengan catatan dari admin.
   - **Feedback Admin**: Umpan balik yang diberikan oleh admin jika perbaikan telah ditanggapi.

---

### D. Cara Admin Mengelola Pengaduan
1. Setelah login sebagai Admin, Anda berada di **Dashboard Admin** yang menampilkan statistik total aspirasi, jumlah menunggu, diproses, selesai, serta jumlah siswa.
2. Pilih menu **"Pengaduan"** di navigasi bawah untuk melihat daftar seluruh pengaduan yang masuk dari para siswa.
3. Anda dapat menggunakan filter pencarian berdasarkan status, kategori, atau tanggal.
4. Ketuk salah satu pengaduan untuk membuka **Halaman Detail Pengaduan (Mode Admin)**.

---

### E. Cara Admin Mengubah Status & Memberikan Umpan Balik (*Feedback*)
1. Di halaman detail pengaduan (mode admin), admin dapat melihat data pelapor (nama, kelas, NIS), lokasi, keterangan, serta **Bukti Foto Kerusakan** (ketuk foto untuk melihat dalam ukuran penuh).
2. **Mengubah Status**:
   - Ketuk tombol **"Ubah Status"**.
   - Pilih status baru (*Menunggu*, *Diproses*, atau *Selesai*), lalu isi catatan progres jika diperlukan.
   - Simpan perubahan status. Riwayat akan otomatis tercatat di timeline siswa.
3. **Memberikan Feedback**:
   - Ketuk tombol **"Beri Feedback"**.
   - Ketik pesan umpan balik atau tanggapan penyelesaian kepada siswa.
   - Simpan feedback. Pesan ini akan langsung dapat dibaca oleh siswa pada detail pengaduannya.
4. *Catatan*: Jika status pengaduan telah diubah menjadi **"Selesai"**, sistem akan mengunci pengaduan tersebut agar status dan feedback tidak dapat diubah kembali.
