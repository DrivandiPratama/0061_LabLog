package com.example.lablog.model

data class LogPraktikum(
    val id_log: Int,
    val id_sesi: Int,
    val judul_kegiatan: String,
    val tujuan: String?,
    val langkah_kerja: String?,
    val hasil_pengamatan: String?,
    val kesimpulan: String?
)