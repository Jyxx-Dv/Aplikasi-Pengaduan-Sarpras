package com.example.applicationprasarana.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.applicationprasarana.data.local.UserPreferences
import com.example.applicationprasarana.ui.screen.*
import com.example.applicationprasarana.ui.viewmodel.AdminViewModel
import com.example.applicationprasarana.ui.viewmodel.AuthViewModel
import com.example.applicationprasarana.ui.viewmodel.SiswaViewModel

@Composable
fun AppNavGraph(userPreferences: UserPreferences) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val siswaViewModel: SiswaViewModel = viewModel()
    val adminViewModel: AdminViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                userPreferences = userPreferences,
                onNavigateToLogin = {
                    navController.navigate("login") { popUpTo("splash") { inclusive = true } }
                },
                onNavigateToSiswa = {
                    navController.navigate("siswa_dashboard") { popUpTo("splash") { inclusive = true } }
                },
                onNavigateToAdmin = {
                    navController.navigate("admin_dashboard") { popUpTo("splash") { inclusive = true } }
                }
            )
        }

        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccessSiswa = {
                    navController.navigate("siswa_dashboard") { popUpTo("login") { inclusive = true } }
                },
                onLoginSuccessAdmin = {
                    navController.navigate("admin_dashboard") { popUpTo("login") { inclusive = true } }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable("siswa_dashboard") {
            SiswaDashboardScreen(
                siswaViewModel = siswaViewModel,
                authViewModel = authViewModel,
                onNavigateToForm = { navController.navigate("form_pengaduan") },
                onNavigateToList = { navController.navigate("daftar_pengaduan") },
                onNavigateToHistori = { navController.navigate("siswa_histori") },
                onNavigateToDetail = { id -> navController.navigate("siswa_detail/$id") },
                onNavigateToProfile = { navController.navigate("siswa_profil") },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") { popUpTo("siswa_dashboard") { inclusive = true } }
                }
            )
        }

        composable("form_pengaduan") {
            FormPengaduanScreen(
                siswaViewModel = siswaViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }

        composable("daftar_pengaduan") {
            DaftarPengaduanScreen(
                siswaViewModel = siswaViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate("siswa_detail/$id") }
            )
        }

        composable("siswa_histori") {
            HistoriPengaduanScreen(
                siswaViewModel = siswaViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate("siswa_detail/$id") }
            )
        }

        composable(
            route = "siswa_detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            DetailPengaduanScreen(
                idAspirasi = id,
                siswaViewModel = siswaViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("siswa_profil") {
            ProfilScreen(
                isAdmin = false,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") { popUpTo("siswa_profil") { inclusive = true } }
                }
            )
        }

        composable("admin_dashboard") {
            AdminDashboardScreen(
                adminViewModel = adminViewModel,
                authViewModel = authViewModel,
                onNavigateToPengaduan = { navController.navigate("admin_pengaduan") },
                onNavigateToKategori = { navController.navigate("admin_kategori") },
                onNavigateToDetail = { id -> navController.navigate("admin_detail/$id") },
                onNavigateToProfile = { navController.navigate("admin_profil") },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") { popUpTo("admin_dashboard") { inclusive = true } }
                }
            )
        }

        composable("admin_pengaduan") {
            AdminPengaduanScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate("admin_detail/$id") }
            )
        }

        composable(
            route = "admin_detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            AdminDetailScreen(
                idAspirasi = id,
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("admin_kategori") {
            AdminKategoriScreen(
                adminViewModel = adminViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("admin_profil") {
            ProfilScreen(
                isAdmin = true,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") { popUpTo("admin_profil") { inclusive = true } }
                }
            )
        }
    }
}
