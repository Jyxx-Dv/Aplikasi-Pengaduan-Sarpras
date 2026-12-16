# Dokumen Desain: ERD dan Diagram Alir Program
**Aplikasi Pengaduan Sarana dan Prasarana Sekolah**

---

## 1. Entity Relationship Diagram (ERD)

Struktur basis data aplikasi terdiri dari 5 tabel utama yang saling berelasi: `admin`, `siswa`, `kategori`, `aspirasi`, dan `riwayat_status`.

```mermaid
erDiagram
    ADMIN {
        int id_admin PK
        string username
        string password
        tinyint aktif
    }
    SISWA {
        string nis PK
        string nama_siswa
        string kelas
        string password
        tinyint aktif
    }
    KATEGORI {
        int id_kategori PK
        string ket_kategori
    }
    ASPIRASI {
        int id_aspirasi PK
        string nis FK
        int id_kategori FK
        string lokasi
        string keterangan
        string foto
        enum status "Menunggu, Diproses, Selesai"
        text feedback
        datetime tanggal
        datetime updated_at
    }
    RIWAYAT_STATUS {
        int id_riwayat PK
        int id_aspirasi FK
        enum status "Menunggu, Diproses, Selesai"
        text catatan
        int id_admin FK
        datetime tanggal
    }

    SISWA ||--o{ ASPIRASI : "mengirim"
    KATEGORI ||--o{ ASPIRASI : "dikategorikan"
    ASPIRASI ||--o{ RIWAYAT_STATUS : "memiliki"
    ADMIN ||--o{ RIWAYAT_STATUS : "mencatat"
```

### Penjelasan Relasi Tabel:
1. **Siswa ke Aspirasi (1 ke N)**: Satu siswa (`nis`) dapat mengirimkan banyak pengaduan/aspirasi (`aspirasi`).
2. **Kategori ke Aspirasi (1 ke N)**: Satu kategori (`id_kategori`) dapat digunakan oleh banyak aspirasi.
3. **Aspirasi ke Riwayat Status (1 ke N)**: Satu aspirasi (`id_aspirasi`) memiliki riwayat perubahan status dari `Menunggu`, `Diproses`, hingga `Selesai`.
4. **Admin ke Riwayat Status (1 ke N)**: Admin (`id_admin`) dapat mencatat perubahan status dan memberikan feedback pada riwayat aspirasi.

---

## 2. Diagram Alir Program (Flowchart)

### A. Alur Kerja Pengguna: Siswa
```mermaid
flowchart TD
    Start([Mulai Aplikasi]) --> SplashScreen[Splash Screen & Cek Sesi]
    SplashScreen --> AuthCheck{Sudah Login?}
    AuthCheck -- Belum --> Login[Halaman Login Siswa]
    AuthCheck -- Sudah --> SiswaDash[Dashboard Siswa]

    Login --> InputCred[Masukkan NIS & Password]
    InputCred --> BtnLogin[Tekan Tombol Login]
    BtnLogin --> APIAuth{Autentikasi API Berhasil?}
    APIAuth -- Tidak --> ErrLogin[Tampilkan Pesan Error: Username/NIS atau password salah] --> Login
    APIAuth -- Ya --> SimpanToken[Simpan Sesi & Token di DataStore] --> SiswaDash

    SiswaDash --> MenuSiswa{Pilih Menu Navigasi}

    MenuSiswa -- Buat Pengaduan --> FormPengaduan[Formulir Pengaduan]
    FormPengaduan --> IsiForm[Pilih Kategori, Ketik Lokasi & Keterangan]
    IsiForm --> PilihFoto[(Opsional: Pilih Bukti Foto dari Galeri)]
    PilihFoto --> BtnKirim[Tekan Kirim Pengaduan]
    BtnKirim --> APISubmit{Kirim ke API Berhasil?}
    APISubmit -- Tidak --> ErrSubmit[Tampilkan Pesan Error] --> FormPengaduan
    APISubmit -- Ya --> SuksesSubmit[Navigasi Kembali ke Dashboard] --> SiswaDash

    MenuSiswa -- Daftar Pengaduan --> ListPengaduan[Daftar Pengaduan Saya & Detail]
    ListPengaduan --> KlikDetail[Klik Pengaduan untuk Lihat Progres & Timeline Riwayat + Foto]

    MenuSiswa -- Histori --> HistoriSelesai[Histori Pengaduan Selesai]
    MenuSiswa -- Profil --> ProfilSiswa[Profil Siswa & Tombol Logout]
    ProfilSiswa --> Logout[Hapus Sesi & Kembali ke Login] --> Login
```

### B. Alur Kerja Pengguna: Admin
```mermaid
flowchart TD
    StartAdmin([Mulai Aplikasi]) --> SplashAdmin[Splash Screen]
    SplashAdmin --> CheckAdmin{Token Admin Aktif?}
    CheckAdmin -- Belum --> LoginAdmin[Halaman Login Admin]
    CheckAdmin -- Sudah --> AdminDash[Dashboard Admin]

    LoginAdmin --> InputAdmin[Masukkan Username 'admin' & Password]
    InputAdmin --> ClickLogin[Tekan Tombol Login]
    ClickLogin --> APIAdminAuth{Login Admin Berhasil?}
    APIAdminAuth -- Tidak --> ErrAdmin[Tampilkan Error] --> LoginAdmin
    APIAdminAuth -- Ya --> SaveAdmin[Simpan Token Admin] --> AdminDash

    AdminDash --> MenuAdmin{Pilih Menu Navigasi Admin}

    MenuAdmin -- Manajemen Pengaduan --> ListAdmin[Daftar Seluruh Aspirasi Siswa]
    ListAdmin --> FilterAspirasi[Filter Berdasarkan Status / Kategori / Tanggal]
    FilterAspirasi --> PilihAspirasi[Pilih Aspirasi untuk Dikelola]
    PilihAspirasi --> DetailAdmin[Halaman Detail Aspirasi & Bukti Foto Full-Screen Zoom]

    DetailAdmin --> AksiAdmin{Pilih Aksi Pengelolaan}
    AksiAdmin -- Ubah Status --> DialogStatus[Dialog Ubah Status: Menunggu / Diproses / Selesai]
    DialogStatus --> SubmitStatus[Simpan Perubahan & Catatan Riwayat] --> DetailAdmin

    AksiAdmin -- Beri Feedback --> DialogFeedback[Dialog Umpan Balik / Feedback Admin]
    DialogFeedback --> SubmitFeedback[Simpan Feedback untuk Siswa] --> DetailAdmin

    MenuAdmin -- Kategori --> CRUDKategori[Kelola Kategori Sarpras: Tambah, Ubah, Hapus]
    MenuAdmin -- Profil --> ProfilAdmin[Profil Admin & Logout]
    ProfilAdmin --> LogoutAdmin[Keluar Sesi] --> LoginAdmin
```
