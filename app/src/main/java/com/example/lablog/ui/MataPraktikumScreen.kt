package com.example.lablog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Info
import com.example.lablog.model.MataPraktikum
import com.example.lablog.viewmodel.MataPraktikumViewModel
import com.example.lablog.ui.theme.LabNavy
import com.example.lablog.ui.theme.LabBlue
import com.example.lablog.ui.theme.LabBlueLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MataPraktikumScreen(
    onKembali: () -> Unit,
    onPilihMataPraktikum: (MataPraktikum) -> Unit,
    mataPraktikumViewModel: MataPraktikumViewModel = viewModel()
) {
    val uiState = mataPraktikumViewModel.uiState

    var pencarian by rememberSaveable { mutableStateOf("") }
    val hasilPencarian = remember(uiState.dataMataPraktikum, pencarian) {
        uiState.dataMataPraktikum.cariMataPraktikum(pencarian)
    }

    var tampilForm by remember { mutableStateOf(false) }
    var nama by remember { mutableStateOf("") }
    var mataDipilih by remember {
        mutableStateOf<MataPraktikum?>(null)
    }
    var tampilKonfirmasiHapus by remember {
        mutableStateOf(false)
    }

    // MENGAMBIL DATA MATA PRAKTIKUM
    LaunchedEffect(Unit) {
        mataPraktikumViewModel.ambilMataPraktikum()
    }

    // MENUTUP FORM SETELAH OPERASI BERHASIL
    LaunchedEffect(uiState.pesanSukses) {
        if (uiState.pesanSukses.isNotBlank()) {
            tampilForm = false
            tampilKonfirmasiHapus = false
            mataDipilih = null
            nama = ""
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mata Praktikum",
                        style = MaterialTheme.typography.titleLarge
                    )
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
        },

        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    mataDipilih = null
                    nama = ""
                    tampilForm = true
                },
                containerColor = LabBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text("Tambah Praktikum")
                }
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // HEADER MATA PRAKTIKUM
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
                        top = 12.dp,
                        bottom = 24.dp
                    )
            ) {

                Text(
                    text = "Praktikum Saya",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Kelola seluruh mata praktikum dalam satu tempat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // RINGKASAN JUMLAH PRAKTIKUM
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF1E293B)
                ) {

                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = LabBlue
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {

                            Text(
                                text = "Total Mata Praktikum",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (
                                    uiState.isLoading ||
                                    uiState.pesan.isNotBlank()
                                ) {
                                    "—"
                                } else {
                                    uiState.dataMataPraktikum.size.toString()
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // KONTEN DAFTAR PRAKTIKUM
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                when {

                    // LOADING
                    uiState.isLoading -> {

                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(
                                color = LabBlue
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Memuat mata praktikum...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // ERROR
                    uiState.pesan.isNotBlank() -> {

                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(52.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Terjadi Kesalahan",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = uiState.pesan,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    mataPraktikumViewModel.ambilMataPraktikum()
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Coba Lagi")
                            }
                        }
                    }

                    // DATA KOSONG
                    uiState.dataMataPraktikum.isEmpty() -> {

                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Surface(
                                modifier = Modifier.size(88.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = LabBlueLight
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = LabBlue,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Belum Ada Praktikum",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Tambahkan mata praktikum pertamamu untuk mulai mencatat kegiatan praktikum.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    mataDipilih = null
                                    nama = ""
                                    tampilForm = true
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Tambah Praktikum")
                            }
                        }
                    }

                    // DAFTAR MATA PRAKTIKUM
                    else -> {

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 24.dp,
                                end = 24.dp,
                                top = 24.dp,
                                bottom = 100.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {

                            item {

                                Column {

                                    Text(
                                        text = "Daftar Praktikum",
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Pilih praktikum untuk melihat detail kegiatan.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }

                            item(key = "pencarian") {
                                KolomPencarianPraktikum(
                                    pencarian = pencarian,
                                    onPencarianChange = { pencarian = it },
                                    label = "Cari nama praktikum",
                                    jumlahHasil = hasilPencarian.size
                                )
                            }

                            items(
                                items = hasilPencarian,
                                key = { it.id_mata_praktikum }
                            ) { mata ->

                                MataPraktikumCard(
                                    mata = mata,

                                    onDetail = {
                                        onPilihMataPraktikum(mata)
                                    },

                                    onEdit = {
                                        mataDipilih = mata
                                        nama = mata.nama_mata_praktikum
                                        tampilForm = true
                                    },

                                    onHapus = {
                                        mataDipilih = mata
                                        tampilKonfirmasiHapus = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH DAN EDIT
    if (tampilForm) {

        AlertDialog(
            onDismissRequest = {
                if (!uiState.isSaving) {
                    tampilForm = false
                    mataDipilih = null
                }
            },

            shape = RoundedCornerShape(24.dp),

            icon = {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = LabBlueLight
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (mataDipilih == null) {
                                Icons.Default.Add
                            } else {
                                Icons.Default.Edit
                            },
                            contentDescription = null,
                            tint = LabBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },

            title = {
                Text(
                    text = if (mataDipilih == null) {
                        "Tambah Mata Praktikum"
                    } else {
                        "Edit Mata Praktikum"
                    },
                    textAlign = TextAlign.Center
                )
            },

            text = {

                Column {

                    Text(
                        text = if (mataDipilih == null) {
                            "Masukkan nama mata praktikum yang ingin ditambahkan."
                        } else {
                            "Perbarui nama mata praktikum yang dipilih."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Nama Mata Praktikum",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        placeholder = {
                            Text("Contoh: Basis Data")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.pesanForm.isNotBlank()) {

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = uiState.pesanForm,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        val dataDipilih = mataDipilih

                        if (dataDipilih == null) {

                            mataPraktikumViewModel.tambahMataPraktikum(
                                nama = nama,
                                deskripsi = ""
                            )

                        } else {

                            mataPraktikumViewModel.editMataPraktikum(
                                id = dataDipilih.id_mata_praktikum,
                                nama = nama,
                                deskripsi = dataDipilih.deskripsi ?: ""
                            )
                        }
                    },
                    enabled = nama.isNotBlank() && !uiState.isSaving
                ) {

                    if (uiState.isSaving) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text(
                            if (mataDipilih == null) {
                                "Simpan"
                            } else {
                                "Simpan Perubahan"
                            }
                        )
                    }
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        tampilForm = false
                        mataDipilih = null
                    },
                    enabled = !uiState.isSaving
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // DIALOG KONFIRMASI HAPUS
    if (tampilKonfirmasiHapus && mataDipilih != null) {

        AlertDialog(
            onDismissRequest = {
                if (!uiState.isDeleting) {
                    tampilKonfirmasiHapus = false
                    mataDipilih = null
                }
            },

            shape = RoundedCornerShape(24.dp),

            icon = {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },

            title = {
                Text("Hapus Mata Praktikum?")
            },

            text = {

                Column {

                    Text(
                        text = "Apakah kamu yakin ingin menghapus mata praktikum berikut?"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = mataDipilih?.nama_mata_praktikum ?: "",
                            modifier = Modifier.padding(14.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Data yang dihapus tidak dapat dikembalikan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )

                    if (uiState.pesan.isNotBlank()) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = uiState.pesan,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        mataDipilih?.let {
                            mataPraktikumViewModel.hapusMataPraktikum(
                                it.id_mata_praktikum
                            )
                        }
                    },
                    enabled = !uiState.isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {

                    if (uiState.isDeleting) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text("Hapus")
                    }
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        tampilKonfirmasiHapus = false
                        mataDipilih = null
                    },
                    enabled = !uiState.isDeleting
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


// KOMPONEN CARD MATA PRAKTIKUM
@Composable
private fun MataPraktikumCard(
    mata: MataPraktikum,
    onDetail: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {

    Card(
        onClick = onDetail,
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
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = LabBlueLight
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = LabBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = mata.nama_mata_praktikum,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = mata.deskripsi
                            ?.takeIf { it.isNotBlank() }
                            ?: "Kelola kegiatan dan jurnal praktikum.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Mata Praktikum",
                        tint = LabBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(onClick = onHapus) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Mata Praktikum",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                TextButton(onClick = onDetail) {

                    Text(
                        text = "Detail",
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
