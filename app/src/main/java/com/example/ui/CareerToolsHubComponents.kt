package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyMedium
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TealCyan
import com.example.ui.theme.WhiteActive

private data class CareerToolEntry(
    val routeKey: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun CareerToolsHubScreen(
    isAdminOwner: Boolean,
    onSelectTool: (String) -> Unit,
    onOpenDossier: () -> Unit
) {
    val tools = listOf(
        CareerToolEntry(
            routeKey = "Radar",
            title = "Visa Slot Radar",
            subtitle = "Embassy appointment openings and filing alerts",
            icon = Icons.Default.NotificationsActive,
            accent = EmeraldGreen
        ),
        CareerToolEntry(
            routeKey = "Sponsors",
            title = "Sponsor Registry",
            subtitle = "Verify licensed UK, EU, US, and CA employers",
            icon = Icons.Default.VerifiedUser,
            accent = TealCyan
        ),
        CareerToolEntry(
            routeKey = "Salaries",
            title = "Salary & Tax Bench",
            subtitle = "Net take-home pay and relocation cost estimates",
            icon = Icons.Default.AccountBalanceWallet,
            accent = EmeraldGreen
        ),
        CareerToolEntry(
            routeKey = "Interview",
            title = "Consular Prep",
            subtitle = "Embassy interview and genuine vacancy practice",
            icon = Icons.Default.RecordVoiceOver,
            accent = TealCyan
        ),
        CareerToolEntry(
            routeKey = "Mentors",
            title = "Relocation Mentors",
            subtitle = "Consult vetted immigration and career advisors",
            icon = Icons.Default.People,
            accent = AmberGold
        ),
        CareerToolEntry(
            routeKey = "Family",
            title = "Family & Dependents",
            subtitle = "Spouse work rights, childcare, and school rules",
            icon = Icons.Default.FamilyRestroom,
            accent = EmeraldGreen
        ),
        CareerToolEntry(
            routeKey = "Reviews",
            title = "Employer Reviews",
            subtitle = "Workplace feedback from sponsored candidates",
            icon = Icons.Default.RateReview,
            accent = TealCyan
        ),
        CareerToolEntry(
            routeKey = "Remittance",
            title = "Remittance Rates",
            subtitle = "Compare transparent cross-border transfer fees",
            icon = Icons.Default.CurrencyExchange,
            accent = AmberGold
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Career & Relocation Suite",
                    style = MaterialTheme.typography.headlineSmall,
                    color = WhiteActive,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Practical planning utilities for visa sponsorship, compliance verification, and settlement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }

            // Highlighted Dossier export card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tools_open_dossier")
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenDossier),
                colors = CardDefaults.cardColors(containerColor = NavyMedium),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = EmeraldGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Visa Dossier",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official Visa Dossier (PDF)",
                            color = WhiteActive,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Export your verified work credentials, salary threshold checks, and target checklist.",
                            color = SlateMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Visa Dossier",
                        tint = EmeraldGreen
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 600.dp) 2 else 2
                val rows = tools.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { tool ->
                                CareerToolCard(
                                    entry = tool,
                                    onClick = { onSelectTool(tool.routeKey) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (isAdminOwner) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_open_admin_seo")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTool("SEO") },
                    colors = CardDefaults.cardColors(containerColor = NavyMedium),
                    border = BorderStroke(1.dp, TealCyan.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = TealCyan.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Owner SEO Console",
                                    tint = TealCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Owner Console — SEO, Audit & Cron",
                                color = WhiteActive,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Private domain diagnostics, automated feeds, and Ahrefs telemetry.",
                                color = SlateMuted,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Owner Console",
                            tint = TealCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CareerToolCard(
    entry: CareerToolEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("tool_card_${entry.routeKey.lowercase()}")
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.dp, NavyLight),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = entry.accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = entry.title,
                        tint = entry.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = entry.title,
                color = WhiteActive,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.subtitle,
                color = SlateMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
