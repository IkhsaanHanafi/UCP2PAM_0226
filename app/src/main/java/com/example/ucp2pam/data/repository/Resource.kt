package com.example.ucp2pam.data.repository

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

/** Pembungkus semua panggilan API: sukses, error HTTP, dan error jaringan ditangani di sini. */
suspend fun <R, T> safeApi(
    call: suspend () -> Response<R>,
    map: (R?) -> T
): Resource<T> = try {
    val r = call()
    if (r.isSuccessful) Resource.Success(map(r.body()))
    else {
        val req = r.raw().request
        // Bagian [..] di belakang hanya untuk debugging, hapus kalau sudah beres.
        Resource.Error(
            errorMessage(r.errorBody()?.string(), r.code()) +
                    " [${r.code()} ${req.method} ${req.url}]",
            r.code()
        )
    }
} catch (e: IOException) {
    Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi dan BASE_URL.")
} catch (e: Exception) {
    Resource.Error(e.message ?: "Terjadi kesalahan tak terduga.")
}

private fun errorMessage(body: String?, code: Int): String {
    val fromServer = try {
        val o = JsonParser.parseString(body).asJsonObject

        // Format express-validator: { "errors": [ { "msg": "..." }, ... ] }
        val errs = o.get("errors")
        val fromErrors = if (errs != null && errs.isJsonArray) {
            errs.asJsonArray.mapNotNull { e ->
                when {
                    e.isJsonPrimitive -> e.asString
                    e.isJsonObject -> listOf("msg", "message").firstNotNullOfOrNull { k ->
                        e.asJsonObject.get(k)?.takeIf { it.isJsonPrimitive }?.asString
                    }
                    else -> null
                }
            }.joinToString("\n")
        } else null

        if (!fromErrors.isNullOrBlank()) fromErrors
        else listOf("message", "error", "msg").firstNotNullOfOrNull { k ->
            o.get(k)?.takeIf { it.isJsonPrimitive }?.asString
        }
    } catch (e: Exception) {
        null
    }
    if (!fromServer.isNullOrBlank()) return fromServer
    return when (code) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Sesi berakhir atau kredensial salah. Silakan login ulang."
        403 -> "Anda tidak memiliki akses."
        404 -> "Data tidak ditemukan."
        in 500..599 -> "Terjadi kesalahan pada server."
        else -> "Gagal ($code)."
    }
}

// ---------- Parsing response yang fleksibel (array langsung atau dibungkus "data") ----------

private fun JsonElement?.asObjectOrNull(): JsonObject? =
    if (this != null && isJsonObject) asJsonObject else null

private fun JsonObject.stringOf(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { k -> get(k)?.takeIf { it.isJsonPrimitive }?.asString }

fun JsonElement?.toToken(): String? {
    val root = asObjectOrNull() ?: return null
    root.stringOf("token", "accessToken", "access_token")?.let { return it }
    return root.get("data").asObjectOrNull()?.stringOf("token", "accessToken", "access_token")
}

fun JsonElement?.toArrayOrEmpty(): JsonArray {
    if (this == null || isJsonNull) return JsonArray()
    if (isJsonArray) return asJsonArray
    val o = asObjectOrNull() ?: return JsonArray()
    for (k in listOf("data", "katalog", "items", "result")) {
        val e = o.get(k)
        if (e != null && e.isJsonArray) return e.asJsonArray
    }
    return JsonArray()
}

/** Ambil objek item dari response tunggal (bisa dibungkus "data"). */
fun JsonElement?.toItemObject(): JsonElement? {
    val o = asObjectOrNull() ?: return null
    val data = o.get("data")
    return if (data != null && data.isJsonObject) data else this
}