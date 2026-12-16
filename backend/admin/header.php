<?php
if (!headers_sent()) {
    header("Cache-Control: no-store, no-cache, must-revalidate, max-age=0, private");
    header("Pragma: no-cache");
    header("Expires: 0");
}
checkAdminAuth();
$current_page = basename($_SERVER['PHP_SELF']);
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Panel - Pengaduan Sarpras</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    <style>
        body {
            background-color: #F4F8FF;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .sidebar {
            width: 260px;
            height: 100vh;
            position: fixed;
            top: 0;
            left: 0;
            background: linear-gradient(180deg, #0D47A1, #1565C0);
            color: white;
            transition: all 0.3s;
            z-index: 1000;
        }
        .sidebar .brand {
            padding: 20px;
            font-size: 1.1rem;
            font-weight: bold;
            border-bottom: 1px solid rgba(255,255,255,0.1);
        }
        .sidebar .nav-link {
            color: rgba(255,255,255,0.8);
            padding: 14px 20px;
            margin: 6px 12px;
            border-radius: 12px;
            font-weight: 500;
            display: flex;
            align-items: center;
            gap: 12px;
        }
        .sidebar .nav-link:hover, .sidebar .nav-link.active {
            color: white;
            background: rgba(255,255,255,0.15);
        }
        .main-content {
            margin-left: 260px;
            padding: 30px;
        }
        .card-custom {
            background: white;
            border-radius: 20px;
            border: none;
            box-shadow: 0 6px 20px rgba(0,0,0,0.04);
            overflow: hidden;
        }
        .stat-card {
            border-radius: 20px;
            border: none;
            color: white;
            padding: 24px;
            box-shadow: 0 8px 20px rgba(0,0,0,0.08);
            position: relative;
            overflow: hidden;
        }
        .stat-card i {
            position: absolute;
            right: -10px;
            bottom: -10px;
            font-size: 5rem;
            opacity: 0.15;
        }
    </style>
</head>
<body>

    <!-- Sidebar -->
    <div class="sidebar">
        <div class="brand d-flex align-items-center gap-2">
            <img src="/pengaduan/admin/assets/logo_smk3.png" alt="Logo SMK" style="height: 38px; width: 38px; object-fit: contain; background: white; border-radius: 8px; padding: 2px;">
            <div>
                <div style="font-size: 1rem; font-weight: bold; line-height: 1.2;">SARPRAS ADMIN</div>
                <div style="font-size: 0.72rem; opacity: 0.85; font-weight: normal;">SMK Negeri 3 Manado</div>
            </div>
        </div>
        <ul class="nav flex-column mt-3">
            <li class="nav-item">
                <a href="index" class="nav-link <?= $current_page == 'index.php' ? 'active' : '' ?>">
                    <i class="fa-solid fa-chart-pie"></i> Dashboard
                </a>
            </li>
            <li class="nav-item">
                <a href="registrasi" class="nav-link <?= $current_page == 'registrasi.php' ? 'active' : '' ?>">
                    <i class="fa-solid fa-id-card"></i> Persetujuan Registrasi
                </a>
            </li>
            <li class="nav-item">
                <a href="pengaduan" class="nav-link <?= $current_page == 'pengaduan.php' || $current_page == 'detail.php' ? 'active' : '' ?>">
                    <i class="fa-solid fa-clipboard-list"></i> Manajemen Pengaduan
                </a>
            </li>
            <li class="nav-item">
                <a href="siswa" class="nav-link <?= $current_page == 'siswa.php' ? 'active' : '' ?>">
                    <i class="fa-solid fa-users-rectangle"></i> Manajemen Siswa
                </a>
            </li>
            <li class="nav-item">
                <a href="kategori" class="nav-link <?= $current_page == 'kategori.php' ? 'active' : '' ?>">
                    <i class="fa-solid fa-list-check"></i> Manajemen Kategori
                </a>
            </li>
            <li class="nav-item mt-5">
                <a href="logout" class="nav-link text-warning">
                    <i class="fa-solid fa-right-from-bracket"></i> Keluar
                </a>
            </li>
        </ul>
    </div>

    <!-- Main Content Wrapper -->
    <div class="main-content">
