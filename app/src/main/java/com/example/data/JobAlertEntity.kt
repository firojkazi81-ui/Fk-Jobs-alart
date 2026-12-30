package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class JobCategory(
    val key: String,
    val labelMr: String,
    val labelEn: String
) {
    GOVT("GOVT", "सरकारी", "Govt / MPSC"),
    BANKING("BANKING", "बँकिंग", "Banking"),
    RAILWAY("RAILWAY", "रेल्वे", "Railway"),
    POLICE("POLICE", "पोलिस व संरक्षण", "Police & Defence"),
    TECH("TECH", "तांत्रिक / IT", "Tech & IT"),
    EDUCATION("EDUCATION", "शिक्षण", "Education");

    companion object {
        fun fromKey(key: String): JobCategory =
            entries.firstOrNull { it.key == key } ?: GOVT
    }
}

@Entity(tableName = "job_alerts")
data class JobAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleMr: String,
    val titleEn: String,
    val organization: String,
    val categoryKey: String,
    val vacancies: String,
    val qualification: String,
    val location: String,
    val salary: String,
    val ageLimit: String,
    val applicationFee: String,
    val postedDateLabel: String,
    val lastDateLabel: String,
    val daysRemaining: Int,
    val selectionProcess: String,
    val documentsRequired: String,
    val officialUrl: String,
    val summaryNotes: String,
    val isBookmarked: Boolean = false,
    val isApplied: Boolean = false,
    val isRead: Boolean = false,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val category: JobCategory
        get() = JobCategory.fromKey(categoryKey)

    val isClosingSoon: Boolean
        get() = daysRemaining in 0..5

    val isNew: Boolean
        get() = !isRead
}

@Entity(tableName = "alert_preferences")
data class AlertPreferenceEntity(
    @PrimaryKey val id: Int = 1,
    val govtEnabled: Boolean = true,
    val bankingEnabled: Boolean = true,
    val railwayEnabled: Boolean = true,
    val policeEnabled: Boolean = true,
    val techEnabled: Boolean = true,
    val educationEnabled: Boolean = true,
    val deadlineReminderEnabled: Boolean = true,
    val showEnglishSubtitles: Boolean = true
) {
    fun isCategoryEnabled(category: JobCategory): Boolean = when (category) {
        JobCategory.GOVT -> govtEnabled
        JobCategory.BANKING -> bankingEnabled
        JobCategory.RAILWAY -> railwayEnabled
        JobCategory.POLICE -> policeEnabled
        JobCategory.TECH -> techEnabled
        JobCategory.EDUCATION -> educationEnabled
    }
}
