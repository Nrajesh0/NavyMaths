package com.example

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
        assertFalse(GameCatalog.isAureliaEventActive)
        assertFalse(GameCatalog.isCinderellaEventActive)

        val res2 = repo.redeemCode("GETLIMITED2")
        assertTrue(res2 is RedeemCodeResult.MascotUnlocked)
        assertTrue(GameCatalog.isAureliaEventActive)
        assertTrue(dao.isRewardUnlocked(GameCatalog.AURELIA_MASCOT_ID))
        assertEquals(GameCatalog.AURELIA_MASCOT_ID, dao.currentProfile().equippedMascotId)

        val res3 = repo.redeemCode("GETLIMITED3")
        assertTrue(res3 is RedeemCodeResult.MascotUnlocked)
        assertTrue(GameCatalog.isCinderellaEventActive)
        assertTrue(dao.isRewardUnlocked(GameCatalog.CINDERELLA_MASCOT_ID))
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

    override suspend fun getQuestProgressOnce(nodeId: String): QuestProgressEntity? =
        questFlow.value[nodeId]

    override suspend fun upsertQuestProgress(progress: QuestProgressEntity) {
        questFlow.value = questFlow.value + (progress.nodeId to progress)
    }

    override fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>> =
        rewardsFlow.map { it.values.toList() }

    override suspend fun isRewardUnlocked(rewardId: String): Boolean =
        rewardsFlow.value.containsKey(rewardId)

    override suspend fun insertUnlockedReward(reward: UnlockedRewardEntity): Long {
        if (rewardsFlow.value.containsKey(reward.rewardId)) return -1L
        rewardsFlow.value = rewardsFlow.value + (reward.rewardId to reward)
        return rewardsFlow.value.size.toLong()
    }

    override fun observeClaimedChests(): Flow<List<ClaimedChestEntity>> =
        chestsFlow.map { it.values.toList() }

    override suspend fun insertClaimedChest(chest: ClaimedChestEntity): Long {
        if (chestsFlow.value.containsKey(chest.chestId)) return -1L
        chestsFlow.value = chestsFlow.value + (chest.chestId to chest)
        return chestsFlow.value.size.toLong()
    }

    override fun observeMissions(periodId: Long, periodType: String): Flow<List<DailyMissionEntity>> =
        missionsFlow.map { map ->
            map.values
                .filter { it.epochDay == periodId && it.periodType == periodType }
                .sortedBy { it.missionKey }
        }

    override suspend fun getMissionsOnce(periodId: Long, periodType: String): List<DailyMissionEntity> =
        missionsFlow.value.values.filter { it.epochDay == periodId && it.periodType == periodType }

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

    override suspend fun getOperationStatOnce(operation: String): OperationStatEntity? =
        opStatsFlow.value[operation]

    override suspend fun upsertOperationStat(stat: OperationStatEntity) {
        opStatsFlow.value = opStatsFlow.value + (stat.operation to stat)
    }

    override fun observeMemoryFacts(): Flow<List<MemoryFactEntity>> =
        memoryFactsFlow.map { it.values.toList() }

    override suspend fun getMemoryFactOnce(factKey: String): MemoryFactEntity? =
        memoryFactsFlow.value[factKey]

    override suspend fun upsertMemoryFact(fact: MemoryFactEntity) {
        memoryFactsFlow.value = memoryFactsFlow.value + (fact.factKey to fact)
    }

    override fun observeMistakes(): Flow<List<MistakeRecordEntity>> =
        mistakesFlow.map { it.values.toList() }

    override suspend fun getMistakeOnce(expression: String): MistakeRecordEntity? =
        mistakesFlow.value[expression]

    override suspend fun upsertMistake(record: MistakeRecordEntity) {
        mistakesFlow.value = mistakesFlow.value + (record.expression to record)
    }

    override suspend fun deleteMistake(expression: String) {
        mistakesFlow.value = mistakesFlow.value - expression
    }
}
