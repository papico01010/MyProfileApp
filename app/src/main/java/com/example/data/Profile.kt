package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Database의 "Profile" 테이블 구조를 정의하는 Entity 클래스입니다.
 * 앱에서는 한 명의 프로필만 관리하므로 기본 키(id)를 1로 고정해 사용합니다.
 */
@Entity(tableName = "Profile")
data class Profile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val department: String,
    val interests: String,
    val dream: String
)
