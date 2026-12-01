package com.ryaanime.app.data.network

import com.ryaanime.app.data.model.AnimeDetailResponse
import com.ryaanime.app.data.model.AnimeListResponse
import com.ryaanime.app.data.model.StreamResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface RyaAnimeApiService {
    @GET("api/home")
    suspend fun getHome(): AnimeListResponse

    @GET("api/search")
    suspend fun searchAnime(@Query("q") query: String): AnimeListResponse

    @GET("api/genre/{slug}")
    suspend fun getByGenre(@Path("slug") slug: String): AnimeListResponse

    @GET("api/schedule")
    suspend fun getSchedule(): AnimeListResponse

    @GET("api/detail/{slug}")
    suspend fun getDetail(@Path("slug") slug: String): AnimeDetailResponse

    @GET("api/stream")
    suspend fun getStream(@Query("playUrl") playUrl: String): StreamResponse
}

object ApiClient {
    var baseUrl: String = "http://191.222.39.226:30001/"
        private set

    private var serviceInstance: RyaAnimeApiService? = null

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    fun updateBaseUrl(newUrl: String) {
        val normalized = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        if (normalized != baseUrl) {
            baseUrl = normalized
            serviceInstance = null
        }
    }

    val api: RyaAnimeApiService
        get() {
            val current = serviceInstance
            if (current != null) return current
            val created = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(RyaAnimeApiService::class.java)
            serviceInstance = created
            return created
        }
}
