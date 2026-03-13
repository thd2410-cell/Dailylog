package com.dailylog.diary.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "diary_photo")
class DiaryPhoto(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val photoId: Long = 0,
    @Column(nullable = false)
    val diaryId: Long,
    @Column(nullable = false)
    var imageUrl: String,
    var displayOrder: Int = 0,
    val uploadedAt: OffsetDateTime = OffsetDateTime.now(),
    var width: Int? = null,
    var height: Int? = null,
    var fileSize: Long? = null,
)

