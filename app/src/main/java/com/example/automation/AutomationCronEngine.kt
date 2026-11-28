package com.example.automation

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.AppDatabase
import com.example.data.JobRepository
import com.example.network.AhrefsApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class CronJobId(
    val workName: String,
    val title: String,
    val description: String,
    val defaultInterval: CronScheduleInterval,
    val defaultEnabled: Boolean,
    val requiresNetwork: Boolean,
    val ownerOnly: Boolean
) {
    SEARCH_ENGINE_JOB_SYNC(
        workName = "gvj_cron_search_engine_job_sync",
        title = "Search-Engine Visa Jobs Sync",
        description = "Queries Google Search Grounding, Google Jobs, Indeed & Multi-Source feeds for fresh visa-sponsored and Kenya County roles.",
        defaultInterval = CronScheduleInterval.SIX_HOURS,
        defaultEnabled = true,
        requiresNetwork = true,
        ownerOnly = false
    ),
    ALERT_DIGEST_MATCHER(
        workName = "gvj_cron_alert_digest_matcher",
        title = "Visa Alert Matcher & Digest",
        description = "Evaluates your Custom Alerts & Skill Profile against newly indexed jobs and dispatches match notifications.",
        defaultInterval = CronScheduleInterval.TWELVE_HOURS,
        defaultEnabled = true,
        requiresNetwork = false,
        ownerOnly = false
    ),
    DOC_EXPIRY_WATCHDOG(
        workName = "gvj_cron_doc_expiry_watchdog",
        title = "Document Expiry & Relocation Watchdog",
        description = "Scans Passport, IELTS/OET, Police Clearance & CoS expiry dates (<90 days / expired) plus pending relocation milestones.",
        defaultInterval = CronScheduleInterval.TWENTY_FOUR_HOURS,
        defaultEnabled = true,
        requiresNetwork = false,
        ownerOnly = false
    ),
    SEO_AHREFS_SITE_AUDIT(
        workName = "gvj_cron_seo_ahrefs_site_audit",
        title = "SEO, Ahrefs AI & Scam Purge Audit",
        description = "Fetches Ahrefs v3 AI citation metrics for globalvisajobs.website and quarantines high-risk or scam-flagged listings.",
        defaultInterval = CronScheduleInterval.TWENTY_FOUR_HOURS,
        defaultEnabled = false,
        requiresNetwork = true,
        ownerOnly = true
    )
}

enum class CronScheduleInterval(
    val intervalMinutes: Long,
    val cronExpression: String,
    val shortLabel: String,
    val displayLabel: String
) {
    FIFTEEN_MINUTES(15L, "*/15 * * * *", "15m", "Every 15 min"),
    SIX_HOURS(360L, "0 */6 * * *", "6h", "Every 6 hours"),
    TWELVE_HOURS(720L, "0 */12 * * *", "12h", "Every 12 hours"),
    TWENTY_FOUR_HOURS(1440L, "0 6 * * *", "24h", "Daily (06:00)")
}

data class CronJobConfig(
    val id: CronJobId,
    val title: String = id.title,
    val description: String = id.description,
    val enabled: Boolean = id.defaultEnabled,
    val interval: CronScheduleInterval = id.defaultInterval,
    val wifiOnly: Boolean = false,
    val requiresCharging: Boolean = false,
    val ownerOnly: Boolean = id.ownerOnly,
    val lastRunEpochMs: Long = 0L,
    val nextRunEpochMs: Long = 0L,
    val lastStatus: String = "IDLE", // IDLE, ENQUEUED, RUNNING, SUCCEEDED, FAILED
    val lastSummary: String = "Scheduled and awaiting next run.",
    val totalRuns: Int = 0
)

data class CronExecutionLog(
    val id: String,
    val cronJobId: CronJobId,
    val cronTitle: String,
    val timestampEpochMs: Long,
    val status: String,
    val summary: String,
    val itemsAffected: Int,
    val triggerSource: String // "SCHEDULED" or "MANUAL"
)

object AutomationCronHelpers {
    fun computeNextRunTimestamp(nowEpochMs: Long, interval: CronScheduleInterval): Long {
        return nowEpochMs + TimeUnit.MINUTES.toMillis(interval.intervalMinutes)
    }

    fun formatTimestampShort(epochMs: Long): String {
        if (epochMs <= 0L) return "Never"
        val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun formatCountdownUntil(targetEpochMs: Long, nowEpochMs: Long = System.currentTimeMillis()): String {
        if (targetEpochMs <= 0L) return "Paused"
        val diffMs = targetEpochMs - nowEpochMs
        if (diffMs <= 0L) return "Due now"
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return when {
            hours >= 24 -> "in ${hours / 24}d ${hours % 24}h"
            hours > 0 -> "in ${hours}h ${mins}m"
            else -> "in ${mins.coerceAtLeast(1)}m"
        }
    }

    fun renderGitHubActionsCronYaml(cronExpression: String = "0 */6 * * *"): String = """
        name: Global Visa Jobs — Cron Refresh & SEO Sync
        on:
          schedule:
            - cron: '$cronExpression'
          workflow_dispatch: {}
        permissions:
          contents: write
        jobs:
          cron-sync:
            runs-on: ubuntu-latest
            steps:
              - uses: actions/checkout@v4
              - name: Refresh Sitemap & Verify Public Parity
                run: |
                  TODAY=${'$'}(date -u +%Y-%m-%d)
                  sed -i "s|<lastmod>.*</lastmod>|<lastmod>${'$'}TODAY</lastmod>|g" sitemap.xml public/sitemap.xml
                  diff -u index.html public/index.html
              - name: Commit Updated Sitemap
                run: |
                  git config user.name "gvj-cron-bot"
                  git config user.email "vincentmwangangi28@gmail.com"
                  git diff --quiet || (git add sitemap.xml public/sitemap.xml && git commit -m "chore(cron): refresh sitemap" && git push)
              - name: Trigger Render Deploy Hook
                env:
                  RENDER_DEPLOY_HOOK_URL: ${'$'}{{ secrets.RENDER_DEPLOY_HOOK_URL }}
                run: |
                  [ -n "${'$'}RENDER_DEPLOY_HOOK_URL" ] && curl -fsS -X POST "${'$'}RENDER_DEPLOY_HOOK_URL" -o /dev/null || true
    """.trimIndent()
}

object AutomationCronStore {
    private const val PREFS_NAME = "gvj_cron_automations_v1"
    private const val KEY_LOGS_JSON = "cron_execution_logs"
    private const val KEY_BOOTSTRAPPED = "cron_bootstrapped"
    private const val MAX_LOGS = 30

    private val _stateVersion = MutableStateFlow(0L)
    val stateVersion: StateFlow<Long> = _stateVersion.asStateFlow()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isBootstrapped(context: Context): Boolean =
        prefs(context).getBoolean(KEY_BOOTSTRAPPED, false)

    fun markBootstrapped(context: Context) {
        prefs(context).edit().putBoolean(KEY_BOOTSTRAPPED, true).apply()
    }

    fun loadAllConfigs(context: Context): List<CronJobConfig> {
        val sp = prefs(context)
        return CronJobId.entries.map { id ->
            val prefix = "job_${id.name}_"
            val enabled = sp.getBoolean("${prefix}enabled", id.defaultEnabled)
            val intervalName = sp.getString("${prefix}interval", id.defaultInterval.name)
            val interval = CronScheduleInterval.entries.firstOrNull { it.name == intervalName }
                ?: id.defaultInterval
            val wifiOnly = sp.getBoolean("${prefix}wifi", false)
            val charging = sp.getBoolean("${prefix}charging", false)
            val lastRun = sp.getLong("${prefix}last_run", 0L)
            val nextRun = sp.getLong(
                "${prefix}next_run",
                if (enabled) AutomationCronHelpers.computeNextRunTimestamp(System.currentTimeMillis(), interval) else 0L
            )
            val status = sp.getString("${prefix}status", if (enabled) "ENQUEUED" else "PAUSED") ?: "IDLE"
            val summary = sp.getString("${prefix}summary", "Ready • Cron ${interval.cronExpression}")
                ?: "Ready"
            val totalRuns = sp.getInt("${prefix}runs", 0)

            CronJobConfig(
                id = id,
                enabled = enabled,
                interval = interval,
                wifiOnly = wifiOnly,
                requiresCharging = charging,
                ownerOnly = id.ownerOnly,
                lastRunEpochMs = lastRun,
                nextRunEpochMs = nextRun,
                lastStatus = status,
                lastSummary = summary,
                totalRuns = totalRuns
            )
        }
    }

    fun saveConfig(context: Context, config: CronJobConfig) {
        val prefix = "job_${config.id.name}_"
        prefs(context).edit()
            .putBoolean("${prefix}enabled", config.enabled)
            .putString("${prefix}interval", config.interval.name)
            .putBoolean("${prefix}wifi", config.wifiOnly)
            .putBoolean("${prefix}charging", config.requiresCharging)
            .putLong("${prefix}last_run", config.lastRunEpochMs)
            .putLong("${prefix}next_run", config.nextRunEpochMs)
            .putString("${prefix}status", config.lastStatus)
            .putString("${prefix}summary", config.lastSummary)
            .putInt("${prefix}runs", config.totalRuns)
            .apply()
        _stateVersion.value = _stateVersion.value + 1
    }

    fun loadLogs(context: Context): List<CronExecutionLog> {
        val raw = prefs(context).getString(KEY_LOGS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val idStr = obj.optString("cronJobId")
                    val jobId = CronJobId.entries.firstOrNull { it.name == idStr } ?: continue
                    add(
                        CronExecutionLog(
                            id = obj.optString("id", "log_$i"),
                            cronJobId = jobId,
                            cronTitle = obj.optString("cronTitle", jobId.title),
                            timestampEpochMs = obj.optLong("timestampEpochMs", 0L),
                            status = obj.optString("status", "SUCCEEDED"),
                            summary = obj.optString("summary", ""),
                            itemsAffected = obj.optInt("itemsAffected", 0),
                            triggerSource = obj.optString("triggerSource", "SCHEDULED")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("AutomationCronStore", "Failed to parse cron logs", e)
            emptyList()
        }
    }

    fun appendLog(context: Context, log: CronExecutionLog) {
        val updated = (listOf(log) + loadLogs(context)).take(MAX_LOGS)
        val arr = JSONArray()
        updated.forEach { entry ->
            arr.put(JSONObject().apply {
                put("id", entry.id)
                put("cronJobId", entry.cronJobId.name)
                put("cronTitle", entry.cronTitle)
                put("timestampEpochMs", entry.timestampEpochMs)
                put("status", entry.status)
                put("summary", entry.summary)
                put("itemsAffected", entry.itemsAffected)
                put("triggerSource", entry.triggerSource)
            })
        }
        prefs(context).edit().putString(KEY_LOGS_JSON, arr.toString()).apply()
        _stateVersion.value = _stateVersion.value + 1
    }

    fun clearLogs(context: Context) {
        prefs(context).edit().remove(KEY_LOGS_JSON).apply()
        _stateVersion.value = _stateVersion.value + 1
    }
}

object AutomationCronExecutor {
    suspend fun executeCronJob(
        context: Context,
        repository: JobRepository,
        cronId: CronJobId,
        triggerSource: String
    ): CronExecutionLog {
        val now = System.currentTimeMillis()
        val configs = AutomationCronStore.loadAllConfigs(context)
        val currentConfig = configs.first { it.id == cronId }

        var status = "SUCCEEDED"
        var itemsAffected = 0
        var summary: String

        try {
            when (cronId) {
                CronJobId.SEARCH_ENGINE_JOB_SYNC -> {
                    val alerts = repository.allAlerts.firstOrNull() ?: emptyList()
                    val profile = repository.userProfile.firstOrNull()
                    val firstAlert = alerts.firstOrNull()
                    val query = firstAlert?.queryText?.ifBlank { null }
                        ?: profile?.skills?.split(",")?.firstOrNull()?.trim()?.ifBlank { null }
                        ?: "Visa sponsorship"
                    val country = firstAlert?.country?.ifBlank { null }
                        ?: profile?.desiredCountries?.split(",")?.firstOrNull()?.trim()?.ifBlank { null }
                        ?: "All"
                    val result = repository.fetchAllJobsFromAllApis(query = query, country = country)
                    itemsAffected = result.totalJobsAdded
                    summary = "Synced $itemsAffected job(s) for '$query' ($country) via Search Grounding (${result.geminiJobsCount}), Google Jobs (${result.googleJobsCount}), Multi-Source (${result.multiSourceJobsCount}) & Indeed (${result.indeedJobsCount})."
                }

                CronJobId.ALERT_DIGEST_MATCHER -> {
                    val (count, msg) = repository.runAlertDigestAutomation()
                    itemsAffected = count
                    summary = msg
                }

                CronJobId.DOC_EXPIRY_WATCHDOG -> {
                    val (count, msg) = repository.runDocumentExpiryWatchdog(now)
                    itemsAffected = count
                    summary = msg
                }

                CronJobId.SEO_AHREFS_SITE_AUDIT -> {
                    val (quarantined, scamSummary) = repository.runScamAuditAutomation()
                    val ahrefsState = AhrefsApiClient.fetchAiResponsesCount("globalvisajobs.website/")
                    val ahrefsText = when (ahrefsState) {
                        is AhrefsApiClient.AiResponsesFetchState.Success -> {
                            itemsAffected = ahrefsState.counts.allPlatforms + quarantined
                            "Ahrefs AI mentions: ${ahrefsState.counts.allPlatforms} (ChatGPT ${ahrefsState.counts.chatgpt}, Gemini ${ahrefsState.counts.gemini}, AI Overviews ${ahrefsState.counts.googleAiOverviews})."
                        }
                        is AhrefsApiClient.AiResponsesFetchState.MissingApiKey -> {
                            itemsAffected = quarantined
                            "Ahrefs API key awaiting Secrets configuration; local site & scam audit active."
                        }
                        is AhrefsApiClient.AiResponsesFetchState.Error -> {
                            itemsAffected = quarantined
                            "Ahrefs check deferred (${ahrefsState.message}); local audit completed."
                        }
                        else -> {
                            itemsAffected = quarantined
                            "Local audit completed."
                        }
                    }
                    summary = "$scamSummary $ahrefsText"
                }
            }
        } catch (e: Exception) {
            Log.e("AutomationCronExecutor", "Cron execution failed for $cronId", e)
            status = "FAILED"
            summary = "Execution failed: ${e.message ?: "unexpected error"}"
        }

        val nextRun = if (currentConfig.enabled) {
            AutomationCronHelpers.computeNextRunTimestamp(now, currentConfig.interval)
        } else {
            0L
        }

        AutomationCronStore.saveConfig(
            context,
            currentConfig.copy(
                lastRunEpochMs = now,
                nextRunEpochMs = nextRun,
                lastStatus = status,
                lastSummary = summary,
                totalRuns = currentConfig.totalRuns + 1
            )
        )

        val log = CronExecutionLog(
            id = "cron_${cronId.name}_$now",
            cronJobId = cronId,
            cronTitle = cronId.title,
            timestampEpochMs = now,
            status = status,
            summary = summary,
            itemsAffected = itemsAffected,
            triggerSource = triggerSource
        )
        AutomationCronStore.appendLog(context, log)
        return log
    }
}

class AutomationCronWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val rawId = inputData.getString(KEY_CRON_JOB_ID) ?: return@withContext Result.failure()
        val cronId = CronJobId.entries.firstOrNull { it.name == rawId } ?: return@withContext Result.failure()
        val triggerSource = inputData.getString(KEY_TRIGGER_SOURCE) ?: "SCHEDULED"

        return@withContext try {
            val db = Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "visajobs-db"
            ).fallbackToDestructiveMigration().build()

            try {
                val repository = JobRepository(db, applicationContext)
                val log = AutomationCronExecutor.executeCronJob(
                    context = applicationContext,
                    repository = repository,
                    cronId = cronId,
                    triggerSource = triggerSource
                )
                if (log.status == "SUCCEEDED") Result.success() else Result.retry()
            } finally {
                db.close()
            }
        } catch (e: Exception) {
            Log.e("AutomationCronWorker", "Worker exception for $cronId", e)
            Result.retry()
        }
    }

    companion object {
        const val KEY_CRON_JOB_ID = "cron_job_id"
        const val KEY_TRIGGER_SOURCE = "trigger_source"
    }
}

object AutomationCronScheduler {
    fun bootstrapDefaultSchedules(context: Context) {
        val configs = AutomationCronStore.loadAllConfigs(context)
        val firstTime = !AutomationCronStore.isBootstrapped(context)
        configs.filter { it.enabled }.forEach { config ->
            enqueuePeriodic(
                context = context,
                config = config,
                policy = if (firstTime) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP
            )
        }
        if (firstTime) {
            AutomationCronStore.markBootstrapped(context)
        }
    }

    fun applyConfig(context: Context, config: CronJobConfig) {
        val updated = if (config.enabled) {
            config.copy(
                nextRunEpochMs = AutomationCronHelpers.computeNextRunTimestamp(
                    System.currentTimeMillis(),
                    config.interval
                ),
                lastStatus = if (config.lastStatus == "PAUSED") "ENQUEUED" else config.lastStatus
            )
        } else {
            config.copy(
                nextRunEpochMs = 0L,
                lastStatus = "PAUSED"
            )
        }
        AutomationCronStore.saveConfig(context, updated)

        if (updated.enabled) {
            enqueuePeriodic(context, updated, ExistingPeriodicWorkPolicy.UPDATE)
        } else {
            cancelWork(context, updated.id.workName)
        }
    }

    fun enqueueImmediateWorker(context: Context, cronId: CronJobId) {
        try {
            val request = OneTimeWorkRequestBuilder<AutomationCronWorker>()
                .setInputData(
                    workDataOf(
                        AutomationCronWorker.KEY_CRON_JOB_ID to cronId.name,
                        AutomationCronWorker.KEY_TRIGGER_SOURCE to "MANUAL"
                    )
                )
                .addTag("gvj_cron_manual_${cronId.name}")
                .build()
            WorkManager.getInstance(context.applicationContext).enqueue(request)
        } catch (e: Exception) {
            Log.w("AutomationCronScheduler", "WorkManager unavailable in current context: ${e.message}")
        }
    }

    private fun enqueuePeriodic(
        context: Context,
        config: CronJobConfig,
        policy: ExistingPeriodicWorkPolicy
    ) {
        try {
            val networkType = when {
                config.wifiOnly -> NetworkType.UNMETERED
                config.id.requiresNetwork -> NetworkType.CONNECTED
                else -> NetworkType.NOT_REQUIRED
            }
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(networkType)
                .setRequiresCharging(config.requiresCharging)
                .build()

            val request = PeriodicWorkRequestBuilder<AutomationCronWorker>(
                config.interval.intervalMinutes.coerceAtLeast(15L),
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15L, TimeUnit.MINUTES)
                .setInputData(
                    workDataOf(
                        AutomationCronWorker.KEY_CRON_JOB_ID to config.id.name,
                        AutomationCronWorker.KEY_TRIGGER_SOURCE to "SCHEDULED"
                    )
                )
                .addTag("gvj_cron_${config.id.name}")
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(config.id.workName, policy, request)
        } catch (e: Exception) {
            Log.w("AutomationCronScheduler", "WorkManager enqueue skipped: ${e.message}")
        }
    }

    private fun cancelWork(context: Context, uniqueWorkName: String) {
        try {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(uniqueWorkName)
        } catch (e: Exception) {
            Log.w("AutomationCronScheduler", "WorkManager cancel skipped: ${e.message}")
        }
    }
}
