package com.justunfold.bmitracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.justunfold.bmitracker.data.local.dao.UserProfileDao
import com.justunfold.bmitracker.data.local.dao.WeightLogDao
import com.justunfold.bmitracker.data.local.entity.UserProfileEntity
import com.justunfold.bmitracker.data.local.entity.WeightLogEntity

@Database(
    entities = [UserProfileEntity::class, WeightLogEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weightLogDao(): WeightLogDao
}