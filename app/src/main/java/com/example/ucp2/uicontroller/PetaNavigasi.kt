package com.example.ucp2.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.uicontroller.route.DestinasiDetail
import com.example.ucp2.uicontroller.route.DestinasiEdit
import com.example.ucp2.uicontroller.route.DestinasiEntry
import com.example.ucp2.uicontroller.route.DestinasiHome
import com.example.ucp2.uicontroller.route.DestinasiLogin
import com.example.ucp2.uicontroller.route.DestinasiRegister
import com.example.ucp2.view.DetailHewanScreen
import com.example.ucp2.view.EditHewanScreen
import com.example.ucp2.view.EntryHewanScreen
import com.example.ucp2.view.HomeScreen
import com.example.ucp2.view.LoginScreen
import com.example.ucp2.view.RegisterScreen

@Composable
fun DataHewanApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

// Mengatur perpindahan antar halaman
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        // Login, setelah berhasil halaman login dihapus dari riwayat
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToHome = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        // Registrasi, setelah berhasil kembali ke login
        composable(DestinasiRegister.route) {
            RegisterScreen(navigateBack = { navController.popBackStack() })
        }

        // Home
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToItemUpdate = {
                    navController.navigate("${DestinasiDetail.route}/${it}")
                }
            )
        }

        // Tambah hewan, kembali ke home tanpa menumpuk halaman
        composable(DestinasiEntry.route) {
            EntryHewanScreen(navigateBack = {
                navController.navigate(DestinasiHome.route) {
                    popUpTo(DestinasiHome.route) { inclusive = true }
                }
            })
        }

        // Detail hewan
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailHewanScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEdit.route}/$it") },
                navigateBack = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }

        // Edit hewan
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                navigateBack = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
