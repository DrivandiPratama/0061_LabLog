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
                }
            )
        }

        composable("mata-praktikum") {
            MataPraktikumScreen(
                onKembali = {
                    navController.popBackStack()
                }
            )
        }
    }
}
