package com.dailylog.data.remote

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionStore(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "dailylog_secure_prefs",
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    init {
        syncState()
    }

    fun token(): String?          = prefs.getString(KEY_TOKEN, null)
    fun refreshToken(): String?   = prefs.getString(KEY_REFRESH_TOKEN, null)
    fun userId(): String?         = prefs.getString(KEY_USER_ID, null)
    fun nickname(): String?       = prefs.getString(KEY_NICKNAME, null)
    fun onboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    fun fcmToken(): String?       = prefs.getString(KEY_FCM_TOKEN, null)

    fun saveSession(userId: String, token: String, refreshToken: String? = null) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_TOKEN, token)
            .apply {
                if (refreshToken != null) {
                    putString(KEY_REFRESH_TOKEN, refreshToken)
                }
            }
            .apply()
        syncState()
    }

    fun saveTokens(token: String, refreshToken: String? = null) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .apply {
                if (refreshToken != null) {
                    putString(KEY_REFRESH_TOKEN, refreshToken)
                }
            }
            .apply()
        syncState()
    }

    fun saveProfile(nickname: String) {
        prefs.edit().putString(KEY_NICKNAME, nickname).apply()
    }

    fun setOnboardingDone(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun saveFcmToken(token: String) {
        prefs.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
        syncState()
    }

    fun tokenFlow(): StateFlow<String?> = tokenState.asStateFlow()

    private fun syncState() {
        tokenState.value = token()
    }

    companion object {
        private val tokenState = MutableStateFlow<String?>(null)
        private const val KEY_TOKEN           = "token"
        private const val KEY_REFRESH_TOKEN   = "refresh_token"
        private const val KEY_USER_ID         = "user_id"
        private const val KEY_NICKNAME        = "nickname"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_FCM_TOKEN       = "fcm_token"
    }
}
