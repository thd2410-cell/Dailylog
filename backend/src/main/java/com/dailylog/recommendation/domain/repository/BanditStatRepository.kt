package com.dailylog.recommendation.domain.repository

import com.dailylog.recommendation.domain.model.BanditStat
import org.springframework.data.jpa.repository.JpaRepository

interface BanditStatRepository : JpaRepository<BanditStat, Long> {
    fun findBySelectedAxisAndActivityId(selectedAxis: String, activityId: Int): BanditStat?
    fun findBySelectedAxis(selectedAxis: String): List<BanditStat>
}

