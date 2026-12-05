package com.example.data.model

object GameCatalog {

    val timedDurationsSeconds = listOf(60, 120, 300) // 1 min, 2 min, 5 min

    val mascots: List<MascotDefinition> = listOf(
        MascotDefinition(
            id = "mascot_pip",
            name = "Pip",
            speciesLabel = "Spark Fox",
            personality = "Energetic & cheerful lightning buddy",
            perkLabel = "+10% Sprint XP",
            costCoins = 0,
            defaultColorHex = 0xFF2ED48F,
            accentHex = 0xFF18B86A
        ),
        MascotDefinition(
            id = "mascot_mochi",
            name = "Mochi",
            speciesLabel = "Cloud Bunny",
            personality = "Sweet floppy-eared combo cheerleader",
            perkLabel = "+15% Combo Coins",
            costCoins = 400,
            defaultColorHex = 0xFFF9A8D4,
            accentHex = 0xFFEC4899
        ),
        MascotDefinition(
            id = "mascot_kibo",
            name = "Kibo",
            speciesLabel = "Scholar Owl",
            personality = "Razor-sharp nocturnal mentalist",
            perkLabel = "+20% Squares XP",
            costCoins = 950,
            defaultColorHex = 0xFF38BDF8,
            accentHex = 0xFF0284C7
        ),
        MascotDefinition(
            id = "mascot_pebble",
            name = "Pebble",
            speciesLabel = "Red Panda",
            personality = "Cozy round bear-cub who loves streaks",
            perkLabel = "+15% Quest Coins",
            costCoins = 1650,
            defaultColorHex = 0xFFFB923C,
            accentHex = 0xFFEA580C
        ),
        MascotDefinition(
            id = "mascot_bloop",
            name = "Bloop",
            speciesLabel = "Coral Axolotl",
            personality = "Chill bubbly underwater speed genius",
            perkLabel = "+20% Arcade Coins",
            costCoins = 2600,
            defaultColorHex = 0xFFFB7185,
            accentHex = 0xFFE11D48
        ),
        MascotDefinition(
            id = "mascot_astro",
            name = "Astro",
            speciesLabel = "Star Dragon",
            personality = "Legendary cosmic grandmaster companion",
            perkLabel = "+20% All Rewards",
            costCoins = 4200,
            defaultColorHex = 0xFF818CF8,
            accentHex = 0xFF4F46E5
        )
    )

    val bots: List<BotOpponent> = listOf(
        BotOpponent(
            id = "bot_beeper",
            name = "Beeper",
            title = "Rookie Spark",
            tagline = "Steady warm-up bot. Great for building rhythm!",
            elo = 800,
            difficulty = Difficulty.EASY,
            durationSeconds = 60,
            avgSecondsPerQuestion = 4.6,
            varianceSeconds = 1.1,
            accuracyRate = 0.88,
            rewardCoins = 55,
            rewardXp = 70,
            badgeSymbol = "B1",
            accentHex = 0xFF18B86A,
            playStyle = BotPlayStyle.STEADY
        ),
        BotOpponent(
            id = "bot_zappy",
            name = "Zappy",
            title = "Bolt Runner",
            tagline = "Sprints blazing fast early, then slips under fatigue.",
            elo = 1100,
            difficulty = Difficulty.EASY,
            durationSeconds = 90,
            avgSecondsPerQuestion = 3.5,
            varianceSeconds = 0.9,
            accuracyRate = 0.91,
            rewardCoins = 80,
            rewardXp = 100,
            badgeSymbol = "Z2",
            accentHex = 0xFF0EA5E9,
            playStyle = BotPlayStyle.FAST_OPENER
        ),
        BotOpponent(
            id = "bot_prism",
            name = "Prism-7",
            title = "Grid Tactician",
            tagline = "Strikes in sharp 3-question bursts with calm resets.",
            elo = 1400,
            difficulty = Difficulty.MEDIUM,
            durationSeconds = 120,
            avgSecondsPerQuestion = 3.1,
            varianceSeconds = 0.7,
            accuracyRate = 0.93,
            rewardCoins = 115,
            rewardXp = 145,
            badgeSymbol = "P7",
            accentHex = 0xFF6366F1,
            playStyle = BotPlayStyle.BURST_WAVE
        ),
        BotOpponent(
            id = "bot_nova",
            name = "Nova Core",
            title = "Turbo Solver",
            tagline = "Ignites Overdrive in the final 30 seconds. Hold your combo!",
            elo = 1750,
            difficulty = Difficulty.HARD,
            durationSeconds = 120,
            avgSecondsPerQuestion = 2.7,
            varianceSeconds = 0.6,
            accuracyRate = 0.94,
            rewardCoins = 155,
            rewardXp = 210,
            badgeSymbol = "NC",
            accentHex = 0xFFF59E0B,
            playStyle = BotPlayStyle.LATE_SURGE
        ),
        BotOpponent(
            id = "bot_cipher",
            name = "Cipher X",
            title = "Speed Architect",
            tagline = "Ice-cold mental sniper with near-zero misses.",
            elo = 2100,
            difficulty = Difficulty.HARD,
            durationSeconds = 120,
            avgSecondsPerQuestion = 2.25,
            varianceSeconds = 0.45,
            accuracyRate = 0.96,
            rewardCoins = 200,
            rewardXp = 290,
            badgeSymbol = "CX",
            accentHex = 0xFFEF4444,
            playStyle = BotPlayStyle.PRECISION
        ),
        BotOpponent(
            id = "bot_quantum",
            name = "Quantum Apex",
            title = "Grandmaster AI",
            tagline = "Adapts live and overclocks whenever you take the lead.",
            elo = 2450,
            difficulty = Difficulty.EXPERT,
            durationSeconds = 120,
            avgSecondsPerQuestion = 1.9,
            varianceSeconds = 0.35,
            accuracyRate = 0.97,
            rewardCoins = 260,
            rewardXp = 420,
            badgeSymbol = "QA",
            accentHex = 0xFFD97706,
            playStyle = BotPlayStyle.ADAPTIVE_BOSS
        )
    )

    val questNodes: List<QuestNode> = listOf(
        // Chapter 1: Spark Valley (Foundations)
        QuestNode(
            id = "q_1_1", chapter = 1, chapterName = "Spark Valley", stageNumber = 1,
            title = "First Ignition", subtitle = "Warm up with crisp sums",
            ruleType = QuestRuleType.SPEED, difficulty = Difficulty.EASY, durationSeconds = 60,
            targetCorrect = 12, targetAccuracy = 80, operation = OperationType.ADD,
            rewardCoins = 45, rewardXp = 65
        ),
        QuestNode(
            id = "q_1_2", chapter = 1, chapterName = "Spark Valley", stageNumber = 2,
            title = "Clean Subtracts", subtitle = "Hit 88%+ precision on differences",
            ruleType = QuestRuleType.PRECISION, difficulty = Difficulty.EASY, durationSeconds = 60,
            targetCorrect = 12, targetAccuracy = 88, operation = OperationType.SUB,
            rewardCoins = 55, rewardXp = 80
        ),
        QuestNode(
            id = "q_1_3", chapter = 1, chapterName = "Spark Valley", stageNumber = 3,
            title = "Square Roots Awaken", subtitle = "Master squares up to 18²",
            ruleType = QuestRuleType.SQUARES, difficulty = Difficulty.EASY, durationSeconds = 60,
            targetCorrect = 12, targetAccuracy = 82, operation = OperationType.SQUARES,
            rewardCoins = 65, rewardXp = 95
        ),
        QuestNode(
            id = "q_1_4", chapter = 1, chapterName = "Spark Valley", stageNumber = 4,
            title = "Valley Guardian", subtitle = "Boss · 2-min mixed sprint",
            ruleType = QuestRuleType.BOSS, difficulty = Difficulty.EASY, durationSeconds = 120,
            targetCorrect = 26, targetAccuracy = 85, operation = OperationType.MIXED,
            isBoss = true, rewardCoins = 125, rewardXp = 175
        ),

        // Chapter 2: Cloud Foundry (Medium Speed)
        QuestNode(
            id = "q_2_1", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 5,
            title = "Combo Ignition", subtitle = "Reach an 8× streak on 2-digit sums",
            ruleType = QuestRuleType.COMBO, difficulty = Difficulty.MEDIUM, durationSeconds = 90,
            targetCorrect = 16, targetAccuracy = 84, targetCombo = 8, operation = OperationType.ADD,
            rewardCoins = 80, rewardXp = 120
        ),
        QuestNode(
            id = "q_2_2", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 6,
            title = "Exact Splits", subtitle = "Rapid mental divisions",
            ruleType = QuestRuleType.SPEED, difficulty = Difficulty.MEDIUM, durationSeconds = 90,
            targetCorrect = 18, targetAccuracy = 84, operation = OperationType.DIV,
            rewardCoins = 85, rewardXp = 130
        ),
        QuestNode(
            id = "q_2_3", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 7,
            title = "Squares to 30²", subtitle = "Build instant square recall",
            ruleType = QuestRuleType.SQUARES, difficulty = Difficulty.MEDIUM, durationSeconds = 90,
            targetCorrect = 16, targetAccuracy = 85, operation = OperationType.SQUARES,
            rewardCoins = 95, rewardXp = 145
        ),
        QuestNode(
            id = "q_2_4", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 8,
            title = "Foundry Overlord", subtitle = "Boss · 2-min medium gauntlet",
            ruleType = QuestRuleType.BOSS, difficulty = Difficulty.MEDIUM, durationSeconds = 120,
            targetCorrect = 30, targetAccuracy = 86, operation = OperationType.MIXED,
            isBoss = true, rewardCoins = 175, rewardXp = 240
        ),

        // Chapter 3: Prism Peak (Hard Mastery)
        QuestNode(
            id = "q_3_1", chapter = 3, chapterName = "Prism Peak", stageNumber = 9,
            title = "Razor Products", subtitle = "2-digit × 1-digit lightning",
            ruleType = QuestRuleType.SPEED, difficulty = Difficulty.HARD, durationSeconds = 120,
            targetCorrect = 22, targetAccuracy = 85, operation = OperationType.MUL,
            rewardCoins = 125, rewardXp = 185
        ),
        QuestNode(
            id = "q_3_2", chapter = 3, chapterName = "Prism Peak", stageNumber = 10,
            title = "Laser Precision", subtitle = "Hold 92%+ accuracy under pressure",
            ruleType = QuestRuleType.PRECISION, difficulty = Difficulty.HARD, durationSeconds = 120,
            targetCorrect = 20, targetAccuracy = 92, operation = OperationType.MIXED,
            rewardCoins = 140, rewardXp = 210
        ),
        QuestNode(
            id = "q_3_3", chapter = 3, chapterName = "Prism Peak", stageNumber = 11,
            title = "Squares to 42²", subtitle = "Vedic mental squaring mastery",
            ruleType = QuestRuleType.SQUARES, difficulty = Difficulty.HARD, durationSeconds = 120,
            targetCorrect = 18, targetAccuracy = 85, operation = OperationType.SQUARES,
            rewardCoins = 155, rewardXp = 225
        ),
        QuestNode(
            id = "q_3_4", chapter = 3, chapterName = "Prism Peak", stageNumber = 12,
            title = "Prism Titan", subtitle = "Boss · 2-min hard mastery",
            ruleType = QuestRuleType.BOSS, difficulty = Difficulty.HARD, durationSeconds = 120,
            targetCorrect = 32, targetAccuracy = 88, operation = OperationType.MIXED,
            isBoss = true, rewardCoins = 240, rewardXp = 340
        ),

        // Chapter 4: Nova Summit (Expert Legends)
        QuestNode(
            id = "q_4_1", chapter = 4, chapterName = "Nova Summit", stageNumber = 13,
            title = "Squares 50² Club", subtitle = "Conquer every square up to 50²",
            ruleType = QuestRuleType.SQUARES, difficulty = Difficulty.EXPERT, durationSeconds = 120,
            targetCorrect = 18, targetAccuracy = 85, operation = OperationType.SQUARES,
            rewardCoins = 190, rewardXp = 280
        ),
        QuestNode(
            id = "q_4_2", chapter = 4, chapterName = "Nova Summit", stageNumber = 14,
            title = "5-Min Marathon", subtitle = "Endurance focus across 5 minutes",
            ruleType = QuestRuleType.SPEED, difficulty = Difficulty.MEDIUM, durationSeconds = 300,
            targetCorrect = 72, targetAccuracy = 88, operation = OperationType.MIXED,
            rewardCoins = 260, rewardXp = 380
        ),
        QuestNode(
            id = "q_4_3", chapter = 4, chapterName = "Nova Summit", stageNumber = 15,
            title = "Unbroken 12×", subtitle = "Nail a 12× streak on Expert",
            ruleType = QuestRuleType.COMBO, difficulty = Difficulty.EXPERT, durationSeconds = 120,
            targetCorrect = 22, targetAccuracy = 86, targetCombo = 12, operation = OperationType.MIXED,
            rewardCoins = 280, rewardXp = 410
        ),
        QuestNode(
            id = "q_4_4", chapter = 4, chapterName = "Nova Summit", stageNumber = 16,
            title = "Apex Singularity", subtitle = "Final Boss · Grandmaster crown",
            ruleType = QuestRuleType.BOSS, difficulty = Difficulty.EXPERT, durationSeconds = 180,
            targetCorrect = 42, targetAccuracy = 90, operation = OperationType.MIXED,
            isBoss = true, rewardCoins = 450, rewardXp = 650
        )
    )

    val chapterChests: List<ChapterChest> = listOf(
        ChapterChest("chest_c1", 1, "Spark Valley Chest", 8, 120, 150),
        ChapterChest("chest_c2", 2, "Cloud Foundry Chest", 8, 180, 220),
        ChapterChest("chest_c3", 3, "Prism Peak Chest", 8, 260, 320),
        ChapterChest("chest_c4", 4, "Nova Summit Chest", 8, 420, 500)
    )

    val rewards: List<RewardItem> = listOf(
        // Universal + Mascot-Exclusive Hats (Balanced for 5-6 week progression)
        RewardItem("hat_none", "Classic Crest", "Natural signature mascot look", RewardCategory.HAT, 0, 0xFF18B86A, "sprout"),
        RewardItem("hat_headphones", "Focus Pods", "Crisp studio headphones for deep flow", RewardCategory.HAT, 150, 0xFF6366F1, "headphones"),
        RewardItem("hat_beanie", "Cozy Beanie", "Soft coral knit beanie with pom-pom", RewardCategory.HAT, 280, 0xFFF43F5E, "beanie"),
        RewardItem("hat_visor", "Aero Visor", "Sleek sky-blue speed visor", RewardCategory.HAT, 450, 0xFF0EA5E9, "visor"),
        RewardItem("hat_halo", "Solar Halo", "Floating golden streak halo", RewardCategory.HAT, 720, 0xFFF59E0B, "halo"),
        RewardItem("hat_crown", "Royal Crown", "Grandmaster jeweled golden crown", RewardCategory.HAT, 1200, 0xFFEAB308, "crown"),
        // Mascot-Exclusive Signature Hats!
        RewardItem("hat_mochi_bow", "Sakura Ribbon", "Mochi Exclusive · Pastel ribbon bow", RewardCategory.HAT, 380, 0xFFEC4899, "bow", exclusiveMascotId = "mascot_mochi"),
        RewardItem("hat_kibo_wizard", "Star Wizard Hat", "Kibo Exclusive · Enchanted scholar cap", RewardCategory.HAT, 650, 0xFF4F46E5, "wizard", exclusiveMascotId = "mascot_kibo"),
        RewardItem("hat_pebble_chef", "Master Toque", "Pebble Exclusive · Cozy chef hat", RewardCategory.HAT, 750, 0xFFEA580C, "chef", exclusiveMascotId = "mascot_pebble"),
        RewardItem("hat_bloop_tiara", "Pearl Tiara", "Bloop Exclusive · Shimmering ocean tiara", RewardCategory.HAT, 950, 0xFFE11D48, "tiara", exclusiveMascotId = "mascot_bloop"),
        RewardItem("hat_astro_supernova", "Supernova Crown", "Astro Exclusive · Cosmic star diadem", RewardCategory.HAT, 1600, 0xFF7C3AED, "supernova", exclusiveMascotId = "mascot_astro"),

        // Live Animated Canvas FX around your Mascot!
        RewardItem("fx_none", "Clean Minimal", "Zero distraction pure canvas", RewardCategory.FX, 0, 0xFF94A3B8, "none"),
        RewardItem("fx_sparkles", "Soft Sparkles", "Gentle twinkling pastel stars", RewardCategory.FX, 280, 0xFFF59E0B, "sparkles"),
        RewardItem("fx_bubbles", "Floating Bubbles", "Dreamy rising pastel bubbles", RewardCategory.FX, 480, 0xFF38BDF8, "bubbles"),
        RewardItem("fx_orbit", "Starlight Orbit", "Twin planets orbiting your mascot", RewardCategory.FX, 780, 0xFF6366F1, "orbit"),
        RewardItem("fx_lightning", "Volt Surge", "High-speed golden sparks pulsing", RewardCategory.FX, 1150, 0xFF18B86A, "lightning"),
        RewardItem("fx_aurora", "Aurora Ring", "Prismatic rotating grandmaster halo", RewardCategory.FX, 1850, 0xFFEC4899, "aurora"),

        // Coats / Color Styles
        RewardItem("color_default", "Signature Coat", "Each mascot's original studio colors", RewardCategory.COLOR, 0, 0xFF2ED48F, "default"),
        RewardItem("color_sky", "Cloud Sky", "Crisp cerulean blue coat", RewardCategory.COLOR, 180, 0xFF38BDF8, "sky"),
        RewardItem("color_peach", "Warm Peach", "Sunny apricot pastel coat", RewardCategory.COLOR, 320, 0xFFFB923C, "peach"),
        RewardItem("color_lavender", "Soft Lilac", "Dreamy modern lavender coat", RewardCategory.COLOR, 520, 0xFFA78BFA, "lavender"),
        RewardItem("color_gold", "Championship Gold", "Precious warm honey-gold finish", RewardCategory.COLOR, 980, 0xFFFBBF24, "gold"),
        RewardItem("color_midnight", "Obsidian Star", "Sleek midnight indigo collector coat", RewardCategory.COLOR, 1450, 0xFF334155, "midnight"),

        // Profile Titles
        RewardItem("title_spark", "Spark Rookie", "Starting profile title", RewardCategory.TITLE, 0, 0xFF18B86A, "bolt"),
        RewardItem("title_flash", "Flash Solver", "Clean rapid mental pace", RewardCategory.TITLE, 220, 0xFF0EA5E9, "flash"),
        RewardItem("title_squares", "Square Savant", "Master of squares up to 50²", RewardCategory.TITLE, 480, 0xFF6366F1, "squares"),
        RewardItem("title_bot_slayer", "Arena Champion", "Conqueror of the Bot Arena", RewardCategory.TITLE, 850, 0xFFF43F5E, "bot"),
        RewardItem("title_grandmaster", "Grandmaster Mind", "Peak mental calculation legend", RewardCategory.TITLE, 1600, 0xFFF59E0B, "crown")
    )

    const val STREAK_FREEZE_COST = 350
    const val STREAK_FREEZE_MAX = 5
    const val PRESTIGE_STAR_COST = 1500

    fun dailyChallengeMedalForScore(score: Int): String = when {
        score >= 2000 -> "DIAMOND"
        score >= 1300 -> "GOLD"
        score >= 750 -> "SILVER"
        score >= 350 -> "BRONZE"
        else -> ""
    }

    fun dailyChallengeMedalRank(medal: String): Int = when (medal) {
        "DIAMOND" -> 4
        "GOLD" -> 3
        "SILVER" -> 2
        "BRONZE" -> 1
        else -> 0
    }

    fun dailyChallengeMedalBonus(medal: String): Int = when (medal) {
        "DIAMOND" -> 160
        "GOLD" -> 110
        "SILVER" -> 65
        "BRONZE" -> 35
        else -> 0
    }

    val mathTricks: List<MathTrick> = listOf(
        MathTrick(
            id = "trick_square_near_50",
            title = "Square Any Number Near 50",
            tag = "SQUARES TO 50²",
            summary = "Compare to 50 (diff d): compute (25 ± d) for the hundreds, then add d²!",
            exampleProblem = "47²",
            steps = listOf(
                "47 is 3 less than 50 (d = −3)",
                "Hundreds part: 25 − 3 = 22 → 2200",
                "Add d²: 3² = 9 → 2209 instantly!"
            )
        ),
        MathTrick(
            id = "trick_square_5",
            title = "Square Numbers Ending in 5",
            tag = "INSTANT",
            summary = "Multiply the tens digit by (tens + 1), then attach 25.",
            exampleProblem = "35²",
            steps = listOf(
                "Take tens digit 3 × (3 + 1) = 3 × 4 = 12",
                "Append 25 at the end → 1225"
            )
        ),
        MathTrick(
            id = "trick_left_right",
            title = "Left-to-Right Addition",
            tag = "SPEED +40%",
            summary = "Add hundreds and tens first instead of carrying from the right.",
            exampleProblem = "68 + 57",
            steps = listOf(
                "Add tens first: 60 + 50 = 110",
                "Add ones: 8 + 7 = 15",
                "Combine: 110 + 15 = 125"
            )
        ),
        MathTrick(
            id = "trick_mul_11",
            title = "Multiply Any 2-Digit by 11",
            tag = "VEDIC CLASSIC",
            summary = "Split the two digits and drop their sum right in the middle.",
            exampleProblem = "43 × 11",
            steps = listOf(
                "Take digits 4 and 3",
                "Add them: 4 + 3 = 7",
                "Place 7 in the middle → 473 (carry if sum ≥ 10)"
            )
        ),
        MathTrick(
            id = "trick_mul_5",
            title = "Instant ×5 Shortcut",
            tag = "REFLEX",
            summary = "Halve the number and attach a zero (or multiply by 10 then halve).",
            exampleProblem = "48 × 5",
            steps = listOf(
                "Half of 48 is 24",
                "Multiply by 10 → 240",
                "For odd numbers like 37 × 5: 36/2 = 18, append 5 → 185"
            )
        ),
        MathTrick(
            id = "trick_sub_round",
            title = "Round & Adjust Subtraction",
            tag = "ZERO BORROW",
            summary = "Round the subtracted number up to the nearest 10, then add back the difference.",
            exampleProblem = "83 − 28",
            steps = listOf(
                "Round 28 up to 30 (+2)",
                "Compute 83 − 30 = 53",
                "Add the 2 back → 55"
            )
        ),
        MathTrick(
            id = "trick_mul_9",
            title = "Lightning ×9 & ×99",
            tag = "PRO MOVE",
            summary = "Multiply by 10 (or 100) and subtract the original number once.",
            exampleProblem = "34 × 9",
            steps = listOf(
                "Multiply by 10: 340",
                "Subtract 34: 340 − 30 = 310, − 4 = 306"
            )
        ),
        MathTrick(
            id = "trick_double_half",
            title = "Double & Halve Multiplication",
            tag = "GAME CHANGER",
            summary = "Double one factor and halve the other until one is effortless.",
            exampleProblem = "16 × 35",
            steps = listOf(
                "Halve 16 → 8, double 35 → 70",
                "Now compute 8 × 70 = 560 effortlessly!"
            )
        )
    )

    fun getBotById(id: String): BotOpponent = bots.firstOrNull { it.id == id } ?: bots.first()
    fun getQuestById(id: String): QuestNode = questNodes.firstOrNull { it.id == id } ?: questNodes.first()
    fun getMascotById(id: String): MascotDefinition = mascots.firstOrNull { it.id == id } ?: mascots.first()

    fun xpForLevel(level: Int): Int = 120 + (level - 1) * 80

    fun calculateLevelFromXp(totalXp: Int): Pair<Int, Float> {
        var remaining = totalXp
        var level = 1
        while (remaining >= xpForLevel(level)) {
            remaining -= xpForLevel(level)
            level++
        }
        val progress = remaining.toFloat() / xpForLevel(level).toFloat()
        return level to progress.coerceIn(0f, 1f)
    }

    fun calculateMascotBond(bondXp: Int): Pair<Int, Float> {
        // Level 1..10 companion bond
        val clamped = bondXp.coerceAtLeast(0)
        val perLevel = 80
        val level = ((clamped / perLevel) + 1).coerceAtMost(10)
        val progress = if (level >= 10) 1f else (clamped % perLevel).toFloat() / perLevel.toFloat()
        return level to progress
    }

    fun mascotTipOfTheMoment(seed: Int, mascotName: String): String {
        val tips = listOf(
            "Square near 50 fast: 48² → (25−2)00 + 2² = 2304!",
            "Ready whenever you are — let's chase a fresh personal best!",
            "Try Math Drop in Games to sharpen split-second reflexes.",
            "Weekly Goals drop huge coins to unlock new companions!",
            "Add left-to-right: tens first, ones second, zero carry stress.",
            "Hit a 5-streak to ignite Fever Mode and multiply your score!",
            "Each companion grants a unique XP or Coin bonus!"
        )
        return "$mascotName: ${tips[Math.floorMod(seed, tips.size)]}"
    }
}
