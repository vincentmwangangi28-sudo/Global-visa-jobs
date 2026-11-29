package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.RenderDeployClient
import com.example.ui.theme.*

/**
 * Ahrefs Site Explorer & Site Audit Center
 * Tailored for: Globalvisajobs (https://globalvisajobs.website/)
 * Implements all 12 SEO & Growth Opportunities across Content, Links, and Technical categories.
 */

enum class SeoOpportunityCategory(val label: String, val iconColor: Color) {
    CONTENT("Content", TealCyan),
    LINKS("Links", EmeraldGreen),
    TECHNICAL("Technical", AmberGold)
}

enum class OpportunityStatus(val label: String, val badgeColor: Color) {
    OPEN("Open", CoralRed),
    IN_PROGRESS("In Progress", AmberGold),
    RESOLVED("Resolved", EmeraldGreen)
}

data class SeoOpportunityItem(
    val id: String,
    val title: String,
    val sourceTool: String,
    val category: SeoOpportunityCategory,
    val description: String,
    val impact: String,
    val currentPositionOrMetric: String,
    val targetUrl: String,
    val keyCompetitors: List<String> = emptyList(),
    val recommendedAction: String,
    val generatedSnippetOrCode: String,
    var status: OpportunityStatus = OpportunityStatus.OPEN
)

val defaultAhrefsOpportunities = listOf(
    // --- CONTENT OPPORTUNITIES (6 ITEMS) ---
    SeoOpportunityItem(
        id = "content_low_hanging",
        title = "Low-hanging fruit keywords",
        sourceTool = "Site Explorer",
        category = SeoOpportunityCategory.CONTENT,
        description = "Dedicated canonical pillar guides deployed to lift target terms from positions 4–15 into Top 3 SERP results.",
        impact = "High Traffic Lift",
        currentPositionOrMetric = "Positions 4–15 • Deployed Live",
        targetUrl = "https://globalvisajobs.website/uk-skilled-worker-visa-jobs/",
        keyCompetitors = listOf("Relocate.me", "MyVisaJobs", "Otta"),
        recommendedAction = "Live on /uk-skilled-worker-visa-jobs/ and /germany-blue-card-chancenkarte/: Added H2 subheadings targeting 'Tier-2 CoS without an agent', UK £38,700 / £29,000 comparison table, and 2026 EU Blue Card €50,700 / €45,934.20 rates.",
        generatedSnippetOrCode = """
<!-- Live Deployed Canonical Page: /uk-skilled-worker-visa-jobs/index.html -->
<link rel="canonical" href="https://globalvisajobs.website/uk-skilled-worker-visa-jobs/" />
<title>UK Skilled Worker Visa Jobs 2026 | Global Visa Jobs</title>
<meta name="description" content="Explore verified 2026 UK Skilled Worker Certificate of Sponsorship (CoS) & NHS Band 5/6 Health and Care Visa jobs with £38,700 / £29,000 salary thresholds and relocation support." />
<h1>UK Skilled Worker Visa Sponsorship Jobs 2026</h1>
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "content_ai_overviews",
        title = "AI Overviews and featured snippets",
        sourceTool = "Site Explorer",
        category = SeoOpportunityCategory.CONTENT,
        description = "Structured 45-word direct answer blocks, comparison tables, and FAQPage JSON-LD added to capture Google AI Overviews and featured snippets (positions 2–8).",
        impact = "AI Snippet Dominance",
        currentPositionOrMetric = "Positions 2–8 • Snippet Blocks Live",
        targetUrl = "https://globalvisajobs.website/uk-skilled-worker-visa-jobs/",
        keyCompetitors = listOf("Gov.uk", "Relocate.me", "VanHack"),
        recommendedAction = "Deployed direct-answer summary boxes, numbered <ol> step checklists, and FAQPage + Article JSON-LD across all 6 country pillar pages and /llms.txt.",
        generatedSnippetOrCode = """
<!-- Live AI Overview & Featured Snippet Direct Answer Block (FAQPage JSON-LD + Visible Box) -->
<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "FAQPage",
  "mainEntity": [{
    "@type": "Question",
    "name": "How do you get a UK Certificate of Sponsorship (CoS) directly without an agent?",
    "acceptedAnswer": {
      "@type": "Answer",
      "text": "Apply directly to UK Home Office A-rated licensed sponsors offering eligible SOC 2020 occupations, secure a conditional offer meeting the £38,700 general or £29,000 Health & Care salary threshold, receive a Defined CoS reference number from the employer's Sponsor Management System, and submit your visa online at GOV.UK."
    }
  }]
}
</script>
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "content_gap_suggestions",
        title = "Top suggestions from Content gap",
        sourceTool = "Competitive Analysis",
        category = SeoOpportunityCategory.CONTENT,
        description = "Published dedicated landing hubs covering high-volume competitor content gaps (US Cap-Exempt H-1B, NHS Band 5/6 Nurse CoS, and Verified Sponsor Methodology).",
        impact = "New Keyword Influx",
        currentPositionOrMetric = "6 Dedicated Pillar Hubs Deployed",
        targetUrl = "https://globalvisajobs.website/usa-h1b-cap-exempt-jobs/",
        keyCompetitors = listOf("Relocate.me", "VanHack", "BrighterMonday", "MyVisaJobs"),
        recommendedAction = "Created dedicated crawlable HTML pages: /uk-skilled-worker-visa-jobs/, /canada-lmia-sponsorship-jobs/, /germany-blue-card-chancenkarte/, /usa-h1b-cap-exempt-jobs/, /kenya-county-cpsb-jobs/, and /verified-visa-sponsors/.",
        generatedSnippetOrCode = """
# Deployed Content Gap Canonical Hubs (All 200 OK & Listed in sitemap.xml):
1. https://globalvisajobs.website/uk-skilled-worker-visa-jobs/
2. https://globalvisajobs.website/canada-lmia-sponsorship-jobs/
3. https://globalvisajobs.website/germany-blue-card-chancenkarte/
4. https://globalvisajobs.website/usa-h1b-cap-exempt-jobs/
5. https://globalvisajobs.website/kenya-county-cpsb-jobs/
6. https://globalvisajobs.website/verified-visa-sponsors/
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "content_declining_traffic",
        title = "Content with declining traffic",
        sourceTool = "Site Explorer",
        category = SeoOpportunityCategory.CONTENT,
        description = "Refreshed 2026 immigration figures across index.html, llms.txt, SOC tables, and relocation roadmaps to reverse traffic decay.",
        impact = "Traffic Reclaim & Freshness",
        currentPositionOrMetric = "2026 Data Refreshed Live",
        targetUrl = "https://globalvisajobs.website/canada-lmia-sponsorship-jobs/",
        keyCompetitors = listOf("CanadaVisa", "Moving2Canada"),
        recommendedAction = "Replaced outdated €45,300 / €41,041 Germany Blue Card figures with €50,700 / €45,934.20 STEM 2026 rates across index.html SOC_DATA, timelines, and dossier tables; updated article:modified_time and automated 6-hour sitemap refresh.",
        generatedSnippetOrCode = """
<!-- Deployed 2026 Freshness Signals -->
<meta property="article:modified_time" content="2026-11-29T08:00:00+00:00" />
<!-- Germany EU Blue Card 2026 Unified Rates: €50,700 general / €45,934.20 STEM -->
<!-- Canada Express Entry Category Draws (Healthcare, STEM, French, Trades) + 10-day GTS -->
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "content_pages_once",
        title = "Pages only published once",
        sourceTool = "Content Explorer",
        category = SeoOpportunityCategory.CONTENT,
        description = "Upgraded static evergreen guides with interactive calculators, KNOCS county bridges, and live job filter deep-links.",
        impact = "Evergreen Activation",
        currentPositionOrMetric = "Evergreen Guides Upgraded",
        targetUrl = "https://globalvisajobs.website/kenya-county-cpsb-jobs/",
        keyCompetitors = listOf("CitizensInformation.ie", "Relocate.me"),
        recommendedAction = "Transformed Kenya County & European pathways into structured pillar pages cross-linked directly into live interactive salary, tax, and visa points calculators on /.",
        generatedSnippetOrCode = """
<!-- Deployed Evergreen Hub: /kenya-county-cpsb-jobs/index.html -->
<link rel="canonical" href="https://globalvisajobs.website/kenya-county-cpsb-jobs/" />
<!-- Bridges Nairobi, Mombasa, Kisumu, Nakuru & Kiambu CPSB portals with UK NHS & Germany Blue Card tracks -->
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "content_cannibalization",
        title = "Potential cannibalization",
        sourceTool = "Site Explorer",
        category = SeoOpportunityCategory.CONTENT,
        description = "Eliminated soft-200 wildcard SPA cannibalization and consolidated overlapping country/visa intents under unique canonical URLs.",
        impact = "Equity Consolidation",
        currentPositionOrMetric = "Soft-200 Rewrite Removed",
        targetUrl = "https://globalvisajobs.website/uk-skilled-worker-visa-jobs/",
        keyCompetitors = listOf("Internal Conflict"),
        recommendedAction = "Removed blanket /* -> /index.html 200 rewrite in render.yaml and _redirects; added noindex 404.html, distinct single H1 & canonical per pillar URL, and 301 consolidated legacy UK/CA/DE/KE URLs.",
        generatedSnippetOrCode = """
# Deployed in _redirects & render.yaml (Zero Cannibalization):
/uk-sponsored-jobs-2026 /uk-skilled-worker-visa-jobs/ 301
/uk-visa-jobs           /uk-skilled-worker-visa-jobs/ 301
/*                      /404.html                    404
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),

    // --- LINKS OPPORTUNITIES (5 ITEMS) ---
    SeoOpportunityItem(
        id = "links_redirects_404",
        title = "Redirects to implement (404 Reclaim)",
        sourceTool = "Site Explorer",
        category = SeoOpportunityCategory.LINKS,
        description = "301 redirect rules deployed in both render.yaml and _redirects to reclaim legacy 404 URLs and preserve external link equity.",
        impact = "High Domain Authority Lift",
        currentPositionOrMetric = "21 301 Rules Deployed",
        targetUrl = "https://globalvisajobs.website/verified-visa-sponsors/",
        keyCompetitors = listOf("Legacy Archive Backlinks"),
        recommendedAction = "Configured 301 Permanent Redirects in render.yaml & _redirects mapping legacy 2024/archive paths (/apply/vanhack-partner-2024, /jobs/uk-sponsorship-2024, /kenya-county-vacancies-old, /canada-lmia-directory-archive, /sponsors) to active canonical hubs.",
        generatedSnippetOrCode = """
# Deployed in render.yaml routes[] and _redirects:
/apply/vanhack-partner-2024             /verified-visa-sponsors/      301
/jobs/uk-sponsorship-2024               /uk-skilled-worker-visa-jobs/ 301
/kenya-county-vacancies-old             /kenya-county-cpsb-jobs/      301
/canada-lmia-directory-archive          /canada-lmia-sponsorship-jobs/ 301
/germany-eu-blue-card-jobs              /germany-blue-card-chancenkarte/ 301
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "links_internal_link_opps",
        title = "Internal link opportunities",
        sourceTool = "Site Audit",
        category = SeoOpportunityCategory.LINKS,
        description = "Added contextual internal link mesh (#visa-pathway-pillar-guides), header nav links, and footer hubs linking `/` and all 6 pillar guides.",
        impact = "Crawl Depth & PageRank Flow",
        currentPositionOrMetric = "Zero Orphan Pages (7/7 Linked)",
        targetUrl = "https://globalvisajobs.website/#visa-pathway-pillar-guides",
        keyCompetitors = listOf("Self Audit"),
        recommendedAction = "Injected crawlable internal link cards in index.html main body + footer + cross-links across all 6 dedicated country guide pages and ItemList JSON-LD.",
        generatedSnippetOrCode = """
<!-- Deployed Internal Link Mesh in index.html -->
<nav id="visa-pathway-pillar-guides" aria-label="2026 Dedicated Country Visa Guides and Sponsor Verification Index">
  <a href="/uk-skilled-worker-visa-jobs/">UK Skilled Worker CoS & NHS Band 5/6 Nurse Visa Guide (2026)</a>
  <a href="/canada-lmia-sponsorship-jobs/">Canada Positive LMIA & 10-Day Global Talent Stream Jobs</a>
  <a href="/germany-blue-card-chancenkarte/">Germany EU Blue Card (€45,934 STEM) & Opportunity Card Points</a>
  <a href="/usa-h1b-cap-exempt-jobs/">USA H-1B Cap-Exempt Universities & Hospitals (No Lottery)</a>
  <a href="/kenya-county-cpsb-jobs/">Kenya 47 County Public Service Board Careers & Mobility</a>
  <a href="/verified-visa-sponsors/">2026 Verified Government Visa Sponsor Registry & Methodology</a>
</nav>
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),
    SeoOpportunityItem(
        id = "links_link_intersect",
        title = "Top links from Link intersect",
        sourceTool = "Competitive Analysis",
        category = SeoOpportunityCategory.LINKS,
        description = "External backlink outreach needed from authoritative domains linking to competitors (Relocate.me, MyVisaJobs, VanHack), backed by our new /verified-visa-sponsors/ data hub.",
        impact = "Competitor Parity (Off-Page)",
        currentPositionOrMetric = "Outreach Asset Live • Pitch Ready",
        targetUrl = "Outreach Targets: Expatistan.com, KenyanWallStreet.com, Workpermit.com",
        keyCompetitors = listOf("Relocate.me", "VanHack", "MyVisaJobs"),
        recommendedAction = "Use our newly deployed https://globalvisajobs.website/verified-visa-sponsors/ public data index (with copyable HTML citation snippet) to pitch migration portals and Kenyan tech/expat publishers.",
        generatedSnippetOrCode = """
Subject: 2026 Verified Visa Sponsor Registry Dataset for [Site Name]

Hi [Editor],

I noticed your guide on international work relocation cites static sponsor directories.

Our team at Global Visa Jobs just published our open 2026 Verified Visa Sponsor Registry (https://globalvisajobs.website/verified-visa-sponsors/) cross-referencing UK Home Office CoS licenses, Canada 10-day Global Talent Stream employers, US Cap-Exempt H-1B hospitals, and Germany §18g EU Blue Card sponsors.

Feel free to reference our methodology or share the direct sponsor lookup tool with your readers.

Best regards,
Vincent Mwangangi | Global Visa Jobs
        """.trimIndent(),
        status = OpportunityStatus.IN_PROGRESS
    ),
    SeoOpportunityItem(
        id = "links_unlinked_brand_mentions",
        title = "Unlinked brand mentions",
        sourceTool = "Content Explorer",
        category = SeoOpportunityCategory.LINKS,
        description = "Reclaim high-trust referral backlinks from diaspora threads, GitHub lists, and blogs mentioning Global Visa Jobs without an active hyperlink.",
        impact = "Quick Backlink Win (Off-Page)",
        currentPositionOrMetric = "Citation Attribution Active",
        targetUrl = "Reddit r/IWantOut, Nairaland Career, Diaspora News Kenya",
        keyCompetitors = listOf("Unclaimed Authority"),
        recommendedAction = "Reach out to forum authors and newsletter curators with our clean canonical link https://globalvisajobs.website/verified-visa-sponsors/ or regional guide URLs.",
        generatedSnippetOrCode = """
Subject: Quick link update for your Global Visa Jobs mention

Hi [Author],

Thanks for mentioning Global Visa Jobs in your international relocation resource!

Could you make the mention clickable to https://globalvisajobs.website/verified-visa-sponsors/ so readers can check official UK Home Office, Canada LMIA, and German EU Blue Card employers directly with zero agency fees?

Thanks so much,
Vincent Mwangangi | Global Visa Jobs
        """.trimIndent(),
        status = OpportunityStatus.IN_PROGRESS
    ),
    SeoOpportunityItem(
        id = "links_descriptive_anchors",
        title = "Descriptive anchors",
        sourceTool = "Site Explorer",
        category = SeoOpportunityCategory.LINKS,
        description = "Replaced generic footer/CTA text with descriptive, intent-rich anchor labels explaining destination guides across all pages.",
        impact = "Keyword Context Optimization",
        currentPositionOrMetric = "100% Descriptive Anchors",
        targetUrl = "https://globalvisajobs.website/verified-visa-sponsors/",
        keyCompetitors = listOf("Internal Link Structure"),
        recommendedAction = "Updated index.html footer links, modal CTAs ('Review Role & Apply'), and cross-pillar links to use descriptive country + visa intent phrases instead of generic text.",
        generatedSnippetOrCode = """
<!-- Deployed Descriptive Anchor Architecture -->
<a href="/uk-skilled-worker-visa-jobs/" title="2026 UK Skilled Worker CoS and NHS Nurse Sponsorship Guide">UK Skilled Worker CoS Guide</a>
<a href="/verified-visa-sponsors/" title="Official Home Office, ESDC, and DOL Sponsor Verification Index">Verified Visa Sponsor Index</a>
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    ),

    // --- TECHNICAL OPPORTUNITIES (CRITICAL ISSUES FIXED) ---
    SeoOpportunityItem(
        id = "technical_critical_issues",
        title = "Critical issues: Site Audit technical fixes",
        sourceTool = "Site Audit",
        category = SeoOpportunityCategory.TECHNICAL,
        description = "Resolved technical criticals: deduplicated 7-URL sitemap.xml, strict self-canonicals, single-H1 enforcement, JobPosting JSON-LD, 404.html, and IndexNow 6h cron.",
        impact = "Site Audit Health Lift",
        currentPositionOrMetric = "Technical Fixes Deployed Live",
        targetUrl = "https://globalvisajobs.website/sitemap.xml",
        keyCompetitors = listOf("Site Audit Diagnostic"),
        recommendedAction = "Verified clean 7-URL sitemap.xml mirrored in public/, explicit HSTS/COOP/XFO security headers in render.yaml, noindex 404.html, JobPosting JSON-LD with directApply: true, and GitHub Actions 6h parity + IndexNow cron.",
        generatedSnippetOrCode = """
<!-- Verified Schema.org JobPosting JSON-LD + Canonical + Clean Sitemap -->
<script type="application/ld+json">
{
  "@context": "https://schema.org/",
  "@type": "JobPosting",
  "title": "Senior Cloud Platform Engineer - UK Skilled Worker CoS",
  "directApply": true,
  "hiringOrganization": {
    "@type": "Organization",
    "name": "Monzo Bank Ltd",
    "sameAs": "https://globalvisajobs.website/"
  }
}
</script>
<!-- Clean sitemap.xml (7 canonical URLs, 0 fragments) + self-referential <link rel="canonical"> on every route -->
        """.trimIndent(),
        status = OpportunityStatus.RESOLVED
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeoAuditCenterHub(
    onNavigateBack: () -> Unit = {},
    renderDeployState: RenderDeployClient.DeployTriggerState = RenderDeployClient.DeployTriggerState.Idle,
    onTriggerRenderDeploy: (() -> Unit)? = null
) {
    var opportunities by remember { mutableStateOf(defaultAhrefsOpportunities) }
    var selectedCategory by remember { mutableStateOf<SeoOpportunityCategory?>(null) }
    var selectedStatusFilter by remember { mutableStateOf<OpportunityStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedOpportunityId by remember { mutableStateOf<String?>("content_ai_overviews") }
    var showSnippetModal by remember { mutableStateOf<SeoOpportunityItem?>(null) }
    var showSchemaGeneratorDialog by remember { mutableStateOf(false) }
    var showRedirectsExportDialog by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Calculate dynamic health score: 96% base + up to 4% for resolving issues
    val resolvedCount = opportunities.count { it.status == OpportunityStatus.RESOLVED }
    val healthScore = 96 + (resolvedCount * 4 / opportunities.size)

    val filteredOpportunities = remember(opportunities, selectedCategory, selectedStatusFilter, searchQuery) {
        opportunities.filter { item ->
            val matchCategory = selectedCategory == null || item.category == selectedCategory
            val matchStatus = selectedStatusFilter == null || item.status == selectedStatusFilter
            val matchSearch = searchQuery.isBlank() || 
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true) ||
                item.recommendedAction.contains(searchQuery, ignoreCase = true) ||
                item.targetUrl.contains(searchQuery, ignoreCase = true)
            matchCategory && matchStatus && matchSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .testTag("seo_audit_center_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Ahrefs Site Explorer Brand Header ---
        item {
            AhrefsDomainOverviewBanner(
                domain = "globalvisajobs.website/",
                project = "Globalvisajobs",
                healthScore = healthScore,
                resolvedCount = resolvedCount,
                totalCount = opportunities.size,
                onGenerateSchema = { showSchemaGeneratorDialog = true },
                onExportRedirects = { showRedirectsExportDialog = true },
                onCopyFullReport = {
                    val reportText = buildAuditReportMarkdown(opportunities, healthScore)
                    clipboardManager.setText(AnnotatedString(reportText))
                    Toast.makeText(context, "Full Ahrefs Audit Report copied to clipboard!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // --- 1.0 Deployed Canonical Pillar Pages & IndexNow Summary (Owner Only) ---
        item {
            DeployedCanonicalPillarPagesCard(
                renderDeployState = renderDeployState,
                onTriggerRenderDeploy = onTriggerRenderDeploy,
                onCopySitemapUrls = {
                    val urls = listOf(
                        "https://globalvisajobs.website/",
                        "https://globalvisajobs.website/uk-skilled-worker-visa-jobs/",
                        "https://globalvisajobs.website/canada-lmia-sponsorship-jobs/",
                        "https://globalvisajobs.website/germany-blue-card-chancenkarte/",
                        "https://globalvisajobs.website/usa-h1b-cap-exempt-jobs/",
                        "https://globalvisajobs.website/kenya-county-cpsb-jobs/",
                        "https://globalvisajobs.website/verified-visa-sponsors/"
                    ).joinToString("\n")
                    clipboardManager.setText(AnnotatedString(urls))
                    Toast.makeText(context, "Copied all 7 canonical pillar URLs to clipboard!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // --- 1.0B Backlink & Unlinked Brand Mention Outreach Tracker ---
        item {
            BacklinkOutreachTrackerCard()
        }

        // --- 1.1 Ahrefs API v3 AI Responses & Citations Tracker ---
        item {
            AhrefsAiResponsesCard()
        }

        // --- 1A. Ahrefs Site Audit — All 16 Actual Issues (185 Tracked) & Fix with Letaido Engine ---
        item {
            AhrefsSiteAudit16ActualIssuesCard()
        }

        // --- 1B. Lighthouse 13.5.0 Web Vitals, Accessibility, Security & Agentic Browsing Suite ---
        item {
            LighthouseWebVitalsAndAgenticSuiteCard()
        }

        // --- 1C. Google AdSense Publisher Integration & CLS-Safe Loader (ca-pub-1375386376692976) ---
        item {
            GoogleAdSensePublisherIntegrationCard()
        }

        // --- 2. Category & Status Filter Chips ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Category Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Opportunities (${opportunities.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("seo_cat_all")
                    )
                    FilterChip(
                        selected = selectedCategory == SeoOpportunityCategory.CONTENT,
                        onClick = { selectedCategory = SeoOpportunityCategory.CONTENT },
                        label = { 
                            Text(
                                "Content (6)", 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedCategory == SeoOpportunityCategory.CONTENT) Color.White else TealCyan
                            ) 
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TealCyan,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("seo_cat_content")
                    )
                    FilterChip(
                        selected = selectedCategory == SeoOpportunityCategory.LINKS,
                        onClick = { selectedCategory = SeoOpportunityCategory.LINKS },
                        label = { 
                            Text(
                                "Links (5)", 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedCategory == SeoOpportunityCategory.LINKS) Color.White else EmeraldGreen
                            ) 
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("seo_cat_links")
                    )
                    FilterChip(
                        selected = selectedCategory == SeoOpportunityCategory.TECHNICAL,
                        onClick = { selectedCategory = SeoOpportunityCategory.TECHNICAL },
                        label = { 
                            Text(
                                "Technical (4 Critical)", 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedCategory == SeoOpportunityCategory.TECHNICAL) Color.White else AmberGold
                            ) 
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberGold,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("seo_cat_technical")
                    )
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search 12 audit opportunities, keywords, URLs...", fontSize = 13.sp, color = SlateMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SlateMuted) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = SlateMuted)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("seo_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NavyMedium,
                        unfocusedContainerColor = NavyMedium,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = NavyLight
                    ),
                    singleLine = true
                )
            }
        }

        // --- 3. Section Header ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ahrefs Actionable Opportunities (${filteredOpportunities.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = WhiteActive
                )
                Text(
                    text = "Audit Source: 2026 Live Crawl",
                    fontSize = 11.sp,
                    color = SlateMuted
                )
            }
        }

        // --- 4. Interactive List of 12 Opportunities ---
        items(filteredOpportunities, key = { it.id }) { item ->
            val isExpanded = expandedOpportunityId == item.id
            SeoOpportunityCard(
                item = item,
                isExpanded = isExpanded,
                onToggleExpand = {
                    expandedOpportunityId = if (isExpanded) null else item.id
                },
                onStatusChange = { newStatus ->
                    opportunities = opportunities.map {
                        if (it.id == item.id) it.copy(status = newStatus) else it
                    }
                    val msg = when (newStatus) {
                        OpportunityStatus.RESOLVED -> "Resolved! Health score increased."
                        OpportunityStatus.IN_PROGRESS -> "Status set to In Progress."
                        OpportunityStatus.OPEN -> "Status reset to Open."
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                onViewCodeSnippet = {
                    showSnippetModal = item
                },
                onCopyFix = {
                    clipboardManager.setText(AnnotatedString(item.generatedSnippetOrCode))
                    Toast.makeText(context, "Implementation fix copied to clipboard!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // --- 5. Quick Tools & Generators Footer Card ---
        item {
            QuickToolsAndSchemaBox(
                onOpenSchemaDialog = { showSchemaGeneratorDialog = true },
                onOpenRedirectsDialog = { showRedirectsExportDialog = true },
                onOpenSnippets = {
                    expandedOpportunityId = "content_ai_overviews"
                    Toast.makeText(context, "Opened AI Overview Snippet card above", Toast.LENGTH_SHORT).show()
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Modal: Full Code / Implementation Snippet Viewer
    showSnippetModal?.let { modalItem ->
        SeoCodeSnippetDialog(
            item = modalItem,
            onDismiss = { showSnippetModal = null }
        )
    }

    // Modal: Interactive Schema.org JobPosting Generator
    if (showSchemaGeneratorDialog) {
        JobPostingSchemaGeneratorDialog(
            onDismiss = { showSchemaGeneratorDialog = false }
        )
    }

    // Modal: 301 Redirects Export Generator
    if (showRedirectsExportDialog) {
        RedirectRulesExportDialog(
            onDismiss = { showRedirectsExportDialog = false }
        )
    }
}

/**
 * Domain Overview Banner styled after Ahrefs Site Explorer
 */
@Composable
fun AhrefsDomainOverviewBanner(
    domain: String,
    project: String,
    healthScore: Int,
    resolvedCount: Int,
    totalCount: Int,
    onGenerateSchema: () -> Unit,
    onExportRedirects: () -> Unit,
    onCopyFullReport: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ahrefs_domain_overview_banner"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.dp, NavyLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Brand & Domain
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(TealCyan.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Domain",
                            tint = TealCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = project,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = WhiteActive
                        )
                        Text(
                            text = domain,
                            fontSize = 12.sp,
                            color = EmeraldGreen,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Health Score Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (healthScore >= 98) EmeraldGreen.copy(alpha = 0.12f) else AmberGold.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, if (healthScore >= 98) EmeraldGreen else AmberGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Health: $healthScore%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (healthScore >= 98) EmeraldGreen else AmberGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = NavyLight)
            Spacer(modifier = Modifier.height(14.dp))

            // 3-Metric Summary Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricMiniItem(
                    label = "Opportunities",
                    value = "$totalCount Items",
                    subtext = "Content, Links, Tech",
                    color = WhiteActive
                )
                MetricMiniItem(
                    label = "Resolved",
                    value = "$resolvedCount / $totalCount",
                    subtext = "${(resolvedCount * 100) / totalCount}% Completed",
                    color = EmeraldGreen
                )
                MetricMiniItem(
                    label = "Off-Page Outreach",
                    value = "2 Active Pitches",
                    subtext = "Link Intersect & Mentions",
                    color = AmberGold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onGenerateSchema,
                    modifier = Modifier.weight(1f).height(40.dp).testTag("btn_quick_schema"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TealCyan),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = TealCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Job Schema", fontSize = 11.sp, color = TealCyan, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onExportRedirects,
                    modifier = Modifier.weight(1f).height(40.dp).testTag("btn_quick_redirects"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AmberGold),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.AltRoute, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("301 Redirects", fontSize = 11.sp, color = AmberGold, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onCopyFullReport,
                    modifier = Modifier.weight(1.1f).height(40.dp).testTag("btn_copy_audit_report"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Report", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MetricMiniItem(label: String, value: String, subtext: String, color: Color) {
    Column {
        Text(text = label, fontSize = 11.sp, color = SlateMuted)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = subtext, fontSize = 10.sp, color = SlateMuted)
    }
}

/**
 * Individual Interactive Opportunity Card with Expandable Detail View
 */
@Composable
fun SeoOpportunityCard(
    item: SeoOpportunityItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onStatusChange: (OpportunityStatus) -> Unit,
    onViewCodeSnippet: () -> Unit,
    onCopyFix: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { onToggleExpand() }
            .testTag("seo_card_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(
            1.dp,
            if (isExpanded) item.category.iconColor.copy(alpha = 0.5f) else NavyLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Category Tag, Source Tool, and Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = item.category.iconColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = item.category.label.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = item.category.iconColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.sourceTool,
                        fontSize = 11.sp,
                        color = SlateMuted,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = item.status.badgeColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, item.status.badgeColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = item.status.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = item.status.badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Position Metric
            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WhiteActive
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.currentPositionOrMetric,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AmberGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = TealCyan,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.impact,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TealCyan
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Brief Description
            Text(
                text = item.description,
                fontSize = 13.sp,
                color = SlateMuted,
                lineHeight = 18.sp
            )

            // Target URL Pill
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = NavyDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.targetUrl,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = WhiteActive,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Expanded Details Section
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = NavyLight)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Ahrefs Actionable Remedy:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = WhiteActive
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.recommendedAction,
                        fontSize = 12.sp,
                        color = SlateMuted,
                        lineHeight = 18.sp
                    )

                    if (item.keyCompetitors.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Top Competitors Ranking for this Intent:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = WhiteActive
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.keyCompetitors.forEach { comp ->
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = NavyDark,
                                    border = BorderStroke(1.dp, NavyLight)
                                ) {
                                    Text(
                                        text = comp,
                                        fontSize = 11.sp,
                                        color = WhiteActive,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Action Buttons Row: Copy Fix, View Full Code, Change Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onCopyFix,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.height(36.dp).weight(1f).testTag("copy_fix_${item.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Fix", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = onViewCodeSnippet,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp).weight(1f).testTag("view_code_${item.id}"),
                            border = BorderStroke(1.dp, TealCyan),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(14.dp), tint = TealCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Inspect Code", fontSize = 11.sp, color = TealCyan, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status Switcher Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Change Status:", fontSize = 11.sp, color = SlateMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OpportunityStatus.values().forEach { st ->
                                val isSelected = item.status == st
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onStatusChange(st) },
                                    label = { Text(st.label, fontSize = 10.sp) },
                                    shape = RoundedCornerShape(6.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = st.badgeColor,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.height(28.dp).testTag("status_${st.name.lowercase()}_${item.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Quick Tools Box for Schema.org and Redirects
 */
@Composable
fun QuickToolsAndSchemaBox(
    onOpenSchemaDialog: () -> Unit,
    onOpenRedirectsDialog: () -> Unit,
    onOpenSnippets: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.dp, NavyLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = EmeraldGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ahrefs Resolution Toolkit for globalvisajobs.website",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = WhiteActive
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Use these built-in generators to directly deploy the required technical fixes, Google Jobs rich snippets, and server redirect maps.",
                fontSize = 12.sp,
                color = SlateMuted,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenSchemaDialog,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealCyan),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text("JobPosting Schema", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onOpenRedirectsDialog,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text("301 Redirect Rules", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Dialog displaying full generated code snippet
 */
@Composable
fun SeoCodeSnippetDialog(
    item: SeoOpportunityItem,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = WhiteActive
                )
                Text(
                    text = "Implementation Code & Markup",
                    fontSize = 12.sp,
                    color = SlateMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.generatedSnippetOrCode,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(item.generatedSnippetOrCode))
                    Toast.makeText(context, "Code copied to clipboard!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Code")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = SlateMuted)
            }
        },
        containerColor = NavyMedium,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * Dialog to generate customized JobPosting JSON-LD Schema
 */
@Composable
fun JobPostingSchemaGeneratorDialog(
    onDismiss: () -> Unit
) {
    var jobTitle by remember { mutableStateOf("Senior Cloud Software Engineer - UK Skilled Worker CoS") }
    var companyName by remember { mutableStateOf("Monzo Bank Ltd") }
    var salary by remember { mutableStateOf("85000") }
    var currency by remember { mutableStateOf("GBP") }
    var location by remember { mutableStateOf("London, United Kingdom") }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val generatedSchema = remember(jobTitle, companyName, salary, currency, location) {
        """
<script type="application/ld+json">
{
  "@context": "https://schema.org/",
  "@type": "JobPosting",
  "title": "$jobTitle",
  "description": "Full visa sponsorship provided. Defined Certificate of Sponsorship (CoS) issued directly. Relocation allowance, flight tickets, and 30-day temporary accommodation included.",
  "identifier": {
    "@type": "PropertyValue",
    "name": "Global Visa Jobs",
    "value": "GVJ-SCHEMA-${System.currentTimeMillis() % 100000}"
  },
  "datePosted": "2026-03-01T00:00:00Z",
  "validThrough": "2026-06-30T23:59:59Z",
  "employmentType": "FULL_TIME",
  "hiringOrganization": {
    "@type": "Organization",
    "name": "$companyName",
    "sameAs": "https://globalvisajobs.website"
  },
  "jobLocation": {
    "@type": "Place",
    "address": {
      "@type": "PostalAddress",
      "addressLocality": "$location"
    }
  },
  "baseSalary": {
    "@type": "MonetaryAmount",
    "currency": "$currency",
    "value": {
      "@type": "QuantitativeValue",
      "value": ${salary.toLongOrNull() ?: 75000},
      "unitText": "YEAR"
    }
  },
  "directApply": true
}
</script>
        """.trimIndent()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Schema.org JobPosting Generator",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = WhiteActive
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Generates Google Jobs-compliant JSON-LD structured data to index job listings in Google SERP carousels.",
                    fontSize = 12.sp,
                    color = SlateMuted
                )

                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("Job Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Hiring Company (Licensed Sponsor)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = salary,
                        onValueChange = { salary = it },
                        label = { Text("Salary (Annual)") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it },
                        label = { Text("Currency") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = generatedSchema,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(generatedSchema))
                    Toast.makeText(context, "Schema.org JSON-LD copied!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealCyan)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy JSON-LD")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = SlateMuted)
            }
        },
        containerColor = NavyMedium,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * Dialog to export 301 Redirect Rules
 */
@Composable
fun RedirectRulesExportDialog(
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val nginxRules = """
# ==============================================================================
# Live 301 Redirect Configuration for globalvisajobs.website (public/_redirects & render.yaml)
# ==============================================================================

# 1. UK Intent Cannibalization & Legacy 404 Consolidation
/uk-sponsored-jobs-2026                        /uk-skilled-worker-visa-jobs/   301
/uk-visa-jobs                                  /uk-skilled-worker-visa-jobs/   301
/uk-tier-2-skilled-worker-jobs                 /uk-skilled-worker-visa-jobs/   301
/jobs/uk-sponsorship-2024                      /uk-skilled-worker-visa-jobs/   301
/healthcare/nhs-international-nurse-sponsorship /uk-skilled-worker-visa-jobs/  301

# 2. Canada, Germany, Kenya & Verified Sponsors 404 Link Reclaim
/canada-lmia-directory-archive                 /canada-lmia-sponsorship-jobs/  301
/canada-lmia-jobs                              /canada-lmia-sponsorship-jobs/  301
/germany-eu-blue-card-jobs                     /germany-blue-card-chancenkarte/ 301
/kenya-county-vacancies-old                    /kenya-county-cpsb-jobs/        301
/kenya-counties/nairobi                        /kenya-county-cpsb-jobs/        301
/apply/vanhack-partner-2024                    /verified-visa-sponsors/        301
/sponsors                                      /verified-visa-sponsors/        301

# 3. Real 404 Catch-All (Prevents Soft-200 Duplicate Cannibalization)
/*                                             /404.html                       404
    """.trimIndent()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "301 Redirect Rules (NGINX / Cloudflare)",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = WhiteActive
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Copy and paste into your NGINX server block or Cloudflare Page Rules to reclaim lost backlink equity and resolve 404 errors.",
                    fontSize = 12.sp,
                    color = SlateMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = nginxRules,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(nginxRules))
                    Toast.makeText(context, "Redirect rules copied!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Rules")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = SlateMuted)
            }
        },
        containerColor = NavyMedium,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * Builds a markdown report of all 12 Ahrefs opportunities
 */
fun buildAuditReportMarkdown(items: List<SeoOpportunityItem>, healthScore: Int): String {
    val sb = StringBuilder()
    sb.appendLine("# Ahrefs Site Explorer & Site Audit Report")
    sb.appendLine("**Target:** Globalvisajobs (`https://globalvisajobs.website/`)")
    sb.appendLine("**Current Health Score:** $healthScore% (Base: 96%)")
    sb.appendLine("**Total Action Items:** ${items.size} Opportunities across Content, Links, and Technical\n")

    items.groupBy { it.category }.forEach { (category, categoryItems) ->
        sb.appendLine("## ${category.label} Opportunities (${categoryItems.size})")
        categoryItems.forEachIndexed { index, item ->
            sb.appendLine("### ${index + 1}. ${item.title}")
            sb.appendLine("- **Source:** ${item.sourceTool}")
            sb.appendLine("- **Metric:** ${item.currentPositionOrMetric}")
            sb.appendLine("- **Target URL:** ${item.targetUrl}")
            sb.appendLine("- **Impact:** ${item.impact}")
            sb.appendLine("- **Status:** ${item.status.label}")
            sb.appendLine("- **Remedy:** ${item.recommendedAction}")
            sb.appendLine()
        }
    }
    return sb.toString()
}

@Composable
fun DeployedCanonicalPillarPagesCard(
    renderDeployState: RenderDeployClient.DeployTriggerState = RenderDeployClient.DeployTriggerState.Idle,
    onTriggerRenderDeploy: (() -> Unit)? = null,
    onCopySitemapUrls: () -> Unit
) {
    val pages = listOf(
        "/" to "Primary Visa Jobs Directory & Calculators (Priority 1.0)",
        "/uk-skilled-worker-visa-jobs/" to "UK Skilled Worker CoS & NHS Nurse Hub (£38.7k / £29k)",
        "/canada-lmia-sponsorship-jobs/" to "Canada LMIA & 10-Day Global Talent Stream Guide",
        "/germany-blue-card-chancenkarte/" to "Germany EU Blue Card (§18g: €50.7k / €45.9k) & Chancenkarte",
        "/usa-h1b-cap-exempt-jobs/" to "USA H-1B Cap-Exempt Universities & Teaching Hospitals",
        "/kenya-county-cpsb-jobs/" to "Kenya 47 County CPSB Careers & International Mobility",
        "/verified-visa-sponsors/" to "2026 Sponsor Verification Index (Link-Intersect Magnet)"
    )
    val isDeploying = renderDeployState is RenderDeployClient.DeployTriggerState.Triggering

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("deployed_pillar_pages_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Canonical Pillar Pages (7 in Sitemap)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = WhiteActive
                    )
                    Text(
                        text = "Self-canonical, 301-protected, noindex 404.html, mirrored to public/",
                        fontSize = 11.sp,
                        color = SlateMuted
                    )
                }
                OutlinedButton(
                    onClick = onCopySitemapUrls,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, EmeraldGreen),
                    modifier = Modifier.height(48.dp).testTag("btn_copy_canonical_urls"),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("Copy URLs", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            pages.forEach { (path, summary) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = path,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = TealCyan
                        )
                        Text(
                            text = summary,
                            fontSize = 11.sp,
                            color = SlateMuted
                        )
                    }
                }
            }

            if (onTriggerRenderDeploy != null) {
                Spacer(modifier = Modifier.height(12.dp))
                when (renderDeployState) {
                    is RenderDeployClient.DeployTriggerState.Success -> {
                        Text(
                            text = buildString {
                                append("Render deploy queued for ${renderDeployState.serviceId} at ${renderDeployState.triggeredAt}")
                                renderDeployState.deployId?.let { append(" (ID: $it)") }
                            },
                            color = EmeraldGreen,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldGreen.copy(alpha = 0.12f))
                                .border(1.dp, EmeraldGreen.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    is RenderDeployClient.DeployTriggerState.MissingHookUrl -> {
                        Text(
                            text = "Add RENDER_DEPLOY_HOOK_URL in Secrets to deploy pillar pages directly from this panel.",
                            color = AmberGold,
                            fontSize = 11.5.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AmberGold.copy(alpha = 0.12f))
                                .border(1.dp, AmberGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    is RenderDeployClient.DeployTriggerState.InvalidHookUrl -> {
                        Text(
                            text = renderDeployState.reason,
                            color = CoralRed,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    is RenderDeployClient.DeployTriggerState.Error -> {
                        Text(
                            text = renderDeployState.message,
                            color = CoralRed,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    else -> {}
                }

                Button(
                    onClick = onTriggerRenderDeploy,
                    enabled = !isDeploying,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_seo_trigger_render_deploy")
                ) {
                    if (isDeploying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Queueing Render Deploy...", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    } else {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Deploy Pillar Pages Live to Render", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

enum class OutreachStatus(val label: String, val badgeColor: Color) {
    READY("Ready", TealCyan),
    PITCHED("Pitched", AmberGold),
    BACKLINK_LIVE("Backlink Live", EmeraldGreen)
}

enum class OutreachChannelType(val label: String) {
    LINK_INTERSECT("Link Intersect"),
    UNLINKED_MENTION("Unlinked Mention")
}

data class BacklinkOutreachTarget(
    val id: String,
    val publisherName: String,
    val domainOrCommunity: String,
    val channelType: OutreachChannelType,
    val recommendedAnchor: String,
    val targetLandingUrl: String,
    val rationale: String,
    val status: OutreachStatus = OutreachStatus.READY
)

val defaultBacklinkOutreachTargets = listOf(
    BacklinkOutreachTarget(
        id = "outreach_expatistan",
        publisherName = "Expatistan.com",
        domainOrCommunity = "expatistan.com",
        channelType = OutreachChannelType.LINK_INTERSECT,
        recommendedAnchor = "2026 Verified International Visa Sponsor Registry",
        targetLandingUrl = "https://globalvisajobs.website/verified-visa-sponsors/",
        rationale = "Links to Relocate.me & cost-of-living guides; complement with audited UK/EU/CA sponsor index."
    ),
    BacklinkOutreachTarget(
        id = "outreach_kenyan_wall_street",
        publisherName = "KenyanWallStreet.com",
        domainOrCommunity = "kenyanwallstreet.com",
        channelType = OutreachChannelType.LINK_INTERSECT,
        recommendedAnchor = "Kenya 47 County CPSB & Diaspora Visa Pathways",
        targetLandingUrl = "https://globalvisajobs.website/kenya-county-cpsb-jobs/",
        rationale = "Covers Kenyan tech & diaspora talent; bridge Kenya 47 CPSB & UK NHS/Germany Blue Card hubs."
    ),
    BacklinkOutreachTarget(
        id = "outreach_workpermit",
        publisherName = "Workpermit.com",
        domainOrCommunity = "workpermit.com",
        channelType = OutreachChannelType.LINK_INTERSECT,
        recommendedAnchor = "UK Skilled Worker CoS & NHS Nurse Guide 2026",
        targetLandingUrl = "https://globalvisajobs.website/uk-skilled-worker-visa-jobs/",
        rationale = "Links to competitor visa hubs; pitch updated £38,700 / £29,000 Home Office CoS reference."
    ),
    BacklinkOutreachTarget(
        id = "outreach_moving2canada",
        publisherName = "Moving2Canada.com",
        domainOrCommunity = "moving2canada.com",
        channelType = OutreachChannelType.LINK_INTERSECT,
        recommendedAnchor = "Canada LMIA & 10-Day Global Talent Stream Jobs",
        targetLandingUrl = "https://globalvisajobs.website/canada-lmia-sponsorship-jobs/",
        rationale = "Strong Express Entry audience; offer direct 10-day GTS & ESDC LMIA employer lookup."
    ),
    BacklinkOutreachTarget(
        id = "outreach_reddit_iwantout",
        publisherName = "Reddit r/IWantOut",
        domainOrCommunity = "reddit.com/r/IWantOut",
        channelType = OutreachChannelType.UNLINKED_MENTION,
        recommendedAnchor = "Global Visa Jobs Sponsor Verification Index",
        targetLandingUrl = "https://globalvisajobs.website/verified-visa-sponsors/",
        rationale = "Threads mention Global Visa Jobs in discussions without clickable canonical reference."
    ),
    BacklinkOutreachTarget(
        id = "outreach_nairaland_career",
        publisherName = "Nairaland Career",
        domainOrCommunity = "nairaland.com",
        channelType = OutreachChannelType.UNLINKED_MENTION,
        recommendedAnchor = "Global Visa Jobs UK NHS & EU Blue Card Tracks",
        targetLandingUrl = "https://globalvisajobs.website/uk-skilled-worker-visa-jobs/",
        rationale = "West African diaspora discussions citing zero-fee NHS/tech relocation without active link."
    ),
    BacklinkOutreachTarget(
        id = "outreach_diaspora_kenya",
        publisherName = "Diaspora News Kenya",
        domainOrCommunity = "diasporanewskenya",
        channelType = OutreachChannelType.UNLINKED_MENTION,
        recommendedAnchor = "Global Visa Jobs 2026 Verified Visa Sponsors",
        targetLandingUrl = "https://globalvisajobs.website/verified-visa-sponsors/",
        rationale = "Convert brand citations in Kenyan diaspora mobility guides into attributed backlinks."
    )
)

fun buildPersonalizedOutreachPitch(target: BacklinkOutreachTarget): String {
    return when (target.channelType) {
        OutreachChannelType.LINK_INTERSECT -> """
Subject: 2026 Verified Visa Sponsor Dataset for ${target.publisherName}

Hi ${target.publisherName} Editorial Team,

I noticed your relocation resources cover international work permits and sponsor directories. We recently published an audited 2026 public resource at ${target.targetLandingUrl} cross-referencing UK Home Office A-rated sponsors, Canada 10-day Global Talent Stream employers, US Cap-Exempt H-1B hospitals, and Germany §18g EU Blue Card thresholds.

Suggested citation:
<a href="${target.targetLandingUrl}">${target.recommendedAnchor}</a>

Best regards,
Vincent Mwangangi | Global Visa Jobs (https://globalvisajobs.website/)
        """.trimIndent()
        OutreachChannelType.UNLINKED_MENTION -> """
Subject: Clickable link update for Global Visa Jobs mention on ${target.publisherName}

Hi ${target.publisherName} Contributor / Moderator,

Thank you for referencing Global Visa Jobs in your international career and relocation discussion. To help readers verify licensed zero-fee employers directly against official government registers, could you update the mention with a clickable link to:
${target.targetLandingUrl}

Suggested anchor text: ${target.recommendedAnchor}

Warm regards,
Vincent Mwangangi | Global Visa Jobs (https://globalvisajobs.website/)
        """.trimIndent()
    }
}

@Composable
fun BacklinkOutreachTrackerCard() {
    var targets by remember { mutableStateOf(defaultBacklinkOutreachTargets) }
    var selectedChannel by remember { mutableStateOf<OutreachChannelType?>(null) }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val liveCount = targets.count { it.status == OutreachStatus.BACKLINK_LIVE }
    val pitchedCount = targets.count { it.status == OutreachStatus.PITCHED }
    val visibleTargets = remember(targets, selectedChannel) {
        if (selectedChannel == null) targets else targets.filter { it.channelType == selectedChannel }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("backlink_outreach_tracker_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Off-Page Backlink & Mention Outreach",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = WhiteActive
                    )
                    Text(
                        text = "Link Intersect & Unlinked Mentions • $liveCount Live • $pitchedCount Pitched",
                        fontSize = 11.sp,
                        color = SlateMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${targets.size} Targets",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedChannel == null,
                    onClick = { selectedChannel = null },
                    label = { Text("All (${targets.size})", fontSize = 11.5.sp) },
                    modifier = Modifier.height(48.dp).testTag("outreach_filter_all")
                )
                FilterChip(
                    selected = selectedChannel == OutreachChannelType.LINK_INTERSECT,
                    onClick = { selectedChannel = OutreachChannelType.LINK_INTERSECT },
                    label = { Text("Link Intersect (4)", fontSize = 11.5.sp) },
                    modifier = Modifier.height(48.dp).testTag("outreach_filter_intersect")
                )
                FilterChip(
                    selected = selectedChannel == OutreachChannelType.UNLINKED_MENTION,
                    onClick = { selectedChannel = OutreachChannelType.UNLINKED_MENTION },
                    label = { Text("Unlinked Mentions (3)", fontSize = 11.5.sp) },
                    modifier = Modifier.height(48.dp).testTag("outreach_filter_mentions")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleTargets.forEach { target ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NavyDark,
                        border = BorderStroke(1.dp, NavyLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("outreach_row_${target.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = target.publisherName,
                                        color = WhiteActive,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${target.channelType.label} • ${target.domainOrCommunity}",
                                        color = TealCyan,
                                        fontSize = 11.sp
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = target.status.badgeColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, target.status.badgeColor.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = target.status.label,
                                        color = target.status.badgeColor,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = target.rationale,
                                color = SlateMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Target: ${target.targetLandingUrl}",
                                color = EmeraldGreen,
                                fontSize = 10.5.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        val pitch = buildPersonalizedOutreachPitch(target)
                                        clipboardManager.setText(AnnotatedString(pitch))
                                        Toast.makeText(
                                            context,
                                            "Outreach pitch copied for ${target.publisherName}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("btn_copy_pitch_${target.id}"),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy Pitch", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val nextStatus = when (target.status) {
                                            OutreachStatus.READY -> OutreachStatus.PITCHED
                                            OutreachStatus.PITCHED -> OutreachStatus.BACKLINK_LIVE
                                            OutreachStatus.BACKLINK_LIVE -> OutreachStatus.READY
                                        }
                                        targets = targets.map {
                                            if (it.id == target.id) it.copy(status = nextStatus) else it
                                        }
                                        Toast.makeText(
                                            context,
                                            "${target.publisherName}: ${nextStatus.label}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, target.status.badgeColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("btn_cycle_status_${target.id}"),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = when (target.status) {
                                            OutreachStatus.READY -> "Mark Pitched"
                                            OutreachStatus.PITCHED -> "Mark Live"
                                            OutreachStatus.BACKLINK_LIVE -> "Reset"
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = target.status.badgeColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

