package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NumSparkDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionHistoryEntity): Long

    @Query("SELECT * FROM session_history ORDER BY timestampMillis DESC LIMIT 60")
    fun observeRecentSessions(): Flow<List<SessionHistoryEntity>>

    @Query("SELECT mode, MAX(score) as bestScore, COUNT(*) as runCount, MAX(maxCombo) as bestCombo, MAX(accuracyPercent) as bestAccuracy, MAX(qpm) as bestQpm FROM session_history GROUP BY mode")
    fun observeModeRecords(): Flow<List<ModeRecordSummary>>

    @Query("SELECT DISTINCT botName FROM session_history WHERE wonBotMatch = 1 AND botName IS NOT NULL")
    fun observeBeatenBotNames(): Flow<List<String>>

    @Query("SELECT epochDay, SUM(totalAnswered) as totalSolved FROM session_history WHERE epochDay >= :sinceEpochDay GROUP BY epochDay")
    fun observeDailyActivitySince(sinceEpochDay: Long): Flow<List<DailyActivityCount>>

    @Query("SELECT * FROM quest_progress")
    fun observeQuestProgress(): Flow<List<QuestProgressEntity>>

    @Query("SELECT * FROM quest_progress WHERE nodeId = :nodeId")
    suspend fun getQuestProgressOnce(nodeId: String): QuestProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestProgress(progress: QuestProgressEntity)

    @Query("SELECT * FROM unlocked_rewards")
    fun observeUnlockedRewards(): Flow<List<UnlockedRewardEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM unlocked_rewards WHERE rewardId = :rewardId)")
    suspend fun isRewardUnlocked(rewardId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedReward(reward: UnlockedRewardEntity): Long

    @Query("SELECT * FROM claimed_chests")
    fun observeClaimedChests(): Flow<List<ClaimedChestEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaimedChest(chest: ClaimedChestEntity): Long

    @Query("SELECT * FROM daily_missions WHERE epochDay = :periodId AND periodType = :periodType ORDER BY missionKey ASC")
    fun observeMissions(periodId: Long, periodType: String): Flow<List<DailyMissionEntity>>

    @Query("SELECT * FROM daily_missions WHERE epochDay = :periodId AND periodType = :periodType")
    suspend fun getMissionsOnce(periodId: Long, periodType: String): List<DailyMissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMissions(missions: List<DailyMissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMission(mission: DailyMissionEntity)

    @Query("SELECT * FROM operation_stats")
    fun observeOperationStats(): Flow<List<OperationStatEntity>>

    @Query("SELECT * FROM operation_stats WHERE operation = :operation")
    suspend fun getOperationStatOnce(operation: String): OperationStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOperationStat(stat: OperationStatEntity)
}
