package com.justunfold.bmitracker.data.repository

import com.justunfold.bmitracker.data.local.dao.UserProfileDao
import com.justunfold.bmitracker.data.local.dao.WeightLogDao
import com.justunfold.bmitracker.data.local.entity.UserProfileEntity
import com.justunfold.bmitracker.data.local.entity.WeightLogEntity
import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.domain.model.WeightHistoryPoint
import com.justunfold.bmitracker.domain.repository.UserProfileRepository
import com.justunfold.bmitracker.utils.Gender
import com.justunfold.bmitracker.utils.UnitConverter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class UserProfileRepositoryImpl(
    private val profileDao: UserProfileDao,
    private val weightLogDao: WeightLogDao
) : UserProfileRepository {

    private val _activeProfileId = MutableStateFlow<String?>(null)

    override fun getActiveProfileId(): Flow<String?> = _activeProfileId

    override suspend fun setActiveProfileId(profileId: String) {
        _activeProfileId.value = profileId
    }

    override suspend fun saveUserProfile(profile: UserProfile) {
        val entity = UserProfileEntity(
            profileId = profile.id,
            name = profile.name,
            gender = profile.gender.name,
            birthDateInMillis = profile.birthDateInMillis,
            heightCm = profile.heightCm
        )
        profileDao.insertProfile(entity)

        val initialLog = WeightLogEntity(
            profileOwnerId = profile.id,
            weightKg = profile.currentWeightKg,
            bmiValue = profile.currentBmi
        )
        weightLogDao.insertLog(initialLog)

        _activeProfileId.value = profile.id
    }

    override fun getUserProfiles(): Flow<List<UserProfile>> {
        return profileDao.getAllProfiles().map { entities ->
            entities.map { entity ->
                UserProfile(
                    id = entity.profileId,
                    name = entity.name,
                    gender = Gender.valueOf(entity.gender),
                    birthDateInMillis = entity.birthDateInMillis,
                    heightCm = entity.heightCm,
                    currentWeightKg = 70.0,
                    currentBmi = UnitConverter.calculateBmi(70.0, entity.heightCm)
                )
            }
        }
    }

    override suspend fun getProfileById(profileId: String): UserProfile? = null

    override suspend fun updateHeightAndWeight(
        profileId: String,
        newHeightCm: Double,
        newWeightKg: Double
    ) {
        var targetProfileId = profileId
        if (targetProfileId.isBlank()) {
            val defaultProfileId = UUID.randomUUID().toString()
            val defaultEntity = UserProfileEntity(
                profileId = defaultProfileId,
                name = "User",
                gender = Gender.MALE.name,
                birthDateInMillis = System.currentTimeMillis(),
                heightCm = newHeightCm
            )
            profileDao.insertProfile(defaultEntity)
            targetProfileId = defaultProfileId
        } else {
            profileDao.updateHeight(targetProfileId, newHeightCm)
        }

        val bmi = UnitConverter.calculateBmi(newWeightKg, newHeightCm)
        val log = WeightLogEntity(
            profileOwnerId = targetProfileId,
            weightKg = newWeightKg,
            bmiValue = bmi
        )
        weightLogDao.insertLog(log)
    }

    override fun get7DayWeightHistory(profileId: String): Flow<List<WeightHistoryPoint>> {
        return weightLogDao.get7DayLogs(profileId).map { logs ->
            logs.map { log ->
                WeightHistoryPoint(
                    id = log.logId,
                    weightKg = log.weightKg,
                    bmiValue = log.bmiValue,
                    timestamp = log.loggedAt
                )
            }.reversed()
        }
    }
}