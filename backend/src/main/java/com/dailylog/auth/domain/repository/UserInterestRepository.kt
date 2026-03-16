package com.dailylog.auth.domain.repository

import com.dailylog.auth.domain.model.UserInterest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

interface UserInterestRepository : JpaRepository<UserInterest, Long> {
    fun findByUserId(userId: UUID): List<UserInterest>

    @Modifying
    @Transactional
    @Query("DELETE FROM UserInterest ui WHERE ui.userId = :userId")
    fun deleteByUserId(@Param("userId") userId: UUID)
}

