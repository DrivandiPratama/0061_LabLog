package com.example.lablog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.model.Dokumentasi
import com.example.lablog.viewmodel.DokumentasiViewModel
import com.example.lablog.ui.theme.LabNavy
import com.example.lablog.ui.theme.LabBlue
import com.example.lablog.ui.theme.LabBlueLight
import com.example.lablog.ui.theme.LabTeal
import com.example.lablog.ui.theme.LabTealLight
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokumentasiScreen(
    idLog: Int,
    judulLog: String,
    onKembali: () -> Unit,
    dokumentasiViewModel: DokumentasiViewModel = viewModel()
) {

    val state = dokumentasiViewModel.uiState

    val warnaUngu = Color(0xFF7C3AED)
    val warnaUnguMuda = Color(0xFFEDE9FE)

    var tampilForm by remember { mutableStateOf(false) }

    var dataEdit by remember {
        mutableStateOf<Dokumentasi?>(null)
    }

    var dataHapus by remember {
        mutableStateOf<Dokumentasi?>(null)
    }

    var judul by remember { mutableStateOf("") }
    var namaFile by remember { mutableStateOf("") }
    var lokasiFile by remember { mutableStateOf("") }
    var pencarian by remember { mutableStateOf("") }

    // MENGAMBIL DATA DOKUMENTASI
    LaunchedEffect(idLog) {
        dokumentasiViewModel.ambilDokumentasi(idLog)
    }

    // MENUTUP DIALOG SETELAH OPERASI BERHASIL
    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses.isNotBlank()) {
            tampilForm = false
            dataHapus = null
            dataEdit = null

            if (pencarian.isBlank()) {
                dokumentasiViewModel.ambilDokumentasi(idLog)
            } else {
                dokumentasiViewModel.cariDokumentasi(
                    idLog,
                    pencarian
                )
            }
        }
    }

    // MEMBUKA FORM TAMBAH
    fun bukaFormTambah() {
        dataEdit = null
        judul = ""
        namaFile = ""
        lokasiFile = ""
        tampilForm = true
    }

    // MENCARI DOKUMENTASI
    fun cariDokumentasi() {
        if (pencarian.isBlank()) {
            dokumentasiViewModel.ambilDokumentasi(idLog)
        } else {
            dokumentasiViewModel.cariDokumentasi(
                idLog,
                pencarian
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text("Dokumentasi Praktikum")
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
                    Text("Tambah Dokumentasi")
                }
            )
        }

    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // HEADER DOKUMENTASI
            item {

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
                        text = "LOG PRAKTIKUM",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = judulLog,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Simpan dan kelola dokumentasi kegiatan praktikum.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // RINGKASAN DOKUMENTASI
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
                                color = warnaUngu
                            ) {

                                Box(
                                    contentAlignment = Alignment.Center
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Folder,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {

                                Text(
                                    text = "Dokumentasi Ditampilkan",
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
                                        state.dataDokumentasi.size.toString()
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // KOLOM PENCARIAN
            item {

                Column(
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {

                    OutlinedTextField(
                        value = pencarian,
                        onValueChange = {

                            pencarian = it

                            if (it.isBlank()) {
                                dokumentasiViewModel.ambilDokumentasi(idLog)
                            }
                        },
                        placeholder = {
                            Text("Cari judul dokumentasi...")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                if (pencarian.isNotBlank()) {

                                    IconButton(
                                        onClick = {
                                            pencarian = ""
                                            dokumentasiViewModel.ambilDokumentasi(
                                                idLog
                                            )
                                        },
                                        enabled = !state.isLoading
                                    ) {

                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Hapus pencarian"
                                        )
                                    }
                                }

                                IconButton(
                                    enabled = !state.isLoading,
                                    onClick = {
                                        cariDokumentasi()
                                    }
                                ) {

                                    Surface(
                                        modifier = Modifier.size(34.dp),
                                        shape = RoundedCornerShape(9.dp),
                                        color = LabBlue
                                    ) {

                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {

                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Cari",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (!state.isLoading) {
                                    cariDokumentasi()
                                }
                            }
                        ),
                        singleLine = true,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Arsip Dokumentasi",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Daftar dokumentasi kegiatan praktikum.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {

                // LOADING
                state.isLoading -> {

                    item {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(color = LabBlue)

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Memuat dokumentasi...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // ERROR
                state.pesan.isNotBlank() -> {

                    item {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    cariDokumentasi()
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
                }

                // DATA KOSONG
                state.dataDokumentasi.isEmpty() -> {

                    item {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Surface(
                                modifier = Modifier.size(88.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = warnaUnguMuda
                            ) {

                                Box(
                                    contentAlignment = Alignment.Center
                                ) {

                                    Icon(
                                        imageVector = if (pencarian.isBlank()) {
                                            Icons.Default.Folder
                                        } else {
                                            Icons.Default.Search
                                        },
                                        contentDescription = null,
                                        tint = warnaUngu,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = if (pencarian.isBlank()) {
                                    "Belum Ada Dokumentasi"
                                } else {
                                    "Dokumentasi Tidak Ditemukan"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (pencarian.isBlank()) {
                                    "Tambahkan dokumentasi untuk melengkapi catatan kegiatan praktikum."
                                } else {
                                    "Tidak ada dokumentasi yang sesuai dengan kata kunci pencarian."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {

                                    if (pencarian.isBlank()) {
                                        bukaFormTambah()
                                    } else {
                                        pencarian = ""
                                        dokumentasiViewModel.ambilDokumentasi(
                                            idLog
                                        )
                                    }
                                }
                            ) {

                                Text(
                                    if (pencarian.isBlank()) {
                                        "Tambah Dokumentasi"
                                    } else {
                                        "Tampilkan Semua"
                                    }
                                )
                            }
                        }
                    }
                }

                // DAFTAR DOKUMENTASI
                else -> {

                    items(
                        items = state.dataDokumentasi,
                        key = { it.id_dokumentasi }
                    ) { dokumentasi ->

                        Box(
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {

                            DokumentasiCard(
                                dokumentasi = dokumentasi,

                                onEdit = {
                                    dataEdit = dokumentasi
                                    judul = dokumentasi.judul
                                    namaFile = dokumentasi.nama_file
                                    lokasiFile = dokumentasi.lokasi_file
                                    tampilForm = true
                                },

                                onHapus = {
                                    dataHapus = dokumentasi
                                }
                            )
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
                if (!state.isSaving) {
                    tampilForm = false
                }
            },

            shape = RoundedCornerShape(24.dp),

            icon = {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = warnaUnguMuda
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = if (dataEdit == null) {
                                Icons.Default.Folder
                            } else {
                                Icons.Default.Edit
                            },
                            contentDescription = null,
                            tint = warnaUngu,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },

            title = {
                Text(
                    text = if (dataEdit == null) {
                        "Tambah Dokumentasi"
                    } else {
                        "Edit Dokumentasi"
                    },
                    textAlign = TextAlign.Center
                )
            },

            text = {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Lengkapi informasi dokumentasi praktikum.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // INPUT JUDUL
                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = {
                            Text("Judul Dokumentasi")
                        },
                        placeholder = {
                            Text("Contoh: Hasil Praktikum")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null
                            )
                        },
                        enabled = !state.isSaving,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // INPUT NAMA FILE
                    OutlinedTextField(
                        value = namaFile,
                        onValueChange = { namaFile = it },
                        label = {
                            Text("Nama File")
                        },
                        placeholder = {
                            Text("Contoh: hasil_praktikum.pdf")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.InsertDriveFile,
                                contentDescription = null
                            )
                        },
                        enabled = !state.isSaving,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // INPUT LOKASI FILE
                    OutlinedTextField(
                        value = lokasiFile,
                        onValueChange = { lokasiFile = it },
                        label = {
                            Text("Lokasi atau URL File")
                        },
                        placeholder = {
                            Text("https://drive.google.com/...")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null
                            )
                        },
                        enabled = !state.isSaving,
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // INFORMASI PENYIMPANAN
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = warnaUnguMuda
                    ) {

                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {

                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = warnaUngu,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Masukkan nama dan lokasi file yang sudah tersimpan. LabLog menyimpan informasi referensi dokumentasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = warnaUngu
                            )
                        }
                    }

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

                        val dataDipilih = dataEdit

                        if (dataDipilih == null) {

                            dokumentasiViewModel.tambahDokumentasi(
                                idLog = idLog,
                                judul = judul,
                                namaFile = namaFile,
                                lokasiFile = lokasiFile
                            )

                        } else {

                            dokumentasiViewModel.editDokumentasi(
                                id = dataDipilih.id_dokumentasi,
                                idLog = idLog,
                                judul = judul,
                                namaFile = namaFile,
                                lokasiFile = lokasiFile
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
                            if (dataEdit == null) {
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

    // DIALOG KONFIRMASI HAPUS
    dataHapus?.let { dokumentasi ->

        AlertDialog(
            onDismissRequest = {
                if (!state.isDeleting) {
                    dataHapus = null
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
                Text("Hapus Dokumentasi?")
            },

            text = {

                Column {

                    Text(
                        text = "Apakah kamu yakin ingin menghapus dokumentasi berikut?"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Text(
                                text = dokumentasi.judul,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = dokumentasi.nama_file,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Data dokumentasi yang dihapus tidak dapat dikembalikan.",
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
                        dokumentasiViewModel.hapusDokumentasi(
                            dokumentasi.id_dokumentasi
                        )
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
                        dataHapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


// KOMPONEN CARD DOKUMENTASI
@Composable
private fun DokumentasiCard(
    dokumentasi: Dokumentasi,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {

    // MENGAMBIL EKSTENSI NAMA FILE
    val ekstensi = dokumentasi.nama_file
        .substringAfterLast(".", "")
        .lowercase()

    // MENENTUKAN IKON FILE
    val ikonFile = when (ekstensi) {

        "jpg", "jpeg", "png", "webp", "gif" ->
            Icons.Default.Image

        "pdf" ->
            Icons.Default.PictureAsPdf

        "doc", "docx", "txt", "xls", "xlsx" ->
            Icons.Default.Description

        else ->
            Icons.Default.InsertDriveFile
    }

    // MENENTUKAN WARNA FILE
    val warnaFile = when (ekstensi) {

        "jpg", "jpeg", "png", "webp", "gif" ->
            Color(0xFF7C3AED)

        "pdf" ->
            Color(0xFFDC2626)

        "doc", "docx", "txt" ->
            LabBlue

        "xls", "xlsx" ->
            LabTeal

        else ->
            Color(0xFF64748B)
    }

    val warnaBackgroundFile = when (ekstensi) {

        "jpg", "jpeg", "png", "webp", "gif" ->
            Color(0xFFEDE9FE)

        "pdf" ->
            Color(0xFFFEE2E2)

        "doc", "docx", "txt" ->
            LabBlueLight

        "xls", "xlsx" ->
            LabTealLight

        else ->
            Color(0xFFF1F5F9)
    }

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
            modifier = Modifier.padding(16.dp)
        ) {

            // HEADER CARD
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = warnaBackgroundFile
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = ikonFile,
                            contentDescription = null,
                            tint = warnaFile,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "DOKUMENTASI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF7C3AED)
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = dokumentasi.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // LABEL EKSTENSI FILE
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = warnaBackgroundFile
                ) {

                    Text(
                        text = ekstensi
                            .uppercase()
                            .take(8)
                            .ifBlank { "FILE" },
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = warnaFile
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // INFORMASI FILE
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {

                Column(
                    modifier = Modifier.padding(14.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.Top
                    ) {

                        Icon(
                            imageVector = Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Nama File",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = dokumentasi.nama_file,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.Top
                    ) {

                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Lokasi File",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = dokumentasi.lokasi_file,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // TANGGAL DOKUMENTASI
            if (!dokumentasi.tanggal_upload.isNullOrBlank()) {

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = formatTanggalDokumentasi(
                            dokumentasi.tanggal_upload.orEmpty()
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // TOMBOL EDIT DAN HAPUS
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


// FORMAT TANGGAL DOKUMENTASI
private fun formatTanggalDokumentasi(
    tanggal: String
): String {

    return try {

        val formatAwal = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }

        val formatTampilan = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        val hasil = formatAwal.parse(tanggal.take(10))

        if (hasil != null) {
            formatTampilan.format(hasil)
        } else {
            tanggal
        }

    } catch (e: Exception) {
        tanggal
    }
}