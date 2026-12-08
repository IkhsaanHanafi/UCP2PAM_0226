package com.example.ucp2pam.data.remote

/**
 * Emulator Android  -> http://10.0.2.2:PORT/
 * HP fisik          -> http://IP_LAPTOP:PORT/
 * Wajib diakhiri "/"
 */
object ApiConfig {
    const val BASE_URL = "http://10.0.2.2:3000/"
}

/** Path endpoint (tanpa slash di depan). Sesuai backend: /api/v1 + /auth atau /hewan */
object Endpoints {
    const val LOGIN = "api/v1/auth/login"
    const val REGISTER = "api/v1/auth/register"
    const val KATALOG = "api/v1/hewan"
}