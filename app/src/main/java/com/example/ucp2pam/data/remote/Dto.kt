package com.example.ucp2pam.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Model katalog. Nama field JSON bisa beda di backend: tambahkan di `alternate`
 * (untuk membaca response) dan ubah key di Katalog.toBody() (untuk request).
 * Semua nullable supaya aman kalau ada field yang tidak dikirim backend.
 */
data class Katalog(
    @SerializedName(value = "id", alternate = ["_id", "id_katalog", "katalog_id"])
    val id: String? = null,
    @SerializedName(value = "nama", alternate = ["name", "nama_hewan", "nama_ternak"])
    val nama: String? = null,
    @SerializedName(value = "jenis", alternate = ["kategori", "type", "jenis_hewan"])
    val jenis: String? = null,
    @SerializedName(value = "harga", alternate = ["price"])
    val harga: Double? = null,
    @SerializedName(value = "tanggal_lahir", alternate = ["tanggalLahir"])
    val tanggalLahir: String? = null,
    @SerializedName(value = "status")
    val status: String? = null
)

/** Body login. Kalau backend memakai "username", ganti key "email" jadi "username". */
fun loginBody(identifier: String, password: String): Map<String, String> =
    mapOf("email" to identifier, "password" to password)

/** Body register. */
fun registerBody(username: String, email: String, password: String): Map<String, String> =
    mapOf("username" to username, "email" to email, "password" to password)

/** Body create/update katalog. */
fun Katalog.toBody(): Map<String, Any?> = mapOf(
    "nama" to nama,
    "jenis" to jenis,
    "harga" to harga,
    "tanggal_lahir" to tanggalLahir?.takeIf { it.isNotBlank() },
    "status" to status
)