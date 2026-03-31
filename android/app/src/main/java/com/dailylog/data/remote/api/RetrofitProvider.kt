package com.dailylog.data.remote.api

import android.content.Context
import com.dailylog.BuildConfig
import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.dto.ReissueReq
import com.dailylog.data.remote.dto.ReissueRes
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.toReissueRes
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.module.kotlin.KotlinFeature
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.jackson.JacksonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitProvider {
    @Volatile private var api: ApiService? = null
    private val refreshLock = Any()
    private const val HEADER_NO_AUTH = "X-No-Auth"

    fun get(context: Context): ApiService {
        return api ?: synchronized(this) {
            api ?: build(context.applicationContext).also { api = it }
        }
    }

    fun invalidate() {
        synchronized(this) { api = null }
    }

    private fun build(context: Context): ApiService {
        val sessionStore = SessionStore(context)
        val mapper = createMapper()

        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            if (originalRequest.header(HEADER_NO_AUTH) == "true") {
                return@Interceptor chain.proceed(
                    originalRequest.newBuilder()
                        .removeHeader(HEADER_NO_AUTH)
                        .build()
                )
            }

            val token = sessionStore.token()
            val request = originalRequest.newBuilder().apply {
                token?.takeIf { it.isNotBlank() }?.let { header("Authorization", "Bearer $it") }
            }.build()
            chain.proceed(request)
        }

        val tokenAuthenticator = Authenticator { _: Route?, response: Response ->
            reissueRequestIfPossible(context, sessionStore, mapper, response)
        }

        val okHttp = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(createLoggingInterceptor())
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttp)
            .addConverterFactory(JacksonConverterFactory.create(mapper))
            .build()
            .create(ApiService::class.java)
    }

    private fun reissueRequestIfPossible(
        context: Context,
        sessionStore: SessionStore,
        mapper: ObjectMapper,
        response: Response,
    ): Request? {
        if (response.request.header(HEADER_NO_AUTH) == "true") return null
        if (responseCount(response) >= 2) return null

        synchronized(refreshLock) {
            val latestToken = sessionStore.token()
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            if (!latestToken.isNullOrBlank() && latestToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestToken")
                    .build()
            }

            val refreshToken = sessionStore.refreshToken()
            if (refreshToken.isNullOrBlank()) {
                sessionStore.clear()
                invalidate()
                return null
            }

            val reissued = runCatching {
                reissueTokens(context, mapper, refreshToken)
            }.getOrNull() ?: run {
                sessionStore.clear()
                invalidate()
                return null
            }

            sessionStore.saveTokens(
                token = reissued.accessToken,
                refreshToken = reissued.refreshToken ?: refreshToken,
            )
            invalidate()

            return response.request.newBuilder()
                .header("Authorization", "Bearer ${reissued.accessToken}")
                .build()
        }
    }

    private fun reissueTokens(
        context: Context,
        mapper: ObjectMapper,
        refreshToken: String,
    ): ReissueRes = runBlocking {
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(createLoggingInterceptor())
            .build()

        val refreshApi = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(refreshClient)
            .addConverterFactory(JacksonConverterFactory.create(mapper))
            .build()
            .create(ApiService::class.java)

        refreshApi.reissue(ReissueReq(refreshToken))
            .requireData()
            .toReissueRes()
    }

    private fun createMapper(): ObjectMapper = jacksonObjectMapper()
        .registerModule(
            KotlinModule.Builder()
                .configure(KotlinFeature.NullIsSameAsDefault, true)
                .build()
        )
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

    private fun createLoggingInterceptor() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
        else HttpLoggingInterceptor.Level.NONE
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var priorResponse = response.priorResponse
        while (priorResponse != null) {
            count += 1
            priorResponse = priorResponse.priorResponse
        }
        return count
    }
}
