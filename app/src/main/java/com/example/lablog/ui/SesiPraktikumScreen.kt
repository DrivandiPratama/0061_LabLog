package com.example.lablog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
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
import com.example.lablog.model.SesiPraktikum
import com.example.lablog.viewmodel.SesiPraktikumViewModel
import com.example.lablog.ui.theme.LabNavy
import com.example.lablog.ui.theme.LabBlue
import com.example.lablog.ui.theme.LabBlueLight
import com.example.lablog.ui.theme.LabTeal
import com.example.lablog.ui.theme.LabTealLight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ArrowForward

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesiPraktikumScreen(
    idMataPraktikum: Int,
    namaMataPraktikum: String,
    onKembali: () -> Unit,
    onPilihSesi: (SesiPraktikum) -> Unit,
    onPilihAlatBahan: (SesiPraktikum) -> Unit,
    mode: String = "sesi",
    sesiViewModel: SesiPraktikumViewModel = viewModel()
) {

    val state = sesiViewModel.uiState

    var pencarian by rememberSaveable(idMataPraktikum, mode) { mutableStateOf("") }
    val hasilPencarian = remember(state.dataSesiPraktikum, pencarian) {
        state.dataSesiPraktikum.cariSesi(pencarian)
    }

    val modeKelolaSesi = mode == "sesi"

    var tampilForm by remember { mutableStateOf(false) }

    var sesiDipilih by remember {
        mutableStateOf<SesiPraktikum?>(null)
    }

    var tampilKonfirmasiHapus by remember {
        mutableStateOf<SesiPraktikum?>(null)
    }

    var judul by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var pertemuan by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var pesanValidasi by remember { mutableStateOf("") }

    var tampilDatePicker by remember {
        mutableStateOf(false)
    }

    var dropdownPertemuan by remember {
        mutableStateOf(false)
    }

    // BATAS TANGGAL PRAKTIKUM
    val hariIni = Calendar.getInstance()

    val batasTanggalUtc = Calendar.getInstance(
        TimeZone.getTimeZone("UTC")
    ).apply {
        set(Calendar.YEAR, hariIni.get(Calendar.YEAR))
        set(Calendar.MONTH, hariIni.get(Calendar.MONTH))
        set(
            Calendar.DAY_OF_MONTH,
            hariIni.get(Calendar.DAY_OF_MONTH)
        )
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // MENGAMBIL DATA SESI
    LaunchedEffect(idMataPraktikum) {
        sesiViewModel.ambilSesiPraktikum(idMataPraktikum)
    }

    // MENUTUP DIALOG SETELAH OPERASI BERHASIL
    LaunchedEffect(state.pesanSukses) {
        if (state.pesanSukses.isNotBlank()) {
            tampilForm = false
            tampilKonfirmasiHapus = null
            sesiDipilih = null
            pesanValidasi = ""
        }
    }

    // MEMBUKA FORM TAMBAH
    fun bukaFormTambah() {
        sesiDipilih = null
        judul = ""
        tanggal = ""
        pertemuan = ""
        deskripsi = ""
        pesanValidasi = ""
        dropdownPertemuan = false
        tampilForm = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (modeKelolaSesi) {
                            "Sesi Praktikum"
                        } else {
                            "Pilih Sesi Praktikum"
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

            if (modeKelolaSesi) {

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
                        Text("Tambah Sesi")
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

            // HEADER SESI PRAKTIKUM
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
                    text = "MATA PRAKTIKUM",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = namaMataPraktikum,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (mode) {
                        "log" -> "Pilih sesi untuk mengelola log praktikum."
                        "alat" -> "Pilih sesi untuk mengelola alat dan bahan."
                        "dokumentasi" -> "Pilih sesi untuk melihat log dan dokumentasi."
                        else -> "Kelola pertemuan dan kegiatan praktikum."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // RINGKASAN JUMLAH SESI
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
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {

                            Text(
                                text = "Total Sesi Praktikum",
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
                                    state.dataSesiPraktikum.size.toString()
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // KONTEN SESI PRAKTIKUM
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
                                text = "Memuat sesi praktikum...",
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
                                    sesiViewModel.ambilSesiPraktikum(
                                        idMataPraktikum
                                    )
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
                    state.dataSesiPraktikum.isEmpty() -> {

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
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = LabBlue,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Belum Ada Sesi Praktikum",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (modeKelolaSesi) {
                                    "Tambahkan pertemuan pertama untuk mulai mencatat kegiatan praktikum."
                                } else {
                                    "Belum ada sesi yang dapat dipilih. Tambahkan sesi melalui menu Sesi Praktikum terlebih dahulu."
                                },
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            if (modeKelolaSesi) {

                                Button(
                                    onClick = { bukaFormTambah() }
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text("Tambah Sesi")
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

                    // DAFTAR SESI PRAKTIKUM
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
                                        text = if (modeKelolaSesi) {
                                            "Daftar Pertemuan"
                                        } else {
                                            "Pilih Pertemuan"
                                        },
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = when (mode) {
                                            "log" -> "Pilih pertemuan untuk membuka log praktikum."
                                            "alat" -> "Pilih pertemuan untuk membuka alat dan bahan."
                                            "dokumentasi" -> "Pilih pertemuan untuk membuka daftar log kegiatan."
                                            else -> "Kelola aktivitas pada setiap sesi praktikum."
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
                                    label = "Cari judul atau nomor pertemuan",
                                    jumlahHasil = hasilPencarian.size
                                )
                            }

                            items(
                                items = hasilPencarian,
                                key = { it.id_sesi }
                            ) { sesi ->

                                SesiPraktikumCard(
                                    sesi = sesi,
                                    mode = mode,

                                    onLog = {
                                        onPilihSesi(sesi)
                                    },

                                    onAlatBahan = {
                                        onPilihAlatBahan(sesi)
                                    },

                                    onEdit = {
                                        sesiDipilih = sesi
                                        judul = sesi.judul_sesi
                                        tanggal = sesi.tanggal.take(10)
                                        pertemuan = sesi.pertemuan.toString()
                                        deskripsi = sesi.deskripsi.orEmpty()
                                        pesanValidasi = ""
                                        dropdownPertemuan = false
                                        tampilForm = true
                                    },

                                    onHapus = {
                                        tampilKonfirmasiHapus = sesi
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH DAN EDIT SESI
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
                    color = LabBlueLight
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (sesiDipilih == null) {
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
                    text = if (sesiDipilih == null) {
                        "Tambah Sesi Praktikum"
                    } else {
                        "Edit Sesi Praktikum"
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Lengkapi informasi pertemuan praktikum.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // INPUT JUDUL
                    OutlinedTextField(
                        value = judul,
                        onValueChange = { judul = it },
                        label = { Text("Judul Sesi") },
                        placeholder = {
                            Text("Contoh: Pengenalan Kotlin")
                        },
                        singleLine = true,
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // INPUT TANGGAL
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = {},
                        readOnly = true,
                        enabled = !state.isSaving,
                        label = {
                            Text("Tanggal Praktikum")
                        },
                        placeholder = {
                            Text("Pilih tanggal")
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    tampilDatePicker = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Pilih tanggal"
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // DROPDOWN PERTEMUAN
                    Box {

                        OutlinedTextField(
                            value = if (pertemuan.isNotBlank()) {
                                "Pertemuan $pertemuan"
                            } else {
                                ""
                            },
                            onValueChange = {},
                            readOnly = true,
                            enabled = !state.isSaving,
                            label = {
                                Text("Nomor Pertemuan")
                            },
                            placeholder = {
                                Text("Pilih pertemuan")
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        dropdownPertemuan = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Pilih pertemuan"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        DropdownMenu(
                            expanded = dropdownPertemuan,
                            onDismissRequest = {
                                dropdownPertemuan = false
                            },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {

                            (1..16).forEach { nomor ->

                                DropdownMenuItem(
                                    text = {
                                        Text("Pertemuan $nomor")
                                    },
                                    onClick = {
                                        pertemuan = nomor.toString()
                                        dropdownPertemuan = false
                                    }
                                )
                            }
                        }
                    }

                    // INPUT DESKRIPSI
                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = {
                            Text("Deskripsi (Opsional)")
                        },
                        placeholder = {
                            Text("Tuliskan gambaran kegiatan praktikum")
                        },
                        minLines = 3,
                        maxLines = 5,
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // PESAN VALIDASI DAN ERROR
                    val pesan = pesanValidasi.ifBlank {
                        state.pesanForm
                    }

                    if (pesan.isNotBlank()) {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {

                            Text(
                                text = pesan,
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

                        pesanValidasi = ""

                        val nomor = pertemuan.toIntOrNull()

                        when {

                            judul.isBlank() -> {
                                pesanValidasi = "Judul sesi wajib diisi"
                            }

                            tanggal.isBlank() -> {
                                pesanValidasi = "Tanggal praktikum wajib dipilih"
                            }

                            nomor == null || nomor !in 1..16 -> {
                                pesanValidasi = "Nomor pertemuan wajib dipilih"
                            }

                            else -> {

                                val dataDipilih = sesiDipilih

                                if (dataDipilih == null) {

                                    sesiViewModel.tambahSesiPraktikum(
                                        idMataPraktikum,
                                        judul,
                                        tanggal,
                                        nomor,
                                        deskripsi
                                    )

                                } else {

                                    sesiViewModel.editSesiPraktikum(
                                        dataDipilih.id_sesi,
                                        idMataPraktikum,
                                        judul,
                                        tanggal,
                                        nomor,
                                        deskripsi
                                    )
                                }
                            }
                        }
                    }
                ) {

                    if (state.isSaving) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text(
                            if (sesiDipilih == null) {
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

    // DIALOG DATE PICKER
    if (tampilDatePicker) {

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }

        val tanggalAwal = runCatching {
            formatter.parse(tanggal)?.time
        }.getOrNull()?.takeIf {
            it <= batasTanggalUtc
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggalAwal,
            selectableDates = object : SelectableDates {

                override fun isSelectableDate(
                    utcTimeMillis: Long
                ): Boolean {
                    return utcTimeMillis <= batasTanggalUtc
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year <= hariIni.get(Calendar.YEAR)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = {
                tampilDatePicker = false
            },

            confirmButton = {

                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {

                        datePickerState.selectedDateMillis?.let { millis ->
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
                    onClick = {
                        tampilDatePicker = false
                    }
                ) {
                    Text("Batal")
                }
            }
        ) {

            DatePicker(state = datePickerState)
        }
    }

    // DIALOG KONFIRMASI HAPUS
    tampilKonfirmasiHapus?.let { sesi ->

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
                Text("Hapus Sesi Praktikum?")
            },

            text = {

                Column {

                    Text(
                        text = "Apakah kamu yakin ingin menghapus sesi berikut?"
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
                                text = "Pertemuan ${sesi.pertemuan}",
                                style = MaterialTheme.typography.labelMedium,
                                color = LabBlue
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = sesi.judul_sesi,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Data yang dihapus tidak dapat dikembalikan.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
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
                        sesiViewModel.hapusSesiPraktikum(sesi.id_sesi)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {

                    if (state.isDeleting) {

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


// KOMPONEN CARD SESI PRAKTIKUM
@Composable
private fun SesiPraktikumCard(
    sesi: SesiPraktikum,
    mode: String,
    onLog: () -> Unit,
    onAlatBahan: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {

    val modeKelolaSesi = mode == "sesi"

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

            // NOMOR PERTEMUAN DAN JUDUL
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = LabBlueLight
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = sesi.pertemuan.toString()
                                .padStart(2, '0'),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = LabBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "PERTEMUAN ${sesi.pertemuan}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = LabBlue
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = sesi.judul_sesi,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TANGGAL PRAKTIKUM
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
                    text = formatTanggalSesi(sesi.tanggal),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // DESKRIPSI SESI
            if (!sesi.deskripsi.isNullOrBlank()) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = sesi.deskripsi.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (modeKelolaSesi) {

                // MENU LOG DAN ALAT BAHAN
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    FilledTonalButton(
                        onClick = onLog,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(
                            horizontal = 8.dp,
                            vertical = 12.dp
                        ),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = LabTealLight,
                            contentColor = LabTeal
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = "Log Praktikum",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    FilledTonalButton(
                        onClick = onAlatBahan,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(
                            horizontal = 8.dp,
                            vertical = 12.dp
                        ),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color(0xFFFEF3C7),
                            contentColor = Color(0xFF92400E)
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = "Alat & Bahan",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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

            } else {

                // MENENTUKAN TOMBOL BERDASARKAN MODE
                val judulTombol = when (mode) {
                    "alat" -> "Buka Alat & Bahan"
                    "dokumentasi" -> "Pilih Log Kegiatan"
                    else -> "Buka Log Praktikum"
                }

                val ikonTombol = when (mode) {
                    "alat" -> Icons.Default.Science
                    "dokumentasi" -> Icons.Default.Folder
                    else -> Icons.Default.EditNote
                }

                val warnaBackground = when (mode) {
                    "alat" -> Color(0xFFFEF3C7)
                    "dokumentasi" -> Color(0xFFEDE9FE)
                    else -> LabTealLight
                }

                val warnaTeks = when (mode) {
                    "alat" -> Color(0xFF92400E)
                    "dokumentasi" -> Color(0xFF7C3AED)
                    else -> LabTeal
                }

                // TOMBOL PILIH SESI
                FilledTonalButton(
                    onClick = {
                        if (mode == "alat") {
                            onAlatBahan()
                        } else {
                            onLog()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = warnaBackground,
                        contentColor = warnaTeks
                    )
                ) {

                    Icon(
                        imageVector = ikonTombol,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(judulTombol)

                    Spacer(modifier = Modifier.weight(1f))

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


// FORMAT TANGGAL UNTUK TAMPILAN
private fun formatTanggalSesi(tanggal: String): String {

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
