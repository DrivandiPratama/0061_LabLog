package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Person

@Composable
fun HomeScreen(
    nama: String?,
    onLogout: () -> Unit,
    onMataPraktikum: () -> Unit,
    onProfil: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Selamat datang di LabLog!",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = nama ?: "Pengguna LabLog",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onMataPraktikum) {
            Text("Mata Praktikum")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onLogout) {
            Icon(
                imageVector = Icons.Filled.ExitToApp,
                contentDescription = "Logout"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout")
        }

        Button(onClick = onProfil) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profil Pengguna"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Profil Pengguna")
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}