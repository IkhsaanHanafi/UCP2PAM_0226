package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.data.remote.Katalog
import com.example.ucp2pam.data.remote.toBody
import com.google.gson.Gson

class KatalogRepository(private val api: ApiService) {
    private val gson = Gson()

    suspend fun getAll(): Resource<List<Katalog>> =
        safeApi({ api.getKatalog() }) { el ->
            el.toArrayOrEmpty().map { gson.fromJson(it, Katalog::class.java) }
        }

    suspend fun getById(id: String): Resource<Katalog> =
        safeApi({ api.getKatalogById(id) }) { el ->
            gson.fromJson(el.toItemObject(), Katalog::class.java) ?: Katalog()
        }

    suspend fun create(item: Katalog): Resource<Unit> =
        safeApi({ api.createKatalog(item.toBody()) }) { }

    suspend fun update(id: String, item: Katalog): Resource<Unit> =
        safeApi({ api.updateKatalog(id, item.toBody()) }) { }

    suspend fun delete(id: String): Resource<Unit> =
        safeApi({ api.deleteKatalog(id) }) { }
}