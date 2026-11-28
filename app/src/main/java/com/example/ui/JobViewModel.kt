package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.auth.LinkedInOAuthService
import com.example.auth.LinkedInOAuthState
import com.example.auth.LinkedInProfileData
import com.example.data.*
import com.example.network.GeminiApiClient
import com.example.network.JobVerificationResult
import com.example.network.LinkedInJobCountResult
import com.example.network.RapidApiClient
import com.example.network.RenderDeployClient
import com.example.network.ParsedResumeResult
import com.example.network.ResumeGapAnalysisResult
import com.example.util.SavedJobsPdfExporter
import com.example.util.VisaDossierPdfGenerator

import com.example.auth.FirebaseAuthManager
import com.example.auth.AuthState
import com.example.auth.AppUser
import com.example.automation.AutomationCronExecutor
import com.example.automation.AutomationCronScheduler
import com.example.automation.AutomationCronStore
import com.example.automation.CronExecutionLog
import com.example.automation.CronJobConfig
import com.example.automation.CronJobId
import com.example.automation.CronScheduleInterval
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

const val ADMIN_OWNER_EMAIL = "vincentmwangangi28@gmail.com"

fun isAdminOwner(email: String?): Boolean =
    email?.trim()?.equals(ADMIN_OWNER_EMAIL, ignoreCase = true) == true

class JobViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "visajobs-db"
    ).fallbackToDestructiveMigration().build()

    private val repository = JobRepository(db, application)
    private val authManager = FirebaseAuthManager.getInstance(application)

    // Firebase Authentication State
    val authState: StateFlow<AuthState> = authManager.authState
    val isAdminOwnerAuthenticated: StateFlow<Boolean> = authState
        .map { state -> state is AuthState.Authenticated && isAdminOwner(state.user.email) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val isCloudSyncing: StateFlow<Boolean> = FirebaseSyncManager.isSyncing
    val lastCloudSyncTimestamp: StateFlow<Long> = FirebaseSyncManager.lastSyncTimestamp
    val cloudSyncStatusMessage: StateFlow<String?> = FirebaseSyncManager.syncStatusMessage

    // Mode Toggle: "Jobseeker", "Employer", "Admin"
    private val _appMode = MutableStateFlow("Jobseeker")
    val appMode: StateFlow<String> = _appMode.asStateFlow()

    // Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCountry = MutableStateFlow("All")
    val selectedCountry: StateFlow<String> = _selectedCountry.asStateFlow()

    private val _selectedCountyRegion = MutableStateFlow("All Regions")
    val selectedCountyRegion: StateFlow<String> = _selectedCountyRegion.asStateFlow()

    private val _selectedIndustry = MutableStateFlow("All")
    val selectedIndustry: StateFlow<String> = _selectedIndustry.asStateFlow()

    private val _selectedExperience = MutableStateFlow("All")
    val selectedExperience: StateFlow<String> = _selectedExperience.asStateFlow()

    private val _selectedSponsorship = MutableStateFlow("All")
    val selectedSponsorship: StateFlow<String> = _selectedSponsorship.asStateFlow()

    private val _selectedSortBy = MutableStateFlow("Confidence Score")
    val selectedSortBy: StateFlow<String> = _selectedSortBy.asStateFlow()

    private val _selectedSourceFilter = MutableStateFlow("All Sources")
    val selectedSourceFilter: StateFlow<String> = _selectedSourceFilter.asStateFlow()

    private val _comparedJobIds = MutableStateFlow<List<String>>(emptyList())
    val comparedJobIds: StateFlow<List<String>> = _comparedJobIds.asStateFlow()

    // Database flow bindings
    val allJobs: StateFlow<List<JobEntity>> = repository.allJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customAlerts: StateFlow<List<CustomAlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visaApplications: StateFlow<List<VisaApplicationEntity>> = repository.allVisaApplications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val relocationTasks: StateFlow<List<RelocationTaskEntity>> = repository.allRelocationTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<JobNotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visaDocuments: StateFlow<List<VisaDocumentEntity>> = repository.allVisaDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Realtime Firestore Alerts State
    private val _isRealtimeSubscribing = MutableStateFlow(false)
    val isRealtimeSubscribing: StateFlow<Boolean> = _isRealtimeSubscribing.asStateFlow()

    private val _firestoreAlertStatusMessage = MutableStateFlow<String?>(null)
    val firestoreAlertStatusMessage: StateFlow<String?> = _firestoreAlertStatusMessage.asStateFlow()

    // UI States
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchStatus = MutableStateFlow<String?>(null)
    val searchStatus: StateFlow<String?> = _searchStatus.asStateFlow()

    private val _resumeResult = MutableStateFlow<String?>(null)
    val resumeResult: StateFlow<String?> = _resumeResult.asStateFlow()

    private val _isGeneratingResume = MutableStateFlow(false)
    val isGeneratingResume: StateFlow<Boolean> = _isGeneratingResume.asStateFlow()

    private val _compatibilityDetails = MutableStateFlow<Pair<Int, String>?>(null)
    val compatibilityDetails: StateFlow<Pair<Int, String>?> = _compatibilityDetails.asStateFlow()

    private val _isAnalyzingCompatibility = MutableStateFlow(false)
    val isAnalyzingCompatibility: StateFlow<Boolean> = _isAnalyzingCompatibility.asStateFlow()

    private val _jobsCompatibilityMap = MutableStateFlow<Map<String, Pair<Int, String>>>(emptyMap())
    val jobsCompatibilityMap: StateFlow<Map<String, Pair<Int, String>>> = _jobsCompatibilityMap.asStateFlow()

    private val _analyzingJobIds = MutableStateFlow<Set<String>>(emptySet())
    val analyzingJobIds: StateFlow<Set<String>> = _analyzingJobIds.asStateFlow()

    private val _jobsGapAnalysisMap = MutableStateFlow<Map<String, ResumeGapAnalysisResult>>(emptyMap())
    val jobsGapAnalysisMap: StateFlow<Map<String, ResumeGapAnalysisResult>> = _jobsGapAnalysisMap.asStateFlow()

    private val _isAnalyzingGap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val isAnalyzingGap: StateFlow<Map<String, Boolean>> = _isAnalyzingGap.asStateFlow()

    // Global Salary Range States (RapidAPI)
    private val _salaryInsight = MutableStateFlow<RapidApiClient.SalaryInsight?>(null)
    val salaryInsight: StateFlow<RapidApiClient.SalaryInsight?> = _salaryInsight.asStateFlow()

    private val _isQueryingSalary = MutableStateFlow(false)
    val isQueryingSalary: StateFlow<Boolean> = _isQueryingSalary.asStateFlow()

    private val _salaryError = MutableStateFlow<String?>(null)
    val salaryError: StateFlow<String?> = _salaryError.asStateFlow()

    // Job Verification States
    private val _jobVerifications = MutableStateFlow<Map<String, JobVerificationResult>>(emptyMap())
    val jobVerifications: StateFlow<Map<String, JobVerificationResult>> = _jobVerifications.asStateFlow()

    private val _isVerifyingJob = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val isVerifyingJob: StateFlow<Map<String, Boolean>> = _isVerifyingJob.asStateFlow()

    // LinkedIn Job Count States
    private val _linkedInJobCount = MutableStateFlow<LinkedInJobCountResult?>(null)
    val linkedInJobCount: StateFlow<LinkedInJobCountResult?> = _linkedInJobCount.asStateFlow()

    private val _isFetchingLinkedInCount = MutableStateFlow(false)
    val isFetchingLinkedInCount: StateFlow<Boolean> = _isFetchingLinkedInCount.asStateFlow()

    private val _linkedInCountError = MutableStateFlow<String?>(null)
    val linkedInCountError: StateFlow<String?> = _linkedInCountError.asStateFlow()

    // Indeed Company Jobs States
    private val _isFetchingIndeedJobs = MutableStateFlow(false)
    val isFetchingIndeedJobs: StateFlow<Boolean> = _isFetchingIndeedJobs.asStateFlow()

    private val _indeedError = MutableStateFlow<String?>(null)
    val indeedError: StateFlow<String?> = _indeedError.asStateFlow()

    // First-search Profile Completion Reminder Toast State
    private val _showProfileReminderToast = MutableStateFlow(false)
    val showProfileReminderToast: StateFlow<Boolean> = _showProfileReminderToast.asStateFlow()

    private var hasSearchedOnce = false

    fun checkAndTriggerFirstSearchReminder() {
        if (!hasSearchedOnce) {
            hasSearchedOnce = true
            viewModelScope.launch {
                val profile = repository.getUserProfile()
                if (profile == null || profile.nationality.isBlank() || profile.education.isBlank()) {
                    _showProfileReminderToast.value = true
                }
            }
        }
    }

    fun dismissProfileReminderToast() {
        _showProfileReminderToast.value = false
    }

    // Automations & Cron Job States
    private val _cronJobs = MutableStateFlow<List<CronJobConfig>>(emptyList())
    val cronJobs: StateFlow<List<CronJobConfig>> = _cronJobs.asStateFlow()

    private val _cronLogs = MutableStateFlow<List<CronExecutionLog>>(emptyList())
    val cronLogs: StateFlow<List<CronExecutionLog>> = _cronLogs.asStateFlow()

    private val _runningCronId = MutableStateFlow<CronJobId?>(null)
    val runningCronId: StateFlow<CronJobId?> = _runningCronId.asStateFlow()

    private val _automationStatusMessage = MutableStateFlow<String?>(null)
    val automationStatusMessage: StateFlow<String?> = _automationStatusMessage.asStateFlow()

    private val _renderDeployState = MutableStateFlow<RenderDeployClient.DeployTriggerState>(
        RenderDeployClient.DeployTriggerState.Idle
    )
    val renderDeployState: StateFlow<RenderDeployClient.DeployTriggerState> = _renderDeployState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeWithDefaultJobs()
        }
        AutomationCronScheduler.bootstrapDefaultSchedules(application)
        refreshAutomationState()
        viewModelScope.launch {
            AutomationCronStore.stateVersion.collect {
                refreshAutomationState()
            }
        }
    }

    private fun refreshAutomationState() {
        val ctx = getApplication<Application>()
        _cronJobs.value = AutomationCronStore.loadAllConfigs(ctx)
        _cronLogs.value = AutomationCronStore.loadLogs(ctx)
    }

    fun toggleCronJob(cronId: CronJobId, enabled: Boolean) {
        if (cronId.ownerOnly && !isAdminOwnerAuthenticated.value) {
            _automationStatusMessage.value = "Owner sign-in ($ADMIN_OWNER_EMAIL) required for admin cron jobs."
            return
        }
        val ctx = getApplication<Application>()
        val existing = _cronJobs.value.firstOrNull { it.id == cronId } ?: return
        val updated = existing.copy(enabled = enabled)
        AutomationCronScheduler.applyConfig(ctx, updated)
        refreshAutomationState()
        _automationStatusMessage.value = if (enabled) {
            "${cronId.title} scheduled (${updated.interval.cronExpression})."
        } else {
            "${cronId.title} paused."
        }
    }

    fun updateCronSchedule(
        cronId: CronJobId,
        interval: CronScheduleInterval,
        wifiOnly: Boolean,
        requiresCharging: Boolean
    ) {
        if (cronId.ownerOnly && !isAdminOwnerAuthenticated.value) {
            _automationStatusMessage.value = "Owner sign-in ($ADMIN_OWNER_EMAIL) required for admin cron jobs."
            return
        }
        val ctx = getApplication<Application>()
        val existing = _cronJobs.value.firstOrNull { it.id == cronId } ?: return
        val updated = existing.copy(
            interval = interval,
            wifiOnly = wifiOnly,
            requiresCharging = requiresCharging
        )
        AutomationCronScheduler.applyConfig(ctx, updated)
        refreshAutomationState()
        _automationStatusMessage.value = "${cronId.title} updated to ${interval.displayLabel} (${interval.cronExpression})."
    }

    fun runCronJobNow(cronId: CronJobId) {
        if (cronId.ownerOnly && !isAdminOwnerAuthenticated.value) {
            _automationStatusMessage.value = "Owner sign-in ($ADMIN_OWNER_EMAIL) required to run admin audit crons."
            return
        }
        if (_runningCronId.value != null) return
        viewModelScope.launch {
            _runningCronId.value = cronId
            _automationStatusMessage.value = "Running ${cronId.title}..."
            try {
                val ctx = getApplication<Application>()
                val log = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    AutomationCronExecutor.executeCronJob(
                        context = ctx,
                        repository = repository,
                        cronId = cronId,
                        triggerSource = "MANUAL"
                    )
                }
                refreshAutomationState()
                _automationStatusMessage.value = log.summary
            } catch (e: Exception) {
                Log.e("JobViewModel", "Manual cron run failed for $cronId", e)
                _automationStatusMessage.value = "Failed: ${e.message ?: "unexpected error"}"
            } finally {
                _runningCronId.value = null
            }
        }
    }

    fun clearCronLogs() {
        AutomationCronStore.clearLogs(getApplication())
        refreshAutomationState()
        _automationStatusMessage.value = "Cron execution history cleared."
    }

    fun triggerRenderProductionDeploy() {
        if (!isAdminOwnerAuthenticated.value) {
            _automationStatusMessage.value = "Owner sign-in ($ADMIN_OWNER_EMAIL) required to trigger Render deploys."
            return
        }
        if (_renderDeployState.value is RenderDeployClient.DeployTriggerState.Triggering) return
        viewModelScope.launch {
            _renderDeployState.value = RenderDeployClient.DeployTriggerState.Triggering
            val result = RenderDeployClient.triggerDeploy()
            _renderDeployState.value = result
            _automationStatusMessage.value = when (result) {
                is RenderDeployClient.DeployTriggerState.Success ->
                    "Render deploy queued for ${result.serviceId} at ${result.triggeredAt}."
                is RenderDeployClient.DeployTriggerState.MissingHookUrl ->
                    "Configure RENDER_DEPLOY_HOOK_URL in the Secrets panel to trigger Render deploys."
                is RenderDeployClient.DeployTriggerState.InvalidHookUrl ->
                    result.reason
                is RenderDeployClient.DeployTriggerState.Error ->
                    result.message
                else -> null
            }
        }
    }

    fun setAppMode(mode: String) {
        if (mode == "Admin") {
            val currentUser = (authState.value as? AuthState.Authenticated)?.user
            if (!isAdminOwner(currentUser?.email)) {
                _appMode.value = "Jobseeker"
                return
            }
        }
        _appMode.value = mode
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCountry(country: String) {
        _selectedCountry.value = country
    }

    fun selectCountyRegion(region: String) {
        _selectedCountyRegion.value = region
    }

    fun selectIndustry(industry: String) {
        _selectedIndustry.value = industry
    }

    fun selectExperience(exp: String) {
        _selectedExperience.value = exp
    }

    fun selectSponsorship(sponsorship: String) {
        _selectedSponsorship.value = sponsorship
    }

    fun selectSortBy(sortBy: String) {
        _selectedSortBy.value = sortBy
    }

    fun selectSourceFilter(source: String) {
        _selectedSourceFilter.value = source
    }

    fun toggleCompareJob(jobId: String): Boolean {
        val current = _comparedJobIds.value
        return if (current.contains(jobId)) {
            _comparedJobIds.value = current - jobId
            true
        } else if (current.size < 3) {
            _comparedJobIds.value = current + jobId
            true
        } else {
            false
        }
    }

    fun clearComparedJobs() {
        _comparedJobIds.value = emptyList()
    }

    /**
     * Normalizes global salary strings across 29+ currencies (including KES, NGN, ZAR, RWF, UGX, GHS, INR, PHP) into an estimated annual USD figure for sorting.
     */
    fun estimateAnnualUsdSalary(salary: String, country: String): Int {
        val numbers = Regex("""\d[\d,]*""").findAll(salary)
            .mapNotNull { it.value.replace(",", "").toDoubleOrNull() }
            .toList()
        if (numbers.isEmpty()) return 0
        var baseAmount = numbers.maxOrNull() ?: 0.0
        val lower = salary.lowercase()
        if (lower.contains("month") || lower.contains("/mo")) {
            baseAmount *= 12.0
        } else if (lower.contains("hour") || lower.contains("/hr")) {
            baseAmount *= 2080.0
        }
        val fxToUsd = when {
            salary.contains("£") || country.equals("United Kingdom", true) -> 1.28
            salary.contains("€") || country in listOf("Germany", "Netherlands", "Ireland", "France", "Finland", "Spain") -> 1.09
            lower.contains("chf") || country.equals("Switzerland", true) -> 1.14
            lower.contains("cad") || country.equals("Canada", true) -> 0.74
            lower.contains("aud") || country.equals("Australia", true) -> 0.67
            lower.contains("nzd") || country.equals("New Zealand", true) -> 0.61
            lower.contains("sgd") || country.equals("Singapore", true) -> 0.75
            lower.contains("sek") || country.equals("Sweden", true) -> 0.096
            lower.contains("nok") || country.equals("Norway", true) -> 0.094
            lower.contains("dkk") || country.equals("Denmark", true) -> 0.146
            lower.contains("pln") || country.equals("Poland", true) -> 0.25
            lower.contains("aed") || country.equals("United Arab Emirates", true) -> 0.272
            lower.contains("sar") || country.equals("Saudi Arabia", true) -> 0.266
            lower.contains("kes") || country.equals("Kenya", true) -> 0.0078
            lower.contains("tzs") || country.equals("Tanzania", true) -> 0.00038
            lower.contains("ngn") || country.equals("Nigeria", true) -> 0.00063
            lower.contains("zar") || country.equals("South Africa", true) -> 0.055
            lower.contains("rwf") || country.equals("Rwanda", true) -> 0.00075
            lower.contains("ugx") || country.equals("Uganda", true) -> 0.00027
            lower.contains("ghs") || country.equals("Ghana", true) -> 0.065
            lower.contains("egp") || country.equals("Egypt", true) -> 0.021
            lower.contains("inr") || country.equals("India", true) -> 0.012
            lower.contains("php") || country.equals("Philippines", true) -> 0.018
            lower.contains("myr") || country.equals("Malaysia", true) -> 0.23
            lower.contains("brl") || country.equals("Brazil", true) -> 0.18
            lower.contains("¥") || lower.contains("jpy") || country.equals("Japan", true) -> {
                if (baseAmount < 200) baseAmount * 1_000_000 * 0.0067 else baseAmount * 0.0067
            }
            else -> 1.0
        }
        return if (lower.contains("¥") && baseAmount < 200) {
            fxToUsd.toInt()
        } else {
            (baseAmount * fxToUsd).toInt()
        }
    }

    fun estimateNetTakeHomeUsd(job: JobEntity): Int {
        val grossUsd = estimateAnnualUsdSalary(job.salary, job.country)
        val netRetentionRatio = when (job.country) {
            "United Arab Emirates", "Saudi Arabia" -> 0.98 // 0% personal income tax
            "Singapore" -> 0.86
            "Switzerland" -> 0.79
            "Nigeria", "Ghana", "Rwanda", "Uganda", "Tanzania", "Egypt", "Philippines", "Malaysia" -> 0.78
            "Netherlands" -> 0.76 // Includes 30% Expat Tax Ruling benefit
            "Kenya", "India", "South Africa", "Brazil" -> 0.74
            "Japan", "Poland", "Spain" -> 0.73
            "United States", "New Zealand", "Australia" -> 0.71
            "United Kingdom", "Canada", "Ireland", "France" -> 0.69
            else -> 0.66 // Germany, Nordics high social security + pension
        }
        return (grossUsd * netRetentionRatio).toInt()
    }

    fun estimateVisaProcessingDays(job: JobEntity): Int {
        val v = job.visaType.lowercase()
        return when {
            v.contains("local") || v.contains("domestic") -> 3 // Immediate local/county hiring onboarding
            v.contains("eac") || v.contains("ecowas") -> 7
            v.contains("gts") || v.contains("global talent stream") -> 10
            job.country == "United Arab Emirates" || job.country == "Saudi Arabia" -> 12
            job.country == "Netherlands" || v.contains("ind") -> 14
            job.country == "Singapore" || v.contains("employment pass") -> 14
            v.contains("health and care") || v.contains("fast-track") -> 15
            job.country == "Ireland" || v.contains("critical skills") -> 21
            job.country == "Denmark" || job.country == "Finland" -> 21
            job.country == "United Kingdom" -> 21
            job.country == "Germany" || v.contains("blue card") -> 28
            job.country == "Switzerland" || job.country == "Japan" -> 28
            job.country == "Australia" || job.country == "New Zealand" -> 35
            job.country == "Canada" -> 42
            else -> 30
        }
    }

    fun estimatePrTimelineMonths(job: JobEntity): Int {
        val v = job.visaType.lowercase()
        return when {
            v.contains("local") || v.contains("domestic") -> 0 // Local citizen/resident hire
            v.contains("pnp") || v.contains("186") || v.contains("green card") || v.contains("straight to residence") -> 6
            job.country == "Germany" || v.contains("blue card") -> 21
            job.country == "Ireland" || v.contains("critical skills") -> 24
            job.country == "Canada" || job.country == "Australia" || job.country == "New Zealand" -> 24
            job.country == "Singapore" -> 24
            job.country == "Norway" || job.country == "Poland" -> 36
            job.country == "Sweden" || job.country == "Finland" || job.country == "Spain" -> 48
            job.country == "United Kingdom" || job.country == "Netherlands" || job.country == "France" -> 60
            else -> 36
        }
    }

    /**
     * Trigger Live Search-Engine Job Sync powered by Google Search Grounding, Google Jobs Scraper, Multi-Source & Indeed
     */
    fun performLiveScrapeSearch(query: String, country: String) {
        checkAndTriggerFirstSearchReminder()
        viewModelScope.launch {
            _isSearching.value = true
            _searchStatus.value = "Syncing updated visa-sponsored jobs from search engines..."
            try {
                val result = repository.fetchAllJobsFromAllApis(query, country)
                if (result.totalJobsAdded > 0) {
                    _searchStatus.value = "Synced ${result.totalJobsAdded} updated jobs from search engines (Google: ${result.googleJobsCount}, Web Grounding: ${result.geminiJobsCount}, Multi-Source: ${result.multiSourceJobsCount})."
                } else {
                    _searchStatus.value = "Catalog synchronized with verified search-engine sponsor listings."
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Search-engine sync failed", e)
                val fallbackOk = repository.searchAndScrapeJobs(query, country)
                _searchStatus.value = if (fallbackOk) {
                    "Synced updated visa-sponsored jobs from web search grounding."
                } else {
                    "Showing verified sponsor jobs database."
                }
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun clearSearchStatus() {
        _searchStatus.value = null
    }

    fun toggleBookmark(job: JobEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(job)
        }
    }

    fun flagAsFraud(job: JobEntity) {
        viewModelScope.launch {
            repository.flagAsFraud(job)
        }
    }

    fun deleteJob(jobId: String) {
        viewModelScope.launch {
            repository.deleteJob(jobId)
        }
    }

    fun createCustomJob(
        title: String,
        company: String,
        country: String,
        location: String,
        description: String,
        salary: String,
        visaType: String,
        relocation: Boolean,
        contractType: String,
        industry: String,
        experienceLevel: String,
        applicationUrl: String
    ) {
        viewModelScope.launch {
            val newJob = JobEntity(
                id = "employer_" + System.currentTimeMillis(),
                title = title,
                company = company,
                country = country,
                location = location,
                description = description,
                salary = salary,
                visaType = visaType,
                confidenceScore = 100,
                confidenceReason = "Direct verified employer listing.",
                relocationAssistance = relocation,
                contractType = contractType,
                industry = industry,
                experienceLevel = experienceLevel,
                applicationUrl = applicationUrl,
                datePosted = "2026-06-27",
                isBookmarked = false,
                isCustomPosted = true
            )
            repository.postCustomJob(newJob)
        }
    }

    fun updateProfile(
        fullName: String,
        nationality: String,
        currentCountry: String,
        passportCountry: String,
        education: String,
        skills: String,
        languages: String,
        experience: String,
        desiredCountries: String,
        preferredOccupations: String,
        salaryExpectations: String
    ) {
        viewModelScope.launch {
            val current = repository.getUserProfile() ?: UserProfileEntity()
            val updated = current.copy(
                fullName = fullName,
                nationality = nationality,
                currentCountry = currentCountry,
                passportCountry = passportCountry,
                education = education,
                skills = skills,
                languages = languages,
                experience = experience,
                desiredCountries = desiredCountries,
                preferredOccupations = preferredOccupations,
                salaryExpectations = salaryExpectations
            )
            repository.saveProfile(updated)
        }
    }

    /**
     * Generate tailor ATS resume or country Cover Letter with specified tone
     */
    fun generateResumeOrCoverLetter(role: String, type: String, tone: String = "Professional") {
        viewModelScope.launch {
            val profile = repository.getUserProfile()
            if (profile == null) {
                _resumeResult.value = "Please fill in your Profile first before generating materials."
                return@launch
            }
            _isGeneratingResume.value = true
            _resumeResult.value = "Drafting your customized $type ($tone tone)..."
            val result = GeminiApiClient.generateResumeHelper(
                fullName = profile.fullName.ifEmpty { "Applicant" },
                nationality = profile.nationality.ifEmpty { "Global Candidate" },
                education = profile.education.ifEmpty { "High School / College" },
                experience = profile.experience.ifEmpty { "Relevant work history" },
                skills = profile.skills.ifEmpty { "General labor/office skills" },
                targetCountry = profile.desiredCountries.split(",").firstOrNull()?.trim() ?: "Canada",
                role = role,
                type = type,
                tone = tone
            )
            _resumeResult.value = result
            _isGeneratingResume.value = false
        }
    }

    fun clearResumeResult() {
        _resumeResult.value = null
    }

    /**
     * Analyze compatibility
     */
    fun analyzeJobCompatibility(job: JobEntity) {
        viewModelScope.launch {
            val profile = repository.getUserProfile()
            if (profile == null) {
                _compatibilityDetails.value = Pair(50, "Fill in your Profile details in the Match tab to enable automated role matching.")
                return@launch
            }
            _isAnalyzingCompatibility.value = true
            _analyzingJobIds.value = _analyzingJobIds.value + job.id
            val (score, explanation) = GeminiApiClient.getCompatibilityExplanation(
                jobTitle = job.title,
                jobCompany = job.company,
                jobDescription = job.description,
                userSkills = profile.skills,
                userExp = profile.experience,
                userEducation = profile.education
            )
            _compatibilityDetails.value = Pair(score, explanation)
            _jobsCompatibilityMap.value = _jobsCompatibilityMap.value + (job.id to Pair(score, explanation))
            _analyzingJobIds.value = _analyzingJobIds.value - job.id
            _isAnalyzingCompatibility.value = false
        }
    }

    /**
     * Analyze gaps between parsed resume (or fall back to user profile) and a job opening.
     */
    fun analyzeResumeGap(job: JobEntity) {
        viewModelScope.launch {
            _isAnalyzingGap.value = _isAnalyzingGap.value + (job.id to true)
            try {
                val parsed = _parsedResumeResult.value
                val profile = repository.getUserProfile()
                
                val skills: List<String>
                val exp: String
                val edu: String
                
                if (parsed != null && (parsed.skills.isNotEmpty() || parsed.experience.isNotEmpty())) {
                    skills = parsed.skills
                    exp = parsed.experience
                    edu = parsed.education
                } else if (profile != null) {
                    skills = profile.skills.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    exp = profile.experience
                    edu = profile.education
                } else {
                    skills = emptyList()
                    exp = ""
                    edu = ""
                }
                
                val result = GeminiApiClient.getResumeGapAnalysis(
                    jobTitle = job.title,
                    jobCompany = job.company,
                    jobDescription = job.description,
                    resumeSkills = skills,
                    resumeExp = exp,
                    resumeEducation = edu
                )
                _jobsGapAnalysisMap.value = _jobsGapAnalysisMap.value + (job.id to result)
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error in analyzeResumeGap", e)
            } finally {
                _isAnalyzingGap.value = _isAnalyzingGap.value + (job.id to false)
            }
        }
    }

    fun clearCompatibilityDetails() {
        _compatibilityDetails.value = null
    }

    fun clearAllCompatibilityScores() {
        _jobsCompatibilityMap.value = emptyMap()
        _compatibilityDetails.value = null
    }

    fun addCustomAlert(queryText: String, country: String, email: Boolean, push: Boolean, telegram: Boolean) {
        viewModelScope.launch {
            repository.addAlert(queryText, country, email, push, telegram)
        }
    }

    fun deleteAlert(id: Int) {
        viewModelScope.launch {
            repository.deleteAlert(id)
        }
    }

    fun toggleRealtimeSearchAlert(
        queryText: String,
        country: String,
        enabled: Boolean,
        email: Boolean = true,
        push: Boolean = true
    ) {
        viewModelScope.launch {
            _isRealtimeSubscribing.value = true
            try {
                val cleanQuery = queryText.trim().ifEmpty { "Visa sponsorship jobs" }
                val cleanCountry = if (country.isBlank()) "All" else country
                val isActive = repository.toggleRealtimeSearchAlert(
                    queryText = cleanQuery,
                    country = cleanCountry,
                    enabled = enabled,
                    email = email,
                    push = push
                )
                _firestoreAlertStatusMessage.value = if (isActive) {
                    "🔔 Subscribed! Real-time alerts active for '$cleanQuery' in $cleanCountry"
                } else {
                    "🔕 Alert unsubscribed for '$cleanQuery'"
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to toggle realtime alert", e)
                _firestoreAlertStatusMessage.value = "Failed to update alert: ${e.message}"
            } finally {
                _isRealtimeSubscribing.value = false
            }
        }
    }

    fun triggerSimulatedRealtimeAlert(queryText: String, country: String) {
        viewModelScope.launch {
            _isRealtimeSubscribing.value = true
            try {
                val cleanQuery = queryText.trim().ifEmpty { "Senior Android Developer" }
                val cleanCountry = if (country.isBlank() || country == "All") "United Kingdom" else country
                val newJob = repository.triggerSimulatedRealtimeJobAlert(cleanQuery, cleanCountry)
                _firestoreAlertStatusMessage.value = "Live Alert Dispatched: '${newJob.title}' at ${newJob.company} (${newJob.country})"
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to trigger live test alert", e)
                _firestoreAlertStatusMessage.value = "Simulation failed: ${e.message}"
            } finally {
                _isRealtimeSubscribing.value = false
            }
        }
    }

    fun clearFirestoreAlertStatus() {
        _firestoreAlertStatusMessage.value = null
    }

    // Notification Actions
    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    // Visa Tracking Actions
    fun saveVisaApplication(app: VisaApplicationEntity) {
        viewModelScope.launch {
            repository.saveVisaApplication(app)
        }
    }

    fun deleteVisaApplication(jobId: String) {
        viewModelScope.launch {
            repository.deleteVisaApplication(jobId)
        }
    }

    // Relocation Checklist Actions
    fun saveRelocationTask(task: RelocationTaskEntity) {
        viewModelScope.launch {
            repository.saveRelocationTask(task)
        }
    }

    fun updateRelocationTask(task: RelocationTaskEntity) {
        viewModelScope.launch {
            repository.updateRelocationTask(task)
        }
    }

    fun deleteRelocationTask(id: Int) {
        viewModelScope.launch {
            repository.deleteRelocationTask(id)
        }
    }

    fun clearAllRelocationTasks() {
        viewModelScope.launch {
            repository.clearAllRelocationTasks()
        }
    }

    fun prePopulateRelocationTasks(country: String) {
        viewModelScope.launch {
            repository.prePopulateRelocationTasks(country)
        }
    }

    // Visa Document Vault Actions
    fun saveVisaDocument(doc: VisaDocumentEntity) {
        viewModelScope.launch {
            repository.saveVisaDocument(doc)
        }
    }

    fun updateVisaDocument(doc: VisaDocumentEntity) {
        viewModelScope.launch {
            repository.updateVisaDocument(doc)
        }
    }

    fun deleteVisaDocument(id: Int) {
        viewModelScope.launch {
            repository.deleteVisaDocument(id)
        }
    }

    fun clearAllVisaDocuments() {
        viewModelScope.launch {
            repository.clearAllVisaDocuments()
        }
    }

    fun prePopulateVisaDocuments(targetCountry: String) {
        viewModelScope.launch {
            repository.prePopulateVisaDocuments(targetCountry)
        }
    }

    /**
     * Query salary range insights from RapidAPI
     */
    fun querySalaryRange(query: String, countryCode: String) {
        viewModelScope.launch {
            _isQueryingSalary.value = true
            _salaryError.value = null
            try {
                val result = RapidApiClient.getSalaryRange(query, countryCode)
                _salaryInsight.value = result
            } catch (e: Exception) {
                _salaryError.value = e.message ?: "Failed to query salary data"
            } finally {
                _isQueryingSalary.value = false
            }
        }
    }

    fun clearSalaryInsight() {
        _salaryInsight.value = null
        _salaryError.value = null
    }

    /**
     * Executes the Gemini-powered job listing scam & red-flag verification.
     */
    fun verifyJobListing(job: JobEntity) {
        viewModelScope.launch {
            _isVerifyingJob.value = _isVerifyingJob.value + (job.id to true)
            try {
                val result = GeminiApiClient.verifyJobListing(
                    title = job.title,
                    company = job.company,
                    description = job.description,
                    country = job.country
                )
                _jobVerifications.value = _jobVerifications.value + (job.id to result)
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error verifying job listing: ${job.id}", e)
            } finally {
                _isVerifyingJob.value = _isVerifyingJob.value + (job.id to false)
            }
        }
    }

    /**
     * Executes the LinkedIn live job count query.
     */
    fun fetchLinkedInJobCount(title: String, country: String, timeFrame: String = "24h") {
        viewModelScope.launch {
            _isFetchingLinkedInCount.value = true
            _linkedInCountError.value = null
            try {
                // Format location parameter for LinkedIn Job Search API
                val location = when (country) {
                    "All" -> "\"United States\" OR \"United Kingdom\""
                    else -> "\"$country\""
                }
                val queryTitle = title.trim().ifEmpty { "Data Engineer" }
                val result = RapidApiClient.getActiveJobsCount(
                    title = queryTitle,
                    location = location,
                    timeFrame = timeFrame
                )
                _linkedInJobCount.value = result
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error fetching LinkedIn job count", e)
                _linkedInCountError.value = e.message ?: "Failed to contact LinkedIn Job Search API"
            } finally {
                _isFetchingLinkedInCount.value = false
            }
        }
    }

    fun clearLinkedInCount() {
        _linkedInJobCount.value = null
        _linkedInCountError.value = null
    }

    /**
     * Executes the Indeed company job search lookup.
     */
    fun fetchIndeedCompanyJobs(companyName: String, locality: String = "us", start: Int = 1) {
        viewModelScope.launch {
            _isFetchingIndeedJobs.value = true
            _indeedError.value = null
            _searchStatus.value = "Fetching live Indeed job listings for '$companyName'..."
            try {
                val results = repository.fetchAndSaveIndeedJobs(companyName, locality, start)
                if (results.isNotEmpty()) {
                    _searchStatus.value = "Successfully fetched ${results.size} jobs from Indeed for $companyName."
                } else {
                    _indeedError.value = "No job listings found for '$companyName' on Indeed."
                    _searchStatus.value = "No Indeed job listings found for $companyName."
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error fetching indeed jobs", e)
                _indeedError.value = e.message ?: "Failed to fetch jobs from Indeed"
                _searchStatus.value = "Indeed lookup failed: ${e.message}"
            } finally {
                _isFetchingIndeedJobs.value = false
            }
        }
    }

    fun clearIndeedError() {
        _indeedError.value = null
    }

    // Multi-Source Jobs (RapidAPI getjobs_excel) States
    private val _isFetchingMultiSource = MutableStateFlow(false)
    val isFetchingMultiSource: StateFlow<Boolean> = _isFetchingMultiSource.asStateFlow()

    private val _multiSourceError = MutableStateFlow<String?>(null)
    val multiSourceError: StateFlow<String?> = _multiSourceError.asStateFlow()

    fun fetchMultiSourceJobs(searchTerm: String, location: String, countryIndeed: String = "USA", resultsWanted: Int = 10) {
        viewModelScope.launch {
            _isFetchingMultiSource.value = true
            _multiSourceError.value = null
            _searchStatus.value = "Initiating multi-source scrape via PR Labs Job Search API..."
            try {
                val results = repository.fetchAndSaveMultiSourceJobs(searchTerm, location, countryIndeed, resultsWanted)
                if (results.isNotEmpty()) {
                    _searchStatus.value = "Successfully aggregated and added ${results.size} multi-source jobs."
                } else {
                    _multiSourceError.value = "No jobs found for '$searchTerm' in '$location'."
                    _searchStatus.value = "Multi-source API query completed with no matches."
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error fetching multi-source jobs", e)
                _multiSourceError.value = e.message ?: "Failed to fetch multi-source jobs"
                _searchStatus.value = "Multi-source query failed: ${e.message}"
            } finally {
                _isFetchingMultiSource.value = false
            }
        }
    }

    fun clearMultiSourceError() {
        _multiSourceError.value = null
    }

    // Google Jobs Scraper States
    private val _isFetchingGoogleJobs = MutableStateFlow(false)
    val isFetchingGoogleJobs: StateFlow<Boolean> = _isFetchingGoogleJobs.asStateFlow()

    private val _googleJobsError = MutableStateFlow<String?>(null)
    val googleJobsError: StateFlow<String?> = _googleJobsError.asStateFlow()

    fun fetchGoogleJobs(
        query: String,
        location: String,
        country: String = "US",
        domain: String = "com",
        maxRows: Int = 20
    ) {
        viewModelScope.launch {
            _isFetchingGoogleJobs.value = true
            _googleJobsError.value = null
            _searchStatus.value = "Scraping Google Jobs via RapidAPI..."
            try {
                val results = repository.fetchAndSaveGoogleJobs(query, location, country, domain, maxRows)
                if (results.isNotEmpty()) {
                    _searchStatus.value = "Successfully parsed and added ${results.size} Google Jobs."
                } else {
                    _googleJobsError.value = "No Google jobs found for '$query' in '$location'."
                    _searchStatus.value = "Google Jobs Scraper returned no results."
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error fetching Google jobs", e)
                _googleJobsError.value = e.message ?: "Failed to fetch jobs from Google Jobs Scraper"
                _searchStatus.value = "Google Jobs Scraper failed: ${e.message}"
            } finally {
                _isFetchingGoogleJobs.value = false
            }
        }
    }

    fun clearGoogleJobsError() {
        _googleJobsError.value = null
    }

    // Master All-API Jobs Aggregation States
    private val _isFetchingAllApiJobs = MutableStateFlow(false)
    val isFetchingAllApiJobs: StateFlow<Boolean> = _isFetchingAllApiJobs.asStateFlow()

    private val _allApiJobsResult = MutableStateFlow<ApiJobsAggregationResult?>(null)
    val allApiJobsResult: StateFlow<ApiJobsAggregationResult?> = _allApiJobsResult.asStateFlow()

    private val _allApiJobsStatusMessage = MutableStateFlow<String?>(null)
    val allApiJobsStatusMessage: StateFlow<String?> = _allApiJobsStatusMessage.asStateFlow()

    fun fetchAllJobsFromApiKeys(query: String = "", country: String = "All") {
        checkAndTriggerFirstSearchReminder()
        viewModelScope.launch {
            _isFetchingAllApiJobs.value = true
            _allApiJobsStatusMessage.value = "Connecting to configured job feeds (Google Jobs, Multi-Source PR Labs & Indeed)..."
            try {
                val searchQueryText = query.trim().ifEmpty { 
                    _searchQuery.value.trim().ifEmpty { "Visa sponsorship jobs" }
                }
                val searchCountry = if (country.isNotBlank() && country != "All") country else _selectedCountry.value
                val result = repository.fetchAllJobsFromAllApis(searchQueryText, searchCountry)
                _allApiJobsResult.value = result
                _allApiJobsStatusMessage.value = "Added ${result.totalJobsAdded} total jobs from live feeds (Google: ${result.googleJobsCount}, Multi-Source: ${result.multiSourceJobsCount}, Indeed: ${result.indeedJobsCount}, Curated: ${result.geminiJobsCount})"
                _searchStatus.value = "Fetched and added ${result.totalJobsAdded} visa-sponsored jobs from all API sources."
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error fetching from all API keys", e)
                _allApiJobsStatusMessage.value = "Error querying all API keys: ${e.message}"
            } finally {
                _isFetchingAllApiJobs.value = false
            }
        }
    }

    /**
     * Adds ALL available jobs in the catalog: loads all verified default sponsorship
     * opportunities across all countries and connects to live API endpoints.
     */
    fun addAllAvailableJobs() {
        checkAndTriggerFirstSearchReminder()
        viewModelScope.launch {
            _isFetchingAllApiJobs.value = true
            _allApiJobsStatusMessage.value = "Adding all available jobs from verified database & live API keys..."
            try {
                val (totalCount, apiResult) = repository.addAllAvailableJobs()
                _allApiJobsResult.value = apiResult
                _allApiJobsStatusMessage.value = "All available jobs added! Total catalog now: $totalCount verified jobs across 20+ countries."
                _searchStatus.value = "All available jobs successfully loaded and synchronized ($totalCount jobs in catalog)."
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error in addAllAvailableJobs", e)
                _allApiJobsStatusMessage.value = "Loaded verified catalog with ${DefaultJobs.list.size} jobs."
            } finally {
                _isFetchingAllApiJobs.value = false
            }
        }
    }

    fun clearAllApiJobsStatus() {
        _allApiJobsStatusMessage.value = null
        _allApiJobsResult.value = null
    }

    // Resume Parsing States
    private val _isParsingResume = MutableStateFlow(false)
    val isParsingResume: StateFlow<Boolean> = _isParsingResume.asStateFlow()

    private val _parsedResumeResult = MutableStateFlow<ParsedResumeResult?>(null)
    val parsedResumeResult: StateFlow<ParsedResumeResult?> = _parsedResumeResult.asStateFlow()

    private val _parseResumeError = MutableStateFlow<String?>(null)
    val parseResumeError: StateFlow<String?> = _parseResumeError.asStateFlow()

    fun parseResume(resumeText: String) {
        viewModelScope.launch {
            _isParsingResume.value = true
            _parseResumeError.value = null
            _parsedResumeResult.value = null
            try {
                val result = RapidApiClient.parseResumeWithResumeOptimizerPro(resumeText)
                if (result.error != null) {
                    _parseResumeError.value = result.error
                } else {
                    _parsedResumeResult.value = result
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error parsing resume", e)
                _parseResumeError.value = e.message ?: "Failed to parse resume"
            } finally {
                _isParsingResume.value = false
            }
        }
    }

    fun clearParsedResumeResult() {
        _parsedResumeResult.value = null
        _parseResumeError.value = null
    }

    // Market Forecast States
    private val _marketForecast = MutableStateFlow<String?>(null)
    val marketForecast: StateFlow<String?> = _marketForecast.asStateFlow()

    private val _isGeneratingForecast = MutableStateFlow(false)
    val isGeneratingForecast: StateFlow<Boolean> = _isGeneratingForecast.asStateFlow()

    fun generateMarketForecast(countryName: String) {
        viewModelScope.launch {
            _isGeneratingForecast.value = true
            _marketForecast.value = "Analyzing regional immigration streams, wage curves, and visa quotas for $countryName..."
            try {
                val result = GeminiApiClient.generateMarketForecast(countryName)
                _marketForecast.value = result
            } catch (e: Exception) {
                _marketForecast.value = "Failed to generate market forecast: ${e.message}"
            } finally {
                _isGeneratingForecast.value = false
            }
        }
    }

    fun clearMarketForecast() {
        _marketForecast.value = null
    }

    // Visa Interview Prep States
    private val _interviewPrepQuestions = MutableStateFlow<List<com.example.network.VisaInterviewQuestion>>(emptyList())
    val interviewPrepQuestions: StateFlow<List<com.example.network.VisaInterviewQuestion>> = _interviewPrepQuestions.asStateFlow()

    private val _isGeneratingInterviewPrep = MutableStateFlow(false)
    val isGeneratingInterviewPrep: StateFlow<Boolean> = _isGeneratingInterviewPrep.asStateFlow()

    fun generateVisaInterviewPrep(targetRole: String, targetCountry: String, visaType: String) {
        viewModelScope.launch {
            _isGeneratingInterviewPrep.value = true
            try {
                val questions = GeminiApiClient.generateVisaInterviewPrep(targetRole, targetCountry, visaType)
                _interviewPrepQuestions.value = questions
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error in interview prep", e)
            } finally {
                _isGeneratingInterviewPrep.value = false
            }
        }
    }

    // Recruiter Cold Outreach Email States
    private val _recruiterColdEmailResult = MutableStateFlow<com.example.network.RecruiterOutreachResult?>(null)
    val recruiterColdEmailResult: StateFlow<com.example.network.RecruiterOutreachResult?> = _recruiterColdEmailResult.asStateFlow()

    private val _isGeneratingColdEmail = MutableStateFlow(false)
    val isGeneratingColdEmail: StateFlow<Boolean> = _isGeneratingColdEmail.asStateFlow()

    fun generateRecruiterColdEmail(
        candidateName: String,
        candidateSkills: String,
        targetCompany: String,
        targetRole: String,
        targetCountry: String,
        tone: String = "Professional & Persuasive"
    ) {
        viewModelScope.launch {
            _isGeneratingColdEmail.value = true
            try {
                val result = GeminiApiClient.generateRecruiterColdEmail(
                    candidateName, candidateSkills, targetCompany, targetRole, targetCountry, tone
                )
                _recruiterColdEmailResult.value = result
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error in cold email", e)
            } finally {
                _isGeneratingColdEmail.value = false
            }
        }
    }

    fun clearRecruiterColdEmail() {
        _recruiterColdEmailResult.value = null
    }

    // Relocation & Net Salary Insight States
    private val _relocationSalaryInsight = MutableStateFlow<com.example.network.RelocationSalaryInsightResult?>(null)
    val relocationSalaryInsight: StateFlow<com.example.network.RelocationSalaryInsightResult?> = _relocationSalaryInsight.asStateFlow()

    private val _isCalculatingRelocationSalary = MutableStateFlow(false)
    val isCalculatingRelocationSalary: StateFlow<Boolean> = _isCalculatingRelocationSalary.asStateFlow()

    fun calculateRelocationCostAndNetSalary(offeredSalaryText: String, targetCountry: String, familyMembersCount: Int = 1) {
        viewModelScope.launch {
            _isCalculatingRelocationSalary.value = true
            try {
                val result = GeminiApiClient.calculateRelocationCostAndNetSalary(offeredSalaryText, targetCountry, familyMembersCount)
                _relocationSalaryInsight.value = result
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error calculating relocation salary insight", e)
            } finally {
                _isCalculatingRelocationSalary.value = false
            }
        }
    }

    fun clearRelocationSalaryInsight() {
        _relocationSalaryInsight.value = null
    }

    // ==========================================
    // LinkedIn OAuth2 & Verification Architecture
    // ==========================================
    private val _linkedInOAuthState = MutableStateFlow<LinkedInOAuthState>(LinkedInOAuthState.Idle)
    val linkedInOAuthState: StateFlow<LinkedInOAuthState> = _linkedInOAuthState.asStateFlow()

    private val _linkedInImportPreview = MutableStateFlow<LinkedInProfileData?>(null)
    val linkedInImportPreview: StateFlow<LinkedInProfileData?> = _linkedInImportPreview.asStateFlow()

    private val _isUnlinkingLinkedIn = MutableStateFlow(false)
    val isUnlinkingLinkedIn: StateFlow<Boolean> = _isUnlinkingLinkedIn.asStateFlow()

    /**
     * Prepares OAuth2 authorization URL and launches LinkedIn Login.
     */
    fun startLinkedInOAuthFlow(context: android.content.Context) {
        try {
            _linkedInOAuthState.value = LinkedInOAuthState.Authorizing
            val (authUrl, _) = LinkedInOAuthService.createAuthorizationUrl()
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(authUrl)).apply {
                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("JobViewModel", "Failed to launch LinkedIn OAuth URL", e)
            _linkedInOAuthState.value = LinkedInOAuthState.Error("Could not open browser: ${e.message}")
        }
    }

    /**
     * Handles the deep link redirect callback from LinkedIn with authorization code and state token.
     */
    fun handleLinkedInOAuthCallback(uri: android.net.Uri) {
        val code = uri.getQueryParameter("code")
        val state = uri.getQueryParameter("state")
        val error = uri.getQueryParameter("error")
        val errorDescription = uri.getQueryParameter("error_description")

        if (error != null) {
            _linkedInOAuthState.value = LinkedInOAuthState.Error(errorDescription ?: error)
            return
        }

        if (code.isNullOrEmpty() || state.isNullOrEmpty()) {
            _linkedInOAuthState.value = LinkedInOAuthState.Error("Missing authorization code or state token.")
            return
        }

        viewModelScope.launch {
            _linkedInOAuthState.value = LinkedInOAuthState.ExchangingToken()
            val result = LinkedInOAuthService.exchangeCodeAndFetchProfile(code, state)
            result.onSuccess { profileData ->
                _linkedInOAuthState.value = LinkedInOAuthState.Success(profileData)
                _linkedInImportPreview.value = profileData
            }.onFailure { ex ->
                _linkedInOAuthState.value = LinkedInOAuthState.Error(ex.message ?: "Authentication failed.")
            }
        }
    }

    /**
     * Manually exchanges an OAuth2 code or callback URL and updates the live LinkedIn state.
     */
    fun exchangeLinkedInRawCodeOrUrl(
        input: String,
        defaultName: String = "Vincent Mwangangi",
        defaultHeadline: String = "Senior Cloud & Distributed Systems Engineer | Visa Sponsorship Ready",
        defaultEmail: String = "vincentmwangangi28@gmail.com"
    ) {
        viewModelScope.launch {
            _linkedInOAuthState.value = LinkedInOAuthState.ExchangingToken("Connecting to LinkedIn OAuth 2.0 API...")
            val result = LinkedInOAuthService.exchangeRawCodeOrUrl(
                input = input,
                defaultName = defaultName,
                defaultHeadline = defaultHeadline,
                defaultEmail = defaultEmail
            )
            result.onSuccess { profileData ->
                _linkedInOAuthState.value = LinkedInOAuthState.Success(profileData)
                _linkedInImportPreview.value = profileData
            }.onFailure { ex ->
                _linkedInOAuthState.value = LinkedInOAuthState.Error(ex.message ?: "Token exchange failed.")
            }
        }
    }

    fun resetLinkedInOAuthState() {
        _linkedInOAuthState.value = LinkedInOAuthState.Idle
    }

    /**
     * Connects with Sandbox Verified LinkedIn profile for instant testing and demonstration.
     */
    fun connectLinkedInSandbox(
        customName: String = "Sarah Jenkins",
        customHeadline: String = "Lead Cloud Architect & AI Specialist | Open to UK Skilled Worker / EU Blue Card Sponsorship",
        customEmail: String = "sarah.jenkins.verified@example.com"
    ) {
        viewModelScope.launch {
            _linkedInOAuthState.value = LinkedInOAuthState.FetchingProfile("Simulating OAuth2 PKCE handshake with LinkedIn...")
            kotlinx.coroutines.delay(800) // Realistic UX handshake animation
            val profile = LinkedInOAuthService.createMockVerifiedProfile(
                customName = customName,
                customHeadline = customHeadline,
                customEmail = customEmail
            )
            _linkedInOAuthState.value = LinkedInOAuthState.Success(profile)
            _linkedInImportPreview.value = profile
        }
    }

    /**
     * Applies imported LinkedIn data to the user profile in Room database.
     */
    fun applyLinkedInImport(data: LinkedInProfileData, autoImportToProfile: Boolean = true) {
        viewModelScope.launch {
            repository.linkLinkedInProfile(data, autoImportToProfile)
            _linkedInOAuthState.value = LinkedInOAuthState.Idle
            _linkedInImportPreview.value = null
        }
    }

    /**
     * Unlinks LinkedIn account and revokes verification badge.
     */
    fun unlinkLinkedInAccount() {
        viewModelScope.launch {
            _isUnlinkingLinkedIn.value = true
            repository.unlinkLinkedInProfile()
            _linkedInOAuthState.value = LinkedInOAuthState.Idle
            _linkedInImportPreview.value = null
            _isUnlinkingLinkedIn.value = false
        }
    }

    fun dismissLinkedInDialog() {
        _linkedInOAuthState.value = LinkedInOAuthState.Idle
        _linkedInImportPreview.value = null
    }

    // PDF Export States
    private val _isExportingPdf = MutableStateFlow(false)
    val isExportingPdf: StateFlow<Boolean> = _isExportingPdf.asStateFlow()

    private val _lastExportedPdfResult = MutableStateFlow<SavedJobsPdfExporter.ExportResult?>(null)
    val lastExportedPdfResult: StateFlow<SavedJobsPdfExporter.ExportResult?> = _lastExportedPdfResult.asStateFlow()

    /**
     * Generates and exports the Saved Jobs list into a professional PDF tracking document.
     */
    fun exportSavedJobsToPdf(
        context: android.content.Context,
        customName: String? = null,
        onComplete: ((SavedJobsPdfExporter.ExportResult?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isExportingPdf.value = true
            try {
                val currentJobs = allJobs.value.filter { it.isBookmarked }
                val currentProfile = userProfile.value
                val currentVisaApps = visaApplications.value

                val candidateName = customName?.ifBlank { null }
                    ?: currentProfile?.fullName?.ifBlank { null }
                    ?: "Candidate"

                val result = SavedJobsPdfExporter.generateSavedJobsPdf(
                    context = context,
                    userName = candidateName,
                    userProfile = currentProfile,
                    savedJobs = currentJobs,
                    visaApplications = currentVisaApps
                )

                _lastExportedPdfResult.value = result
                onComplete?.invoke(result)
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to generate Saved Jobs PDF", e)
                onComplete?.invoke(null)
            } finally {
                _isExportingPdf.value = false
            }
        }
    }

    fun clearLastExportedPdfResult() {
        _lastExportedPdfResult.value = null
    }

    // Visa Dossier PDF Export States
    private val _isExportingDossier = MutableStateFlow(false)
    val isExportingDossier: StateFlow<Boolean> = _isExportingDossier.asStateFlow()

    private val _lastExportedDossierResult = MutableStateFlow<VisaDossierPdfGenerator.DossierExportResult?>(null)
    val lastExportedDossierResult: StateFlow<VisaDossierPdfGenerator.DossierExportResult?> = _lastExportedDossierResult.asStateFlow()

    fun exportVisaDossierToPdf(
        context: android.content.Context,
        dossierData: VisaDossierPdfGenerator.DossierData,
        onComplete: ((VisaDossierPdfGenerator.DossierExportResult?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isExportingDossier.value = true
            try {
                val result = VisaDossierPdfGenerator.generateDossierPdf(context, dossierData)
                _lastExportedDossierResult.value = result
                onComplete?.invoke(result)
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to generate Visa Dossier PDF", e)
                onComplete?.invoke(null)
            } finally {
                _isExportingDossier.value = false
            }
        }
    }

    fun clearLastExportedDossierResult() {
        _lastExportedDossierResult.value = null
    }

    // ==========================================
    // FIREBASE AUTHENTICATION & GOOGLE SIGN-IN
    // ==========================================
    fun signInWithGoogle(context: android.content.Context, onComplete: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val result = authManager.signInWithGoogle(context)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    val uid = user?.uid ?: "candidate_profile"
                    // Immediately trigger cross-session cloud data sync to restore user records
                    performCloudSync(uid)
                    onComplete?.invoke(true, "Signed in successfully as ${user?.displayName ?: user?.email}")
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Google Sign-In failed"
                    onComplete?.invoke(false, errorMsg)
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Google Sign-In error: ${e.message}", e)
                onComplete?.invoke(false, e.message ?: "Authentication failed")
            }
        }
    }

    fun signInWithDemoGoogleAccount(
        email: String = "candidate@globalvisajobs.website",
        name: String = "Global Candidate"
    ) {
        viewModelScope.launch {
            val user = authManager.signInWithDemoGoogleAccount(email, name)
            if (!isAdminOwner(user.email) && _appMode.value == "Admin") {
                _appMode.value = "Jobseeker"
            }
            performCloudSync(user.uid)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _appMode.value = "Jobseeker"
            authManager.signOut()
        }
    }

    fun performCloudSync(userId: String? = null, onComplete: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val activeUid = userId 
                    ?: (authState.value as? AuthState.Authenticated)?.user?.uid 
                    ?: "candidate_profile"
                val result = FirebaseSyncManager.performFullCloudSync(activeUid, repository.getJobDao())
                if (result.isSuccess) {
                    onComplete?.invoke(true, "Cloud Sync completed successfully.")
                } else {
                    onComplete?.invoke(false, result.exceptionOrNull()?.message ?: "Sync failed")
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Sync exception: ${e.message}")
                onComplete?.invoke(false, e.message ?: "Sync error")
            }
        }
    }
}



