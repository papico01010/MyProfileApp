package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * ViewModel과 DAO 사이에서 데이터 처리를 중개하는 Repository 클래스입니다.
 */
class ProfileRepository(private val profileDao: ProfileDao) {

    val savedProfile: Flow<Profile?> = profileDao.observeProfile()

    suspend fun saveProfile(profile: Profile) {
        profileDao.saveProfile(profile)
    }

    suspend fun deleteProfile() {
        profileDao.deleteAllProfiles()
    }
}
