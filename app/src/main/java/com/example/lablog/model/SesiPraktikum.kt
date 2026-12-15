package com.example.lablog.model

data class SesiPraktikum(
    val id_sesi: Int,
    val id_mata_praktikum: Int,
    val judul_sesi: String,
    val tanggal: String,
    val pertemuan: Int,
    val deskripsi: String?
)
