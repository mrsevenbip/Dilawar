package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_profile WHERE id = 0 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 0 LIMIT 1")
    suspend fun getProfileSync(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    @Query("SELECT * FROM completed_days")
    fun getCompletedDays(): Flow<List<CompletedDay>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedDay(day: CompletedDay)

    @Query("DELETE FROM completed_days")
    suspend fun clearCompletedDays()
    
    @Query("DELETE FROM completed_days WHERE day = :day")
    suspend fun deleteCompletedDay(day: Int)
}
