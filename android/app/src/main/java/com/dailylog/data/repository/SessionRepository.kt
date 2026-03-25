package com.dailylog.data.repository

import com.dailylog.data.remote.SessionStore
import com.dailylog.data.remote.api.RetrofitProvider
import kotlinx.coroutines.flow.StateFlow

class SessionRepository(
    private val sessionStore: SessionStore,
) {
    fun token(): String? = sessionStore.token()
    fun tokenFlow(): StateFlow<String?> = sessionStore.tokenFlow()

    fun userId(): String? = sessionStore.userId()

    fun nickname(): String? = sessionStore.nickname()

    fun onboardingDone(): Boolean = sessionStore.onboardingDone()

    fun fcmToken(): String? = sessionStore.fcmToken()

    fun saveSession(userId: String, token: String) {
        sessionStore.saveSession(userId, token)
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
