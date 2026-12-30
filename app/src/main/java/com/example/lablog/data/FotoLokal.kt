package com.example.lablog.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.lablog.model.Dokumentasi
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.UUID

// Metadata hanya berisi lokasi relatif. Foto tidak ikut Android Auto Backup.
internal data class BerkasFoto(val nama: String, val lokasi: String)

internal class ArsipFoto(private val root: File) {
    private val polaNama = Regex(
        "[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}\\.(jpg|jpeg|png|webp|gif|heic|heif|avif|bmp|img)"
    )

    // Jangan pernah menggunakan URL atau path bebas dari server untuk membaca/menghapus file.
    fun berkas(idLog: Int, nama: String, lokasi: String): File? {
        if (idLog <= 0 || !polaNama.matches(nama) || lokasi != "foto/$idLog/$nama") return null
        val file = File(root, lokasi)
        return file.takeIf { it.canonicalFile == File(root.canonicalFile, lokasi) }
    }

    fun simpan(idLog: Int, sumber: InputStream, cekGambar: (File) -> String): BerkasFoto {
        require(idLog > 0)
        val folder = File(root, "foto/$idLog")
        if (folder.canonicalFile != File(root.canonicalFile, "foto/$idLog") ||
            (!folder.isDirectory && !folder.mkdirs())
        ) throw IOException("Folder foto tidak tersedia")

        val sementara = File.createTempFile("salin-", ".tmp", folder)
        try {
            sementara.outputStream().use { sumber.copyTo(it) }
            val ekstensi = cekGambar(sementara)
            val nama = "${UUID.randomUUID()}.$ekstensi"
            val lokasi = "foto/$idLog/$nama"
            val tujuan = berkas(idLog, nama, lokasi) ?: throw IOException("Nama foto tidak valid")
            if (tujuan.exists() || !sementara.renameTo(tujuan)) throw IOException("Gagal menyimpan foto")
            return BerkasFoto(nama, lokasi)
        } finally {
            sementara.delete()
        }
    }

    fun hapus(idLog: Int, nama: String, lokasi: String): Boolean {
        val target = berkas(idLog, nama, lokasi) ?: return true // Referensi lama tidak disentuh.
        return !target.exists() || (target.isFile && target.delete())
    }
}

// Panggil fungsi yang membaca file dari Dispatchers.IO.
internal class FotoLokal(private val context: Context) {
    private val arsip get() = ArsipFoto(context.noBackupFilesDir)

    fun simpan(idLog: Int, uri: Uri): BerkasFoto = buka(uri).use { stream ->
        arsip.simpan(idLog, stream) { file ->
            // Periksa isi salinan, jangan percaya ekstensi dari pemilih foto.
            val info = ukuran { file.inputStream() }
            val uji = dekode(info, 256) { file.inputStream() }
            uji.recycle()
            when (info.outMimeType) {
                "image/jpeg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                "image/gif" -> "gif"
                "image/heic" -> "heic"
                "image/heif" -> "heif"
                "image/avif" -> "avif"
                "image/bmp" -> "bmp"
                else -> "img"
            }
        }
    }

    fun hapus(idLog: Int, nama: String, lokasi: String): Boolean =
        try {
            arsip.hapus(idLog, nama, lokasi)
        } catch (_: Exception) {
            false
        }

    private fun buka(uri: Uri): InputStream {
        if (uri.scheme != "content") throw IOException("Sumber foto tidak valid")
        return context.contentResolver.openInputStream(uri) ?: throw IOException("Foto tidak tersedia")
    }

    fun baca(pilihan: Uri?, data: Dokumentasi?, sisi: Int): Bitmap {
        val sumber: () -> InputStream = if (pilihan != null) {
            { buka(pilihan) }
        } else {
            val d = data ?: throw IOException("Foto belum dipilih")
            val file = arsip.berkas(d.id_log, d.nama_file, d.lokasi_file)
                ?: throw IOException("Referensi lama")
            val bukaFile: () -> InputStream = { file.inputStream() }
            bukaFile
        }
        val hasil = dekode(ukuran(sumber), sisi, sumber)
        val arah = try {
            sumber().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }
        } catch (_: Exception) {
            1
        }
        val matriks = Matrix()
        when (arah) {
            2 -> matriks.setScale(-1f, 1f)
            3 -> matriks.setRotate(180f)
            4 -> matriks.setScale(1f, -1f)
            5 -> { matriks.setRotate(90f); matriks.postScale(-1f, 1f) }
            6 -> matriks.setRotate(90f)
            7 -> { matriks.setRotate(-90f); matriks.postScale(-1f, 1f) }
            8 -> matriks.setRotate(-90f)
            else -> return hasil
        }
        return Bitmap.createBitmap(hasil, 0, 0, hasil.width, hasil.height, matriks, true)
    }

    private fun ukuran(sumber: () -> InputStream): BitmapFactory.Options {
        val info = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        sumber().use { BitmapFactory.decodeStream(it, null, info) }
        if (info.outWidth <= 0 || info.outHeight <= 0) throw IOException("Format tidak didukung")
        return info
    }

    private fun dekode(info: BitmapFactory.Options, sisi: Int, sumber: () -> InputStream): Bitmap {
        val panjang = maxOf(info.outWidth, info.outHeight)
        var sampel = 1
        while (panjang / sampel > sisi) sampel *= 2
        val opsi = BitmapFactory.Options().apply { inSampleSize = sampel }
        return sumber().use { BitmapFactory.decodeStream(it, null, opsi) }
            ?: throw IOException("Foto tidak terbaca")
    }
}
