package com.example.lablog.model

data class Dokumentasi(
    val id_dokumentasi: Int,
    val id_log: Int,
    val judul: String,
    val nama_file: String,
    val lokasi_file: String,
    val tanggal_upload: String?
)