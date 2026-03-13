package com.dailylog.auth.domain.repository

import com.dailylog.auth.domain.model.CommonCode
import org.springframework.data.jpa.repository.JpaRepository

interface CommonCodeRepository : JpaRepository<CommonCode, String> {
    fun findByGroupCode(groupCode: String): List<CommonCode>
}

