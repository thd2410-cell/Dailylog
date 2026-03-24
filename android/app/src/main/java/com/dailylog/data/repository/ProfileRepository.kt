package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.ChangePasswordReq
import com.dailylog.data.remote.dto.ProfileRes
import com.dailylog.data.remote.dto.ProfileUpdateReq
import com.dailylog.data.remote.dto.toProfileRes
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.requireSuccess

class ProfileRepository(
    private val api: ApiService,
    private val sessionRepository: SessionRepository,
) {
    suspend fun getProfile(): ProfileRes = api.getProfile().requireData().toProfileRes()

    suspend fun updateProfile(
        nickname: String?,
        gender: String?,
        job: String?,
        region: String?,
    ): ProfileRes {
        api.updateProfile(
            ProfileUpdateReq(
                nickname = nickname,
                gender = gender,
                job = job,
                region = region,
            )
        ).requireSuccess()
        val profile = api.getProfile().requireData().toProfileRes()
        sessionRepository.saveProfile(profile.nickname)
        return profile
    }

    suspend fun changePassword(current: String, new: String) {
        api.changePassword(ChangePasswordReq(current, new)).requireSuccess()
    }

    suspend fun deleteAccount() {
        api.deleteAccount().requireSuccess()
        sessionRepository.clearSession()
    }
}
