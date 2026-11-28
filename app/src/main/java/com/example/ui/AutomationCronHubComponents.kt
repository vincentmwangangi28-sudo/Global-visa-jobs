package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.automation.AutomationCronHelpers
import com.example.automation.CronExecutionLog
import com.example.automation.CronJobConfig
import com.example.automation.CronJobId
import com.example.automation.CronScheduleInterval
import com.example.ui.theme.*

@Composable
fun AutomationCronCenterSection(
    viewModel: JobViewModel,
    includeAdminCrons: Boolean,
    showCloudWorkflowCard: Boolean = includeAdminCrons,
    modifier: Modifier = Modifier
) {
    val cronJobs by viewModel.cronJobs.collectAsStateWithLifecycle()
    val cronLogs by viewModel.cronLogs.collectAsStateWithLifecycle()
    val runningCronId by viewModel.runningCronId.collectAsStateWithLifecycle()
    val statusBanner by viewModel.automationStatusMessage.collectAsStateWithLifecycle()
    val renderDeployState by viewModel.renderDeployState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val visibleCrons = remember(cronJobs, includeAdminCrons) {
        cronJobs.filter { includeAdminCrons || !it.ownerOnly }
    }
    val activeCount = visibleCrons.count { it.enabled }
    val totalRuns = visibleCrons.sumOf { it.totalRuns }
    val nextDue = visibleCrons.filter { it.enabled && it.nextRunEpochMs > 0L }
        .minByOrNull { it.nextRunEpochMs }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("automation_cron_center_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Overview Hero Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyMedium),
            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoMode,
                            contentDescription = "WorkManager Cron Engine",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (includeAdminCrons) "Automations & Cron Job Scheduler" else "Smart Job & Visa Automations",
                            color = WhiteActive,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        )
                        Text(
                            text = "WorkManager background crons • Respects network & battery constraints",
                            color = SlateMuted,
                            fontSize = 11.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(EmeraldGreen.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$activeCount/${visibleCrons.size} ACTIVE",
                            color = EmeraldGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AutomationStatPill("Active Crons", "$activeCount", EmeraldGreen, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    AutomationStatPill("Total Runs", "$totalRuns", TealCyan, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    AutomationStatPill(
                        "Next Trigger",
                        nextDue?.let { AutomationCronHelpers.formatCountdownUntil(it.nextRunEpochMs) } ?: "Paused",
                        AmberGold,
                        Modifier.weight(1f)
                    )
                }

                if (!statusBanner.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldGreen.copy(alpha = 0.12f))
                            .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusBanner ?: "",
                            color = WhiteActive,
                            fontSize = 11.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Individual Cron Job Cards
        visibleCrons.forEach { config ->
            CronJobControlCard(
                config = config,
                isRunning = runningCronId == config.id,
                onToggleEnabled = { enabled -> viewModel.toggleCronJob(config.id, enabled) },
                onSelectInterval = { interval ->
                    viewModel.updateCronSchedule(
                        cronId = config.id,
                        interval = interval,
                        wifiOnly = config.wifiOnly,
                        requiresCharging = config.requiresCharging
                    )
                },
                onToggleWifiOnly = { wifi ->
                    viewModel.updateCronSchedule(
                        cronId = config.id,
                        interval = config.interval,
                        wifiOnly = wifi,
                        requiresCharging = config.requiresCharging
                    )
                },
                onToggleCharging = { charging ->
                    viewModel.updateCronSchedule(
                        cronId = config.id,
                        interval = config.interval,
                        wifiOnly = config.wifiOnly,
                        requiresCharging = charging
                    )
                },
                onRunNow = { viewModel.runCronJobNow(config.id) }
            )
        }

        // Cloud & GitHub Actions Cron Blueprint (Owner / Admin View)
        if (showCloudWorkflowCard) {
            CloudCronBlueprintCard(
                context = context,
                deployState = renderDeployState,
                onTriggerDeploy = { viewModel.triggerRenderProductionDeploy() }
            )
        }

        // Recent Execution History Logs
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyMedium),
            border = BorderStroke(1.dp, NavyLight),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TealCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recent Cron Execution Logs",
                        color = WhiteActive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (cronLogs.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearCronLogs() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear Logs",
                                tint = SlateMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", color = SlateMuted, fontSize = 11.5.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (cronLogs.isEmpty()) {
                    Text(
                        text = "No cron runs recorded yet. Tap \"Run Now\" on any schedule above to test an immediate execution.",
                        color = SlateMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cronLogs.take(8).forEach { entry ->
                            CronLogRow(entry = entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutomationStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(NavyDark)
            .border(1.dp, NavyLight, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = label, color = SlateMuted, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
    }
}

@Composable
private fun CronJobControlCard(
    config: CronJobConfig,
    isRunning: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectInterval: (CronScheduleInterval) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onToggleCharging: (Boolean) -> Unit,
    onRunNow: () -> Unit
) {
    val icon = when (config.id) {
        CronJobId.SEARCH_ENGINE_JOB_SYNC -> Icons.Default.CloudSync
        CronJobId.ALERT_DIGEST_MATCHER -> Icons.Default.NotificationsActive
        CronJobId.DOC_EXPIRY_WATCHDOG -> Icons.Default.Schedule
        CronJobId.SEO_AHREFS_SITE_AUDIT -> Icons.Default.Security
    }
    val statusColor = when (config.lastStatus) {
        "SUCCEEDED", "ENQUEUED" -> EmeraldGreen
        "RUNNING" -> TealCyan
        "FAILED" -> CoralRed
        else -> AmberGold
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(
            1.dp,
            if (config.enabled) EmeraldGreen.copy(alpha = 0.45f) else NavyLight
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cron_card_${config.id.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (config.enabled) EmeraldGreen.copy(alpha = 0.14f) else NavyDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = config.title,
                        tint = if (config.enabled) EmeraldGreen else SlateMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = config.title,
                            color = WhiteActive,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (config.ownerOnly) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AmberGold.copy(alpha = 0.18f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "ADMIN",
                                    color = AmberGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = config.interval.cronExpression,
                            color = TealCyan,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "•", color = SlateMuted, fontSize = 11.sp)
                        Text(
                            text = if (config.enabled) {
                                "Next: ${AutomationCronHelpers.formatCountdownUntil(config.nextRunEpochMs)}"
                            } else {
                                "Paused"
                            },
                            color = statusColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Switch(
                    checked = config.enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("cron_switch_${config.id.name.lowercase()}"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NavyDark,
                        checkedTrackColor = EmeraldGreen,
                        uncheckedThumbColor = SlateMuted,
                        uncheckedTrackColor = NavyDark
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = config.description,
                color = SlateMuted,
                fontSize = 12.sp,
                lineHeight = 16.5.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Interval selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CronScheduleInterval.entries.forEach { option ->
                    val selected = config.interval == option
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectInterval(option) },
                        label = {
                            Text(
                                text = "${option.displayLabel} (${option.cronExpression})",
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen.copy(alpha = 0.2f),
                            selectedLabelColor = EmeraldGreen,
                            containerColor = NavyDark,
                            labelColor = SlateMuted
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Constraints & Run Now action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (config.wifiOnly) TealCyan.copy(alpha = 0.16f) else NavyDark,
                    border = BorderStroke(1.dp, if (config.wifiOnly) TealCyan else NavyLight),
                    modifier = Modifier
                        .height(40.dp)
                        .clickable { onToggleWifiOnly(!config.wifiOnly) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Wi-Fi Only",
                            tint = if (config.wifiOnly) TealCyan else SlateMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Wi-Fi Only",
                            color = if (config.wifiOnly) TealCyan else SlateMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (config.requiresCharging) AmberGold.copy(alpha = 0.16f) else NavyDark,
                    border = BorderStroke(1.dp, if (config.requiresCharging) AmberGold else NavyLight),
                    modifier = Modifier
                        .height(40.dp)
                        .clickable { onToggleCharging(!config.requiresCharging) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "While Charging",
                            tint = if (config.requiresCharging) AmberGold else SlateMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Charging",
                            color = if (config.requiresCharging) AmberGold else SlateMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onRunNow,
                    enabled = !isRunning,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cron_run_now_${config.id.name.lowercase()}")
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(
                            color = NavyDark,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Running...", color = NavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Run ${config.title} now",
                            tint = NavyDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Run Now", color = NavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = NavyLight)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last run: ${AutomationCronHelpers.formatTimestampShort(config.lastRunEpochMs)} (${config.totalRuns} total)",
                    color = SlateMuted,
                    fontSize = 10.5.sp
                )
                Text(
                    text = config.lastStatus,
                    color = statusColor,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (config.lastSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = config.lastSummary,
                    color = WhiteActive.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun CronLogRow(entry: CronExecutionLog) {
    val isOk = entry.status == "SUCCEEDED"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(NavyDark)
            .border(1.dp, NavyLight, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
            contentDescription = entry.status,
            tint = if (isOk) EmeraldGreen else CoralRed,
            modifier = Modifier.size(16.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.cronTitle,
                    color = WhiteActive,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "${entry.triggerSource} • ${AutomationCronHelpers.formatTimestampShort(entry.timestampEpochMs)}",
                    color = TealCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = entry.summary,
                color = SlateMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun CloudCronBlueprintCard(
    context: Context,
    deployState: com.example.network.RenderDeployClient.DeployTriggerState,
    onTriggerDeploy: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val yaml = remember { AutomationCronHelpers.renderGitHubActionsCronYaml("0 */6 * * *") }
    val isTriggering = deployState is com.example.network.RenderDeployClient.DeployTriggerState.Triggering

    Card(
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.dp, TealCyan.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = "GitHub Actions Cloud Cron",
                    tint = TealCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cloud & Render Website Cron Workflow",
                        color = WhiteActive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = ".github/workflows/cron-jobs-refresh.yml • Schedule: 0 */6 * * * (UTC)",
                        color = TealCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Automatically refreshes sitemap.xml timestamps, verifies public/index.html parity, and triggers Render production deploys for globalvisajobs.website.",
                color = SlateMuted,
                fontSize = 12.sp,
                lineHeight = 16.5.sp
            )

            when (deployState) {
                is com.example.network.RenderDeployClient.DeployTriggerState.Success -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = buildString {
                            append("Render deploy queued for ${deployState.serviceId} at ${deployState.triggeredAt}")
                            deployState.deployId?.let { append(" (ID: $it)") }
                        },
                        color = EmeraldGreen,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldGreen.copy(alpha = 0.12f))
                            .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                is com.example.network.RenderDeployClient.DeployTriggerState.MissingHookUrl -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add RENDER_DEPLOY_HOOK_URL in the Secrets panel (and GitHub repository secrets) to trigger Render deploys directly.",
                        color = AmberGold,
                        fontSize = 11.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AmberGold.copy(alpha = 0.12f))
                            .border(1.dp, AmberGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
                is com.example.network.RenderDeployClient.DeployTriggerState.InvalidHookUrl -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = deployState.reason,
                        color = CoralRed,
                        fontSize = 11.5.sp
                    )
                }
                is com.example.network.RenderDeployClient.DeployTriggerState.Error -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = deployState.message,
                        color = CoralRed,
                        fontSize = 11.5.sp
                    )
                }
                else -> {}
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTriggerDeploy,
                    enabled = !isTriggering,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("trigger_render_deploy_button")
                ) {
                    if (isTriggering) {
                        CircularProgressIndicator(
                            color = NavyDark,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Deploying...", color = NavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Deploy globalvisajobs.website on Render",
                            tint = NavyDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Deploy Render", color = NavyDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    border = BorderStroke(1.dp, TealCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (expanded) "Hide YAML" else "Inspect YAML",
                        color = TealCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("cron-jobs-refresh.yml", yaml))
                        Toast.makeText(context, "Cron workflow YAML copied to clipboard.", Toast.LENGTH_SHORT).show()
                    },
                    border = BorderStroke(1.dp, TealCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Cron YAML",
                        tint = TealCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy YAML", color = TealCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = yaml,
                    color = EmeraldGreen,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(NavyDark)
                        .padding(10.dp)
                )
            }
        }
    }
}
