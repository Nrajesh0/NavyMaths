package com.example.data.model

enum class Difficulty(
    val label: String,
    val subtitle: String,
    val scoreMultiplier: Double,
    val baseXpPerCorrect: Int
) {
    EASY("Easy", "Warm-up & flow", 1.0, 4),
    MEDIUM("Medium", "Daily speed builder", 1.5, 7),
    HARD("Hard", "Rapid mental fire", 2.2, 11),
    EXPERT("Expert", "Grandmaster blitz", 3.0, 16)
}

enum class GameMode(val label: String) {
    SPEED_DRILL("Speed Sprint"),
    QUEST("Quest Stage"),
    BOT_DUEL("Bot Duel"),
    SURVIVAL("Endless Surge"),
    ARCADE_DROP("Math Drop"),
    ARCADE_TRUE_FALSE("True/False Blitz"),
    ARCADE_MATRIX("Target Matrix"),
    ARCADE_OPERATOR("Operator Rush")
}

enum class OperationType(val symbol: String, val label: String) {
    MIXED("Mix", "All Mix"),
    ADD("+", "Add"),
    SUB("−", "Sub"),
    MUL("×", "Mul"),
    DIV("÷", "Div"),
    SQUARES("x²", "Squares")
}

data class MathQuestion(
    val id: Int,
    val expression: String,
    val correctAnswer: Int,
    val operation: OperationType,
    val tier: Int,
    val tag: String = operation.label
)

data class BotOpponent(
    val id: String,
    val name: String,
    val title: String,
    val tagline: String,
    val elo: Int,
    val difficulty: Difficulty,
    val durationSeconds: Int,
    val avgSecondsPerQuestion: Double,
    val varianceSeconds: Double,
    val accuracyRate: Double,
    val rewardCoins: Int,
    val rewardXp: Int,
    val badgeSymbol: String,
    val accentHex: Long
)

enum class QuestRuleType(val badge: String) {
    SPEED("Speed Goal"),
    PRECISION("Precision Trial"),
    SQUARES("Squares Mastery"),
    COMBO("Streak Trial"),
    BOSS("Chapter Boss")
}

data class QuestNode(
    val id: String,
    val chapter: Int,
    val chapterName: String,
    val stageNumber: Int,
    val title: String,
    val subtitle: String,
    val ruleType: QuestRuleType,
    val difficulty: Difficulty,
    val durationSeconds: Int,
    val targetCorrect: Int,
    val targetAccuracy: Int,
    val targetCombo: Int = 0,
    val operation: OperationType,
    val isBoss: Boolean = false,
    val rewardCoins: Int,
    val rewardXp: Int
)

data class ChapterChest(
    val chestId: String,
    val chapter: Int,
    val chapterName: String,
    val requiredStars: Int,
    val rewardCoins: Int,
    val rewardXp: Int
)

data class MascotDefinition(
    val id: String,
    val name: String,
    val speciesLabel: String,
    val personality: String,
    val perkLabel: String,
    val costCoins: Int,
    val defaultColorHex: Long,
    val accentHex: Long
)

enum class RewardCategory(val label: String) {
    MASCOT("Mascots"),
    HAT("Hats"),
    FX("Effects"),
    COLOR("Coats"),
    TITLE("Titles")
}

data class RewardItem(
    val id: String,
    val name: String,
    val description: String,
    val category: RewardCategory,
    val costCoins: Int,
    val accentHex: Long,
    val iconKey: String,
    val exclusiveMascotId: String? = null // Non-null means exclusive signature gear for that mascot!
)

data class MathTrick(
    val id: String,
    val title: String,
    val tag: String,
    val summary: String,
    val exampleProblem: String,
    val steps: List<String>
)

data class SessionSummaryResult(
    val mode: GameMode,
    val difficulty: Difficulty,
    val durationSeconds: Int,
    val totalAnswered: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val accuracyPercent: Int,
    val score: Int,
    val qpm: Double,
    val maxCombo: Int,
    val peakTier: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val isNewPersonalBest: Boolean,
    val questNodeId: String? = null,
    val questStarsEarned: Int = 0,
    val questCleared: Boolean = false,
    val botName: String? = null,
    val botScore: Int = 0,
    val wonBotMatch: Boolean = false,
    val eloDelta: Int = 0
)
