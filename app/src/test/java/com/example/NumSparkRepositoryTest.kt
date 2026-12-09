package com.example

import com.example.data.backup.BackupParseResult
import com.example.data.backup.PotatoMathBackupCodec
import com.example.data.local.ClaimedChestEntity
import com.example.data.local.DailyActivityCount
import com.example.data.local.DailyMissionEntity
import com.example.data.local.MemoryFactEntity
import com.example.data.local.MistakeRecordEntity
import com.example.data.local.ModeRecordSummary
import com.example.data.local.NumSparkDao
import com.example.data.local.OperationStatEntity
import com.example.data.local.QuestProgressEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UnlockedRewardEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.Difficulty
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.OperationType
import com.example.data.model.QuestNode
import com.example.data.model.QuestRuleType
import com.example.data.repository.NumSparkRepository
import com.example.data.repository.RedeemCodeResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Fast, offline-safe JVM unit tests for [NumSparkRepository], covering streaks,
 * automatic Streak Freeze consumption, coin purchases & balance guards, promo codes,
 * settings theme overrides, and Quest star grading + 3-fail adaptive assist.
 */
class NumSparkRepositoryTest {

    private lateinit var dao: FakeNumSparkDao
    private lateinit var repo: NumSparkRepository

    @Before
    fun setUp() {
        GameCatalog.resetHiddenEventOverridesForTesting()
        dao = FakeNumSparkDao()
        repo = NumSparkRepository(dao)
    }

    @After
    fun tearDown() {
        GameCatalog.resetHiddenEventOverridesForTesting()
    }

    // -------------------------------------------------------------------------
    // 1. Streaks & Automatic Streak Freeze Protection
    // -------------------------------------------------------------------------

    @Test
    fun streak_firstSessionAndSameDayRepeat_remainsOne() = runBlocking {
        repo.ensureInitialized()
        val first = repo.recordCompletedSession(
            mode = GameMode.SPEED_DRILL,
            difficulty = Difficulty.EASY,
            durationSeconds = 60,
            elapsedSeconds = 60,
            correctCount = 12,
            wrongCount = 1,
            score = 400,
            maxCombo = 6,
            peakTier = 1,
            attempts = emptyList()
        )
        assertFalse(first.streakFreezeUsed)
        assertEquals(1, dao.currentProfile().currentStreak)
        assertEquals(1, dao.currentProfile().bestStreak)

        // Playing again the same day must not double-increment streak
        repo.recordCompletedSession(
            mode = GameMode.SPEED_DRILL,
            difficulty = Difficulty.EASY,
            durationSeconds = 60,
            elapsedSeconds = 60,
            correctCount = 10,
            wrongCount = 0,
            score = 350,
            maxCombo = 10,
            peakTier = 1,
            attempts = emptyList()
        )
        assertEquals(1, dao.currentProfile().currentStreak)
    }

    @Test
    fun streak_nextDayIncrementsWithoutConsumingFreeze() = runBlocking {
        val today = repo.currentEpochDay()
        dao.upsertProfile(
            UserProfileEntity(
                currentStreak = 4,
                bestStreak = 4,
                lastPlayedEpochDay = today - 1L,
                streakFreezes = 2,
                frostEventFirstSeenEpochDay = today
            )
        )

        val result = repo.recordCompletedSession(
            mode = GameMode.SPEED_DRILL,
            difficulty = Difficulty.MEDIUM,
            durationSeconds = 60,
            elapsedSeconds = 55,
            correctCount = 15,
            wrongCount = 1,
            score = 600,
            maxCombo = 8,
            peakTier = 2,
            attempts = emptyList()
        )

        assertFalse(result.streakFreezeUsed)
        assertEquals(5, dao.currentProfile().currentStreak)
        assertEquals(5, dao.currentProfile().bestStreak)
        assertEquals(2, dao.currentProfile().streakFreezes)
    }

    @Test
    fun streak_twoDayGapWithFreeze_consumesOneFreezeAndPreservesStreak() = runBlocking {
        val today = repo.currentEpochDay()
        dao.upsertProfile(
            UserProfileEntity(
                currentStreak = 6,
                bestStreak = 6,
                lastPlayedEpochDay = today - 2L,
                streakFreezes = 2,
                frostEventFirstSeenEpochDay = today
            )
        )

        val result = repo.recordCompletedSession(
            mode = GameMode.SPEED_DRILL,
            difficulty = Difficulty.MEDIUM,
            durationSeconds = 60,
            elapsedSeconds = 60,
            correctCount = 10,
            wrongCount = 0,
            score = 500,
            maxCombo = 10,
            peakTier = 1,
            attempts = emptyList()
        )

        assertTrue("Expected Streak Freeze to trigger on 2-day gap", result.streakFreezeUsed)
        assertEquals(7, dao.currentProfile().currentStreak)
        assertEquals(7, dao.currentProfile().bestStreak)
        assertEquals(1, dao.currentProfile().streakFreezes)
    }

    @Test
    fun streak_twoDayGapWithoutFreeze_resetsToOne() = runBlocking {
        val today = repo.currentEpochDay()
        dao.upsertProfile(
            UserProfileEntity(
                currentStreak = 9,
                bestStreak = 9,
                lastPlayedEpochDay = today - 2L,
                streakFreezes = 0,
                frostEventFirstSeenEpochDay = today
            )
        )

        val result = repo.recordCompletedSession(
            mode = GameMode.SPEED_DRILL,
            difficulty = Difficulty.EASY,
            durationSeconds = 60,
            elapsedSeconds = 60,
            correctCount = 8,
            wrongCount = 2,
            score = 250,
            maxCombo = 4,
            peakTier = 1,
            attempts = emptyList()
        )

        assertFalse(result.streakFreezeUsed)
        assertEquals(1, dao.currentProfile().currentStreak)
        assertEquals(9, dao.currentProfile().bestStreak)
    }

    @Test
    fun streak_threeDayGap_resetsEvenWithFreezesAndDoesNotWasteFreeze() = runBlocking {
        val today = repo.currentEpochDay()
        dao.upsertProfile(
            UserProfileEntity(
                currentStreak = 12,
                bestStreak = 12,
                lastPlayedEpochDay = today - 3L,
                streakFreezes = 3,
                frostEventFirstSeenEpochDay = today
            )
        )

        val result = repo.recordCompletedSession(
            mode = GameMode.SPEED_DRILL,
            difficulty = Difficulty.EASY,
            durationSeconds = 60,
            elapsedSeconds = 60,
            correctCount = 10,
            wrongCount = 0,
            score = 320,
            maxCombo = 10,
            peakTier = 1,
            attempts = emptyList()
        )

        assertFalse(result.streakFreezeUsed)
        assertEquals(1, dao.currentProfile().currentStreak)
        assertEquals(3, dao.currentProfile().streakFreezes)
    }

    @Test
    fun grantTrainingBonus_appliesStreakFreezeOnTwoDayGap() = runBlocking {
        val today = repo.currentEpochDay()
        dao.upsertProfile(
            UserProfileEntity(
                sparkCoins = 50,
                currentStreak = 5,
                bestStreak = 5,
                lastPlayedEpochDay = today - 2L,
                streakFreezes = 1,
                frostEventFirstSeenEpochDay = today
            )
        )

        repo.grantTrainingBonus(coins = 30, xp = 40, solvedCount = 1, workoutStepBit = 4)

        val updated = dao.currentProfile()
        assertEquals(80, updated.sparkCoins)
        assertEquals(6, updated.currentStreak)
        assertEquals(0, updated.streakFreezes)
        assertEquals(today, updated.lastPlayedEpochDay)
    }

    // -------------------------------------------------------------------------
    // 2. Coin Purchases, Balance Guards & Missions
    // -------------------------------------------------------------------------

    @Test
    fun buyOrEquipMascot_enforcesBalanceAndNeverDoubleCharges() = runBlocking {
        val today = repo.currentEpochDay()
        val mochi = GameCatalog.getMascotById("mascot_mochi") // costCoins = 400
        dao.upsertProfile(
            UserProfileEntity(sparkCoins = mochi.costCoins - 1, frostEventFirstSeenEpochDay = today)
        )

        val failedBuy = repo.buyOrEquipMascot(mochi, alreadyUnlocked = false)
        assertFalse("Should block purchase when 1 coin short", failedBuy)
        assertFalse(dao.isRewardUnlocked(mochi.id))
        assertEquals(mochi.costCoins - 1, dao.currentProfile().sparkCoins)

        // Fund enough coins and buy
        dao.upsertProfile(dao.currentProfile().copy(sparkCoins = mochi.costCoins + 250))
        val bought = repo.buyOrEquipMascot(mochi, alreadyUnlocked = false)
        assertTrue(bought)
        assertTrue(dao.isRewardUnlocked(mochi.id))
        assertEquals(250, dao.currentProfile().sparkCoins)
        assertEquals(mochi.id, dao.currentProfile().equippedMascotId)

        // Re-equipping even if UI passes alreadyUnlocked=false must not double-charge
        val reEquip = repo.buyOrEquipMascot(mochi, alreadyUnlocked = false)
        assertTrue(reEquip)
        assertEquals(250, dao.currentProfile().sparkCoins)
    }

    @Test
    fun purchaseOrEquipReward_enforcesExclusiveMascotAndDeductsOnce() = runBlocking {
        val today = repo.currentEpochDay()
        val mochiBow = GameCatalog.rewards.first { it.id == "hat_mochi_bow" }
        dao.upsertProfile(
            UserProfileEntity(sparkCoins = 1_000, frostEventFirstSeenEpochDay = today)
        )

        // Cannot buy Mochi-exclusive hat before unlocking Mochi
        val blocked = repo.purchaseOrEquipReward(mochiBow, alreadyUnlocked = false)
        assertFalse("Should block mascot-exclusive item if mascot not owned", blocked)
        assertEquals(1_000, dao.currentProfile().sparkCoins)

        // Unlock Mochi, then buy Mochi's bow
        dao.insertUnlockedReward(UnlockedRewardEntity("mascot_mochi"))
        val bought = repo.purchaseOrEquipReward(mochiBow, alreadyUnlocked = false)
        assertTrue(bought)
        assertEquals(1_000 - mochiBow.costCoins, dao.currentProfile().sparkCoins)
        assertEquals(mochiBow.id, dao.currentProfile().equippedHatId)

        // Second call equips for free
        val reEquipped = repo.purchaseOrEquipReward(mochiBow, alreadyUnlocked = true)
        assertTrue(reEquipped)
        assertEquals(1_000 - mochiBow.costCoins, dao.currentProfile().sparkCoins)
    }

    @Test
    fun buyStreakFreeze_respectsCostAndMaxCap() = runBlocking {
        dao.upsertProfile(
            UserProfileEntity(
                sparkCoins = GameCatalog.STREAK_FREEZE_COST * 2,
                streakFreezes = GameCatalog.STREAK_FREEZE_MAX - 1
            )
        )

        val (ok1, _) = repo.buyStreakFreeze()
        assertTrue(ok1)
        assertEquals(GameCatalog.STREAK_FREEZE_MAX, dao.currentProfile().streakFreezes)
        assertEquals(GameCatalog.STREAK_FREEZE_COST, dao.currentProfile().sparkCoins)

        // At max cap -> must fail without charging coins
        val (ok2, _) = repo.buyStreakFreeze()
        assertFalse(ok2)
        assertEquals(GameCatalog.STREAK_FREEZE_MAX, dao.currentProfile().streakFreezes)
        assertEquals(GameCatalog.STREAK_FREEZE_COST, dao.currentProfile().sparkCoins)

        // Insufficient funds guard
        dao.upsertProfile(
            UserProfileEntity(
                sparkCoins = GameCatalog.STREAK_FREEZE_COST - 10,
                streakFreezes = 0
            )
        )
        val (ok3, _) = repo.buyStreakFreeze()
        assertFalse(ok3)
        assertEquals(0, dao.currentProfile().streakFreezes)
        assertEquals(GameCatalog.STREAK_FREEZE_COST - 10, dao.currentProfile().sparkCoins)
    }

    @Test
    fun claimMission_rewardsOnceAndPreventsDoubleClaim() = runBlocking {
        repo.ensureInitialized()
        val today = repo.currentEpochDay()
        val mission = dao.getMissionsOnce(today, "DAILY").first()

        // Incomplete mission cannot be claimed
        assertFalse(repo.claimMission(mission))

        // Mark completed
        val completed = mission.copy(currentCount = mission.targetCount)
        dao.upsertDailyMission(completed)
        val coinsBefore = dao.currentProfile().sparkCoins

        assertTrue(repo.claimMission(completed))
        assertEquals(coinsBefore + mission.rewardCoins, dao.currentProfile().sparkCoins)

        // Second attempt must be rejected
        assertFalse(repo.claimMission(completed))
        assertEquals(coinsBefore + mission.rewardCoins, dao.currentProfile().sparkCoins)
    }

    // -------------------------------------------------------------------------
    // 3. Promo Codes (FRENCHFRIES, GETFREYA, GETLIMITED2, GETLIMITED3)
    // -------------------------------------------------------------------------

    @Test
    fun redeemCode_frenchFries_grantsCoinsAndNormalizesInput() = runBlocking {
        repo.ensureInitialized()
        val first = repo.redeemCode("  french fries ")
        assertTrue(first is RedeemCodeResult.CoinsGranted)
        assertEquals(99_999, dao.currentProfile().sparkCoins)

        val second = repo.redeemCode("FRENCHFRIES")
        assertTrue(second is RedeemCodeResult.CoinsGranted)
        assertEquals(109_999, dao.currentProfile().sparkCoins)
    }

    @Test
    fun redeemCode_getFreya_unlocksWithinWindowAndRejectsAfterExpiry() = runBlocking {
        val today = repo.currentEpochDay()
        // Expired window (31 days after first seen)
        dao.upsertProfile(UserProfileEntity(frostEventFirstSeenEpochDay = today - 31L))
        val expired = repo.redeemCode("GETFREYA")
        assertTrue("Expired GETFREYA should fail", expired is RedeemCodeResult.Failed)
        assertFalse(dao.isRewardUnlocked(GameCatalog.FROST_QUEEN_MASCOT_ID))

        // Active window (day 5 of 30)
        dao.upsertProfile(UserProfileEntity(frostEventFirstSeenEpochDay = today - 5L))
        val unlocked = repo.redeemCode("getfreya")
        assertTrue(unlocked is RedeemCodeResult.MascotUnlocked)
        assertFalse((unlocked as RedeemCodeResult.MascotUnlocked).alreadyOwned)
        assertTrue(dao.isRewardUnlocked(GameCatalog.FROST_QUEEN_MASCOT_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.FROST_THEME_BOREALIS_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.FROST_THEME_GLACIER_ID))
        assertEquals(GameCatalog.FROST_QUEEN_MASCOT_ID, dao.currentProfile().equippedMascotId)
    }

    @Test
    fun redeemCode_limited2AndLimited3_unhideUnlockAndRejectInvalid() = runBlocking {
        repo.ensureInitialized()
        assertTrue(GameCatalog.isAureliaEventActive)
        assertFalse(GameCatalog.isCinderellaEventActive)

        val aurelia = GameCatalog.getMascotById(GameCatalog.AURELIA_MASCOT_ID)
        dao.upsertProfile(dao.currentProfile().copy(sparkCoins = 6000, onboardingCompleted = true))

        // Before Dec 15 8:00 AM (e.g., Dec 15 at 7 AM), Aurelia popup & purchase are locked without burning popup opens
        GameCatalog.overrideCalendarForTesting = Triple(12, 15, 7)
        assertFalse(repo.consumeAureliaPromoPopupIfEligible())
        assertEquals(0, dao.currentProfile().aureliaPromoPopupShownCount)
        assertFalse(repo.buyOrEquipMascot(aurelia, alreadyUnlocked = false))

        // Starting Dec 15 at 8:00 AM, launch popup appears for the first 3 app opens then stops
        GameCatalog.overrideCalendarForTesting = Triple(12, 15, 8)
        assertTrue(repo.consumeAureliaPromoPopupIfEligible())
        assertTrue(repo.consumeAureliaPromoPopupIfEligible())
        assertTrue(repo.consumeAureliaPromoPopupIfEligible())
        assertFalse(repo.consumeAureliaPromoPopupIfEligible())
        assertEquals(3, dao.currentProfile().aureliaPromoPopupShownCount)

        // Buying Aurelia with coins automatically gifts both of her free full-app UI themes
        dao.upsertProfile(dao.currentProfile().copy(aureliaPromoPopupShownCount = 1))
        assertTrue(repo.buyOrEquipMascot(aurelia, alreadyUnlocked = false))
        assertEquals(500, dao.currentProfile().sparkCoins)
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_MASCOT_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_THEME_LANTERN_NIGHT_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_THEME_SUNDROP_BLOOM_ID))
        assertFalse(repo.consumeAureliaPromoPopupIfEligible())

        val res2 = repo.redeemCode("GETLIMITED2")
        assertTrue(res2 is RedeemCodeResult.MascotUnlocked)
        assertTrue(GameCatalog.isAureliaEventActive)
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_MASCOT_ID))
        assertEquals(GameCatalog.AURELIA_MASCOT_ID, dao.currentProfile().equippedMascotId)

        val res3 = repo.redeemCode("GETLIMITED3")
        assertTrue(res3 is RedeemCodeResult.MascotUnlocked)
        assertTrue(GameCatalog.isCinderellaEventActive)
        assertTrue(dao.isRewardUnlocked(GameCatalog.CINDERELLA_MASCOT_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.CINDERELLA_THEME_MIDNIGHT_BALL_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.CINDERELLA_THEME_GLASS_SLIPPER_ID))
        assertEquals(GameCatalog.CINDERELLA_MASCOT_ID, dao.currentProfile().equippedMascotId)

        val coinsBefore = dao.currentProfile().sparkCoins
        val invalid = repo.redeemCode("NOT_A_REAL_CODE")
        assertTrue(invalid is RedeemCodeResult.Failed)
        assertEquals(coinsBefore, dao.currentProfile().sparkCoins)
    }

    @Test
    fun settingsThemeUpdates_resetEquippedFullAppThemeToDefault() = runBlocking {
        dao.upsertProfile(
            UserProfileEntity(equippedThemeId = GameCatalog.FROST_THEME_GLACIER_ID)
        )
        repo.updateSurfaceTheme("dark_obsidian")
        assertEquals("dark_obsidian", dao.currentProfile().surfaceThemeId)
        assertTrue(dao.currentProfile().darkThemeEnabled)
        assertEquals(GameCatalog.DEFAULT_THEME_ID, dao.currentProfile().equippedThemeId)

        dao.upsertProfile(
            dao.currentProfile().copy(equippedThemeId = GameCatalog.FROST_THEME_BOREALIS_ID)
        )
        repo.updateAccentColor("accent_emerald")
        assertEquals("accent_emerald", dao.currentProfile().accentColorId)
        assertEquals(GameCatalog.DEFAULT_THEME_ID, dao.currentProfile().equippedThemeId)
    }

    // -------------------------------------------------------------------------
    // 4. Quest Star Grading & 3-Fail Adaptive Assist
    // -------------------------------------------------------------------------

    @Test
    fun questNodeEvaluateStars_respectsCountAccuracyAndComboThresholds() {
        val node = QuestNode(
            id = "test_node",
            chapter = 1,
            chapterName = "Test Chapter",
            stageNumber = 1,
            title = "Combo Precision",
            subtitle = "Test",
            ruleType = QuestRuleType.COMBO,
            difficulty = Difficulty.MEDIUM,
            durationSeconds = 60,
            targetCorrect = 15,
            targetAccuracy = 80,
            targetCombo = 6,
            operation = OperationType.ADD,
            rewardCoins = 50,
            rewardXp = 60,
            assistEligible = true
        )

        // Miss count, accuracy, or combo -> 0 stars
        assertEquals(0, node.evaluateStars(correctCount = 14, accuracyPercent = 95, maxCombo = 10))
        assertEquals(0, node.evaluateStars(correctCount = 20, accuracyPercent = 79, maxCombo = 10))
        assertEquals(0, node.evaluateStars(correctCount = 20, accuracyPercent = 95, maxCombo = 5))

        // Exact 1-star pass
        assertEquals(1, node.evaluateStars(correctCount = 15, accuracyPercent = 80, maxCombo = 6))

        // 2-star pass
        assertEquals(
            2,
            node.evaluateStars(
                correctCount = node.twoStarTarget,
                accuracyPercent = node.twoStarAccuracy,
                maxCombo = 6
            )
        )

        // 3-star pass
        assertEquals(
            3,
            node.evaluateStars(
                correctCount = node.threeStarTarget,
                accuracyPercent = node.threeStarAccuracy,
                maxCombo = 6
            )
        )
    }

    @Test
    fun questProgress_threeFailsActivateAdaptiveAssistAndClearResetsCounter() = runBlocking {
        repo.ensureInitialized()
        val assistNode = GameCatalog.questNodes.first { it.assistEligible }
        val assistedNode = assistNode.withAdaptiveAssist(true)
        assertTrue(assistedNode.targetCorrect < assistNode.targetCorrect)

        // Fail 3 times in a row
        var lastSummary = repo.recordCompletedSession(
            mode = GameMode.QUEST,
            difficulty = assistNode.difficulty,
            durationSeconds = assistNode.durationSeconds,
            elapsedSeconds = assistNode.durationSeconds,
            correctCount = 2,
            wrongCount = 8,
            score = 40,
            maxCombo = 1,
            peakTier = 1,
            attempts = emptyList(),
            questNodeId = assistNode.id
        )
        assertFalse(lastSummary.questCleared)
        assertFalse(lastSummary.questAssistNextRun)
        assertEquals(1, dao.getQuestProgressOnce(assistNode.id)?.consecutiveFailures)

        lastSummary = repo.recordCompletedSession(
            mode = GameMode.QUEST,
            difficulty = assistNode.difficulty,
            durationSeconds = assistNode.durationSeconds,
            elapsedSeconds = assistNode.durationSeconds,
            correctCount = 2,
            wrongCount = 8,
            score = 40,
            maxCombo = 1,
            peakTier = 1,
            attempts = emptyList(),
            questNodeId = assistNode.id
        )
        assertFalse(lastSummary.questAssistNextRun)
        assertEquals(2, dao.getQuestProgressOnce(assistNode.id)?.consecutiveFailures)

        lastSummary = repo.recordCompletedSession(
            mode = GameMode.QUEST,
            difficulty = assistNode.difficulty,
            durationSeconds = assistNode.durationSeconds,
            elapsedSeconds = assistNode.durationSeconds,
            correctCount = 2,
            wrongCount = 8,
            score = 40,
            maxCombo = 1,
            peakTier = 1,
            attempts = emptyList(),
            questNodeId = assistNode.id
        )
        assertTrue("3rd consecutive fail must flag adaptive assist for next run", lastSummary.questAssistNextRun)
        assertEquals(3, dao.getQuestProgressOnce(assistNode.id)?.consecutiveFailures)

        // 4th run meets eased assist target (below normal target) -> clears with 1 star & resets failures
        val assistedClear = repo.recordCompletedSession(
            mode = GameMode.QUEST,
            difficulty = assistedNode.difficulty,
            durationSeconds = assistNode.durationSeconds,
            elapsedSeconds = assistNode.durationSeconds,
            correctCount = assistedNode.targetCorrect,
            wrongCount = 0,
            score = 300,
            maxCombo = maxOf(assistedNode.targetCombo, assistedNode.targetCorrect),
            peakTier = 1,
            attempts = emptyList(),
            questNodeId = assistNode.id,
            questAssistApplied = true
        )
        assertTrue(assistedClear.questAssistActive)
        assertTrue(assistedClear.questCleared)
        assertEquals(1, assistedClear.questStarsEarned)
        val saved = dao.getQuestProgressOnce(assistNode.id)
        assertEquals(1, saved?.starsEarned)
        assertEquals(0, saved?.consecutiveFailures)
    }

    // -------------------------------------------------------------------------
    // 5. Full-Database Import / Export Backup & SHA-256 Integrity Validation
    // -------------------------------------------------------------------------

    @Test
    fun backupExportAndRestore_roundTripsAllNineTablesAndHiddenMarkers() = runBlocking {
        repo.ensureInitialized()
        val today = repo.currentEpochDay()

        // Populate rich data across all 9 Room tables (including Unicode & escaped characters)
        dao.upsertProfile(
            dao.currentProfile().copy(
                displayName = "Navya \"Ace\" ✨",
                xp = 4850,
                level = 12,
                sparkCoins = 7420,
                currentStreak = 14,
                bestStreak = 21,
                lastPlayedEpochDay = today,
                botElo = 1380,
                totalSolved = 540,
                totalCorrect = 512,
                bestQpm = 42.5,
                bestScore = 3980,
                autoSubmitEnabled = false,
                hapticsEnabled = false,
                soundEnabled = true,
                sfxVolume = 0.65f,
                soundPackId = "arcade",
                surfaceThemeId = "dark_obsidian",
                darkThemeEnabled = true,
                accentColorId = "accent_emerald",
                equippedMascotId = GameCatalog.AURELIA_MASCOT_ID,
                equippedHatId = "hat_pascal_pal",
                equippedColorId = "color_sundrop_silk",
                equippedFxId = "fx_lantern_flotilla",
                equippedThemeId = GameCatalog.AURELIA_THEME_LANTERN_NIGHT_ID,
                equippedTitleId = "title_sundrop_luminary",
                mascotBondXp = 410,
                streakFreezes = 3,
                prestigeStars = 2,
                onboardingCompleted = true,
                dailyGoalMinutes = 15,
                reminderEnabled = true,
                reminderHour = 20,
                reminderMinute = 30,
                numpadCalculatorLayout = true,
                completedLessonIds = "lesson_1,lesson_2",
                aureliaPromoPopupShownCount = 2
            )
        )
        dao.insertSession(
            SessionHistoryEntity(
                epochDay = today,
                mode = GameMode.BOT_DUEL.name,
                difficulty = Difficulty.MEDIUM.name,
                durationSeconds = 120,
                totalAnswered = 35,
                correctCount = 33,
                wrongCount = 2,
                accuracyPercent = 94,
                score = 2150,
                qpm = 28.4,
                maxCombo = 19,
                peakTier = 3,
                xpEarned = 260,
                coinsEarned = 180,
                botName = "Nova",
                botScore = 1900,
                wonBotMatch = true,
                questNodeId = null
            )
        )
        dao.upsertQuestProgress(
            QuestProgressEntity(
                nodeId = "q_1",
                starsEarned = 3,
                bestScore = 1240,
                bestAccuracy = 98,
                consecutiveFailures = 0
            )
        )
        listOf(
            GameCatalog.AURELIA_MASCOT_ID,
            GameCatalog.UNHIDE_LIMITED_2_MARKER,
            "hat_pascal_pal",
            "color_sundrop_silk",
            "fx_lantern_flotilla",
            "title_sundrop_luminary"
        ).forEach { dao.insertUnlockedReward(UnlockedRewardEntity(it)) }
        dao.insertClaimedChest(ClaimedChestEntity("chapter_1"))
        dao.upsertOperationStat(OperationStatEntity("MUL", totalAttempts = 120, correctAttempts = 114, totalResponseMs = 95_000L))
        dao.upsertMemoryFact(MemoryFactEntity("tbl_17_8", "tables", attempts = 10, correct = 9, streak = 4, avgResponseMs = 1850L, bestResponseMs = 1100L))
        dao.upsertMistake(MistakeRecordEntity("17 × 8", correctAnswer = 136, lastWrongAnswer = "126", hint = "10×8 + 7×8", operation = "MUL", missCount = 2, redemptionStreak = 1, mastered = false))

        // Also verify custom daily mission progress round-trips intact
        dao.upsertDailyMission(
            DailyMissionEntity(
                missionKey = "D_${today}_1_solve",
                epochDay = today,
                periodType = "DAILY",
                missionType = "SOLVE_COUNT",
                title = "Solve 40 calculations today",
                targetCount = 40,
                currentCount = 27,
                rewardCoins = 50,
                rewardXp = 65,
                claimed = false
            )
        )

        // Export JSON backup
        val (exportedJson, exportSummary) = repo.exportBackupJson()
        assertEquals("Navya \"Ace\" ✨", exportSummary.displayName)
        assertEquals(7420, exportSummary.sparkCoins)
        assertEquals(1, exportSummary.sessionCount)
        assertEquals(3, exportSummary.totalQuestStars)

        // Completely wipe and overwrite local DB with a fresh beginner account
        GameCatalog.resetHiddenEventOverridesForTesting()
        dao.clearAllProfiles()
        dao.clearAllSessions()
        dao.clearAllQuestProgress()
        dao.clearAllUnlockedRewards()
        dao.clearAllClaimedChests()
        dao.clearAllDailyMissions()
        dao.clearAllOperationStats()
        dao.clearAllMemoryFacts()
        dao.clearAllMistakes()
        dao.upsertProfile(UserProfileEntity(displayName = "FreshPhone", sparkCoins = 50, level = 1))
        assertEquals("FreshPhone", dao.currentProfile().displayName)
        assertTrue(dao.getAllSessionsOnce().isEmpty())

        // Validate & restore backup
        val parsed = repo.parseAndValidateBackup(exportedJson)
        assertTrue("Expected valid backup parse result", parsed is BackupParseResult.Valid)
        val valid = parsed as BackupParseResult.Valid
        val restored = repo.restoreBackupSnapshot(valid.snapshot)
        val restoredSummary = restored.summary

        assertEquals("Navya \"Ace\" ✨", restoredSummary.displayName)
        assertEquals("Navya \"Ace\" ✨", restored.profile.displayName)
        assertEquals("Navya \"Ace\" ✨", dao.currentProfile().displayName)
        assertEquals(7420, dao.currentProfile().sparkCoins)
        assertEquals(12, dao.currentProfile().level)
        assertEquals(14, dao.currentProfile().currentStreak)
        assertEquals(GameCatalog.AURELIA_MASCOT_ID, dao.currentProfile().equippedMascotId)
        assertEquals(GameCatalog.AURELIA_THEME_LANTERN_NIGHT_ID, dao.currentProfile().equippedThemeId)
        assertTrue(dao.currentProfile().numpadCalculatorLayout)
        assertEquals(20, dao.currentProfile().reminderHour)
        assertEquals(30, dao.currentProfile().reminderMinute)
        assertEquals(2, dao.currentProfile().aureliaPromoPopupShownCount)

        // Verify all other tables + auto-gifted free UI themes + hidden-event override sync
        assertEquals(1, dao.getAllSessionsOnce().size)
        assertEquals("Nova", dao.getAllSessionsOnce().first().botName)
        assertEquals(3, dao.getQuestProgressOnce("q_1")?.starsEarned)
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_MASCOT_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_THEME_LANTERN_NIGHT_ID))
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_THEME_SUNDROP_BLOOM_ID))
        assertTrue(GameCatalog.aureliaUnhiddenByCode)
        assertEquals(1, dao.getAllClaimedChestsOnce().size)
        assertEquals(27, dao.getMissionsOnce(today, "DAILY").first { it.missionKey == "D_${today}_1_solve" }.currentCount)
        assertEquals(114, dao.getOperationStatOnce("MUL")?.correctAttempts)
        assertEquals(4, dao.getMemoryFactOnce("tbl_17_8")?.streak)
        assertEquals("10×8 + 7×8", dao.getMistakeOnce("17 × 8")?.hint)
    }

    @Test
    fun backupValidation_rejectsTamperedCorruptedWrongAppAndFutureSchema() = runBlocking {
        repo.ensureInitialized()
        dao.upsertProfile(dao.currentProfile().copy(sparkCoins = 1234))
        val (validJson, _) = repo.exportBackupJson()

        // 1. Tampering even 1 digit fails SHA-256 integrity verification
        val tampered = validJson.replace("\"sparkCoins\": 1234", "\"sparkCoins\": 9999")
        val tamperedResult = repo.parseAndValidateBackup(tampered)
        assertTrue("Tampered backup must be rejected", tamperedResult is BackupParseResult.Invalid)
        assertTrue((tamperedResult as BackupParseResult.Invalid).reason.contains("integrity", ignoreCase = true))

        // 2. Non-Potato-Math JSON rejected
        val wrongApp = repo.parseAndValidateBackup("""{"app":"other_game","schemaVersion":1,"checksum":"abc","payload":{}}""")
        assertTrue(wrongApp is BackupParseResult.Invalid)

        // 3. Future schema version rejected gracefully
        val futureSchema = validJson.replace(
            "\"schemaVersion\": ${PotatoMathBackupCodec.CURRENT_SCHEMA_VERSION}",
            "\"schemaVersion\": 99"
        )
        val futureResult = repo.parseAndValidateBackup(futureSchema)
        assertTrue(futureResult is BackupParseResult.Invalid)
        assertTrue((futureResult as BackupParseResult.Invalid).reason.contains("newer version", ignoreCase = true))

        // 4. Malformed / truncated / empty JSON rejected
        assertTrue(repo.parseAndValidateBackup("") is BackupParseResult.Invalid)
        assertTrue(repo.parseAndValidateBackup("{not json") is BackupParseResult.Invalid)
        assertTrue(repo.parseAndValidateBackup(validJson.take(validJson.length / 2)) is BackupParseResult.Invalid)
    }
}

/**
 * In-memory [NumSparkDao] test double for deterministic, offline JVM unit tests.
 */
private class FakeNumSparkDao : NumSparkDao {
    private val profileFlow = MutableStateFlow<UserProfileEntity?>(null)
    private val sessionsFlow = MutableStateFlow<List<SessionHistoryEntity>>(emptyList())
    private val questFlow = MutableStateFlow<Map<String, QuestProgressEntity>>(emptyMap())
    private val rewardsFlow = MutableStateFlow<Map<String, UnlockedRewardEntity>>(emptyMap())
    private val chestsFlow = MutableStateFlow<Map<String, ClaimedChestEntity>>(emptyMap())
    private val missionsFlow = MutableStateFlow<Map<String, DailyMissionEntity>>(emptyMap())
    private val opStatsFlow = MutableStateFlow<Map<String, OperationStatEntity>>(emptyMap())
    private val memoryFactsFlow = MutableStateFlow<Map<String, MemoryFactEntity>>(emptyMap())
    private val mistakesFlow = MutableStateFlow<Map<String, MistakeRecordEntity>>(emptyMap())
    private var nextSessionId = 1L

    fun currentProfile(): UserProfileEntity = profileFlow.value ?: UserProfileEntity()

    override fun observeProfile(): Flow<UserProfileEntity?> = profileFlow
    override suspend fun getProfileOnce(): UserProfileEntity? = profileFlow.value
    override suspend fun upsertProfile(profile: UserProfileEntity) {
        profileFlow.value = profile
    }

    override suspend fun insertSession(session: SessionHistoryEntity): Long {
        val id = nextSessionId++
        sessionsFlow.value = listOf(session.copy(id = id)) + sessionsFlow.value
        return id
    }

    override suspend fun insertSessions(sessions: List<SessionHistoryEntity>) {
        sessionsFlow.value = sessions + sessionsFlow.value
    }

    override suspend fun getAllSessionsOnce(): List<SessionHistoryEntity> = sessionsFlow.value

    override fun observeRecentSessions(): Flow<List<SessionHistoryEntity>> =
        sessionsFlow.map { it.take(60) }

    override fun observeModeRecords(): Flow<List<ModeRecordSummary>> =
        sessionsFlow.map { list ->
            list.groupBy { it.mode }.map { (mode, runs) ->
                ModeRecordSummary(
                    mode = mode,
                    bestScore = runs.maxOf { it.score },
                    runCount = runs.size,
                    bestCombo = runs.maxOf { it.maxCombo },
                    bestAccuracy = runs.maxOf { it.accuracyPercent },
                    bestQpm = runs.maxOf { it.qpm }
                )
            }
        }

    override fun observeBeatenBotNames(): Flow<List<String>> =
        sessionsFlow.map { list ->
            list.filter { it.wonBotMatch && it.botName != null }.mapNotNull { it.botName }.distinct()
        }

    override fun observeDailyActivitySince(sinceEpochDay: Long): Flow<List<DailyActivityCount>> =
        sessionsFlow.map { list ->
            list.filter { it.epochDay >= sinceEpochDay }
                .groupBy { it.epochDay }
                .map { (day, runs) -> DailyActivityCount(day, runs.sumOf { it.totalAnswered }) }
        }

    override fun observeQuestProgress(): Flow<List<QuestProgressEntity>> =
        questFlow.map { it.values.toList() }

    override suspend fun getAllQuestProgressOnce(): List<QuestProgressEntity> =
        questFlow.value.values.toList()

    override suspend fun getQuestProgressOnce(nodeId: String): QuestProgressEntity? =
        questFlow.value[nodeId]

    override suspend fun upsertQuestProgress(progress: QuestProgressEntity) {
        questFlow.value = questFlow.value + (progress.nodeId to progress)
    }

    override suspend fun upsertQuestProgressList(progressList: List<QuestProgressEntity>) {
        val next = questFlow.value.toMutableMap()
        progressList.forEach { next[it.nodeId] = it }
        questFlow.value = next
    }

    override fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>> =
        rewardsFlow.map { it.values.toList() }

    override suspend fun getAllUnlockedRewardsOnce(): List<UnlockedRewardEntity> =
        rewardsFlow.value.values.toList()

    override suspend fun isRewardUnlocked(rewardId: String): Boolean =
        rewardsFlow.value.containsKey(rewardId)

    override suspend fun insertUnlockedReward(reward: UnlockedRewardEntity): Long {
        if (rewardsFlow.value.containsKey(reward.rewardId)) return -1L
        rewardsFlow.value = rewardsFlow.value + (reward.rewardId to reward)
        return rewardsFlow.value.size.toLong()
    }

    override suspend fun insertUnlockedRewards(rewards: List<UnlockedRewardEntity>) {
        val next = rewardsFlow.value.toMutableMap()
        rewards.forEach { next[it.rewardId] = it }
        rewardsFlow.value = next
    }

    override fun observeClaimedChests(): Flow<List<ClaimedChestEntity>> =
        chestsFlow.map { it.values.toList() }

    override suspend fun getAllClaimedChestsOnce(): List<ClaimedChestEntity> =
        chestsFlow.value.values.toList()

    override suspend fun insertClaimedChest(chest: ClaimedChestEntity): Long {
        if (chestsFlow.value.containsKey(chest.chestId)) return -1L
        chestsFlow.value = chestsFlow.value + (chest.chestId to chest)
        return chestsFlow.value.size.toLong()
    }

    override suspend fun insertClaimedChests(chests: List<ClaimedChestEntity>) {
        val next = chestsFlow.value.toMutableMap()
        chests.forEach { next[it.chestId] = it }
        chestsFlow.value = next
    }

    override fun observeMissions(periodId: Long, periodType: String): Flow<List<DailyMissionEntity>> =
        missionsFlow.map { map ->
            map.values
                .filter { it.epochDay == periodId && it.periodType == periodType }
                .sortedBy { it.missionKey }
        }

    override suspend fun getMissionsOnce(periodId: Long, periodType: String): List<DailyMissionEntity> =
        missionsFlow.value.values.filter { it.epochDay == periodId && it.periodType == periodType }

    override suspend fun getAllMissionsOnce(): List<DailyMissionEntity> =
        missionsFlow.value.values.toList()

    override suspend fun upsertDailyMissions(missions: List<DailyMissionEntity>) {
        val next = missionsFlow.value.toMutableMap()
        missions.forEach { next[it.missionKey] = it }
        missionsFlow.value = next
    }

    override suspend fun upsertDailyMission(mission: DailyMissionEntity) {
        missionsFlow.value = missionsFlow.value + (mission.missionKey to mission)
    }

    override fun observeOperationStats(): Flow<List<OperationStatEntity>> =
        opStatsFlow.map { it.values.toList() }

    override suspend fun getAllOperationStatsOnce(): List<OperationStatEntity> =
        opStatsFlow.value.values.toList()

    override suspend fun getOperationStatOnce(operation: String): OperationStatEntity? =
        opStatsFlow.value[operation]

    override suspend fun upsertOperationStat(stat: OperationStatEntity) {
        opStatsFlow.value = opStatsFlow.value + (stat.operation to stat)
    }

    override suspend fun upsertOperationStats(stats: List<OperationStatEntity>) {
        val next = opStatsFlow.value.toMutableMap()
        stats.forEach { next[it.operation] = it }
        opStatsFlow.value = next
    }

    override fun observeMemoryFacts(): Flow<List<MemoryFactEntity>> =
        memoryFactsFlow.map { it.values.toList() }

    override suspend fun getAllMemoryFactsOnce(): List<MemoryFactEntity> =
        memoryFactsFlow.value.values.toList()

    override suspend fun getMemoryFactOnce(factKey: String): MemoryFactEntity? =
        memoryFactsFlow.value[factKey]

    override suspend fun upsertMemoryFact(fact: MemoryFactEntity) {
        memoryFactsFlow.value = memoryFactsFlow.value + (fact.factKey to fact)
    }

    override suspend fun upsertMemoryFacts(facts: List<MemoryFactEntity>) {
        val next = memoryFactsFlow.value.toMutableMap()
        facts.forEach { next[it.factKey] = it }
        memoryFactsFlow.value = next
    }

    override fun observeMistakes(): Flow<List<MistakeRecordEntity>> =
        mistakesFlow.map { it.values.toList() }

    override suspend fun getAllMistakesOnce(): List<MistakeRecordEntity> =
        mistakesFlow.value.values.toList()

    override suspend fun getMistakeOnce(expression: String): MistakeRecordEntity? =
        mistakesFlow.value[expression]

    override suspend fun upsertMistake(record: MistakeRecordEntity) {
        mistakesFlow.value = mistakesFlow.value + (record.expression to record)
    }

    override suspend fun upsertMistakes(records: List<MistakeRecordEntity>) {
        val next = mistakesFlow.value.toMutableMap()
        records.forEach { next[it.expression] = it }
        mistakesFlow.value = next
    }

    override suspend fun deleteMistake(expression: String) {
        mistakesFlow.value = mistakesFlow.value - expression
    }

    override suspend fun clearAllProfiles() {
        profileFlow.value = null
    }

    override suspend fun clearAllSessions() {
        sessionsFlow.value = emptyList()
    }

    override suspend fun clearAllQuestProgress() {
        questFlow.value = emptyMap()
    }

    override suspend fun clearAllUnlockedRewards() {
        rewardsFlow.value = emptyMap()
    }

    override suspend fun clearAllClaimedChests() {
        chestsFlow.value = emptyMap()
    }

    override suspend fun clearAllDailyMissions() {
        missionsFlow.value = emptyMap()
    }

    override suspend fun clearAllOperationStats() {
        opStatsFlow.value = emptyMap()
    }

    override suspend fun clearAllMemoryFacts() {
        memoryFactsFlow.value = emptyMap()
    }

    override suspend fun clearAllMistakes() {
        mistakesFlow.value = emptyMap()
    }
}
