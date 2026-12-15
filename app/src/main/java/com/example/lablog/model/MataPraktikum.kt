package com.example.lablog.model

data class MataPraktikum(
    val id_mata_praktikum: Int,
    val id_user: Int,
    val nama_mata_praktikum: String,
    val deskripsi: String?
)

data class MataPraktikumResponse(
    val status: String,
    val message: String,
    val data: List<MataPraktikum>
)

data class MataPraktikumRequest(
    val nama_mata_praktikum: String,
    val deskripsi: String?
)

data class TambahMataPraktikumResponse(
    val status: String,
    val message: String,
    val data: MataPraktikum
)

data class HapusMataPraktikumResponse(
    val status: String,
    val message: String
)