package com.example.lablog.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lablog.ui.auth.LoginScreen
import com.example.lablog.ui.auth.RegisterScreen
import com.example.lablog.viewmodel.AuthViewModel
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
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
    val authViewModel: AuthViewModel = viewModel()
    val uiState = authViewModel.uiState

    when {
        uiState.sedangMemeriksaSesi -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        uiState.perluCobaLagi -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Text(uiState.pesan)
                Button(onClick = authViewModel::cekStatusLogin) { Text("Coba lagi") }
                TextButton(onClick = authViewModel::logout) { Text("Keluar dari akun") }
            }
        }

        uiState.sudahLogin -> key(uiState.idSesi) {
            NavigasiPengguna(authViewModel)
        }

        else -> NavigasiMasuk(authViewModel)
    }
}

@Composable
private fun NavigasiMasuk(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onRegisterClick = {
                    if (!authViewModel.uiState.isLoading) {
                        authViewModel.resetState()
                        navController.navigate("register") { launchSingleTop = true }
                    }
                }
            )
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

    }
}

// Back stack akun lama dilepas ketika status login berubah.
@Composable
private fun NavigasiPengguna(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                nama = authViewModel.uiState.nama,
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
                },

                onNamaBerubah = { namaBaru ->
                    authViewModel.perbaruiNama(namaBaru)
                },

                onLogout = authViewModel::logout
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

            val id = backStackEntry.arguments
                ?.getString("id")
                ?.toIntOrNull()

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

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("namaMataPraktikum", namaMata)

                        navController.navigate("sesi-praktikum/$idMata/sesi")
                    },

                    onLogPraktikum = { idMata, namaMata ->

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("namaMataPraktikum", namaMata)

                        navController.navigate("sesi-praktikum/$idMata/log")
                    },

                    onAlatBahan = { idMata, namaMata ->

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("namaMataPraktikum", namaMata)

                        navController.navigate("sesi-praktikum/$idMata/alat")
                    },

                    onDokumentasi = { idMata, namaMata ->

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("namaMataPraktikum", namaMata)

                        navController.navigate("sesi-praktikum/$idMata/dokumentasi")
                    }
                )
            }
        }

        composable("sesi-praktikum/{id}/{mode}") { backStackEntry ->

            val id = backStackEntry.arguments
                ?.getString("id")
                ?.toIntOrNull()

            val mode = backStackEntry.arguments
                ?.getString("mode") ?: "sesi"

            val nama = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("namaMataPraktikum") ?: ""

            if (id != null) {

                SesiPraktikumScreen(
                    idMataPraktikum = id,
                    namaMataPraktikum = nama,
                    mode = mode,

                    onKembali = {
                        navController.popBackStack()
                    },

                    onPilihSesi = { sesi ->

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("judulSesi", sesi.judul_sesi)

                        val modeLog = if (mode == "dokumentasi") {
                            "dokumentasi"
                        } else {
                            "log"
                        }

                        navController.navigate(
                            "log-praktikum/${sesi.id_sesi}/$modeLog"
                        )
                    },

                    onPilihAlatBahan = { sesi ->

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("judulSesi", sesi.judul_sesi)

                        navController.navigate(
                            "alat-bahan/${sesi.id_sesi}"
                        )
                    }
                )
            }
        }

        composable("log-praktikum/{idSesi}/{mode}") { backStackEntry ->

            val idSesi = backStackEntry.arguments
                ?.getString("idSesi")
                ?.toIntOrNull()

            val mode = backStackEntry.arguments
                ?.getString("mode") ?: "log"

            val judulSesi = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<String>("judulSesi") ?: ""

            if (idSesi != null) {

                LogPraktikumScreen(
                    idSesi = idSesi,
                    judulSesi = judulSesi,
                    mode = mode,

                    onKembali = {
                        navController.popBackStack()
                    },

                    onPilihDokumentasi = { log ->

                        navController.currentBackStackEntry
                            ?.savedStateHandle
                            ?.set("judulLog", log.judul_kegiatan)

                        navController.navigate(
                            "dokumentasi/${log.id_log}"
                        )
                    }
                )
            }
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
