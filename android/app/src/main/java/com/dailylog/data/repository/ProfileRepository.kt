package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.ChangePasswordReq
import com.dailylog.data.remote.dto.ProfileRes
import com.dailylog.data.remote.dto.ProfileUpdateReq

class ProfileRepository(
    private val api: ApiService,
    private val sessionRepository: SessionRepository,
) {
    suspend fun getProfile(): ProfileRes = api.getProfile()

    suspend fun updateProfile(
        nickname: String?,
        gender: String?,
        name: String?,
        job: String?,
        region: String?,
    ): ProfileRes {
        val profile = api.updateProfile(
            ProfileUpdateReq(
                nickname = nickname,
                gender = gender,
                name = name,
                job = job,
                region = region,
            )
        )
        sessionRepository.saveProfile(profile.nickname)
        return profile
    }

    suspend fun changePassword(current: String, new: String) {
        api.changePassword(ChangePasswordReq(current, new))
    }

    suspend fun deleteAccount() {
        api.deleteAccount()
        sessionRepository.clearSession()
    }
}
