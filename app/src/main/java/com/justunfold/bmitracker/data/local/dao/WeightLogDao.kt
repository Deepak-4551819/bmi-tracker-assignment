package com.justunfold.bmitracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.justunfold.bmitracker.data.local.entity.WeightLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WeightLogEntity)

    @Query("SELECT * FROM weight_logs WHERE profileOwnerId = :profileId ORDER BY loggedAt DESC")
    fun getLogsForProfile(profileId: String): Flow<List<WeightLogEntity>>

    @Query("SELECT * FROM weight_logs WHERE profileOwnerId = :profileId ORDER BY loggedAt DESC LIMIT 7")
    fun get7DayLogs(profileId: String): Flow<List<WeightLogEntity>>
}