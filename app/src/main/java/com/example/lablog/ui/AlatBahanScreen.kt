    package com.example.lablog.ui

    import androidx.compose.foundation.background
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Add
    import androidx.compose.material.icons.filled.ArrowBack
    import androidx.compose.material.icons.filled.Edit
    import androidx.compose.material.icons.filled.Delete
    import androidx.compose.material.icons.filled.Build
    import androidx.compose.material.icons.filled.Science
    import androidx.compose.material.icons.filled.Inventory2
    import androidx.compose.material.icons.filled.Info
    import androidx.compose.material.icons.filled.Refresh
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.graphics.vector.ImageVector
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.example.lablog.model.AlatBahan
    import com.example.lablog.viewmodel.AlatBahanViewModel
    import com.example.lablog.ui.theme.LabNavy
    import com.example.lablog.ui.theme.LabBlue
    import com.example.lablog.ui.theme.LabBlueLight
    import com.example.lablog.ui.theme.LabTeal
    import com.example.lablog.ui.theme.LabTealLight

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

        var dataEdit by remember {
            mutableStateOf<AlatBahan?>(null)
        }

        var dataHapus by remember {
            mutableStateOf<AlatBahan?>(null)
        }

        var nama by remember { mutableStateOf("") }
        var jenis by remember { mutableStateOf("") }
        var jumlah by remember { mutableStateOf("") }
        var keterangan by remember { mutableStateOf("") }

        // STATUS VALIDASI FORM
        var sudahKlikSimpan by remember { mutableStateOf(false) }
        var sudahKirimForm by remember { mutableStateOf(false) }

        // VALIDASI NAMA
        val errorNama = sudahKlikSimpan && nama.isBlank()

        // VALIDASI JENIS
        val errorJenis = sudahKlikSimpan &&
                jenis !in listOf("Alat", "Bahan")

        // VALIDASI JUMLAH
        val pesanErrorJumlah = when {
            !sudahKlikSimpan -> ""
            jumlah.isBlank() -> "Jumlah wajib diisi."
            jumlah.toIntOrNull() == null -> "Jumlah tidak valid."
            (jumlah.toIntOrNull() ?: 0) < 1 -> "Jumlah minimal 1."
            else -> ""
        }

        val errorJumlah = pesanErrorJumlah.isNotBlank()

        var dropdownExpanded by remember {
            mutableStateOf(false)
        }

        val pilihanJenis = listOf("Alat", "Bahan")

        // MENGHITUNG JUMLAH ENTRI SETIAP KATEGORI
        val totalAlat = state.dataAlatBahan.count {
            it.jenis.equals("Alat", ignoreCase = true)
        }

        val totalBahan = state.dataAlatBahan.count {
            it.jenis.equals("Bahan", ignoreCase = true)
        }

        // MENGAMBIL DATA ALAT DAN BAHAN
        LaunchedEffect(idSesi) {
            alatBahanViewModel.ambilAlatBahan(idSesi)
        }

        // MENUTUP DIALOG SETELAH OPERASI BERHASIL
        LaunchedEffect(state.pesanSukses) {
            if (state.pesanSukses.isNotBlank()) {
                tampilForm = false
                dataHapus = null
                dataEdit = null
                dropdownExpanded = false
            }
        }

        // MEMBUKA FORM TAMBAH
        fun bukaFormTambah() {
            dataEdit = null
            nama = ""
            jenis = ""
            jumlah = ""
            keterangan = ""
            dropdownExpanded = false
            sudahKlikSimpan = false
            sudahKirimForm = false
            tampilForm = true
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,

            topBar = {
                TopAppBar(
                    title = {
                        Text("Alat dan Bahan")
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
                        Text("Tambah Item")
                    }
                )
            }

        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {

                // HEADER ALAT DAN BAHAN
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
                        text = "Kelola kebutuhan inventaris praktikummu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // RINGKASAN ALAT DAN BAHAN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        InventarisSummaryCard(
                            judul = "Jenis Alat",
                            jumlah = if (
                                state.isLoading ||
                                state.pesan.isNotBlank()
                            ) "—" else totalAlat.toString(),
                            ikon = Icons.Default.Build,
                            warnaIkon = LabBlue,
                            modifier = Modifier.weight(1f)
                        )

                        InventarisSummaryCard(
                            judul = "Jenis Bahan",
                            jumlah = if (
                                state.isLoading ||
                                state.pesan.isNotBlank()
                            ) "—" else totalBahan.toString(),
                            ikon = Icons.Default.Science,
                            warnaIkon = LabTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // KONTEN INVENTARIS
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
                                    text = "Memuat alat dan bahan...",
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
                                        alatBahanViewModel.ambilAlatBahan(idSesi)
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
                        state.dataAlatBahan.isEmpty() -> {

                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Surface(
                                    modifier = Modifier.size(88.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color(0xFFFEF3C7)
                                ) {

                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Icon(
                                            imageVector = Icons.Default.Inventory2,
                                            contentDescription = null,
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(44.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Text(
                                    text = "Belum Ada Alat dan Bahan",
                                    style = MaterialTheme.typography.titleLarge,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Tambahkan alat dan bahan yang dibutuhkan dalam kegiatan praktikum.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = { bukaFormTambah() }
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text("Tambah Item")
                                }
                            }
                        }

                        // DAFTAR ALAT DAN BAHAN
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
                                            text = "Inventaris Praktikum",
                                            style = MaterialTheme.typography.titleLarge
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "Daftar alat dan bahan yang digunakan.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                items(
                                    items = state.dataAlatBahan,
                                    key = { it.id_alat_bahan }
                                ) { alatBahan ->

                                    AlatBahanCard(
                                        alatBahan = alatBahan,

                                        onEdit = {
                                            dataEdit = alatBahan
                                            nama = alatBahan.nama
                                            jenis = alatBahan.jenis
                                            jumlah = alatBahan.jumlah.toString()
                                            keterangan = alatBahan.keterangan.orEmpty()
                                            dropdownExpanded = false
                                            sudahKlikSimpan = false
                                            sudahKirimForm = false
                                            tampilForm = true
                                        },

                                        onHapus = {
                                            dataHapus = alatBahan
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
                    if (!state.isSaving) {
                        tampilForm = false
                        dropdownExpanded = false
                    }
                },

                shape = RoundedCornerShape(24.dp),

                icon = {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFEF3C7)
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = if (dataEdit == null) {
                                    Icons.Default.Inventory2
                                } else {
                                    Icons.Default.Edit
                                },
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },

                title = {
                    Text(
                        text = if (dataEdit == null) {
                            "Tambah Alat dan Bahan"
                        } else {
                            "Edit Alat dan Bahan"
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
                            text = "Lengkapi informasi kebutuhan praktikum.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // PESAN KESALAHAN PENYIMPANAN
                        if (sudahKirimForm && state.pesanForm.isNotBlank()) {

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {

                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = state.pesanForm,
                                        modifier = Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        // INPUT NAMA
                        OutlinedTextField(
                            value = nama,
                            onValueChange = {
                                nama = it
                                sudahKirimForm = false
                            },
                            label = {
                                Text("Nama Alat atau Bahan")
                            },
                            placeholder = {
                                Text("Contoh: Laptop")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Inventory2,
                                    contentDescription = null
                                )
                            },

                            isError = errorNama,

                            supportingText = {
                                if (errorNama) {
                                    Text("Nama alat atau bahan wajib diisi.")
                                }
                            },

                            enabled = !state.isSaving,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // DROPDOWN JENIS
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = {
                                if (!state.isSaving) {
                                    dropdownExpanded = !dropdownExpanded
                                }
                            }
                        ) {

                            OutlinedTextField(
                                value = jenis,
                                onValueChange = {},
                                readOnly = true,
                                enabled = !state.isSaving,
                                label = {
                                    Text("Jenis")
                                },
                                placeholder = {
                                    Text("Pilih Alat atau Bahan")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (jenis == "Bahan") {
                                            Icons.Default.Science
                                        } else {
                                            Icons.Default.Build
                                        },
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = dropdownExpanded
                                    )
                                },
                                isError = errorJenis,

                                supportingText = {
                                    if (errorJenis) {
                                        Text("Jenis wajib dipilih.")
                                    }
                                },

                                shape = RoundedCornerShape(14.dp),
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
                                        text = {
                                            Text(pilihan)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (pilihan == "Alat") {
                                                    Icons.Default.Build
                                                } else {
                                                    Icons.Default.Science
                                                },
                                                contentDescription = null,
                                                tint = if (pilihan == "Alat") {
                                                    LabBlue
                                                } else {
                                                    LabTeal
                                                }
                                            )
                                        },
                                        onClick = {
                                            jenis = pilihan
                                            sudahKirimForm = false
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // INPUT JUMLAH
                        OutlinedTextField(
                            value = jumlah,

                            onValueChange = { input ->
                                if (input.all { it.isDigit() }) {
                                    jumlah = input
                                    sudahKirimForm = false
                                }
                            },

                            label = {
                                Text("Jumlah")
                            },

                            placeholder = {
                                Text("Contoh: 2")
                            },

                            isError = errorJumlah,

                            supportingText = {
                                Text(
                                    if (errorJumlah) {
                                        pesanErrorJumlah
                                    } else {
                                        "Jumlah minimal 1"
                                    }
                                )
                            },

                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),

                            enabled = !state.isSaving,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // INPUT KETERANGAN
                        OutlinedTextField(
                            value = keterangan,
                            onValueChange = {
                                keterangan = it
                                sudahKirimForm = false
                            },
                            label = {
                                Text("Keterangan (Opsional)")
                            },
                            placeholder = {
                                Text("Tuliskan fungsi atau informasi tambahan")
                            },
                            enabled = !state.isSaving,
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },

                confirmButton = {

                    Button(
                        enabled = !state.isSaving,
                        onClick = {

                            sudahKlikSimpan = true
                            sudahKirimForm = false

                            // VALIDASI SEBELUM MENYIMPAN
                            val jumlahAngka = jumlah.toIntOrNull()

                            if (
                                nama.isBlank() ||
                                jenis !in pilihanJenis ||
                                jumlahAngka == null ||
                                jumlahAngka < 1
                            ) {
                                return@Button
                            }

                            sudahKirimForm = true

                            val dataDipilih = dataEdit

                            if (dataDipilih == null) {

                                alatBahanViewModel.tambahAlatBahan(
                                    idSesi = idSesi,
                                    nama = nama,
                                    jenis = jenis,
                                    jumlah = jumlah,
                                    keterangan = keterangan
                                )

                            } else {

                                alatBahanViewModel.editAlatBahan(
                                    id = dataDipilih.id_alat_bahan,
                                    idSesi = idSesi,
                                    nama = nama,
                                    jenis = jenis,
                                    jumlah = jumlah,
                                    keterangan = keterangan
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
                            dropdownExpanded = false
                        }
                    ) {
                        Text("Batal")
                    }
                }
            )
        }

        // DIALOG KONFIRMASI HAPUS
        dataHapus?.let { alatBahan ->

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
                    Text("Hapus Alat dan Bahan?")
                },

                text = {

                    Column {

                        Text(
                            text = "Apakah kamu yakin ingin menghapus item berikut?"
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
                                    text = alatBahan.jenis,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LabBlue
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = alatBahan.nama,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Jumlah: ${alatBahan.jumlah}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                            alatBahanViewModel.hapusAlatBahan(
                                alatBahan.id_alat_bahan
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


    // KOMPONEN RINGKASAN INVENTARIS
    @Composable
    private fun InventarisSummaryCard(
        judul: String,
        jumlah: String,
        ikon: ImageVector,
        warnaIkon: Color,
        modifier: Modifier = Modifier
    ) {

        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF1E293B)
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = warnaIkon
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = ikon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = jumlah,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = judul,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }
    }


    // KOMPONEN CARD ALAT DAN BAHAN
    @Composable
    private fun AlatBahanCard(
        alatBahan: AlatBahan,
        onEdit: () -> Unit,
        onHapus: () -> Unit
    ) {

        val isAlat = alatBahan.jenis.equals(
            "Alat",
            ignoreCase = true
        )

        val warnaIkon = if (isAlat) {
            LabBlue
        } else {
            LabTeal
        }

        val warnaBackgroundIkon = if (isAlat) {
            LabBlueLight
        } else {
            LabTealLight
        }

        val ikon = if (isAlat) {
            Icons.Default.Build
        } else {
            Icons.Default.Science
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Surface(
                        modifier = Modifier.size(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = warnaBackgroundIkon
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = ikon,
                                contentDescription = null,
                                tint = warnaIkon,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = alatBahan.jenis.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = warnaIkon
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = alatBahan.nama,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // JUMLAH ITEM
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        Column(
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = alatBahan.jumlah.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = warnaIkon
                            )

                            Text(
                                text = "Jumlah",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // KETERANGAN ITEM
                if (!alatBahan.keterangan.isNullOrBlank()) {

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {

                            Text(
                                text = "Keterangan",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = alatBahan.keterangan.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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