package com.example.lablog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.LogPraktikum
import com.example.lablog.viewmodel.LogPraktikumViewModel
import com.example.lablog.ui.theme.LabNavy
import com.example.lablog.ui.theme.LabBlue
import com.example.lablog.ui.theme.LabBlueLight
import com.example.lablog.ui.theme.LabTeal
import com.example.lablog.ui.theme.LabTealLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogPraktikumScreen(
    idSesi: Int,
    judulSesi: String,
    onKembali: () -> Unit,
    onPilihDokumentasi: (LogPraktikum) -> Unit,
    mode: String = "log",
    logViewModel: LogPraktikumViewModel = viewModel()
) {

    val state = logViewModel.uiState

    var pencarian by rememberSaveable(idSesi, mode) { mutableStateOf("") }
    val hasilPencarian = remember(state.dataLogPraktikum, pencarian) {
        state.dataLogPraktikum.cariLog(pencarian)
    }

    val modeKelolaLog = mode != "dokumentasi"

    var tampilForm by remember { mutableStateOf(false) }

    var logDipilih by remember {
        mutableStateOf<LogPraktikum?>(null)
    }

    var tampilKonfirmasiHapus by remember {
        mutableStateOf<LogPraktikum?>(null)
    }

    var judul by remember { mutableStateOf("") }
    var tujuan by remember { mutableStateOf("") }
    var langkahKerja by remember { mutableStateOf("") }
    var hasilPengamatan by remember { mutableStateOf("") }
    var kesimpulan by remember { mutableStateOf("") }

    // MENGAMBIL DATA LOG PRAKTIKUM
    LaunchedEffect(idSesi) {
        logViewModel.ambilLogPraktikum(idSesi)
    }

    // MENUTUP FORM SETELAH OPERASI BERHASIL
    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses.isNotBlank()) {
            tampilForm = false
            tampilKonfirmasiHapus = null
            logDipilih = null
        }
    }

    // MEMBUKA FORM TAMBAH
    fun bukaFormTambah() {
        logDipilih = null
        judul = ""
        tujuan = ""
        langkahKerja = ""
        hasilPengamatan = ""
        kesimpulan = ""
        tampilForm = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (modeKelolaLog) {
                            "Log Praktikum"
                        } else {
                            "Pilih Log Kegiatan"
                        }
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

            if (modeKelolaLog) {

                ExtendedFloatingActionButton(
                    onClick = { bukaFormTambah() },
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
                        Text("Tambah Log")
                    }
                )
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // HEADER LOG PRAKTIKUM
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
                    text = "SESI PRAKTIKUM",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = judulSesi,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (modeKelolaLog) {
                        "Catat proses dan hasil kegiatan praktikummu."
                    } else {
                        "Pilih log kegiatan untuk mengelola dokumentasi praktikum."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // RINGKASAN JUMLAH LOG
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
                            color = LabTeal
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {

                            Text(
                                text = "Total Log Praktikum",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )

                            Text(
                                text = if (
                                    state.isLoading ||
                                    state.pesan.isNotBlank()
                                ) {
                                    "—"
                                } else {
                                    state.dataLogPraktikum.size.toString()
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // KONTEN LOG PRAKTIKUM
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                when {

                    // LOADING
                    state.isLoading -> {

                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(color = LabBlue)

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Memuat log praktikum...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // ERROR
                    state.pesan.isNotBlank() -> {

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
                                text = state.pesan,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    logViewModel.ambilLogPraktikum(idSesi)
                                }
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
                    state.dataLogPraktikum.isEmpty() -> {

                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Surface(
                                modifier = Modifier.size(88.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = LabTealLight
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = LabTeal,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Belum Ada Log Praktikum",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (modeKelolaLog) {
                                    "Mulai catat tujuan, langkah kerja, hasil pengamatan, dan kesimpulan praktikummu."
                                } else {
                                    "Belum ada log yang dapat dipilih. Tambahkan log melalui menu Log Praktikum terlebih dahulu."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (modeKelolaLog) {

                                Button(
                                    onClick = { bukaFormTambah() }
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text("Tambah Log")
                                }

                            } else {

                                OutlinedButton(
                                    onClick = onKembali
                                ) {
                                    Text("Kembali")
                                }
                            }
                        }
                    }

                    // DAFTAR LOG PRAKTIKUM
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
                                        text = if (modeKelolaLog) {
                                            "Jurnal Praktikum"
                                        } else {
                                            "Pilih Log Kegiatan"
                                        },
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = if (modeKelolaLog) {
                                            "Daftar catatan kegiatan praktikum."
                                        } else {
                                            "Pilih catatan kegiatan yang ingin kamu dokumentasikan."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            item(key = "pencarian") {
                                KolomPencarianPraktikum(
                                    pencarian = pencarian,
                                    onPencarianChange = { pencarian = it },
                                    label = "Cari judul kegiatan",
                                    jumlahHasil = hasilPencarian.size
                                )
                            }

                            items(
                                items = hasilPencarian,
                                key = { it.id_log }
                            ) { log ->

                                LogPraktikumCard(
                                    log = log,
                                    modeKelolaLog = modeKelolaLog,

                                    onDokumentasi = {
                                        onPilihDokumentasi(log)
                                    },

                                    onEdit = {
                                        logDipilih = log
                                        judul = log.judul_kegiatan
                                        tujuan = log.tujuan.orEmpty()
                                        langkahKerja = log.langkah_kerja.orEmpty()
                                        hasilPengamatan = log.hasil_pengamatan.orEmpty()
                                        kesimpulan = log.kesimpulan.orEmpty()
                                        tampilForm = true
                                    },

                                    onHapus = {
                                        tampilKonfirmasiHapus = log
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH DAN EDIT LOG
    if (tampilForm) {

        AlertDialog(
            onDismissRequest = {
                if (!state.isSaving) {
                    tampilForm = false
                }
            },

            shape = RoundedCornerShape(24.dp),

            icon = {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = LabTealLight
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (logDipilih == null) {
                                Icons.Default.EditNote
                            } else {
                                Icons.Default.Edit
                            },
                            contentDescription = null,
                            tint = LabTeal,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },

            title = {
                Text(
                    text = if (logDipilih == null) {
                        "Tambah Log Praktikum"
                    } else {
                        "Edit Log Praktikum"
                    },
                    textAlign = TextAlign.Center
                )
            },

            text = {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Lengkapi catatan kegiatan praktikum secara terstruktur.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // INPUT JUDUL
                    LogFormField(
                        label = "Judul Kegiatan",
                        placeholder = "Contoh: Membuat UI Android",
                        value = judul,
                        onValueChange = { judul = it },
                        ikon = Icons.Default.EditNote,
                        warnaIkon = LabTeal,
                        minLines = 1,
                        enabled = !state.isSaving
                    )

                    // INPUT TUJUAN
                    LogFormField(
                        label = "Tujuan",
                        placeholder = "Tuliskan tujuan praktikum",
                        value = tujuan,
                        onValueChange = { tujuan = it },
                        ikon = Icons.Default.Flag,
                        warnaIkon = LabBlue,
                        minLines = 2,
                        enabled = !state.isSaving
                    )

                    // INPUT LANGKAH KERJA
                    LogFormField(
                        label = "Langkah Kerja",
                        placeholder = "Tuliskan tahapan kegiatan praktikum",
                        value = langkahKerja,
                        onValueChange = { langkahKerja = it },
                        ikon = Icons.Default.FormatListNumbered,
                        warnaIkon = Color(0xFF7C3AED),
                        minLines = 3,
                        enabled = !state.isSaving
                    )

                    // INPUT HASIL PENGAMATAN
                    LogFormField(
                        label = "Hasil Pengamatan",
                        placeholder = "Tuliskan hasil yang diperoleh",
                        value = hasilPengamatan,
                        onValueChange = { hasilPengamatan = it },
                        ikon = Icons.Default.Assignment,
                        warnaIkon = Color(0xFFD97706),
                        minLines = 3,
                        enabled = !state.isSaving
                    )

                    // INPUT KESIMPULAN
                    LogFormField(
                        label = "Kesimpulan",
                        placeholder = "Tuliskan kesimpulan praktikum",
                        value = kesimpulan,
                        onValueChange = { kesimpulan = it },
                        ikon = Icons.Default.CheckCircle,
                        warnaIkon = LabTeal,
                        minLines = 2,
                        enabled = !state.isSaving
                    )

                    // PESAN VALIDASI
                    if (state.pesanForm.isNotBlank()) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {

                            Text(
                                text = state.pesanForm,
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
                    enabled = !state.isSaving,
                    onClick = {

                        val dataDipilih = logDipilih

                        if (dataDipilih == null) {

                            logViewModel.tambahLogPraktikum(
                                idSesi,
                                judul,
                                tujuan,
                                langkahKerja,
                                hasilPengamatan,
                                kesimpulan
                            )

                        } else {

                            logViewModel.editLogPraktikum(
                                dataDipilih.id_log,
                                idSesi,
                                judul,
                                tujuan,
                                langkahKerja,
                                hasilPengamatan,
                                kesimpulan
                            )
                        }
                    }
                ) {

                    if (state.isSaving) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )

                    } else {

                        Text(
                            if (logDipilih == null) {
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
                    },
                    enabled = !state.isSaving
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // DIALOG KONFIRMASI HAPUS
    tampilKonfirmasiHapus?.let { log ->

        AlertDialog(
            onDismissRequest = {
                if (!state.isDeleting) {
                    tampilKonfirmasiHapus = null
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
                Text("Hapus Log Praktikum?")
            },

            text = {

                Column {

                    Text(
                        text = "Apakah kamu yakin ingin menghapus catatan praktikum berikut?"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        Text(
                            text = log.judul_kegiatan,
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

                    if (state.pesan.isNotBlank()) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = state.pesan,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    enabled = !state.isDeleting,
                    onClick = {
                        logViewModel.hapusLogPraktikum(log.id_log)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {

                    if (state.isDeleting) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError
                        )

                    } else {

                        Text("Hapus")
                    }
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        tampilKonfirmasiHapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


// KOMPONEN CARD LOG PRAKTIKUM
@Composable
private fun LogPraktikumCard(
    log: LogPraktikum,
    modeKelolaLog: Boolean,
    onDokumentasi: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {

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
            modifier = Modifier.padding(18.dp)
        ) {

            // HEADER CARD
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = LabTealLight
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = LabTeal,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "CATATAN PRAKTIKUM",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = LabTeal
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = log.judul_kegiatan,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ISI LENGKAP LOG
            if (modeKelolaLog) {

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                // BAGIAN TUJUAN
                LogSection(
                    judul = "Tujuan",
                    isi = log.tujuan.orEmpty(),
                    ikon = Icons.Default.Flag,
                    warnaIkon = LabBlue,
                    warnaBackgroundIkon = LabBlueLight
                )

                // BAGIAN LANGKAH KERJA
                LogSection(
                    judul = "Langkah Kerja",
                    isi = log.langkah_kerja.orEmpty(),
                    ikon = Icons.Default.FormatListNumbered,
                    warnaIkon = Color(0xFF7C3AED),
                    warnaBackgroundIkon = Color(0xFFEDE9FE)
                )

                // BAGIAN HASIL PENGAMATAN
                LogSection(
                    judul = "Hasil Pengamatan",
                    isi = log.hasil_pengamatan.orEmpty(),
                    ikon = Icons.Default.Assignment,
                    warnaIkon = Color(0xFFB45309),
                    warnaBackgroundIkon = Color(0xFFFEF3C7)
                )

                // BAGIAN KESIMPULAN
                LogSection(
                    judul = "Kesimpulan",
                    isi = log.kesimpulan.orEmpty(),
                    ikon = Icons.Default.CheckCircle,
                    warnaIkon = LabTeal,
                    warnaBackgroundIkon = LabTealLight
                )
            }

            // TOMBOL DOKUMENTASI
            FilledTonalButton(
                onClick = onDokumentasi,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(0xFFEDE9FE),
                    contentColor = Color(0xFF7C3AED)
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (modeKelolaLog) {
                        "Dokumentasi Praktikum"
                    } else {
                        "Buka Dokumentasi"
                    },
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            // TOMBOL EDIT DAN HAPUS
            if (modeKelolaLog) {

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    TextButton(onClick = onEdit) {

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text("Edit")
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    TextButton(
                        onClick = onHapus,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text("Hapus")
                    }
                }
            }
        }
    }
}


// KOMPONEN BAGIAN ISI JURNAL
@Composable
private fun LogSection(
    judul: String,
    isi: String,
    ikon: ImageVector,
    warnaIkon: Color,
    warnaBackgroundIkon: Color
) {

    if (isi.isNotBlank()) {

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = warnaBackgroundIkon
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ikon,
                            contentDescription = null,
                            tint = warnaIkon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = warnaIkon
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {

                Text(
                    text = isi,
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}


// KOMPONEN INPUT FORM LOG
@Composable
private fun LogFormField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    ikon: ImageVector,
    warnaIkon: Color,
    minLines: Int,
    enabled: Boolean
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = warnaIkon,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = minLines == 1,
            minLines = minLines,
            maxLines = if (minLines == 1) 1 else 6,
            shape = RoundedCornerShape(14.dp)
        )
    }
}
