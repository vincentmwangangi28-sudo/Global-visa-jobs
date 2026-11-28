package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.AhrefsApiClient
import com.example.network.AhrefsApiClient.AiResponsesFetchState
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Interactive Ahrefs API v3 Site Explorer -> AI Responses & Citations Tracker
 * Targets: https://api.ahrefs.com/v3/site-explorer/ai-responses-count
 */
@Composable
fun AhrefsAiResponsesCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var targetDomain by remember { mutableStateOf(AhrefsApiClient.DEFAULT_TARGET) }
    var fetchState by remember {
        mutableStateOf<AiResponsesFetchState>(
            if (AhrefsApiClient.isApiKeyConfigured()) {
                AiResponsesFetchState.Idle
            } else {
                AiResponsesFetchState.MissingApiKey(
                    target = AhrefsApiClient.DEFAULT_TARGET,
                    endpointUrl = AhrefsApiClient.buildAiResponsesEndpointUrl(AhrefsApiClient.DEFAULT_TARGET)
                )
            }
        )
    }

    LaunchedEffect(Unit) {
        if (AhrefsApiClient.isApiKeyConfigured()) {
            fetchState = AiResponsesFetchState.Loading
            fetchState = AhrefsApiClient.fetchAiResponsesCount(targetDomain)
        }
    }

    val statusBadgeText = when (fetchState) {
        is AiResponsesFetchState.Success -> "LIVE API v3 SYNCED"
        is AiResponsesFetchState.Loading -> "FETCHING..."
        is AiResponsesFetchState.MissingApiKey -> "SECRET KEY NEEDED"
        is AiResponsesFetchState.Error -> "API ERROR"
        is AiResponsesFetchState.Idle -> "READY"
    }
    val statusBadgeColor = when (fetchState) {
        is AiResponsesFetchState.Success -> EmeraldGreen
        is AiResponsesFetchState.Loading -> TealCyan
        is AiResponsesFetchState.MissingApiKey -> AmberGold
        is AiResponsesFetchState.Error -> CoralRed
        is AiResponsesFetchState.Idle -> TealCyan
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Ahrefs API v3 AI Responses and LLM Citations Tracker for globalvisajobs.website"
            }
            .testTag("ahrefs_ai_responses_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.5.dp, TealCyan.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(TealCyan.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = "Ahrefs Search Citations Telemetry",
                            tint = TealCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Ahrefs API v3 • AI Responses Count",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = WhiteActive,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "ChatGPT • Google AI Overviews • AI Mode • Gemini • Perplexity • Copilot • Grok",
                            fontSize = 11.sp,
                            color = SlateMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusBadgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusBadgeColor)
                ) {
                    Text(
                        text = statusBadgeText,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusBadgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Target URL & Sync Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = targetDomain,
                    onValueChange = { targetDomain = it },
                    label = { Text("Ahrefs Target", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ahrefs_ai_target_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NavyDark,
                        unfocusedContainerColor = NavyDark,
                        focusedBorderColor = TealCyan,
                        unfocusedBorderColor = NavyLight,
                        focusedTextColor = WhiteActive,
                        unfocusedTextColor = WhiteActive
                    )
                )

                Button(
                    onClick = {
                        scope.launch {
                            fetchState = AiResponsesFetchState.Loading
                            fetchState = AhrefsApiClient.fetchAiResponsesCount(targetDomain)
                        }
                    },
                    enabled = fetchState !is AiResponsesFetchState.Loading,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealCyan),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("btn_fetch_ahrefs_ai_responses")
                ) {
                    if (fetchState is AiResponsesFetchState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Query Ahrefs API v3",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync v3", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (val state = fetchState) {
                is AiResponsesFetchState.MissingApiKey -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AmberGold.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Configure AHREFS_API_KEY in AI Studio Secrets",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Add your Ahrefs API v3 Bearer token as AHREFS_API_KEY in the Secrets panel to pull live metrics from /v3/site-explorer/ai-responses-count for ${state.target}.",
                                fontSize = 11.5.sp,
                                color = WhiteActive,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
                is AiResponsesFetchState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CoralRed.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Ahrefs API v3 Request Failed",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CoralRed
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.message,
                                fontSize = 11.5.sp,
                                color = WhiteActive
                            )
                        }
                    }
                }
                is AiResponsesFetchState.Success -> {
                    val c = state.counts
                    Text(
                        text = "Live Ahrefs Telemetry (${state.target} • updated ${state.fetchedAt})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val metrics = listOf(
                        "All Platforms" to c.allPlatforms.toString(),
                        "ChatGPT" to c.chatgpt.toString(),
                        "AI Overviews" to "${c.googleAiOverviews} (${c.googleAiOverviewsKeywords} kw)",
                        "AI Mode" to "${c.googleAiMode} (${c.googleAiModeKeywords} kw)",
                        "Gemini" to c.gemini.toString(),
                        "Perplexity" to c.perplexity.toString(),
                        "Copilot" to c.copilot.toString(),
                        "Grok" to c.grok.toString()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        metrics.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { (label, value) ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = NavyDark,
                                        border = BorderStroke(1.dp, NavyLight),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(label, fontSize = 10.5.sp, color = SlateMuted)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = value,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (value.startsWith("0")) AmberGold else EmeraldGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AI Search Citation Checklist (How to lift 0 -> cited across ChatGPT, Gemini, AI Overviews & Perplexity)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NavyDark,
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "AI Citation & Visibility Boost Checklist (globalvisajobs.website)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "✓ Visible FAQPage + 2026 Threshold Table added to index.html for RAG extraction\n" +
                            "✓ /llms.txt & /.well-known/webmcp.json allowlist GPTBot, PerplexityBot & Google-Extended\n" +
                            "• Next Step: Point DNS (A @ -> 216.24.57.1, CNAME www -> global-visa-jobs.onrender.com) & submit sitemap.xml in Google + Bing Webmaster Tools (Bing feeds ChatGPT Search & Copilot).",
                        fontSize = 11.sp,
                        color = SlateMuted,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val endpoint = AhrefsApiClient.buildAiResponsesEndpointUrl(targetDomain)
                    clipboardManager.setText(AnnotatedString(endpoint))
                    Toast.makeText(context, "Copied Ahrefs API v3 endpoint URL!", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TealCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("btn_copy_ahrefs_ai_endpoint")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy Ahrefs API v3 URL",
                    tint = TealCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Copy Ahrefs API v3 ai-responses-count URL",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealCyan,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}
