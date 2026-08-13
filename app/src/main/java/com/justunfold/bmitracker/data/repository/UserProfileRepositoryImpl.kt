package com.justunfold.bmitracker.data.repository

import com.justunfold.bmitracker.data.local.dao.UserProfileDao
import com.justunfold.bmitracker.data.local.entity.UserProfileEntity
import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import com.justunfold.bmitracker.utils.Gender
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserProfileRepositoryImpl(
    private val dao: UserProfileDao
) : UserProfileRepository {

    override suspend fun saveUserProfile(profile: UserProfile) {
        val entity = UserProfileEntity(
            profileId = profile.id,
            name = profile.name,
            gender = profile.gender.name,
            birthDateInMillis = profile.birthDateInMillis,
            heightCm = profile.heightCm
        )
        dao.insertProfile(entity)
    }

    override fun getUserProfiles(): Flow<List<UserProfile>> {
        return dao.getAllProfiles().map { entities ->
            entities.map { entity ->
                UserProfile(
                    id = entity.profileId,
                    name = entity.name,
                    gender = Gender.valueOf(entity.gender),
                    birthDateInMillis = entity.birthDateInMillis,
                    heightCm = entity.heightCm,
                    currentWeightKg = 70.0, // Default baseline for onboarding
                    currentBmi = 22.0
                )
            }
        }
    }

    override suspend fun getProfileById(profileId: String): UserProfile? {
        return null // Will be expanded for multi-profile switching
    }
}