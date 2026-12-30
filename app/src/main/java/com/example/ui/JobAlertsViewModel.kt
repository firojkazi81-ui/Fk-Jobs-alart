package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlertPreferenceEntity
import com.example.data.AppDatabase
import com.example.data.JobAlertEntity
import com.example.data.JobAlertRepository
import com.example.data.JobCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    HOME, SAVED, ALERTS
}

enum class SavedSubTab {
    BOOKMARKED, APPLIED
}

data class JobAlertsUiState(
    val allJobs: List<JobAlertEntity> = emptyList(),
    val filteredJobs: List<JobAlertEntity> = emptyList(),
    val bookmarkedJobs: List<JobAlertEntity> = emptyList(),
    val appliedJobs: List<JobAlertEntity> = emptyList(),
    val preferences: AlertPreferenceEntity = AlertPreferenceEntity(),
    val selectedCategory: JobCategory? = null,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val currentTab: AppTab = AppTab.HOME,
    val savedSubTab: SavedSubTab = SavedSubTab.BOOKMARKED,
    val selectedJobId: Int? = null,
    val showAddSheet: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = true,
    val statusMessage: String? = null
) {
    val unreadCount: Int
        get() = allJobs.count { !it.isRead }

    val closingSoonCount: Int
        get() = allJobs.count { it.isClosingSoon }

    val selectedJob: JobAlertEntity?
        get() = selectedJobId?.let { id -> allJobs.firstOrNull { it.id == id } }
}

private data class FilterInputs(
    val selectedCategory: JobCategory?,
    val searchQuery: String,
    val isSearchActive: Boolean,
    val currentTab: AppTab,
    val savedSubTab: SavedSubTab,
    val selectedJobId: Int?,
    val showAddSheet: Boolean,
    val isRefreshing: Boolean,
    val statusMessage: String?
)

class JobAlertsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: JobAlertRepository = JobAlertRepository(
        AppDatabase.getInstance(application).jobAlertDao()
    )

    private val localUi = MutableStateFlow(
        FilterInputs(
            selectedCategory = null,
            searchQuery = "",
            isSearchActive = false,
            currentTab = AppTab.HOME,
            savedSubTab = SavedSubTab.BOOKMARKED,
            selectedJobId = null,
            showAddSheet = false,
            isRefreshing = false,
            statusMessage = null
        )
    )

    val uiState: StateFlow<JobAlertsUiState> = combine(
        repository.allJobs,
        repository.preferences,
        localUi
    ) { jobs, prefs, ui ->
        val query = ui.searchQuery.trim().lowercase()
        val filtered = jobs.filter { job ->
            val matchesCategory = ui.selectedCategory == null || job.category == ui.selectedCategory
            val matchesQuery = query.isEmpty() ||
                job.titleMr.lowercase().contains(query) ||
                job.titleEn.lowercase().contains(query) ||
                job.organization.lowercase().contains(query) ||
                job.location.lowercase().contains(query) ||
                job.qualification.lowercase().contains(query) ||
                job.category.labelMr.lowercase().contains(query) ||
                job.category.labelEn.lowercase().contains(query)
            matchesCategory && matchesQuery
        }

        JobAlertsUiState(
            allJobs = jobs,
            filteredJobs = filtered,
            bookmarkedJobs = jobs.filter { it.isBookmarked },
            appliedJobs = jobs.filter { it.isApplied },
            preferences = prefs,
            selectedCategory = ui.selectedCategory,
            searchQuery = ui.searchQuery,
            isSearchActive = ui.isSearchActive,
            currentTab = ui.currentTab,
            savedSubTab = ui.savedSubTab,
            selectedJobId = ui.selectedJobId,
            showAddSheet = ui.showAddSheet,
            isRefreshing = ui.isRefreshing,
            isLoading = false,
            statusMessage = ui.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JobAlertsUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        localUi.update { it.copy(currentTab = tab, selectedJobId = null) }
    }

    fun selectSavedSubTab(subTab: SavedSubTab) {
        localUi.update { it.copy(savedSubTab = subTab) }
    }

    fun selectCategory(category: JobCategory?) {
        localUi.update {
            it.copy(selectedCategory = if (it.selectedCategory == category) null else category)
        }
    }

    fun toggleSearchActive() {
        localUi.update {
            val next = !it.isSearchActive
            it.copy(isSearchActive = next, searchQuery = if (!next) "" else it.searchQuery)
        }
    }

    fun onSearchQueryChanged(query: String) {
        localUi.update { it.copy(searchQuery = query) }
    }

    fun openJobDetail(job: JobAlertEntity) {
        localUi.update { it.copy(selectedJobId = job.id) }
        if (!job.isRead) {
            viewModelScope.launch {
                repository.markAsRead(job.id)
            }
        }
    }

    fun closeJobDetail() {
        localUi.update { it.copy(selectedJobId = null) }
    }

    fun toggleBookmark(job: JobAlertEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(job)
            val msg = if (job.isBookmarked) "जतन यादीतून काढले" else "जतन यादीत जोडले"
            localUi.update { it.copy(statusMessage = msg) }
        }
    }

    fun toggleApplied(job: JobAlertEntity) {
        viewModelScope.launch {
            repository.toggleApplied(job)
            val msg = if (job.isApplied) "अर्जाची नोंद काढली" else "अर्ज केला म्हणून नोंदवले"
            localUi.update { it.copy(statusMessage = msg) }
        }
    }

    fun deleteJob(job: JobAlertEntity) {
        viewModelScope.launch {
            repository.deleteJob(job.id)
            localUi.update {
                it.copy(
                    selectedJobId = if (it.selectedJobId == job.id) null else it.selectedJobId,
                    statusMessage = "जॉब अलर्ट काढून टाकला"
                )
            }
        }
    }

    fun showAddSheet(show: Boolean) {
        localUi.update { it.copy(showAddSheet = show) }
    }

    fun addCustomAlert(
        title: String,
        organization: String,
        category: JobCategory,
        vacancies: String,
        qualification: String,
        location: String,
        salary: String,
        lastDateLabel: String,
        notes: String
    ) {
        val cleanTitle = title.trim()
        val cleanOrg = organization.trim()
        if (cleanTitle.isEmpty() || cleanOrg.isEmpty()) return

        viewModelScope.launch {
            val newJob = JobAlertEntity(
                titleMr = cleanTitle,
                titleEn = category.labelEn,
                organization = cleanOrg,
                categoryKey = category.key,
                vacancies = vacancies.trim().ifEmpty { "तपशील पाहा" },
                qualification = qualification.trim().ifEmpty { "पदानुसार पात्रता" },
                location = location.trim().ifEmpty { "महाराष्ट्र" },
                salary = salary.trim().ifEmpty { "नियमानुसार" },
                ageLimit = "नियमानुसार",
                applicationFee = "अधिकृत जाहिरातीनुसार",
                postedDateLabel = "आज",
                lastDateLabel = lastDateLabel.trim().ifEmpty { "लवकरच जाहीर" },
                daysRemaining = 7,
                selectionProcess = "लेखी परीक्षा / मुलाखत (नियमानुसार)",
                documentsRequired = "आधार कार्ड • शैक्षणिक प्रमाणपत्रे • पासपोर्ट फोटो",
                officialUrl = "",
                summaryNotes = notes.trim().ifEmpty { "वैयक्तिक जतन केलेला जॉब अलर्ट." },
                isBookmarked = true,
                isApplied = false,
                isRead = false,
                isCustom = true,
                createdAt = System.currentTimeMillis()
            )
            repository.addCustomAlert(newJob)
            localUi.update {
                it.copy(
                    showAddSheet = false,
                    statusMessage = "नवीन जॉब अलर्ट जतन झाला"
                )
            }
        }
    }

    fun refreshFeed() {
        if (localUi.value.isRefreshing) return
        viewModelScope.launch {
            localUi.update { it.copy(isRefreshing = true) }
            delay(600)
            repository.ensureSeeded()
            localUi.update {
                it.copy(
                    isRefreshing = false,
                    statusMessage = "सर्व जॉब अपडेट्स अद्ययावत आहेत"
                )
            }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            repository.markAllAsRead()
            localUi.update { it.copy(statusMessage = "सर्व अपडेट्स वाचलेले म्हणून चिन्हांकित केले") }
        }
    }

    fun resetSamples() {
        viewModelScope.launch {
            repository.resetSampleAlerts()
            localUi.update { it.copy(statusMessage = "नमुना अपडेट्स पुन्हा लोड केले") }
        }
    }

    fun updateCategoryPreference(category: JobCategory, enabled: Boolean) {
        val current = uiState.value.preferences
        val updated = when (category) {
            JobCategory.GOVT -> current.copy(govtEnabled = enabled)
            JobCategory.BANKING -> current.copy(bankingEnabled = enabled)
            JobCategory.RAILWAY -> current.copy(railwayEnabled = enabled)
            JobCategory.POLICE -> current.copy(policeEnabled = enabled)
            JobCategory.TECH -> current.copy(techEnabled = enabled)
            JobCategory.EDUCATION -> current.copy(educationEnabled = enabled)
        }
        viewModelScope.launch {
            repository.updatePreferences(updated)
        }
    }

    fun updateDeadlineReminder(enabled: Boolean) {
        val updated = uiState.value.preferences.copy(deadlineReminderEnabled = enabled)
        viewModelScope.launch {
            repository.updatePreferences(updated)
        }
    }

    fun updateShowEnglishSubtitles(enabled: Boolean) {
        val updated = uiState.value.preferences.copy(showEnglishSubtitles = enabled)
        viewModelScope.launch {
            repository.updatePreferences(updated)
        }
    }

    fun consumeStatusMessage() {
        localUi.update { it.copy(statusMessage = null) }
    }
}
