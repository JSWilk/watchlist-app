package de.wilk.watchlist.data.network

import de.wilk.watchlist.data.UserSession
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitClient {

    // LAN-IP des Proxmox-Containers mit der Watchlist-App (nginx/Frontend auf Port 80,
    // das /api/ an das Backend weiterreicht). Falls sich die IP aendert (DHCP-Wechsel),
    // hier anpassen (per "ip a" im Container pruefen) - am besten eine feste IP im Router
    // reservieren.
    private const val BASE_URL = "http://192.168.178.37/"

    private val json = Json { ignoreUnknownKeys = true }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val userIdInterceptor = Interceptor { chain ->
        val original = chain.request()
        val userId = UserSession.userId
        val request = if (userId != null) {
            original.newBuilder().header("X-User-Id", userId.toString()).build()
        } else {
            original
        }
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(userIdInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    val apiService: WatchlistApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(WatchlistApiService::class.java)
    }
}
