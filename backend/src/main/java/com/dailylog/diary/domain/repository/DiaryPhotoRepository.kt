package com.dailylog.diary.domain.repository

import com.dailylog.diary.domain.model.DiaryPhoto
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

interface DiaryPhotoRepository : JpaRepository<DiaryPhoto, Long> {
    fun findByDiaryIdOrderByDisplayOrder(diaryId: Long): List<DiaryPhoto>

    @Modifying
    @Transactional
    @Query("DELETE FROM DiaryPhoto dp WHERE dp.diaryId = :diaryId")
    fun deleteByDiaryId(@Param("diaryId") diaryId: Long)
}

