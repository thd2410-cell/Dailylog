package com.dailylog.data.remote.api

import android.content.Context
import com.dailylog.BuildConfig
import com.dailylog.data.remote.SessionStore
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinFeature
import com.fasterxml.jackson.module.kotlin.KotlinModule
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.jackson.JacksonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitProvider {
    @Volatile private var api: ApiService? = null

    fun get(context: Context): ApiService {
        return api ?: synchronized(this) {
            api ?: build(context.applicationContext).also { api = it }
        }
    }

    // Fix 3: 싱글톤 인스턴스를 무효화해 토큰 갱신 후 새 인스턴스 생성
    fun invalidate() {
        synchronized(this) { api = null }
    }

    private fun build(context: Context): ApiService {
        val sessionStore = SessionStore(context)

        // Fix 3: 인터셉터에서 매 요청마다 SessionStore에서 최신 토큰을 읽음
        // 싱글톤이어도 토큰 갱신이 반영됨
        val authInterceptor = Interceptor { chain ->
            val token = sessionStore.token()
            val request = chain.request().newBuilder().apply {
                token?.let { addHeader("Authorization", "Bearer $it") }
            }.build()
            chain.proceed(request)
        }

        val unauthorizedInterceptor = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            if (response.code == 401 && !sessionStore.token().isNullOrBlank()) {
                sessionStore.clear()
                invalidate()
            }
            response
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                    else HttpLoggingInterceptor.Level.NONE
        }

        val okHttp = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)  // AI 응답 대기 여유
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(unauthorizedInterceptor)
            .addInterceptor(logging)
            .build()

        val mapper = jacksonObjectMapper()
            .registerModule(
                KotlinModule.Builder()
                    .configure(KotlinFeature.NullIsSameAsDefault, true)
                    .build()
            )
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttp)
            .addConverterFactory(JacksonConverterFactory.create(mapper))
            .build()
            .create(ApiService::class.java)
    }
}
