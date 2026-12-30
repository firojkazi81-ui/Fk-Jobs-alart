package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class JobAlertRepository(private val dao: JobAlertDao) {
    val allJobs: Flow<List<JobAlertEntity>> = dao.observeAllJobs()

    val preferences: Flow<AlertPreferenceEntity> = dao.observePreferences()
        .map { it ?: AlertPreferenceEntity() }

    suspend fun ensureSeeded() {
        if (dao.countJobs() == 0) {
            dao.insertAll(SampleJobs.initialAlerts())
            dao.upsertPreferences(AlertPreferenceEntity())
        }
    }

    suspend fun toggleBookmark(job: JobAlertEntity) {
        dao.setBookmarked(job.id, !job.isBookmarked)
    }

    suspend fun toggleApplied(job: JobAlertEntity) {
        dao.setApplied(job.id, !job.isApplied)
    }

    suspend fun markAsRead(id: Int) {
        dao.markAsRead(id)
    }

    suspend fun markAllAsRead() {
        dao.markAllAsRead()
    }

    suspend fun addCustomAlert(job: JobAlertEntity): Long {
        return dao.insertJob(job)
    }

    suspend fun deleteJob(id: Int) {
        dao.deleteJobById(id)
    }

    suspend fun resetSampleAlerts() {
        dao.deleteNonCustomJobs()
        dao.insertAll(SampleJobs.initialAlerts())
    }

    suspend fun updatePreferences(prefs: AlertPreferenceEntity) {
        dao.upsertPreferences(prefs)
    }
}
