package com.justunfold.bmitracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.justunfold.bmitracker.data.local.dao.UserProfileDao
import com.justunfold.bmitracker.data.local.entity.UserProfileEntity

@Database(
    entities = [UserProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
}