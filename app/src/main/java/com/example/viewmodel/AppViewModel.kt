package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailyMissionEntity
import com.example.data.local.MemoryFactEntity
import com.example.data.local.MistakeRecordEntity
import com.example.data.local.ModeRecordSummary
import com.example.data.local.OperationStatEntity
import com.example.data.local.QuestProgressEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ChapterChest
import com.example.data.model.Difficulty
import com.example.data.model.MascotDefinition
import com.example.data.model.OperationType
import com.example.data.model.RewardItem
import com.example.audio.SoundEffectEngine
import com.example.data.model.RewardCategory
import com.example.data.repository.NumSparkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuickDrillConfig(
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val durationSeconds: Int = 120,
    val operation: OperationType = OperationType.MIXED
)

data class UnlockCelebrationEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val rarityLabel: String,
    val perkLabel: String? = null,
    val mascotId: String,
    val hatId: String,
    val colorId: String,
    val fxId: String,
    val accentHex: Long,
    val isMascot: Boolean,
    val ctaLabel: String = "Awesome! Equipped",
    val customNote: String? = null,
    val highlightBadges: List<String> = emptyList()
)

class AppViewModel(private val repository: NumSparkRepository) : ViewModel() {

    val loadedProfile: StateFlow<UserProfileEntity?> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val profile: StateFlow<UserProfileEntity> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfileEntity()
    )

    val recentSessions: StateFlow<List<SessionHistoryEntity>> = repository.recentSessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val modeRecords: StateFlow<Map<String, ModeRecordSummary>> = repository.modeRecords.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val beatenBotNames: StateFlow<Set<String>> = repository.beatenBotNames.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val questProgress: StateFlow<Map<String, QuestProgressEntity>> = repository.questProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val unlockedRewardIds: StateFlow<Set<String>> = repository.unlockedRewardIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = setOf("mascot_pip", "title_spark", "hat_none", "color_default", "color_sky", "fx_none")
    )

    val claimedChestIds: StateFlow<Set<String>> = repository.claimedChestIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet()
    )

    val dailyMissions: StateFlow<List<DailyMissionEntity>> = repository.observeDailyMissions().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val weeklyMissions: StateFlow<List<DailyMissionEntity>> = repository.observeWeeklyMissions().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val operationStats: StateFlow<List<OperationStatEntity>> = repository.operationStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val heatmapActivity: StateFlow<Map<Long, Int>> = repository.observeHeatmapActivity(35).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val memoryFacts: StateFlow<Map<String, MemoryFactEntity>> = repository.memoryFacts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val mistakes: StateFlow<List<MistakeRecordEntity>> = repository.mistakes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _quickConfig = MutableStateFlow(QuickDrillConfig())
    val quickConfig: StateFlow<QuickDrillConfig> = _quickConfig.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _unlockEvent = MutableStateFlow<UnlockCelebrationEvent?>(null)
    val unlockEvent: StateFlow<UnlockCelebrationEvent?> = _unlockEvent.asStateFlow()

    private val _showStreakBannerThisSession = MutableStateFlow(true)
    val showStreakBannerThisSession: StateFlow<Boolean> = _showStreakBannerThisSession.asStateFlow()

    private val _showAppTour = MutableStateFlow(false)
    val showAppTour: StateFlow<Boolean> = _showAppTour.asStateFlow()

    private val _recentQuestClearId = MutableStateFlow<String?>(null)
    val recentQuestClearId: StateFlow<String?> = _recentQuestClearId.asStateFlow()

    private val _showFrostPromoPopup = MutableStateFlow(false)
    val showFrostPromoPopup: StateFlow<Boolean> = _showFrostPromoPopup.asStateFlow()
    private var checkedFrostPromoThisLaunch = false

    fun checkFrostPromoPopupOnLaunch() {
        if (checkedFrostPromoThisLaunch) return
        checkedFrostPromoThisLaunch = true
        viewModelScope.launch {
            val shouldShow = repository.consumeFrostPromoPopupIfEligible()
            if (shouldShow) {
                _showFrostPromoPopup.value = true
            }
        }
    }

    fun dismissFrostPromoPopup() {
        _showFrostPromoPopup.value = false
    }

    fun notifyQuestCleared(questNodeId: String) {
        _recentQuestClearId.value = questNodeId
    }

    fun consumeRecentQuestClear() {
        _recentQuestClearId.value = null
    }

    val todayEpochDay: Long get() = repository.currentEpochDay()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _quickConfig.value = _quickConfig.value.copy(difficulty = difficulty)
    }

    fun selectDuration(seconds: Int) {
        _quickConfig.value = _quickConfig.value.copy(durationSeconds = seconds)
    }

    fun selectOperation(op: OperationType) {
        _quickConfig.value = _quickConfig.value.copy(operation = op)
    }

    fun claimMission(mission: DailyMissionEntity) {
        viewModelScope.launch {
            val ok = repository.claimMission(mission)
            if (ok) {
                SoundEffectEngine.playCoinSparkle()
                _toastMessage.value = "+${mission.rewardCoins} Coins & +${mission.rewardXp} XP claimed!"
            }
        }
    }

    fun claimChapterChest(chest: ChapterChest) {
        viewModelScope.launch {
            val ok = repository.claimChapterChest(chest)
            if (ok) {
                SoundEffectEngine.playChestOpen()
                _toastMessage.value = "Opened ${chest.chapterName}! +${chest.rewardCoins} Coins"
            }
        }
    }

    fun buyOrEquipMascot(mascot: MascotDefinition) {
        viewModelScope.launch {
            val alreadyUnlocked = unlockedRewardIds.value.contains(mascot.id)
            val ok = repository.buyOrEquipMascot(mascot, alreadyUnlocked)
            when {
                !ok -> {
                    val expired = mascot.isLimitedTime && !alreadyUnlocked &&
                        com.example.data.model.GameCatalog.limitedEventDaysRemaining(
                            firstSeenEpochDay = profile.value.frostEventFirstSeenEpochDay,
                            todayEpochDay = todayEpochDay,
                            durationDays = mascot.limitedDurationDays
                        ) <= 0
                    _toastMessage.value = if (expired) {
                        "${mascot.name}'s 30-day limited event has ended"
                    } else {
                        "Need ${mascot.costCoins} coins to unlock ${mascot.name}"
                    }
                }
                !alreadyUnlocked -> {
                    if (mascot.id == com.example.data.model.GameCatalog.FROST_QUEEN_MASCOT_ID) {
                        _showFrostPromoPopup.value = false
                    }
                    SoundEffectEngine.playMascotUnlockFanfare(mascot.id)
                    val rarity = when {
                        mascot.isLimitedTime -> "LIMITED EDITION SOVEREIGN"
                        mascot.costCoins >= 1400 -> "LEGENDARY COMPANION"
                        mascot.costCoins >= 700 -> "EPIC COMPANION"
                        else -> "NEW COMPANION"
                    }
                    _unlockEvent.value = UnlockCelebrationEvent(
                        id = mascot.id,
                        title = mascot.name,
                        subtitle = "${mascot.speciesLabel} · ${mascot.personality}",
                        rarityLabel = rarity,
                        perkLabel = mascot.perkLabel,
                        mascotId = mascot.id,
                        hatId = profile.value.equippedHatId,
                        colorId = "color_default",
                        fxId = profile.value.equippedFxId,
                        accentHex = mascot.accentHex,
                        isMascot = true
                    )
                }
                else -> {
                    SoundEffectEngine.playMascotJoy(variant = 0, mascotId = mascot.id)
                    _toastMessage.value = "${mascot.name} is now your active buddy!"
                }
            }
        }
    }

    fun buyOrEquipReward(item: RewardItem) {
        viewModelScope.launch {
            val alreadyUnlocked = unlockedRewardIds.value.contains(item.id)
            val ok = repository.purchaseOrEquipReward(item, alreadyUnlocked)
            when {
                !ok -> _toastMessage.value = "Need ${item.costCoins} coins to unlock ${item.name}"
                !alreadyUnlocked -> {
                    SoundEffectEngine.playUnlockFanfare()
                    val p = profile.value
                    val rarity = when {
                        item.costCoins >= 900 -> "LEGENDARY ${item.category.label.uppercase()}"
                        item.costCoins >= 400 -> "EPIC ${item.category.label.uppercase()}"
                        else -> "RARE ${item.category.label.uppercase()}"
                    }
                    _unlockEvent.value = UnlockCelebrationEvent(
                        id = item.id,
                        title = item.name,
                        subtitle = item.description,
                        rarityLabel = rarity,
                        perkLabel = if (item.category == RewardCategory.TITLE) "Profile Badge Equipped" else "Auto-Equipped on Your Buddy",
                        mascotId = item.exclusiveMascotId ?: p.equippedMascotId,
                        hatId = if (item.category == RewardCategory.HAT) item.id else p.equippedHatId,
                        colorId = if (item.category == RewardCategory.COLOR) item.id else p.equippedColorId,
                        fxId = if (item.category == RewardCategory.FX) item.id else p.equippedFxId,
                        accentHex = item.accentHex,
                        isMascot = false
                    )
                }
                else -> {
                    SoundEffectEngine.playEquip()
                    _toastMessage.value = "Equipped ${item.name}!"
                }
            }
        }
    }

    fun dismissUnlockEvent() {
        _unlockEvent.value = null
    }

    fun buyStreakFreeze() {
        viewModelScope.launch {
            val (ok, msg) = repository.buyStreakFreeze()
            if (ok) SoundEffectEngine.playPurchase() else SoundEffectEngine.playTap()
            _toastMessage.value = msg
        }
    }

    fun buyPrestigeStar() {
        viewModelScope.launch {
            val (ok, msg, newStars) = repository.buyPrestigeStar()
            if (ok) {
                SoundEffectEngine.playUnlockFanfare()
                val p = profile.value
                _unlockEvent.value = UnlockCelebrationEvent(
                    id = "prestige_star_${newStars}_${System.currentTimeMillis()}",
                    title = "Mastery Star ★$newStars",
                    subtitle = "Permanent Prestige Badge & +60 Companion Bond",
                    rarityLabel = "PRESTIGE MILESTONE",
                    perkLabel = "Displayed on Your Profile",
                    mascotId = p.equippedMascotId,
                    hatId = p.equippedHatId,
                    colorId = p.equippedColorId,
                    fxId = p.equippedFxId,
                    accentHex = 0xFFF59E0B,
                    isMascot = false
                )
            } else {
                SoundEffectEngine.playTap()
                _toastMessage.value = msg
            }
        }
    }

    fun toggleAutoSubmit(enabled: Boolean) {
        viewModelScope.launch { repository.updateAutoSubmit(enabled) }
    }

    fun toggleNumpadCalculatorLayout(calculatorLayout: Boolean) {
        viewModelScope.launch { repository.updateNumpadCalculatorLayout(calculatorLayout) }
    }

    fun recordMemoryFactAttempt(factKey: String, deckId: String, isCorrect: Boolean, responseMs: Long) {
        viewModelScope.launch {
            repository.recordMemoryFactAttempt(factKey, deckId, isCorrect, responseMs)
        }
    }

    fun recordMistakeRedemptionAttempt(
        expression: String,
        isCorrect: Boolean,
        onMastered: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val mastered = repository.recordMistakeRedemptionAttempt(expression, isCorrect)
            if (mastered) {
                SoundEffectEngine.playCoinSparkle()
                onMastered()
            }
        }
    }

    fun deleteMistakeRecord(expression: String) {
        viewModelScope.launch { repository.deleteMistakeRecord(expression) }
    }

    fun grantTrainingBonus(
        coins: Int,
        xp: Int,
        solvedCount: Int = 0,
        workoutStepBit: Int = 1,
        toast: String? = null
    ) {
        viewModelScope.launch {
            repository.grantTrainingBonus(coins, xp, solvedCount, workoutStepBit)
            if (toast != null) {
                _toastMessage.value = toast
            }
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.updateHaptics(enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        SoundEffectEngine.enabled = enabled
        if (enabled) {
            SoundEffectEngine.playCorrect(3)
        }
        viewModelScope.launch { repository.updateSoundEnabled(enabled) }
    }

    fun updateSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        SoundEffectEngine.sfxVolume = clamped
        viewModelScope.launch { repository.updateSfxVolume(clamped) }
    }

    fun toggleMascotVoices(enabled: Boolean) {
        SoundEffectEngine.mascotVoicesEnabled = enabled
        if (enabled) {
            SoundEffectEngine.playMascotJoy(variant = 0, mascotId = profile.value.equippedMascotId)
        }
        viewModelScope.launch { repository.updateMascotVoicesEnabled(enabled) }
    }

    fun selectSoundPack(packId: String) {
        SoundEffectEngine.setSoundPack(packId)
        SoundEffectEngine.playPackPreview(packId)
        viewModelScope.launch { repository.updateSoundPack(packId) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.updateDarkTheme(enabled) }
    }

    fun selectSurfaceTheme(themeId: String) {
        viewModelScope.launch { repository.updateSurfaceTheme(themeId) }
    }

    fun selectAccentColor(accentId: String) {
        viewModelScope.launch { repository.updateAccentColor(accentId) }
    }

    fun highFiveMascot() {
        viewModelScope.launch {
            val (firstToday, coins) = repository.highFiveMascot()
            if (firstToday) {
                SoundEffectEngine.playCoinSparkle()
                _toastMessage.value = "Daily High-Five! +$coins Coins & +20 Companion Bond!"
            } else {
                SoundEffectEngine.playMascotJoy(variant = (System.currentTimeMillis() % 3).toInt(), mascotId = profile.value.equippedMascotId)
            }
        }
    }

    fun dismissStreakBanner() {
        _showStreakBannerThisSession.value = false
    }

    fun startAppTour() {
        _showAppTour.value = true
    }

    fun dismissAppTour() {
        _showAppTour.value = false
    }

    fun redeemCode(code: String) {
        viewModelScope.launch {
            when (val result = repository.redeemCode(code)) {
                is com.example.data.repository.RedeemCodeResult.CoinsGranted -> {
                    SoundEffectEngine.playUnlockFanfare()
                    val p = profile.value
                    _unlockEvent.value = UnlockCelebrationEvent(
                        id = "redeem_${result.code}_${System.currentTimeMillis()}",
                        title = "99,999 Coins",
                        subtitle = "Code ${result.code} redeemed",
                        rarityLabel = "COIN DROP",
                        perkLabel = null,
                        mascotId = p.equippedMascotId,
                        hatId = p.equippedHatId,
                        colorId = p.equippedColorId,
                        fxId = p.equippedFxId,
                        accentHex = 0xFF38BDF8,
                        isMascot = false,
                        ctaLabel = "Awesome!"
                    )
                }
                is com.example.data.repository.RedeemCodeResult.MascotUnlocked -> {
                    _showFrostPromoPopup.value = false
                    if (result.alreadyOwned) {
                        SoundEffectEngine.playMascotJoy(variant = 0, mascotId = result.mascot.id)
                        _toastMessage.value = "You already own ${result.mascot.name}! Equipped as your buddy."
                    } else {
                        SoundEffectEngine.playMascotUnlockFanfare(result.mascot.id)
                        val p = profile.value
                        _unlockEvent.value = UnlockCelebrationEvent(
                            id = result.mascot.id,
                            title = result.mascot.name,
                            subtitle = "${result.mascot.speciesLabel} · ${result.mascot.personality}",
                            rarityLabel = "LIMITED EDITION GIVEAWAY",
                            perkLabel = result.mascot.perkLabel,
                            mascotId = result.mascot.id,
                            hatId = p.equippedHatId,
                            colorId = "color_default",
                            fxId = p.equippedFxId,
                            accentHex = result.mascot.accentHex,
                            isMascot = true,
                            customNote = "Unlocked via GETFREYA · Keep Freya & her exclusive Studio ice gear forever!"
                        )
                    }
                }
                is com.example.data.repository.RedeemCodeResult.Failed -> {
                    SoundEffectEngine.playTap()
                    _toastMessage.value = result.message
                }
            }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _toastMessage.value = "Name updated"
        }
    }

    fun completeOnboarding(
        displayName: String,
        dailyGoalMinutes: Int,
        recommendedDifficulty: Difficulty,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        _quickConfig.value = _quickConfig.value.copy(difficulty = recommendedDifficulty)
        viewModelScope.launch {
            val firstTime = repository.completeOnboarding(
                displayName = displayName,
                dailyGoalMinutes = dailyGoalMinutes,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
            if (firstTime) {
                SoundEffectEngine.playUnlockFanfare()
                _showAppTour.value = true
            } else {
                SoundEffectEngine.playVictory()
            }
        }
    }

    fun replayGuidedTour() {
        viewModelScope.launch {
            repository.resetOnboardingForReplay()
        }
    }

    fun updateDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyGoalMinutes(minutes)
            _toastMessage.value = "Goal set to $minutes min/day"
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminderSettings(enabled, hour, minute)
        }
    }

    fun claimDailyMilestoneChest(tier: Int, title: String, rewardCoins: Int, rewardXp: Int) {
        viewModelScope.launch {
            val ok = repository.claimDailyMilestoneChest(tier, rewardCoins, rewardXp)
            if (ok) {
                SoundEffectEngine.playChestOpen()
                val p = profile.value
                _unlockEvent.value = UnlockCelebrationEvent(
                    id = "daily_chest_${todayEpochDay}_$tier",
                    title = title,
                    subtitle = "+$rewardCoins Coins · +$rewardXp XP",
                    rarityLabel = "DAILY CHEST",
                    perkLabel = "+12 Bond XP",
                    mascotId = p.equippedMascotId,
                    hatId = p.equippedHatId,
                    colorId = p.equippedColorId,
                    fxId = p.equippedFxId,
                    accentHex = if (tier == 3) 0xFFF59E0B else 0xFF38BDF8,
                    isMascot = false,
                    ctaLabel = "Collect"
                )
            }
        }
    }

    fun markSplitDuelPlayed() {
        viewModelScope.launch {
            repository.markDailyWorkoutStep(4)
        }
    }

    fun completeExamLesson(lessonId: String, lessonTitle: String, rewardCoins: Int, rewardXp: Int) {
        viewModelScope.launch {
            val firstTime = repository.completeExamLesson(lessonId, rewardCoins, rewardXp)
            if (firstTime) {
                SoundEffectEngine.playUnlockFanfare()
                val p = profile.value
                _unlockEvent.value = UnlockCelebrationEvent(
                    id = "dojo_$lessonId",
                    title = lessonTitle,
                    subtitle = "+$rewardCoins Coins · +$rewardXp XP",
                    rarityLabel = "TRICK MASTERED",
                    perkLabel = null,
                    mascotId = p.equippedMascotId,
                    hatId = p.equippedHatId,
                    colorId = p.equippedColorId,
                    fxId = p.equippedFxId,
                    accentHex = 0xFF0EA5E9,
                    isMascot = false,
                    ctaLabel = "Done"
                )
            } else {
                SoundEffectEngine.playVictory()
                _toastMessage.value = "+15 Coins · +20 XP"
            }
        }
    }

    fun recordArcadeSession(
        mode: com.example.data.model.GameMode,
        difficulty: Difficulty,
        durationSeconds: Int,
        elapsedSeconds: Int,
        correctCount: Int,
        wrongCount: Int,
        score: Int,
        maxCombo: Int,
        peakTier: Int = 1,
        attempts: List<com.example.data.repository.OperationAttemptRecord> = emptyList(),
        onResult: (com.example.data.model.SessionSummaryResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.recordCompletedSession(
                mode = mode,
                difficulty = difficulty,
                durationSeconds = durationSeconds,
                elapsedSeconds = elapsedSeconds.coerceAtLeast(1),
                correctCount = correctCount,
                wrongCount = wrongCount,
                score = score,
                maxCombo = maxCombo,
                peakTier = peakTier,
                attempts = attempts
            )
            onResult(result)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    class Factory(private val repository: NumSparkRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(repository) as T
        }
    }
}
