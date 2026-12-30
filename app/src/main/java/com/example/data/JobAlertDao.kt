package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JobAlertDao {
    @Query("SELECT * FROM job_alerts ORDER BY isCustom DESC, createdAt DESC")
    fun observeAllJobs(): Flow<List<JobAlertEntity>>

    @Query("SELECT * FROM job_alerts WHERE id = :id LIMIT 1")
    fun observeJobById(id: Int): Flow<JobAlertEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobAlertEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(jobs: List<JobAlertEntity>)

    @Update
    suspend fun updateJob(job: JobAlertEntity)

    @Query("UPDATE job_alerts SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Int, bookmarked: Boolean)

    @Query("UPDATE job_alerts SET isApplied = :applied WHERE id = :id")
    suspend fun setApplied(id: Int, applied: Boolean)

    @Query("UPDATE job_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE job_alerts SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM job_alerts WHERE id = :id")
    suspend fun deleteJobById(id: Int)

    @Query("DELETE FROM job_alerts WHERE isCustom = 0")
    suspend fun deleteNonCustomJobs()

    @Query("SELECT COUNT(*) FROM job_alerts")
    suspend fun countJobs(): Int

    @Query("SELECT * FROM alert_preferences WHERE id = 1 LIMIT 1")
    fun observePreferences(): Flow<AlertPreferenceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: AlertPreferenceEntity)
}
