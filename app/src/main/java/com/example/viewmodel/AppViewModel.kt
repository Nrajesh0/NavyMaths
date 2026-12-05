package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailyMissionEntity
import com.example.data.local.OperationStatEntity
import com.example.data.local.QuestProgressEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ChapterChest
import com.example.data.model.Difficulty
import com.example.data.model.MascotDefinition
import com.example.data.model.OperationType
import com.example.data.model.RewardItem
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

class AppViewModel(private val repository: NumSparkRepository) : ViewModel() {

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

    val questProgress: StateFlow<Map<String, QuestProgressEntity>> = repository.questProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    val unlockedRewardIds: StateFlow<Set<String>> = repository.unlockedRewardIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = setOf("mascot_pip", "title_spark", "hat_none", "color_default", "fx_none")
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

    private val _quickConfig = MutableStateFlow(QuickDrillConfig())
    val quickConfig: StateFlow<QuickDrillConfig> = _quickConfig.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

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
                _toastMessage.value = "+${mission.rewardCoins} Coins & +${mission.rewardXp} XP claimed!"
            }
        }
    }

    fun claimChapterChest(chest: ChapterChest) {
        viewModelScope.launch {
            val ok = repository.claimChapterChest(chest)
            if (ok) {
                _toastMessage.value = "Opened ${chest.chapterName}! +${chest.rewardCoins} Coins"
            }
        }
    }

    fun buyOrEquipMascot(mascot: MascotDefinition) {
        viewModelScope.launch {
            val alreadyUnlocked = unlockedRewardIds.value.contains(mascot.id)
            val ok = repository.buyOrEquipMascot(mascot, alreadyUnlocked)
            _toastMessage.value = when {
                !ok -> "Need ${mascot.costCoins} coins to unlock ${mascot.name}"
                !alreadyUnlocked -> "Unlocked ${mascot.name} the ${mascot.speciesLabel}!"
                else -> "${mascot.name} is now your active buddy!"
            }
        }
    }

    fun buyOrEquipReward(item: RewardItem) {
        viewModelScope.launch {
            val alreadyUnlocked = unlockedRewardIds.value.contains(item.id)
            val ok = repository.purchaseOrEquipReward(item, alreadyUnlocked)
            _toastMessage.value = when {
                !ok -> "Need ${item.costCoins} coins to unlock ${item.name}"
                !alreadyUnlocked -> "Unlocked & equipped ${item.name}!"
                else -> "Equipped ${item.name}!"
            }
        }
    }

    fun toggleAutoSubmit(enabled: Boolean) {
        viewModelScope.launch { repository.updateAutoSubmit(enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.updateHaptics(enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        com.example.audio.SoundEffectEngine.enabled = enabled
        viewModelScope.launch { repository.updateSoundEnabled(enabled) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.updateDarkTheme(enabled) }
    }

    fun highFiveMascot() {
        viewModelScope.launch {
            val (firstToday, coins) = repository.highFiveMascot()
            if (firstToday) {
                _toastMessage.value = "Daily High-Five! +$coins Coins & +20 Companion Bond!"
            }
        }
    }

    fun redeemCode(code: String) {
        viewModelScope.launch {
            val msg = repository.redeemCode(code)
            _toastMessage.value = msg ?: "Invalid code. Try again!"
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _toastMessage.value = "Updated name!"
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
