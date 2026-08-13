package com.justunfold.bmitracker.domain.repository

import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.domain.model.WeightHistoryPoint
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    suspend fun saveUserProfile(profile: UserProfile)
    fun getUserProfiles(): Flow<List<UserProfile>>
    suspend fun getProfileById(profileId: String): UserProfile?
    suspend fun updateHeightAndWeight(profileId: String, newHeightCm: Double, newWeightKg: Double)
    fun get7DayWeightHistory(profileId: String): Flow<List<WeightHistoryPoint>>
    fun getActiveProfileId(): Flow<String?>
    suspend fun setActiveProfileId(profileId: String)
}