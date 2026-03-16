package com.dailylog.auth.domain.repository

import com.dailylog.auth.domain.model.UserPurpose
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

interface UserPurposeRepository : JpaRepository<UserPurpose, Long> {
    fun findByUserId(userId: UUID): List<UserPurpose>

    @Modifying
    @Transactional
    @Query("DELETE FROM UserPurpose up WHERE up.userId = :userId")
    fun deleteByUserId(@Param("userId") userId: UUID)
}

