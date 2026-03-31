package com.dailylog.data.repository

import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.RetrofitProvider
import kotlinx.coroutines.flow.StateFlow

class SessionRepository(
    private val sessionStore: SessionStore,
) {
    fun token(): String? = sessionStore.token()
    fun refreshToken(): String? = sessionStore.refreshToken()
    fun tokenFlow(): StateFlow<String?> = sessionStore.tokenFlow()

    fun userId(): String? = sessionStore.userId()

    fun nickname(): String? = sessionStore.nickname()

    fun onboardingDone(): Boolean = sessionStore.onboardingDone()

    fun fcmToken(): String? = sessionStore.fcmToken()

    fun saveSession(userId: String, token: String, refreshToken: String? = null) {
        sessionStore.saveSession(userId, token, refreshToken)
    }

    fun saveTokens(token: String, refreshToken: String? = null) {
        sessionStore.saveTokens(token, refreshToken)
    }

    fun saveProfile(nickname: String) {
        sessionStore.saveProfile(nickname)
    }

    fun setOnboardingDone(done: Boolean) {
        sessionStore.setOnboardingDone(done)
    }

    fun saveFcmToken(token: String) {
        sessionStore.saveFcmToken(token)
    }

    fun clearSession() {
        sessionStore.clear()
        RetrofitProvider.invalidate()
    }

    fun refreshApiClient() {
        RetrofitProvider.invalidate()
    }
}
