package com.justunfold.bmitracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val profileId: String = UUID.randomUUID().toString(),
    val name: String,
    val gender: String,
    val birthDateInMillis: Long,
    val heightCm: Double,
    val createdAt: Long = System.currentTimeMillis()
)