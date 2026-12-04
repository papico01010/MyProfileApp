package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Profile 테이블에 데이터를 조회·저장·삭제하는 DAO 인터페이스입니다.
 */
@Dao
interface ProfileDao {

    // 저장된 프로필을 실시간(Flow)으로 읽어옵니다. 저장된 값이 없으면 null을 전달합니다.
    @Query("SELECT * FROM Profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<Profile?>

    // 프로필을 저장하거나, 이미 같은 id(1)가 있으면 새 내용으로 덮어씁니다(수정).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: Profile)

    // Profile 테이블에 저장된 프로필을 모두 삭제합니다.
    @Query("DELETE FROM Profile")
    suspend fun deleteAllProfiles()
}
