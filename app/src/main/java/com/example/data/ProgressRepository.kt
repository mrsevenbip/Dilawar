package com.example.data

import kotlinx.coroutines.flow.Flow

class ProgressRepository(private val progressDao: ProgressDao) {
    val userProfile: Flow<UserProfile?> = progressDao.getUserProfile()
    val completedDays: Flow<List<CompletedDay>> = progressDao.getCompletedDays()

    suspend fun saveProfile(profile: UserProfile) {
        progressDao.insertProfile(profile)
    }

    suspend fun markDayCompleted(day: Int) {
        progressDao.insertCompletedDay(CompletedDay(day = day))
    }

    suspend fun removeCompletedDay(day: Int) {
        progressDao.deleteCompletedDay(day)
    }

    suspend fun resetAllProgress() {
        progressDao.clearCompletedDays()
        // Optionally reset the profile or keep it. Let's provide a way to clear both.
    }
}
