package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.AlatBahan
import com.example.lablog.viewmodel.AlatBahanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlatBahanScreen(
    idSesi: Int,
    judulSesi: String,
    onKembali: () -> Unit,
    alatBahanViewModel: AlatBahanViewModel = viewModel()
) {
    val state = alatBahanViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var dataEdit by remember { mutableStateOf<AlatBahan?>(null) }
    var dataHapus by remember { mutableStateOf<AlatBahan?>(null) }

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var jumlah by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }

    var dropdownExpanded by remember { mutableStateOf(false) }

    val pilihanJenis = listOf("Alat", "Bahan")

    LaunchedEffect(idSesi) {
        alatBahanViewModel.ambilAlatBahan(idSesi)
    }

    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses.isNotBlank()) {
            tampilForm = false
            dataHapus = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alat dan Bahan") },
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
                    nama = ""
                    jenis = ""
                    jumlah = ""
                    keterangan = ""
                    tampilForm = true
                }
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah Alat dan Bahan"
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
                text = judulSesi,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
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

                if (state.dataAlatBahan.isEmpty()) {

                    Text("Belum ada data alat dan bahan")

                } else {

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.dataAlatBahan,
                            key = { it.id_alat_bahan }
                        ) { alatBahan ->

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
                                            text = alatBahan.nama,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )

                                        IconButton(
                                            onClick = {
                                                dataEdit = alatBahan
                                                nama = alatBahan.nama
                                                jenis = alatBahan.jenis
                                                jumlah = alatBahan.jumlah.toString()
                                                keterangan = alatBahan.keterangan ?: ""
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
                                                dataHapus = alatBahan
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus"
                                            )
                                        }
                                    }

                                    Text("Jenis: ${alatBahan.jenis}")
                                    Text("Jumlah: ${alatBahan.jumlah}")

                                    if (!alatBahan.keterangan.isNullOrBlank()) {
                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        Text(
                                            "Keterangan: ${alatBahan.keterangan}"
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
                        "Tambah Alat dan Bahan"
                    else
                        "Edit Alat dan Bahan"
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
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // DROPDOWN JENIS
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = {
                            dropdownExpanded = !dropdownExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value = jenis,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = dropdownExpanded
                                )
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = {
                                dropdownExpanded = false
                            }
                        ) {
                            pilihanJenis.forEach { pilihan ->

                                DropdownMenuItem(
                                    text = { Text(pilihan) },
                                    onClick = {
                                        jenis = pilihan
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = jumlah,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) {
                                jumlah = input
                            }
                        },
                        label = { Text("Jumlah") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = { keterangan = it },
                        label = { Text("Keterangan (Opsional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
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

                            alatBahanViewModel.tambahAlatBahan(
                                idSesi = idSesi,
                                nama = nama,
                                jenis = jenis,
                                jumlah = jumlah,
                                keterangan = keterangan
                            )

                        } else {

                            alatBahanViewModel.editAlatBahan(
                                id = dataEdit!!.id_alat_bahan,
                                idSesi = idSesi,
                                nama = nama,
                                jenis = jenis,
                                jumlah = jumlah,
                                keterangan = keterangan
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
    dataHapus?.let { alatBahan ->

        AlertDialog(
            onDismissRequest = {
                if (!state.isDeleting) {
                    dataHapus = null
                }
            },

            title = {
                Text("Hapus Alat dan Bahan")
            },

            text = {
                Column {
                    Text(
                        "Apakah kamu yakin ingin menghapus ${alatBahan.nama}?"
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
                        alatBahanViewModel.hapusAlatBahan(
                            alatBahan.id_alat_bahan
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