package com.justunfold.bmitracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "weight_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["profileId"],
            childColumns = ["profileOwnerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class WeightLogEntity(
    @PrimaryKey val logId: String = UUID.randomUUID().toString(),
    val profileOwnerId: String,
    val weightKg: Double,
    val bmiValue: Double,
    val loggedAt: Long = System.currentTimeMillis()
)