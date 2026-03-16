package com.dailylog.auth.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "common_codes")
class CommonCode(
    @Id
    val codeId: String,
    @Column(nullable = false)
    val groupCode: String,
    @Column(nullable = false)
    val codeName: String,
    val sortOrder: Int? = null,
    var isUse: Boolean = true,
)

