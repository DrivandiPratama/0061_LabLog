package com.example.lablog.model

data class AlatBahan(
    val id_alat_bahan: Int,
    val id_sesi: Int,
    val nama: String,
    val jenis: String,
    val jumlah: Int,
    val keterangan: String?
)