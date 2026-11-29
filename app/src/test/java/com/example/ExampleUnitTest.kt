package com.example

import com.example.network.GeminiApiClient
import com.example.network.RapidApiClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testScamVerification_noFlags() {
    val result = GeminiApiClient.performLocalJobVerification(
      title = "Senior Software Engineer",
      company = "Stripe",
      description = "We are seeking a senior engineer to join our team. Excellent skills in Kotlin and Jetpack Compose required. Apply via Stripe corporate site."
    )
    assertEquals(12, result.riskScore)
    assertEquals("Low Risk", result.riskLevel)
    assertTrue(result.redFlags.isEmpty())
  }

  @Test
  fun testScamVerification_withUpfrontFees() {
    val result = GeminiApiClient.performLocalJobVerification(
      title = "Data Entry Operator",
      company = "Global Visa Services",
      description = "Easy work from home. High salary. Requires $50 upfront registration deposit to verify bank account details before starting."
    )
    assertTrue(result.riskScore >= 45)
    assertTrue(result.redFlags.any { it.contains("Upfront Fees") })
  }

  @Test
  fun testScamVerification_withMultipleFlags() {
    val result = GeminiApiClient.performLocalJobVerification(
      title = "Logistics Assistant",
      company = "Apex Transports Ltd",
      description = "Earn $4000/week with no experience! Instant visa guaranteed. Recruitment is done chat-only via Telegram. Please send passport scans to recruitment.apex@gmail.com."
    )
    assertTrue(result.riskScore >= 95)
    assertEquals("High Risk", result.riskLevel)
    assertTrue(result.redFlags.size >= 3)
  }

  @Test
  fun testDocumentExpiryStatus_expiredDate() {
    val (status, text) = com.example.ui.calculateExpiryStatus("2020-01-01")
    assertEquals(com.example.ui.DocumentExpiryStatus.EXPIRED, status)
    assertTrue(text.contains("Expired"))
  }

  @Test
  fun testDocumentExpiryStatus_futureDate() {
    val (status, text) = com.example.ui.calculateExpiryStatus("2035-12-31")
    assertEquals(com.example.ui.DocumentExpiryStatus.VALID, status)
    assertTrue(text.contains("Valid"))
  }

  @Test
  fun testDestinationTaxModels_exist() {
    assertTrue(com.example.ui.destinationTaxModels.isNotEmpty())
    val uk = com.example.ui.destinationTaxModels.find { it.country == "United Kingdom" }
    assertNotNull(uk)
    assertEquals("£", uk?.currencySymbol)
    assertEquals("GBP", uk?.currencyCode)
  }

  @Test
  fun testFirebaseAuthUser_modelValidation() {
    val user = com.example.auth.AppUser(
      uid = "usr_test_123",
      email = "vincentmwangangi28@gmail.com",
      displayName = "Vincent Mwangangi",
      photoUrl = "https://lh3.googleusercontent.com/a/test",
      isGoogleLinked = true
    )
    assertEquals("usr_test_123", user.uid)
    assertEquals("vincentmwangangi28@gmail.com", user.email)
    assertEquals("Vincent Mwangangi", user.displayName)
    assertTrue(user.isGoogleLinked)
  }

  @Test
  fun testFirestoreJobAlert_modelCreation() {
    val alert = com.example.data.FirestoreJobAlert(
      id = "alert_abc_1",
      queryText = "Software Engineer",
      country = "Canada",
      userEmail = "vincentmwangangi28@gmail.com",
      isActive = true
    )
    assertEquals("alert_abc_1", alert.id)
    assertEquals("Software Engineer", alert.queryText)
    assertEquals("Canada", alert.country)
    assertTrue(alert.isActive)
  }

  @Test
  fun testSponsorRegistry_officialSponsorsLoaded() {
    val sponsors = com.example.ui.SponsorRegistryRepository.officialSponsors
    assertTrue(sponsors.isNotEmpty())
    val deepmind = sponsors.find { it.name.contains("DeepMind") }
    assertNotNull(deepmind)
    assertEquals("United Kingdom", deepmind?.country)
    assertTrue(deepmind?.approvalRatePercent ?: 0.0 >= 99.0)
    assertEquals(com.example.ui.SponsorLicenseStatus.PREMIUM_FAST_TRACK, deepmind?.licenseStatus)
  }

  @Test
  fun testSpouseDependant_pathwaysLoaded() {
    val pathways = com.example.ui.SpouseDependantRepository.pathways
    assertTrue(pathways.isNotEmpty())
    val uk = pathways.find { it.country == "United Kingdom" }
    assertNotNull(uk)
    assertTrue(uk?.spouseWorkRights?.contains("Unrestricted") == true)
    val germany = pathways.find { it.country == "Germany" }
    assertNotNull(germany)
    assertTrue(germany?.childrenEducationRights?.contains("Kindergeld") == true)
  }

  @Test
  fun testConsularQuestionBank_questionsExist() {
    val questions = com.example.ui.ConsularQuestionBank.sampleQuestions
    assertTrue(questions.isNotEmpty())
    assertTrue(questions.any { it.visaPathway.contains("Skilled Worker") })
    assertTrue(questions.any { it.visaPathway.contains("H-1B") })
  }

  @Test
  fun testEmployerReviews_repository() {
    val reviews = com.example.ui.EmployerReviewsRepository.sampleReviews
    assertTrue(reviews.isNotEmpty())
    val deepmindReview = reviews.find { it.companyName.contains("DeepMind") }
    assertNotNull(deepmindReview)
    assertEquals(4.9, deepmindReview?.overallImmigrationRating ?: 0.0, 0.01)
    assertEquals(7, deepmindReview?.cosOrLmiaSpeedDays)
  }

  @Test
  fun testTaxAndRemittance_treaties() {
    val treaties = com.example.ui.TaxRemittanceRepository.sampleTreaties
    assertTrue(treaties.isNotEmpty())
    val kenyaUk = treaties.find { it.originCountry == "Kenya" && it.destinationCountry == "United Kingdom" }
    assertNotNull(kenyaUk)
    assertTrue(kenyaUk?.hasDtaaTreaty == true)
  }

  @Test
  fun testRealTimeMobility_pulsesLoaded() {
    val pulses = com.example.ui.RealTimeMobilityRepository.initialPulses
    assertTrue(pulses.isNotEmpty())
    val deepmindPulse = pulses.find { it.companyName.contains("DeepMind") }
    assertNotNull(deepmindPulse)
    assertTrue(deepmindPulse?.isFastTrack == true)
    assertEquals("United Kingdom", deepmindPulse?.country)
  }

  @Test
  fun testRealTimeMobility_embassySlots() {
    val slots = com.example.ui.RealTimeMobilityRepository.sampleEmbassySlots
    assertTrue(slots.isNotEmpty())
    val nbo = slots.find { it.id.contains("nbo") }
    assertNotNull(nbo)
    assertEquals(com.example.ui.EmbassySlotStatus.SLOTS_OPEN_NOW, nbo?.status)
  }

  @Test
  fun testRealTimeMobility_fxRates() {
    val fx = com.example.ui.RealTimeMobilityRepository.sampleFxRates
    assertTrue(fx.isNotEmpty())
    val gbpKes = fx.find { it.currencyPair == "GBP/KES" }
    assertNotNull(gbpKes)
    assertTrue(gbpKes?.rate ?: 0.0 > 150.0)
  }

  @Test
  fun testRealTimeMobility_communityChat() {
    val chat = com.example.ui.RealTimeMobilityRepository.sampleCommunityChat
    assertTrue(chat.isNotEmpty())
    assertTrue(chat.any { it.isAiAdvisor })
  }

  @Test
  fun testAhrefs16ActualIssuesAndLetaidoMasterScript() {
    val issues = com.example.ui.defaultAhrefs16ActualIssues
    assertEquals(16, issues.size)
    assertEquals(782, issues.sumOf { it.crawledCount })

    val groups = issues.map { it.group }.toSet()
    assertEquals(6, groups.size)
    assertTrue(com.example.ui.AHREFS_16_ISSUES_LETAIDO_MASTER_SCRIPT.contains("runAhrefs16IssuesAutoFix"))
    assertTrue(com.example.ui.AHREFS_16_ISSUES_LETAIDO_MASTER_SCRIPT.contains("schema-ahrefs-article"))
    assertTrue(com.example.ui.AHREFS_16_ISSUES_LETAIDO_MASTER_SCRIPT.contains("schema-ahrefs-itemlist"))
    assertTrue(com.example.ui.AHREFS_16_ISSUES_LETAIDO_MASTER_SCRIPT.contains("schema-ahrefs-product"))
    assertTrue(com.example.ui.LIGHTHOUSE_RUN2_FINAL_BOOSTER_SNIPPET.contains("<meta name=\"google-adsense-account\" content=\"ca-pub-1375386376692976\">"))
  }

  @Test
  fun testRenderMigrationAndLighthouse100Fixes() {
    val fixes = com.example.ui.defaultLighthouseAuditFixes
    assertEquals(10, fixes.size)
    val securityFix = fixes.first { it.id == "bp_security_headers_csp_hsts_coop" }
    assertTrue(securityFix.productionCodePatch.contains("Strict-Transport-Security"))
    assertTrue(securityFix.productionCodePatch.contains("Cross-Origin-Opener-Policy"))
    assertTrue(securityFix.productionCodePatch.contains("X-Frame-Options"))
    assertTrue(com.example.ui.GOOGLE_ADSENSE_CRAWLER_UNBLOCK_CONFIG.contains("render.yaml"))
  }

  @Test
  fun testAhrefsApiClientAiResponsesUrlAndParsing() = runBlocking {
    val url = com.example.network.AhrefsApiClient.buildAiResponsesEndpointUrl("globalvisajobs.website/")
    assertTrue(url.startsWith("https://api.ahrefs.com/v3/site-explorer/ai-responses-count"))
    assertTrue(url.contains("chatgpt"))
    assertTrue(url.contains("google_ai_overviews"))
    assertTrue(url.contains("google_ai_mode"))
    assertTrue(url.contains("perplexity"))
    assertTrue(url.contains("grok"))

    val sampleJson = """
      {
        "metrics": {
          "all_platforms": 42,
          "chatgpt": 12,
          "google_ai_overviews": 9,
          "google_ai_overviews_keywords": 18,
          "google_ai_mode": 6,
          "google_ai_mode_keywords": 11,
          "gemini": 7,
          "perplexity": 5,
          "copilot": 2,
          "grok": 1
        }
      }
    """.trimIndent()
    val parsed = com.example.network.AhrefsApiClient.parseAiResponsesJson(sampleJson)
    assertEquals(42, parsed.allPlatforms)
    assertEquals(12, parsed.chatgpt)
    assertEquals(9, parsed.googleAiOverviews)
    assertEquals(18, parsed.googleAiOverviewsKeywords)
    assertEquals(6, parsed.googleAiMode)
    assertEquals(11, parsed.googleAiModeKeywords)
    assertEquals(7, parsed.gemini)
    assertEquals(5, parsed.perplexity)
    assertEquals(2, parsed.copilot)
    assertEquals(1, parsed.grok)

    val missingState = com.example.network.AhrefsApiClient.fetchAiResponsesCount(
      target = "globalvisajobs.website/",
      apiKeyOverride = "MY_AHREFS_API_KEY"
    )
    assertTrue(missingState is com.example.network.AhrefsApiClient.AiResponsesFetchState.MissingApiKey)
  }

  @Test
  fun testAdminOwnerAccessGateOnlyAllowsVincentMwangangi() {
    assertEquals("vincentmwangangi28@gmail.com", com.example.ui.ADMIN_OWNER_EMAIL)
    assertTrue(com.example.ui.isAdminOwner("vincentmwangangi28@gmail.com"))
    assertTrue(com.example.ui.isAdminOwner("  VincentMwangangi28@GMAIL.COM  "))
    assertFalse(com.example.ui.isAdminOwner(null))
    assertFalse(com.example.ui.isAdminOwner(""))
    assertFalse(com.example.ui.isAdminOwner("candidate@globalvisajobs.website"))
    assertFalse(com.example.ui.isAdminOwner("vincentmwangangi28@yahoo.com"))
    assertFalse(com.example.ui.isAdminOwner("other.admin@gmail.com"))
  }

  @Test
  fun testDefaultJobsContainsUpdated2026SearchEngineJobs() {
    val jobs = com.example.data.DefaultJobs.list
    val ids = jobs.map { it.id }
    assertEquals(ids.size, ids.toSet().size)

    val expectedSearchEngineIds = listOf(
      "se_2026_uk_nhs_acute_nurse",
      "se_2026_uk_wise_platform",
      "se_2026_de_personio_cloud",
      "se_2026_de_agilerobots",
      "se_2026_nl_adyen_fintech",
      "se_2026_ca_vch_icu_nurse",
      "se_2026_ca_wealthsimple_gts",
      "se_2026_au_nsw_nurse_482",
      "se_2026_au_wsp_civil_482",
      "se_2026_ie_hse_icu_nurse",
      "se_2026_us_mayo_bioinformatics",
      "se_2026_ae_g42_genai",
      "se_2026_ke_safaricom_cloud",
      "se_2026_ke_kplc_grid",
      "se_2026_ke_cpsb_medical"
    )

    val freshJobs = jobs.filter { it.id in expectedSearchEngineIds }
    assertEquals(15, freshJobs.size)
    assertTrue(freshJobs.all { it.datePosted in setOf("2026-11-27", "2026-11-28") })
    assertTrue(freshJobs.all { it.applicationUrl.startsWith("https://") && !it.applicationUrl.contains("example.com") })
    assertTrue(freshJobs.any { it.visaType.contains("Subclass 482") })
    assertTrue(freshJobs.any { it.visaType.contains("EU Blue Card") })
    assertTrue(freshJobs.any { it.visaType.contains("Health and Care Worker Visa") })
    assertTrue(freshJobs.any { it.visaType.contains("H-1B Cap-Exempt") })
  }

  @Test
  fun testAutomationCronSchedulesAndHelpers() {
    val crons = com.example.automation.CronJobId.entries
    assertEquals(4, crons.size)
    assertTrue(crons.first { it == com.example.automation.CronJobId.SEARCH_ENGINE_JOB_SYNC }.defaultEnabled)
    assertTrue(crons.first { it == com.example.automation.CronJobId.ALERT_DIGEST_MATCHER }.defaultEnabled)
    assertTrue(crons.first { it == com.example.automation.CronJobId.DOC_EXPIRY_WATCHDOG }.defaultEnabled)
    assertTrue(crons.first { it == com.example.automation.CronJobId.SEO_AHREFS_SITE_AUDIT }.ownerOnly)
    assertFalse(crons.first { it == com.example.automation.CronJobId.SEARCH_ENGINE_JOB_SYNC }.ownerOnly)

    val now = 1_795_000_000_000L
    val next6h = com.example.automation.AutomationCronHelpers.computeNextRunTimestamp(
      now,
      com.example.automation.CronScheduleInterval.SIX_HOURS
    )
    assertEquals(now + 360L * 60_000L, next6h)
    assertEquals("0 */6 * * *", com.example.automation.CronScheduleInterval.SIX_HOURS.cronExpression)
    assertEquals("in 6h 0m", com.example.automation.AutomationCronHelpers.formatCountdownUntil(next6h, now))

    val yaml = com.example.automation.AutomationCronHelpers.renderGitHubActionsCronYaml("0 */6 * * *")
    assertTrue(yaml.contains("cron: '0 */6 * * *'"))
    assertTrue(yaml.contains("sitemap.xml"))
    assertTrue(yaml.contains("RENDER_DEPLOY_HOOK_URL"))
  }

  @Test
  fun testRenderDeployClientValidationAndParsing() = runBlocking {
    val validSampleHook = "https://api.render.com/deploy/srv-sample123456?key=sampleDummyKey"
    assertTrue(com.example.network.RenderDeployClient.isValidRenderDeployHookUrl(validSampleHook))
    assertEquals("srv-sample123456", com.example.network.RenderDeployClient.extractServiceId(validSampleHook))

    assertFalse(com.example.network.RenderDeployClient.isValidRenderDeployHookUrl("MY_RENDER_DEPLOY_HOOK_URL"))
    assertFalse(com.example.network.RenderDeployClient.isValidRenderDeployHookUrl("http://api.render.com/deploy/srv-sample123456?key=abc"))
    assertFalse(com.example.network.RenderDeployClient.isValidRenderDeployHookUrl("https://evil.example.com/deploy/srv-sample123456?key=abc"))
    assertFalse(com.example.network.RenderDeployClient.isValidRenderDeployHookUrl("https://api.render.com/deploy/srv-sample123456"))

    assertEquals(
      "dep-abc123",
      com.example.network.RenderDeployClient.parseDeployIdFromJson("""{"deploy":{"id":"dep-abc123"}}""")
    )

    val missingState = com.example.network.RenderDeployClient.triggerDeploy("MY_RENDER_DEPLOY_HOOK_URL")
    assertTrue(missingState is com.example.network.RenderDeployClient.DeployTriggerState.MissingHookUrl)
  }

  @Test
  fun testAhrefsOpportunitiesDeployedStatusAndUrls() {
    val items = com.example.ui.defaultAhrefsOpportunities
    assertEquals(12, items.size)
    val resolved = items.filter { it.status == com.example.ui.OpportunityStatus.RESOLVED }
    val outreachInProgress = items.filter { it.status == com.example.ui.OpportunityStatus.IN_PROGRESS }
    assertEquals(10, resolved.size)
    assertEquals(2, outreachInProgress.size)
    assertTrue(outreachInProgress.any { it.id == "links_link_intersect" })
    assertTrue(outreachInProgress.any { it.id == "links_unlinked_brand_mentions" })
    assertTrue(items.any { it.targetUrl.contains("/uk-skilled-worker-visa-jobs/") })
    assertTrue(items.any { it.targetUrl.contains("/canada-lmia-sponsorship-jobs/") })
    assertTrue(items.any { it.targetUrl.contains("/usa-h1b-cap-exempt-jobs/") })
    assertTrue(items.any { it.targetUrl.contains("/kenya-county-cpsb-jobs/") })
    assertTrue(items.any { it.targetUrl.contains("/verified-visa-sponsors/") })
  }

  @Test
  fun testBacklinkOutreachTargetsAndPitchGeneration() {
    val targets = com.example.ui.defaultBacklinkOutreachTargets
    assertEquals(7, targets.size)
    assertEquals(4, targets.count { it.channelType == com.example.ui.OutreachChannelType.LINK_INTERSECT })
    assertEquals(3, targets.count { it.channelType == com.example.ui.OutreachChannelType.UNLINKED_MENTION })

    targets.forEach { target ->
      assertTrue(target.targetLandingUrl.startsWith("https://globalvisajobs.website/"))
      val pitch = com.example.ui.buildPersonalizedOutreachPitch(target)
      assertTrue(pitch.contains(target.publisherName))
      assertTrue(pitch.contains(target.targetLandingUrl))
      assertTrue(pitch.contains(target.recommendedAnchor))
      assertTrue(pitch.contains("Vincent Mwangangi"))
    }
  }
}


