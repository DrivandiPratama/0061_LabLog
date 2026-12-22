package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.SesiPraktikum
import com.example.lablog.viewmodel.SesiPraktikumViewModel
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SelectableDates
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesiPraktikumScreen(
    idMataPraktikum: Int,
    namaMataPraktikum: String,
    onKembali: () -> Unit,
    onPilihSesi: (SesiPraktikum) -> Unit,
    onPilihAlatBahan: (SesiPraktikum) -> Unit,
    sesiViewModel: SesiPraktikumViewModel = viewModel()
) {
    val state = sesiViewModel.uiState

    var tampilForm by remember { mutableStateOf(false) }
    var sesiDipilih by remember { mutableStateOf<SesiPraktikum?>(null) }
    var tampilKonfirmasiHapus by remember { mutableStateOf<SesiPraktikum?>(null) }

    var judul by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var pertemuan by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var tampilDatePicker by remember { mutableStateOf(false) }
    var dropdownPertemuan by remember { mutableStateOf(false) }

    val hariIni = Calendar.getInstance()

    val batasTanggalUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.YEAR, hariIni.get(Calendar.YEAR))
        set(Calendar.MONTH, hariIni.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, hariIni.get(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= batasTanggalUtc
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= hariIni.get(Calendar.YEAR)
            }
        }
    )

    LaunchedEffect(idMataPraktikum) {
        sesiViewModel.ambilSesiPraktikum(idMataPraktikum)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sesi Praktikum") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                sesiDipilih = null
                judul = ""
                tanggal = ""
                pertemuan = ""
                deskripsi = ""
                tampilForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah sesi")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(namaMataPraktikum, style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(12.dp))

            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (state.pesan.isNotBlank()) {
                Text(state.pesan)
                TextButton(onClick = {
                    sesiViewModel.ambilSesiPraktikum(idMataPraktikum)
                }) {
                    Text("Coba Lagi")
                }
            } else if (state.dataSesiPraktikum.isEmpty()) {
                Text("Belum ada sesi praktikum.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.dataSesiPraktikum) { sesi ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPilihSesi(sesi)
                                }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Pertemuan ${sesi.pertemuan}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    sesi.judul_sesi,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Tanggal: ${sesi.tanggal}")

                                if (!sesi.deskripsi.isNullOrBlank()) {
                                    Text(sesi.deskripsi)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        onPilihAlatBahan(sesi)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Alat dan Bahan")
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        sesiDipilih = sesi
                                        judul = sesi.judul_sesi
                                        tanggal = sesi.tanggal
                                        pertemuan = sesi.pertemuan.toString()
                                        deskripsi = sesi.deskripsi.orEmpty()
                                        tampilForm = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }

                                    IconButton(onClick = {
                                        tampilKonfirmasiHapus = sesi
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (tampilForm) {
        AlertDialog(
            onDismissRequest = { tampilForm = false },
            title = {
                Text(if (sesiDipilih == null) "Tambah Sesi" else "Edit Sesi")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Judul Sesi") }
                    )
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal Praktikum") },
                        placeholder = { Text("Pilih tanggal") },
                        trailingIcon = {
                            IconButton(onClick = { tampilDatePicker = true }) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = "Pilih tanggal"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { tampilDatePicker = true }
                    )
                    Box {
                        OutlinedTextField(
                            value = if (pertemuan.isNotBlank()) {
                                "Pertemuan $pertemuan"
                            } else {
                                ""
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Nomor Pertemuan") },
                            placeholder = { Text("Pilih pertemuan") },
                            trailingIcon = {
                                IconButton(onClick = {
                                    dropdownPertemuan = true
                                }) {
                                    Icon(
                                        Icons.Default.ArrowDropDown,
                                        contentDescription = "Pilih pertemuan"
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dropdownPertemuan = true
                                }
                        )

                        DropdownMenu(
                            expanded = dropdownPertemuan,
                            onDismissRequest = {
                                dropdownPertemuan = false
                            }
                        ) {
                            (1..16).forEach { nomor ->
                                DropdownMenuItem(
                                    text = { Text("Pertemuan $nomor") },
                                    onClick = {
                                        pertemuan = nomor.toString()
                                        dropdownPertemuan = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi") }
                    )

                    if (state.pesanForm.isNotBlank()) {
                        Text(state.pesanForm, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSaving,
                    onClick = {
                        val nomor = pertemuan.toIntOrNull()

                        if (nomor == null || nomor < 1 ||
                            judul.isBlank() || tanggal.isBlank()
                        ) {
                            return@TextButton
                        }

                        if (sesiDipilih == null) {
                            sesiViewModel.tambahSesiPraktikum(
                                idMataPraktikum,
                                judul,
                                tanggal,
                                nomor,
                                deskripsi
                            )
                        } else {
                            sesiViewModel.editSesiPraktikum(
                                sesiDipilih!!.id_sesi,
                                idMataPraktikum,
                                judul,
                                tanggal,
                                nomor,
                                deskripsi
                            )
                        }

                        tampilForm = false
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilForm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (tampilDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                tampilDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.US
                            ).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }

                            tanggal = formatter.format(millis)
                        }

                        tampilDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { tampilDatePicker = false }
                ) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    tampilKonfirmasiHapus?.let { sesi ->
        AlertDialog(
            onDismissRequest = { tampilKonfirmasiHapus = null },
            title = { Text("Hapus Sesi") },
            text = {
                Text("Yakin ingin menghapus ${sesi.judul_sesi}?")
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        sesiViewModel.hapusSesiPraktikum(sesi.id_sesi)
                        tampilKonfirmasiHapus = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilKonfirmasiHapus = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
