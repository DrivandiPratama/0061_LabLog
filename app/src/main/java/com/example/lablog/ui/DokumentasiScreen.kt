package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.Dokumentasi
import com.example.lablog.viewmodel.DokumentasiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokumentasiScreen(
    idLog: Int,
    judulLog: String,
    onKembali: () -> Unit,
    dokumentasiViewModel: DokumentasiViewModel = viewModel()
) {
    val state = dokumentasiViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var dataEdit by remember { mutableStateOf<Dokumentasi?>(null) }
    var dataHapus by remember { mutableStateOf<Dokumentasi?>(null) }

    var judul by remember { mutableStateOf("") }
    var namaFile by remember { mutableStateOf("") }
    var lokasiFile by remember { mutableStateOf("") }
    var pencarian by remember { mutableStateOf("") }

    LaunchedEffect(idLog) {
        dokumentasiViewModel.ambilDokumentasi(idLog)
    }

    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses.isNotBlank()) {
            tampilForm = false
            dataHapus = null

            dokumentasiViewModel.cariDokumentasi(
                idLog,
                pencarian
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dokumentasi Praktikum") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    dataEdit = null
                    judul = ""
                    namaFile = ""
                    lokasiFile = ""
                    tampilForm = true
                }
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah Dokumentasi"
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            Text(
                text = judulLog,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PENCARIAN
            OutlinedTextField(
                value = pencarian,
                onValueChange = {
                    pencarian = it

                    if (it.isBlank()) {
                        dokumentasiViewModel.ambilDokumentasi(idLog)
                    }
                },
                label = { Text("Cari judul dokumentasi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(
                        enabled = !state.isLoading,
                        onClick = {
                            dokumentasiViewModel.cariDokumentasi(
                                idLog,
                                pencarian
                            )
                        }
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Cari"
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else {

                if (state.pesan.isNotBlank()) {
                    Text(
                        text = state.pesan,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (state.dataDokumentasi.isEmpty()) {

                    Text(
                        if (pencarian.isBlank())
                            "Belum ada dokumentasi praktikum"
                        else
                            "Dokumentasi tidak ditemukan"
                    )

                } else {

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(
                            items = state.dataDokumentasi,
                            key = { it.id_dokumentasi }
                        ) { dokumentasi ->

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Text(
                                            text = dokumentasi.judul,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )

                                        IconButton(
                                            onClick = {
                                                dataEdit = dokumentasi
                                                judul = dokumentasi.judul
                                                namaFile = dokumentasi.nama_file
                                                lokasiFile = dokumentasi.lokasi_file
                                                tampilForm = true
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit"
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                dataHapus = dokumentasi
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus"
                                            )
                                        }
                                    }

                                    Text(
                                        "Nama file: ${dokumentasi.nama_file}"
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text(
                                        "Lokasi file: ${dokumentasi.lokasi_file}"
                                    )

                                    if (!dokumentasi.tanggal_upload.isNullOrBlank()) {

                                        Spacer(
                                            modifier = Modifier.height(4.dp)
                                        )

                                        Text(
                                            text = "Tanggal upload: ${
                                                dokumentasi.tanggal_upload.take(10)
                                            }",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // FORM TAMBAH DAN EDIT
    if (tampilForm) {

        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) {
                    tampilForm = false
                }
            },

            title = {
                Text(
                    if (dataEdit == null)
                        "Tambah Dokumentasi"
                    else
                        "Edit Dokumentasi"
                )
            },

            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Judul Dokumentasi") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = namaFile,
                        onValueChange = { namaFile = it },
                        label = { Text("Nama File") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = lokasiFile,
                        onValueChange = { lokasiFile = it },
                        label = { Text("Lokasi atau URL File") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.pesanForm.isNotBlank()) {
                        Text(
                            text = state.pesanForm,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {

                        if (dataEdit == null) {

                            dokumentasiViewModel.tambahDokumentasi(
                                idLog = idLog,
                                judul = judul,
                                namaFile = namaFile,
                                lokasiFile = lokasiFile
                            )

                        } else {

                            dokumentasiViewModel.editDokumentasi(
                                id = dataEdit!!.id_dokumentasi,
                                idLog = idLog,
                                judul = judul,
                                namaFile = namaFile,
                                lokasiFile = lokasiFile
                            )
                        }
                    }
                ) {
                    Text(
                        if (state.isSaving)
                            "Menyimpan..."
                        else
                            "Simpan"
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        tampilForm = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // KONFIRMASI HAPUS
    dataHapus?.let { dokumentasi ->

        AlertDialog(
            onDismissRequest = {
                if (!state.isDeleting) {
                    dataHapus = null
                }
            },

            title = {
                Text("Hapus Dokumentasi")
            },

            text = {
                Column {
                    Text(
                        "Apakah kamu yakin ingin menghapus ${dokumentasi.judul}?"
                    )

                    if (state.pesan.isNotBlank()) {
                        Text(
                            text = state.pesan,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        dokumentasiViewModel.hapusDokumentasi(
                            dokumentasi.id_dokumentasi
                        )
                    }
                ) {
                    Text(
                        if (state.isDeleting)
                            "Menghapus..."
                        else
                            "Hapus"
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        dataHapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}