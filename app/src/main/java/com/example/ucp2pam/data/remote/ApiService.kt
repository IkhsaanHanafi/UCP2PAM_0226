package com.example.ucp2pam.data.remote

import com.google.gson.JsonElement
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST(Endpoints.LOGIN)
    suspend fun login(@Body body: Map<String, String>): Response<JsonElement>

    @POST(Endpoints.REGISTER)
    suspend fun register(@Body body: Map<String, String>): Response<JsonElement>

    @GET(Endpoints.KATALOG)
    suspend fun getKatalog(): Response<JsonElement>

    @GET(Endpoints.KATALOG + "/{id}")
    suspend fun getKatalogById(@Path("id") id: String): Response<JsonElement>

    @POST(Endpoints.KATALOG)
    suspend fun createKatalog(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ResponseBody>

    @PUT(Endpoints.KATALOG + "/{id}")
    suspend fun updateKatalog(
        @Path("id") id: String,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): Response<ResponseBody>

    @DELETE(Endpoints.KATALOG + "/{id}")
    suspend fun deleteKatalog(@Path("id") id: String): Response<Unit>
}