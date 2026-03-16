package com.dailylog.recommendation.domain.repository

import com.dailylog.recommendation.domain.model.ActivityCatalog
import org.springframework.data.jpa.repository.JpaRepository

interface ActivityCatalogRepository : JpaRepository<ActivityCatalog, Int> {
    fun findByTargetAxis(targetAxis: String): List<ActivityCatalog>
}

