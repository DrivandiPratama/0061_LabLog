package com.example.lablog.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lablog.ui.auth.LoginScreen
import com.example.lablog.ui.auth.RegisterScreen
import com.example.lablog.viewmodel.AuthViewModel
import androidx.compose.runtime.LaunchedEffect
import com.example.lablog.ui.HomeScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Modifier
import com.example.lablog.ui.MataPraktikumScreen
import com.example.lablog.ui.DetailMataPraktikumScreen
import com.example.lablog.ui.SesiPraktikumScreen
import com.example.lablog.ui.LogPraktikumScreen
import com.example.lablog.ui.AlatBahanScreen
import com.example.lablog.ui.DokumentasiScreen
import com.example.lablog.ui.ProfilScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val uiState = authViewModel.uiState

    LaunchedEffect(uiState.loginBerhasil, uiState.sudahLogin) {
        if (uiState.loginBerhasil || uiState.sudahLogin) {
            navController.navigate("home") {
                popUpTo("login") {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            if (uiState.sedangMemeriksaSesi) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LoginScreen(
                    authViewModel = authViewModel,
                    onRegisterClick = {
                        navController.navigate("register")
                    }
                )
            }
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onLoginClick = {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }

        composable("home") {
            HomeScreen(
                nama = uiState.nama,
                onLogout = {
                    authViewModel.logout()

                    navController.navigate("login") {
                        popUpTo("home") {
                            inclusive = true
                        }
                    }
                },
                onMataPraktikum = {
                    navController.navigate("mata-praktikum")
                },
                onProfil = {
                    navController.navigate("profil")
                }
            )
        }

        composable("profil") {
            ProfilScreen(
                onKembali = {
                    navController.popBackStack()
                }
            )
        }

        composable("mata-praktikum") {
            MataPraktikumScreen(
                onKembali = {
                    navController.popBackStack()
                },
                onPilihMataPraktikum = { mata ->
                    navController.currentBackStackEntry?.savedStateHandle?.set(
                        "namaMataPraktikum",
                        mata.nama_mata_praktikum
                    )

                    navController.currentBackStackEntry?.savedStateHandle?.set(
                        "deskripsiMataPraktikum",
                        mata.deskripsi ?: ""
                    )

                    navController.navigate(
                        "detail-mata-praktikum/${mata.id_mata_praktikum}"
                    )
                }
            )
        }

        composable("detail-mata-praktikum/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()

            val nama = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("namaMataPraktikum") ?: ""

            val deskripsi = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("deskripsiMataPraktikum") ?: ""

            if (id != null) {
                DetailMataPraktikumScreen(
                    idMataPraktikum = id,
                    namaMataPraktikum = nama,
                    deskripsi = deskripsi,
                    onKembali = {
                        navController.popBackStack()
                    },
                    onSesiPraktikum = { idMata, namaMata ->
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "namaMataPraktikum",
                            namaMata
                        )
                        navController.navigate("sesi-praktikum/$idMata")
                    },
                    onLogPraktikum = { idMata, namaMata ->
                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("namaMataPraktikum", namaMata)

                        navController.navigate("rekap-log-praktikum/$idMata")
                    }
                )
            }
        }

        composable("sesi-praktikum/{id}") { backStackEntry ->
            val id = backStackEntry.arguments
                ?.getString("id")
                ?.toIntOrNull()

            val nama = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("namaMataPraktikum") ?: ""

            if (id != null) {
                SesiPraktikumScreen(
                    idMataPraktikum = id,
                    namaMataPraktikum = nama,
                    onKembali = {
                        navController.popBackStack()
                    },
                    onPilihSesi = { sesi ->
                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("judulSesi", sesi.judul_sesi)

                        navController.navigate("log-praktikum/${sesi.id_sesi}")
                    },
                    onPilihAlatBahan = { sesi ->
                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("judulSesi", sesi.judul_sesi)

                        navController.navigate("alat-bahan/${sesi.id_sesi}")
                    }
                )
            }
        }

        composable("log-praktikum/{idSesi}") { backStackEntry ->
            val idSesi = backStackEntry.arguments
                ?.getString("idSesi")
                ?.toIntOrNull() ?: 0

            val judulSesi = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("judulSesi") ?: ""

            LogPraktikumScreen(
                idSesi = idSesi,
                judulSesi = judulSesi,
                onKembali = {
                    navController.popBackStack()
                },
                onPilihDokumentasi = { log ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("judulLog", log.judul_kegiatan)

                    navController.navigate("dokumentasi/${log.id_log}")
                }
            )
        }

        composable("alat-bahan/{idSesi}") { backStackEntry ->

            val idSesi = backStackEntry.arguments
                ?.getString("idSesi")
                ?.toIntOrNull() ?: 0

            val judulSesi = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("judulSesi") ?: ""

            AlatBahanScreen(
                idSesi = idSesi,
                judulSesi = judulSesi,
                onKembali = {
                    navController.popBackStack()
                }
            )
        }

        composable("dokumentasi/{idLog}") { backStackEntry ->

            val idLog = backStackEntry.arguments
                ?.getString("idLog")
                ?.toIntOrNull()

            val judulLog = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("judulLog") ?: ""

            if (idLog != null) {
                DokumentasiScreen(
                    idLog = idLog,
                    judulLog = judulLog,
                    onKembali = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
