package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.viewmodel.ProfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    onKembali: () -> Unit,
    profilViewModel: ProfilViewModel = viewModel()
) {
    val state = profilViewModel.uiState

    var nama by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        profilViewModel.ambilProfil()
    }

    LaunchedEffect(state.dataProfil) {
        nama = state.dataProfil?.nama ?: ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Pengguna") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (state.isLoading) {

                CircularProgressIndicator()

            } else if (state.pesan.isNotBlank()) {

                Text(
                    text = state.pesan,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        profilViewModel.ambilProfil()
                    }
                ) {
                    Text("Coba Lagi")
                }

            } else {

                state.dataProfil?.let { profil ->

                    // IKON PROFIL
                    Surface(
                        modifier = Modifier.size(100.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Foto Profil",
                                modifier = Modifier.size(60.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = profil.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = profil.role,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // NAMA PENGGUNA
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !state.isSaving
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // EMAIL
                    OutlinedTextField(
                        value = profil.email,
                        onValueChange = {},
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true,
                        supportingText = {
                            Text("Email tidak dapat diubah")
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // ROLE
                    OutlinedTextField(
                        value = profil.role,
                        onValueChange = {},
                        label = { Text("Role") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // PESAN ERROR
                    if (state.pesanForm.isNotBlank()) {
                        Text(
                            text = state.pesanForm,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // PESAN SUKSES
                    if (state.pesanSukses.isNotBlank()) {
                        Text(
                            text = state.pesanSukses,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // SIMPAN PERUBAHAN
                    Button(
                        onClick = {
                            profilViewModel.editProfil(nama)
                        },
                        enabled = !state.isSaving &&
                                nama != profil.nama,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.isSaving)
                                "Menyimpan..."
                            else
                                "Simpan Perubahan"
                        )
                    }
                }
            }
        }
    }
}