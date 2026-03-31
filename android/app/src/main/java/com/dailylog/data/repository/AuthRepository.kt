package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.LoginReq
import com.dailylog.data.remote.dto.LoginRes
import com.dailylog.data.remote.dto.OnboardingReq
import com.dailylog.data.remote.dto.RegisterReq
import com.dailylog.data.remote.dto.RegisterRes
import com.dailylog.data.remote.dto.toLoginRes
import com.dailylog.data.remote.dto.toRegisterRes
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.requireSuccess

class AuthRepository(
    private val api: ApiService,
    private val sessionRepository: SessionRepository,
) {
    suspend fun login(username: String, password: String): LoginRes {
        val res = api.login(LoginReq(username, password)).requireData().toLoginRes()
        persistAuthSession(
            userId = res.userId,
            token = res.accessToken,
            refreshToken = res.refreshToken,
            nickname = res.nickname,
            onboardingDone = res.onboardingDone,
        )
        return res
    }

    suspend fun register(req: RegisterReq): RegisterRes {
        val res = api.register(req).requireData().toRegisterRes()
        persistAuthSession(
            userId = res.userId,
            token = res.accessToken,
            refreshToken = res.refreshToken,
            nickname = res.nickname,
            onboardingDone = false,
        )
        return res
    }

    suspend fun submitOnboarding(purposes: List<String>, interests: List<String>) {
        api.onboarding(OnboardingReq(purposeCodeIds = purposes, interestCodeIds = interests)).requireSuccess()
        sessionRepository.setOnboardingDone(true)
    }

    suspend fun logout() {
        try {
            api.logout().requireSuccess()
        } finally {
            sessionRepository.clearSession()
        }
    }

    private fun persistAuthSession(
        userId: String,
        token: String,
        refreshToken: String?,
        nickname: String,
        onboardingDone: Boolean,
    ) {
        sessionRepository.saveSession(userId, token, refreshToken)
        sessionRepository.saveProfile(nickname)
        sessionRepository.setOnboardingDone(onboardingDone)
        sessionRepository.refreshApiClient()
    }
}
