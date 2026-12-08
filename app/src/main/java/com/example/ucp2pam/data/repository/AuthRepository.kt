package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenStore
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.data.remote.loginBody
import com.example.ucp2pam.data.remote.registerBody

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    suspend fun login(identifier: String, password: String): Resource<Unit> {
        val res = safeApi({ api.login(loginBody(identifier.trim(), password)) }) { it.toToken() }
        return when (res) {
            is Resource.Success -> {
                val token = res.data
                if (token.isNullOrBlank()) {
                    Resource.Error("Login berhasil tetapi token tidak ditemukan pada response.")
                } else {
                    tokenStore.save(token)
                    Resource.Success(Unit)
                }
            }
            is Resource.Error -> res
        }
    }

    suspend fun register(username: String, email: String, password: String): Resource<Unit> {
        return safeApi({ api.register(registerBody(username, email, password)) }) { }
    }

    suspend fun logout() = tokenStore.clear()
}