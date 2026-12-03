package com.example.data

import com.example.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*

object SupabaseClient {
    private val supabaseUrl: String
        get() = try {
            val url = BuildConfig.SUPABASE_URL
            if (url.isBlank() || url.contains("your-supabase-project") || url.contains("your-project.supabase.co")) "https://ysdxnqictecfjvwuppuz.supabase.co" else url
        } catch (e: Exception) {
            "https://ysdxnqictecfjvwuppuz.supabase.co"
        }

    private val supabaseAnonKey: String
        get() = try {
            val key = BuildConfig.SUPABASE_ANON_KEY
            val pubKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
            when {
                !pubKey.isBlank() && pubKey.startsWith("sb_publishable_") -> pubKey
                !key.isBlank() && key.startsWith("eyJ") -> key
                else -> throw IllegalStateException("Valid Supabase public API key is missing")
            }
        } catch (e: Exception) {
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        }

    var authToken: String? = null

    private val client: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("apikey", supabaseAnonKey)
                    .header("Content-Type", "application/json")
                
                val token = authToken
                if (!token.isNullOrBlank()) {
                    requestBuilder.header("Authorization", "Bearer $token")
                } else {
                    // No user session token before login; apikey header is sufficient.
                }
                chain.proceed(requestBuilder.build())
            }
            .build()
    }

    private val retrofit: Retrofit by lazy {
        val baseUrl = if (supabaseUrl.endsWith("/")) supabaseUrl else "$supabaseUrl/"
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
    }

    val api: SupabaseApiService by lazy {
        retrofit.create(SupabaseApiService::class.java)
    }
}

interface SupabaseApiService {
    @GET("rest/v1/signals")
    suspend fun getSignals(
        @Query("status") status: String = "eq.active",
        @Query("order") order: String = "created_at.desc"
    ): List<Signal>

    @GET("rest/v1/app_settings")
    suspend fun getAppSettings(
        @Query("id") id: String = "eq.1"
    ): List<AppSettings>

    @POST("auth/v1/signup")
    suspend fun signUp(@Body body: Map<String, String>): AuthResponse

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body body: Map<String, String>): AuthResponse

    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Query("id") id: String
    ): List<UserProfile>
}
