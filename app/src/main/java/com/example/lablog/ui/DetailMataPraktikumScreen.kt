package com.example.lablog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import com.example.lablog.ui.theme.LabNavy
import com.example.lablog.ui.theme.LabBlue
import com.example.lablog.ui.theme.LabBlueLight
import com.example.lablog.ui.theme.LabTeal
import com.example.lablog.ui.theme.LabTealLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailMataPraktikumScreen(
    idMataPraktikum: Int,
    namaMataPraktikum: String,
    deskripsi: String,
    onKembali: () -> Unit,
    onSesiPraktikum: (Int, String) -> Unit,
    onLogPraktikum: (Int, String) -> Unit,
    onAlatBahan: (Int, String) -> Unit,
    onDokumentasi: (Int, String) -> Unit
) {

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = {
                    Text("Detail Praktikum")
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

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // HEADER DETAIL MATA PRAKTIKUM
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
                    .padding(24.dp)
            ) {

                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = LabBlue
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = deskripsi.takeIf {
                        it.isNotBlank()
                    } ?: "Kelola seluruh aktivitas dan catatan praktikummu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
            }

            // KONTEN MENU PRAKTIKUM
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {

                Text(
                    text = "Menu Praktikum",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Pilih aktivitas yang ingin kamu kelola.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                // MENU SESI PRAKTIKUM
                DetailPraktikumMenuCard(
                    judul = "Sesi Praktikum",
                    deskripsi = "Kelola jadwal dan pertemuan",
                    ikon = Icons.Default.DateRange,
                    warnaIkon = LabBlue,
                    warnaBackgroundIkon = LabBlueLight,
                    onClick = {
                        onSesiPraktikum(
                            idMataPraktikum,
                            namaMataPraktikum
                        )
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // MENU LOG PRAKTIKUM
                DetailPraktikumMenuCard(
                    judul = "Log Praktikum",
                    deskripsi = "Catat kegiatan dan hasil pengamatan",
                    ikon = Icons.Default.EditNote,
                    warnaIkon = LabTeal,
                    warnaBackgroundIkon = LabTealLight,
                    onClick = {
                        onLogPraktikum(
                            idMataPraktikum,
                            namaMataPraktikum
                        )
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // MENU ALAT DAN BAHAN
                DetailPraktikumMenuCard(
                    judul = "Alat & Bahan",
                    deskripsi = "Kelola kebutuhan praktikum",
                    ikon = Icons.Default.Science,
                    warnaIkon = Color(0xFFD97706),
                    warnaBackgroundIkon = Color(0xFFFEF3C7),
                    onClick = {
                        onAlatBahan(
                            idMataPraktikum,
                            namaMataPraktikum
                        )
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // MENU DOKUMENTASI
                DetailPraktikumMenuCard(
                    judul = "Dokumentasi",
                    deskripsi = "Kelola dokumentasi kegiatan",
                    ikon = Icons.Default.Folder,
                    warnaIkon = Color(0xFF7C3AED),
                    warnaBackgroundIkon = Color(0xFFEDE9FE),
                    onClick = {
                        onDokumentasi(
                            idMataPraktikum,
                            namaMataPraktikum
                        )
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // INFORMASI ALUR PRAKTIKUM
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme
                            .colorScheme.primaryContainer
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {

                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme
                                .colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Informasi Praktikum",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme
                                    .colorScheme.onPrimaryContainer
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Pilih menu sesuai kebutuhanmu. Log praktikum dan alat & bahan dikelola berdasarkan sesi, sedangkan dokumentasi dikelola berdasarkan log kegiatan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme
                                    .colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // FOOTER
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "LabLog • Laboratory Journal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


// KOMPONEN CARD MENU DETAIL PRAKTIKUM
@Composable
private fun DetailPraktikumMenuCard(
    judul: String,
    deskripsi: String,
    ikon: ImageVector,
    warnaIkon: Color,
    warnaBackgroundIkon: Color,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(54.dp),
                shape = RoundedCornerShape(16.dp),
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
                    text = judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}