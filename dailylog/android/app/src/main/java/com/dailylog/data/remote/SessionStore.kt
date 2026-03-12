package com.dailylog.data.remote

import android.content.Context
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

    fun token(): String?         = prefs.getString(KEY_TOKEN, null)
    fun userId(): String?        = prefs.getString(KEY_USER_ID, null)
    fun email(): String?         = prefs.getString(KEY_EMAIL, null)
    fun nickname(): String?      = prefs.getString(KEY_NICKNAME, null)
    fun ageGroup(): String?      = prefs.getString(KEY_AGE_GROUP, null)
    fun onboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    fun fcmToken(): String?       = prefs.getString(KEY_FCM_TOKEN, null)

    fun saveSession(userId: String, token: String) {
        prefs.edit().putString(KEY_USER_ID, userId).putString(KEY_TOKEN, token).apply()
    }

    fun saveProfile(email: String, nickname: String, ageGroup: String) {
        prefs.edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_NICKNAME, nickname)
            .putString(KEY_AGE_GROUP, ageGroup)
            .apply()
    }

    fun setOnboardingDone(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun saveFcmToken(token: String) {
        prefs.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN           = "token"
        private const val KEY_USER_ID         = "user_id"
        private const val KEY_EMAIL           = "email"
        private const val KEY_NICKNAME        = "nickname"
        private const val KEY_AGE_GROUP       = "age_group"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_FCM_TOKEN       = "fcm_token"
    }
}
