package com.example.lablog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.viewmodel.ProfilViewModel
import com.example.lablog.ui.theme.LabNavy
import com.example.lablog.ui.theme.LabBlue
import com.example.lablog.ui.theme.LabBlueLight
import com.example.lablog.ui.theme.LabSuccess
import com.example.lablog.ui.theme.LabSuccessLight
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.ExitToApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    onKembali: () -> Unit,
    onLogout: () -> Unit,
    onNamaBerubah: (String) -> Unit,
    profilViewModel: ProfilViewModel = viewModel()
) {

    val state = profilViewModel.uiState

    var nama by remember { mutableStateOf("") }

    var tampilDialogLogout by remember {
        mutableStateOf(false)
    }

    // MENGAMBIL DATA PROFIL
    LaunchedEffect(Unit) {
        profilViewModel.ambilProfil()
    }

    // MENGISI INPUT DAN SINKRONISASI NAMA PENGGUNA
    LaunchedEffect(state.dataProfil) {

        state.dataProfil?.let { profil ->

            nama = profil.nama

            onNamaBerubah(profil.nama)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text("Profil Pengguna")
                },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LabNavy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }

    ) { innerPadding ->

        when {

            // LOADING
            state.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = LabBlue
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Memuat profil pengguna...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ERROR
            state.pesan.isNotBlank() ||
                    state.dataProfil == null -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(56.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Gagal Memuat Profil",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = state.pesan.ifBlank {
                                "Data profil belum tersedia."
                            },
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                profilViewModel.ambilProfil()
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text("Coba Lagi")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // ALTERNATIF LOGOUT KETIKA PROFIL GAGAL DIMUAT
                        TextButton(
                            onClick = {
                                tampilDialogLogout = true
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Keluar dari Akun",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }


            // DATA PROFIL
            else -> {

                state.dataProfil?.let { profil ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .imePadding()
                            .verticalScroll(rememberScrollState())
                    ) {

                        // HEADER PROFIL
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = LabNavy,
                                    shape = RoundedCornerShape(
                                        bottomStart = 32.dp,
                                        bottomEnd = 32.dp
                                    )
                                )
                                .padding(
                                    start = 24.dp,
                                    end = 24.dp,
                                    top = 16.dp,
                                    bottom = 32.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            // AVATAR PROFIL
                            Surface(
                                modifier = Modifier.size(108.dp),
                                shape = CircleShape,
                                color = Color(0xFF334155)
                            ) {

                                Box(
                                    contentAlignment = Alignment.Center
                                ) {

                                    Surface(
                                        modifier = Modifier.size(92.dp),
                                        shape = CircleShape,
                                        color = LabBlue
                                    ) {

                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {

                                            Text(
                                                text = ambilInisialNama(
                                                    profil.nama
                                                ),
                                                style = MaterialTheme.typography.headlineLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // NAMA PENGGUNA
                            Text(
                                text = profil.nama,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // EMAIL PENGGUNA
                            Text(
                                text = profil.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // ROLE PENGGUNA
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF134E4A)
                            ) {

                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 8.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = Color(0xFF99F6E4),
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = profil.role,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF99F6E4)
                                    )
                                }
                            }
                        }

                        // KONTEN INFORMASI AKUN
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {

                            Text(
                                text = "Informasi Akun",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Kelola informasi pribadi akun LabLog.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // CARD DATA PRIBADI
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {

                                    // HEADER CARD
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Surface(
                                            modifier = Modifier.size(46.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = LabBlueLight
                                        ) {

                                            Box(
                                                contentAlignment = Alignment.Center
                                            ) {

                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = LabBlue,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = "Data Pribadi",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = "Informasi pengguna LabLog",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // INPUT NAMA LENGKAP
                                    Text(
                                        text = "Nama Lengkap",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = nama,
                                        onValueChange = {
                                            nama = it
                                        },
                                        placeholder = {
                                            Text("Masukkan nama lengkap")
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = null,
                                                tint = LabBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        enabled = !state.isSaving,
                                        shape = RoundedCornerShape(14.dp)
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // EMAIL READ ONLY
                                    ProfilReadOnlyField(
                                        label = "Alamat Email",
                                        value = profil.email,
                                        ikon = Icons.Default.Email,
                                        keterangan = "Email tidak dapat diubah."
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // ROLE READ ONLY
                                    ProfilReadOnlyField(
                                        label = "Role Pengguna",
                                        value = profil.role,
                                        ikon = Icons.Default.School,
                                        keterangan = "Role ditentukan oleh sistem."
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // PESAN ERROR
                                    if (state.pesanForm.isNotBlank()) {

                                        ProfilMessage(
                                            pesan = state.pesanForm,
                                            isError = true
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    // PESAN SUKSES
                                    if (state.pesanSukses.isNotBlank()) {

                                        ProfilMessage(
                                            pesan = state.pesanSukses,
                                            isError = false
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    // TOMBOL SIMPAN PERUBAHAN
                                    Button(
                                        onClick = {
                                            profilViewModel.editProfil(nama)
                                        },
                                        enabled = !state.isSaving &&
                                                nama != profil.nama,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {

                                        if (state.isSaving) {

                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Text("Menyimpan...")

                                        } else {

                                            Icon(
                                                imageVector = Icons.Default.Save,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text("Simpan Perubahan")
                                        }
                                    }

                                    if (
                                        nama == profil.nama &&
                                        !state.isSaving
                                    ) {

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = "Ubah nama untuk menyimpan perubahan.",
                                            modifier = Modifier.fillMaxWidth(),
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // INFORMASI AKUN
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = LabBlueLight
                            ) {

                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = LabBlue,
                                        modifier = Modifier.size(28.dp)
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {

                                        Text(
                                            text = "Informasi Akun",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = LabBlue
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "Kamu dapat memperbarui nama lengkap. Email dan role pengguna tidak dapat diubah melalui halaman ini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF1D4ED8)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // PENGATURAN AKUN
                            Text(
                                text = "Pengaturan Akun",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Kelola sesi penggunaan akunmu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

// CARD LOGOUT
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Surface(
                                            modifier = Modifier.size(46.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.errorContainer
                                        ) {

                                            Box(
                                                contentAlignment = Alignment.Center
                                            ) {

                                                Icon(
                                                    imageVector = Icons.Default.ExitToApp,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = "Keluar dari Akun",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = "Akhiri sesi penggunaan LabLog.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // TOMBOL LOGOUT
                                    OutlinedButton(
                                        onClick = {
                                            tampilDialogLogout = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        enabled = !state.isSaving,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.error
                                        ),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {

                                        Icon(
                                            imageVector = Icons.Default.ExitToApp,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text("Keluar dari Akun")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // FOOTER
                            Text(
                                text = "LabLog • Laboratory Journal",
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }

    // DIALOG KONFIRMASI LOGOUT
    if (tampilDialogLogout) {

        AlertDialog(
            onDismissRequest = {
                tampilDialogLogout = false
            },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text("Keluar dari Akun?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin keluar dari akun LabLog?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        tampilDialogLogout = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tampilDialogLogout = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


// KOMPONEN INPUT READ ONLY
@Composable
private fun ProfilReadOnlyField(
    label: String,
    value: String,
    ikon: ImageVector,
    keterangan: String
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = ikon,
                    contentDescription = null
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Tidak dapat diubah",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor =
                    MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = keterangan,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


// KOMPONEN PESAN ERROR DAN SUKSES
@Composable
private fun ProfilMessage(
    pesan: String,
    isError: Boolean
) {

    val warnaBackground = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        LabSuccessLight
    }

    val warnaTeks = if (isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        LabSuccess
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = warnaBackground
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = if (isError) {
                    Icons.Default.Info
                } else {
                    Icons.Default.CheckCircle
                },
                contentDescription = null,
                tint = warnaTeks,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = pesan,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = warnaTeks
            )
        }
    }
}


// MENGAMBIL INISIAL NAMA PENGGUNA
private fun ambilInisialNama(nama: String): String {

    return nama
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
        .ifBlank { "U" }
}