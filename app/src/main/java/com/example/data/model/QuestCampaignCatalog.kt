package com.example.data.model

data class QuestCampaignRank(
    val title: String,
    val minStars: Int,
    val nextRankTitle: String?,
    val nextRankStars: Int?
)

/**
 * 20-Chapter, 170-Stage Beginner-to-Pro Mental Math Campaign grouped into 5 progressive Learning Arcs.
 *
 * Pedagogical progression:
 * - Arc I   (Ch 1–4):  Easy → Medium foundations (+, −, ×, ÷, %, basic x², mixed rhythm)
 * - Arc II  (Ch 5–8):  Medium core mental toolkit (Vedic ×/÷, Squares to 35², Missing ?=, √/³√/Cubes)
 * - Arc III (Ch 9–12): Medium → Hard acceleration (2-Step Chains, Prism Peak Hard ramp, Precision/Combos, 3-Digit Quant)
 * - Arc IV  (Ch 13–16): Hard → Expert competitive quant (2×2 & big ÷/%, 50² & cubes, 9-op switching, Nova Summit)
 * - Arc V   (Ch 17–20): Expert Olympiad mastery (Endurance marathons, Expert algebra/chains, 94–95% gates, Omega Potato)
 *
 * Update safety:
 * - Chapters 1 & 2 (`q_1_1..q_2_4`, `chest_c1..chest_c2`) are preserved untouched.
 * - Legacy IDs `q_3_1..q_3_4`, `q_4_1..q_4_4`, `chest_c3`, and `chest_c4` remain valid so existing saves never lose progress.
 */
object QuestCampaignCatalog {

    private const val ARC_1 = "Arc I · Core Foundations"
    private const val ARC_2 = "Arc II · Mental Toolkit"
    private const val ARC_3 = "Arc III · Hard Acceleration"
    private const val ARC_4 = "Arc IV · Quant Mastery"
    private const val ARC_5 = "Arc V · Grandmaster Olympiad"

    private val rankLadder = listOf(
        0 to "Spark Apprentice",
        30 to "Shortcut Tactician",
        80 to "Mental Alchemist",
        160 to "Quant Vanguard",
        270 to "Olympiad Master",
        400 to "Grandmaster Sage",
        510 to "Astral Legend"
    )

    fun rankForStars(totalStars: Int): QuestCampaignRank {
        var idx = 0
        for (i in rankLadder.indices) {
            if (totalStars >= rankLadder[i].first) idx = i
        }
        val (curMin, curTitle) = rankLadder[idx]
        val next = rankLadder.getOrNull(idx + 1)
        return QuestCampaignRank(
            title = curTitle,
            minStars = curMin,
            nextRankTitle = next?.second,
            nextRankStars = next?.first
        )
    }

    fun nextNodeAfter(nodeId: String): QuestNode? {
        val idx = nodes.indexOfFirst { it.id == nodeId }
        if (idx < 0 || idx >= nodes.lastIndex) return null
        return nodes[idx + 1]
    }

    private data class StageSpec(
        val title: String,
        val subtitle: String,
        val ruleType: QuestRuleType,
        val difficulty: Difficulty,
        val duration: Int,
        val targetCorrect: Int,
        val targetAccuracy: Int,
        val op: OperationType,
        val coins: Int,
        val xp: Int,
        val concept: String,
        val tip: String,
        val example: String,
        val targetCombo: Int = 0,
        val isBoss: Boolean = false
    )

    private fun ch(
        chapter: Int,
        chapterName: String,
        arcName: String,
        startStageNumber: Int,
        specs: List<StageSpec>
    ): List<QuestNode> = specs.mapIndexed { idx, s ->
        QuestNode(
            id = "q_${chapter}_${idx + 1}",
            chapter = chapter,
            chapterName = chapterName,
            stageNumber = startStageNumber + idx,
            title = s.title,
            subtitle = s.subtitle,
            ruleType = s.ruleType,
            difficulty = s.difficulty,
            durationSeconds = s.duration,
            targetCorrect = s.targetCorrect,
            targetAccuracy = s.targetAccuracy,
            targetCombo = s.targetCombo,
            operation = s.op,
            isBoss = s.isBoss,
            rewardCoins = s.coins,
            rewardXp = s.xp,
            arcName = arcName,
            conceptTag = s.concept,
            learningTip = s.tip,
            exampleWalkthrough = s.example
        )
    }

    val nodes: List<QuestNode> = buildList {
        // ------------------------------------------------------------------
        // ARC I · CORE FOUNDATIONS (Chapters 1–4 · Easy → Medium)
        // ------------------------------------------------------------------

        // Chapter 1: Spark Valley (4 Stages — Preserved Intact)
        addAll(
            listOf(
                QuestNode(
                    id = "q_1_1", chapter = 1, chapterName = "Spark Valley", stageNumber = 1,
                    title = "First Ignition", subtitle = "Warm up with crisp sums",
                    ruleType = QuestRuleType.SPEED, difficulty = Difficulty.EASY, durationSeconds = 60,
                    targetCorrect = 12, targetAccuracy = 80, operation = OperationType.ADD,
                    rewardCoins = 45, rewardXp = 65,
                    arcName = ARC_1, conceptTag = "Left-to-Right Sums",
                    learningTip = "Add the tens place first, then add the ones digit instead of carrying right-to-left.",
                    exampleWalkthrough = "27 + 16  →  27 + 10 = 37  →  + 6 = 43"
                ),
                QuestNode(
                    id = "q_1_2", chapter = 1, chapterName = "Spark Valley", stageNumber = 2,
                    title = "Clean Subtracts", subtitle = "Hit 88%+ precision on differences",
                    ruleType = QuestRuleType.PRECISION, difficulty = Difficulty.EASY, durationSeconds = 60,
                    targetCorrect = 12, targetAccuracy = 88, operation = OperationType.SUB,
                    rewardCoins = 55, rewardXp = 80,
                    arcName = ARC_1, conceptTag = "Count-Up Gaps",
                    learningTip = "When two numbers sit close together, count forward from the smaller to the larger.",
                    exampleWalkthrough = "42 − 35  →  35 + 5 = 40  →  + 2 = 7"
                ),
                QuestNode(
                    id = "q_1_3", chapter = 1, chapterName = "Spark Valley", stageNumber = 3,
                    title = "Square Sparks", subtitle = "Master squares up to 20²",
                    ruleType = QuestRuleType.SQUARES, difficulty = Difficulty.EASY, durationSeconds = 60,
                    targetCorrect = 12, targetAccuracy = 82, operation = OperationType.SQUARES,
                    rewardCoins = 65, rewardXp = 95,
                    arcName = ARC_1, conceptTag = "Base Anchors 1²–20²",
                    learningTip = "Lock 12²=144, 15²=225, and 20²=400 in memory so neighboring squares are one step away.",
                    exampleWalkthrough = "16²  →  15² (225) + 15 + 16 = 256"
                ),
                QuestNode(
                    id = "q_1_4", chapter = 1, chapterName = "Spark Valley", stageNumber = 4,
                    title = "Valley Guardian", subtitle = "Boss · 2-min mixed sprint",
                    ruleType = QuestRuleType.BOSS, difficulty = Difficulty.EASY, durationSeconds = 120,
                    targetCorrect = 26, targetAccuracy = 85, operation = OperationType.MIXED,
                    isBoss = true, rewardCoins = 125, rewardXp = 175,
                    arcName = ARC_1, conceptTag = "Mixed Rhythm",
                    learningTip = "Glance at the operator symbol before reading digits so your brain switches cleanly.",
                    exampleWalkthrough = "Scan sign (+ − × ÷) first  →  pick shortcut"
                )
            )
        )

        // Chapter 2: Cloud Foundry (4 Stages — Preserved Intact)
        addAll(
            listOf(
                QuestNode(
                    id = "q_2_1", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 5,
                    title = "Combo Ignition", subtitle = "Reach an 8× streak on 2-digit sums",
                    ruleType = QuestRuleType.COMBO, difficulty = Difficulty.MEDIUM, durationSeconds = 90,
                    targetCorrect = 16, targetAccuracy = 84, targetCombo = 8, operation = OperationType.ADD,
                    rewardCoins = 80, rewardXp = 120,
                    arcName = ARC_1, conceptTag = "Make-Ten Grouping",
                    learningTip = "Spot ones digits that sum to 10 (7+3, 8+2, 6+4) to anticipate carries before adding.",
                    exampleWalkthrough = "68 + 47  →  68 + 40 = 108  →  + 7 = 115"
                ),
                QuestNode(
                    id = "q_2_2", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 6,
                    title = "Exact Splits", subtitle = "Rapid mental divisions",
                    ruleType = QuestRuleType.SPEED, difficulty = Difficulty.MEDIUM, durationSeconds = 90,
                    targetCorrect = 18, targetAccuracy = 84, operation = OperationType.DIV,
                    rewardCoins = 85, rewardXp = 130,
                    arcName = ARC_1, conceptTag = "Chunked Division",
                    learningTip = "Pull out the easy 10× multiple of the divisor first, then divide the leftover chunk.",
                    exampleWalkthrough = "168 ÷ 12  →  120 (10×) + 48 (4×) = 14"
                ),
                QuestNode(
                    id = "q_2_3", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 7,
                    title = "Squares to 30²", subtitle = "Build instant square recall",
                    ruleType = QuestRuleType.SQUARES, difficulty = Difficulty.MEDIUM, durationSeconds = 90,
                    targetCorrect = 16, targetAccuracy = 85, operation = OperationType.SQUARES,
                    rewardCoins = 95, rewardXp = 145,
                    arcName = ARC_1, conceptTag = "Ending-in-5 Shortcut",
                    learningTip = "For (n5)², multiply n × (n+1) and attach 25 right behind it.",
                    exampleWalkthrough = "25²  →  2 × 3 = 6  →  attach 25 = 625"
                ),
                QuestNode(
                    id = "q_2_4", chapter = 2, chapterName = "Cloud Foundry", stageNumber = 8,
                    title = "Foundry Overlord", subtitle = "Boss · 2-min medium gauntlet",
                    ruleType = QuestRuleType.BOSS, difficulty = Difficulty.MEDIUM, durationSeconds = 120,
                    targetCorrect = 30, targetAccuracy = 86, operation = OperationType.MIXED,
                    isBoss = true, rewardCoins = 175, rewardXp = 240,
                    arcName = ARC_1, conceptTag = "Steady Cadence",
                    learningTip = "Prioritize clean first tries over frantic speed — unbroken streaks double your points.",
                    exampleWalkthrough = "5× combo = 2× pts  ·  10× = 3×  ·  15× = 4×"
                )
            )
        )

        // Chapter 3: Cobalt Forge (9 Stages · Easy → Medium · Addition & Subtraction Craft)
        addAll(
            ch(
                chapter = 3, chapterName = "Cobalt Forge", arcName = ARC_1, startStageNumber = 9,
                specs = listOf(
                    StageSpec("Tens Before Ones", "Fluid left-to-right sums", QuestRuleType.SPEED, Difficulty.EASY, 75, 16, 84, OperationType.ADD, 100, 145, "Left-to-Right Add", "Say the left tens sum silently first, then fold in the ones carry.", "54 + 38  →  54 + 30 = 84  →  + 8 = 92"),
                    StageSpec("Bridge to 100", "Round up near-10 numbers", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 16, 90, OperationType.ADD, 115, 165, "Round & Compensate", "When a number ends in 8 or 9, add the next ten and subtract 1 or 2.", "76 + 49  →  76 + 50 − 1 = 125"),
                    StageSpec("Round-Up Sub", "Eliminate borrowing forever", QuestRuleType.SPEED, Difficulty.EASY, 75, 16, 84, OperationType.SUB, 120, 175, "Over-Subtract & Refund", "Subtract the next round ten, then add back the tiny difference.", "83 − 29  →  83 − 30 = 53  →  + 1 = 54"),
                    StageSpec("Tight Gap Hop", "8× streak on number-line hops", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 86, OperationType.SUB, 130, 190, "Number-Line Bridging", "Hop from the smaller number to the next 10, then jump straight to the target.", "114 − 87  →  (+3→90) + (+24→114) = 27", targetCombo = 8),
                    StageSpec("Cobalt Anvil", "Mid-Boss · +/- Fluency", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 26, 86, OperationType.MIXED, 195, 275, "Sign Vigilance", "Read '+' vs '−' first so fast muscle memory never flips the operation.", "Verify sign  →  bridge tens  →  settle ones", isBoss = true),
                    StageSpec("Double-Digit Pulse", "10× combo on Medium sums", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 86, OperationType.ADD, 145, 210, "Carry Spotting", "Glance at the ones pair: if it exceeds 9, mentally bump the tens by +1 immediately.", "67 + 58  →  110 + 15 = 125", targetCombo = 10),
                    StageSpec("Complement Snap", "90%+ precision on gaps", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 90, OperationType.SUB, 155, 225, "All-from-9 Last-from-10", "Subtracting from a round 100? Flip tens from 9 and ones from 10.", "100 − 37  →  (9−3)(10−7) = 63"),
                    StageSpec("Forge Mix Sprint", "Blend +/− with ×/÷ cleanly", QuestRuleType.SPEED, Difficulty.MEDIUM, 120, 26, 86, OperationType.MIXED, 165, 240, "Smooth Transitions", "Use fast sums to breathe and build Fever before harder products arrive.", "126 + 48 = 174  →  14 × 6 = 84"),
                    StageSpec("Forge Colossus", "Chapter Boss · Arc I Trial", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 32, 87, OperationType.MIXED, 250, 355, "Zero-Borrow Flow", "Blend Round-and-Compensate with Count-Up gaps to crush every difference.", "142 − 68  →  142 − 70 + 2 = 74", isBoss = true)
                )
            )
        )

        // Chapter 4: Jade Basin (9 Stages · Easy → Medium · Everyday Percentage Foundations)
        addAll(
            ch(
                chapter = 4, chapterName = "Jade Basin", arcName = ARC_1, startStageNumber = 18,
                specs = listOf(
                    StageSpec("Ten-Percent Core", "Master 10%, 20% & 50%", QuestRuleType.SPEED, Difficulty.EASY, 75, 16, 84, OperationType.PERCENT, 145, 210, "Decimal Shift", "Find 10% by dropping a zero (÷10); double it for 20%, halve the whole for 50%.", "20% of 140  →  10% = 14  →  × 2 = 28"),
                    StageSpec("Quarter & Half", "90%+ on 25%, 50%, 75%", QuestRuleType.PRECISION, Difficulty.EASY, 90, 16, 90, OperationType.PERCENT, 160, 230, "Fraction Equivalents", "Think 25% = ÷4 (halve twice) and 75% = 3 × a quarter.", "75% of 80  →  80 ÷ 4 = 20  →  × 3 = 60"),
                    StageSpec("Five-Percent Split", "Build 15% & 35% fast", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 16, 85, OperationType.PERCENT, 170, 245, "10% + 5% Stack", "Compute 10%, halve it for 5%, and add them together for instant 15%.", "15% of 240  →  24 + 12 = 36"),
                    StageSpec("Swap Symmetry", "Flip % and base when easier", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 16, 86, OperationType.PERCENT, 185, 265, "A% of B = B% of A", "Percentages are reversible — flip 16% of 50 into 50% of 16!", "16% of 50  =  50% of 16  =  8", targetCombo = 8),
                    StageSpec("Jade Oracle", "Mid-Boss · Pure % Check", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 22, 87, OperationType.PERCENT, 260, 370, "Base-100 Anchoring", "Compare the base against 100 or 200 to scale rates in one clean step.", "35% of 200  →  35 × 2 = 70", isBoss = true),
                    StageSpec("Complement Rates", "Solve 80% & 75% via 100%−x", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 18, 86, OperationType.PERCENT, 195, 280, "Subtract From Whole", "Instead of multiplying by 80%, just subtract 20% from the whole.", "80% of 150  →  150 − 30 = 120"),
                    StageSpec("Clean Ratios", "91%+ Medium % precision", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 91, OperationType.PERCENT, 210, 300, "Half + 10% + 5%", "Reach 45% via 50% − 5%, and 65% via 50% + 15%.", "45% of 200  →  100 − 10 = 90"),
                    StageSpec("Basin Combo 10×", "10× mixed sprint with %", QuestRuleType.COMBO, Difficulty.MEDIUM, 120, 24, 87, OperationType.MIXED, 225, 320, "Mixed Rate Agility", "Switch smoothly between percentage blocks and core arithmetic.", "25% of 160 = 40  →  84 + 39 = 123", targetCombo = 10),
                    StageSpec("Jade Empress", "Chapter Boss · Arc I Finale", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 32, 88, OperationType.MIXED, 320, 455, "Arc I Mastery", "You've built a rock-solid foundation across +, −, ×, ÷, %, and base squares!", "Use 10% shifts & round-up gaps cleanly", isBoss = true)
                )
            )
        )

        // ------------------------------------------------------------------
        // ARC II · MENTAL TOOLKIT (Chapters 5–8 · Medium Mastery)
        // ------------------------------------------------------------------

        // Chapter 5: Amber Canyon (9 Stages · Multiplication & Exact Division Craft)
        addAll(
            ch(
                chapter = 5, chapterName = "Amber Canyon", arcName = ARC_2, startStageNumber = 27,
                specs = listOf(
                    StageSpec("Half-Ten Engine", "Instant ×5, ×15 & ×9", QuestRuleType.SPEED, Difficulty.EASY, 75, 18, 85, OperationType.MUL, 195, 275, "Halve-and-Double", "Halve even factors with ×5 (28×5 = 14×10) and use ×10−n for ×9.", "24 × 5 = 12 × 10 = 120  ·  17 × 9 = 170 − 17 = 153"),
                    StageSpec("Distributive Split", "Break 2-digit × 1-digit", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 18, 85, OperationType.MUL, 210, 300, "Tens + Ones Split", "Compute tens×d first, hold it cleanly, then add ones×d.", "34 × 7  →  210 + 28 = 238"),
                    StageSpec("Anchor Doubling", "10× streak on nimble products", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 86, OperationType.MUL, 225, 320, "Double Known Facts", "Turn ×4 into double-twice, ×8 into double-thrice, and ×12 into ×10 + ×2.", "18 × 12  →  180 + 36 = 216", targetCombo = 10),
                    StageSpec("Chunked Division", "Peel 10× chunks from dividends", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 18, 85, OperationType.DIV, 235, 335, "10× Chunk Peel", "Subtract 10× or 20× the divisor first, then divide the tiny remainder.", "252 ÷ 14  →  140 (10×) + 112 (8×) = 18"),
                    StageSpec("Canyon Sentry", "Mid-Boss · Product Sprint", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 26, 87, OperationType.MUL, 315, 445, "Over-Shoot & Trim", "For 29×6 or 38×7, round up to 30 or 40 and trim the overshoot.", "29 × 6  →  30 × 6 − 6 = 174", isBoss = true),
                    StageSpec("Even-Pair Halving", "92%+ on exact divisions", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 92, OperationType.DIV, 250, 355, "Halve Both Sides", "When dividend and divisor are both even, halve both until trivial!", "288 ÷ 16  →  144 ÷ 8  →  72 ÷ 4 = 18"),
                    StageSpec("Last-Digit Lock", "Verify quotients in 0.2s", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 92, OperationType.DIV, 265, 375, "Units-Digit Check", "Once you know the tens digit, match divisor×? to the dividend's last digit.", "221 ÷ 13  →  10s=1, 3×7 ends in 1 → 17"),
                    StageSpec("Product Quotient", "10× streak mixing × & ÷", QuestRuleType.COMBO, Difficulty.MEDIUM, 120, 24, 88, OperationType.MIXED, 280, 400, "Inverse Verification", "Multiply your quotient back by the divisor's ones digit to verify.", "19 × 8 = 152  ↔  152 ÷ 8 = 19", targetCombo = 10),
                    StageSpec("Amber Sovereign", "Chapter Boss · Factor Agility", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 34, 88, OperationType.MIXED, 380, 540, "Factor Reflex", "Spot 5s, 9s, and even doubles on sight to cruise through Medium mix.", "16 × 15  →  8 × 30 = 240", isBoss = true)
                )
            )
        )

        // Chapter 6: Crimson Ridge (9 Stages · Squares Mastery 2²–35²)
        addAll(
            ch(
                chapter = 6, chapterName = "Crimson Ridge", arcName = ARC_2, startStageNumber = 36,
                specs = listOf(
                    StageSpec("Fives Club", "Instant (n5)² endings", QuestRuleType.SQUARES, Difficulty.EASY, 75, 18, 86, OperationType.SQUARES, 220, 315, "n(n+1) | 25 Rule", "Square 15, 25, 35, 45 on sight: multiply tens × (tens+1), then attach 25.", "35²  →  3 × 4 = 12  →  attach 25 = 1225"),
                    StageSpec("Neighbor Step", "Step ±1 from anchor squares", QuestRuleType.SQUARES, Difficulty.MEDIUM, 90, 18, 86, OperationType.SQUARES, 235, 335, "(n+1)² = n² + 2n + 1", "Know 20²=400? Add 20 + 21 = 41 to get 21² = 441 immediately.", "26²  →  25² (625) + 25 + 26 = 676"),
                    StageSpec("Step-Back Mirror", "Step down from 20², 25², 30²", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 91, OperationType.SQUARES, 250, 355, "(n−1)² = n² − 2n + 1", "To square 29, start at 30² (900) and subtract 30 + 29 = 59.", "29²  →  900 − 59 = 841"),
                    StageSpec("Base-25 Symmetry", "10× streak across 15²–30²", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 87, OperationType.SQUARES, 265, 375, "(25 ± d)² Pair", "(25 + d)² − (25 − d)² = 100d — so 27² is simply 23² + 200!", "27² = 23² (529) + 200 = 729", targetCombo = 10),
                    StageSpec("Ridge Champion", "Mid-Boss · Squares Rush", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 26, 88, OperationType.SQUARES, 350, 495, "Landmark Anchors", "Keep 15²=225, 20²=400, 25²=625, 30²=900, 35²=1225 automatic.", "24²  →  25² (625) − 49 = 576", isBoss = true),
                    StageSpec("Split (a + b)²", "Expand 31²–39² cleanly", QuestRuleType.SQUARES, Difficulty.MEDIUM, 90, 18, 87, OperationType.SQUARES, 280, 400, "30² + 60b + b²", "Break 32² into 900 + 2(30×2) + 4 = 900 + 124 = 1024.", "33²  →  900 + 180 + 9 = 1089"),
                    StageSpec("Units-Digit Audit", "92%+ Medium squares accuracy", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 92, OperationType.SQUARES, 295, 420, "Ending-Digit Check", "Confirm the ones digit matches units²: 1/9→1, 2/8→4, 3/7→9, 4/6→6.", "28² ends in 4 (8²=64)  →  784"),
                    StageSpec("Squares In The Mix", "10× combo with squares", QuestRuleType.COMBO, Difficulty.MEDIUM, 120, 26, 88, OperationType.MIXED, 310, 440, "Instant Recognition", "When x² flashes inside a mixed sprint, recall the anchor before multiplying.", "21² = 441  →  19² = 361", targetCombo = 10),
                    StageSpec("Crimson Phoenix", "Chapter Boss · Squares & Mix", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 34, 88, OperationType.MIXED, 415, 590, "Squares Fluency", "Squares up to 35² are now free speed boosts inside every future run!", "25² = 625  ·  30² = 900  ·  35² = 1225", isBoss = true)
                )
            )
        )

        // Chapter 7: Obsidian Cavern (9 Stages · Easy → Medium · Missing Operand Algebra)
        addAll(
            ch(
                chapter = 7, chapterName = "Obsidian Cavern", arcName = ARC_2, startStageNumber = 45,
                specs = listOf(
                    StageSpec("Inverse Sums", "Turn a + ? = S into S − a", QuestRuleType.SPEED, Difficulty.EASY, 75, 18, 86, OperationType.MISSING, 240, 340, "Count-Up Complement", "Start at the known number and count forward to the total digit-by-digit.", "27 + ? = 61  →  (+3→30) + 31 = 34"),
                    StageSpec("Sign Polarity", "Spot ? − b vs a − ? fast", QuestRuleType.PRECISION, Difficulty.EASY, 75, 16, 90, OperationType.MISSING, 255, 360, "Before vs After '−'", "If '?' sits BEFORE minus, ADD; if '?' sits AFTER minus, SUBTRACT.", "? − 14 = 29 → 29+14=43  |  43 − ? = 29 → 14"),
                    StageSpec("Missing Factors", "Invert ? × f = Product", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 18, 86, OperationType.MISSING, 270, 385, "Reverse Division", "Read '? × 8 = 112' immediately as 112 ÷ 8 by chunking 80 + 32.", "? × 8 = 112  →  (80 + 32) ÷ 8 = 14"),
                    StageSpec("Divisor Snap", "10× combo on ? ÷ d = q", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 87, OperationType.MISSING, 285, 405, "Multiply vs Divide", "Unknown dividend (? ÷ d = q) multiplies d×q; unknown divisor (D ÷ ? = q) divides.", "? ÷ 7 = 13 → 91  |  91 ÷ ? = 13 → 7", targetCombo = 10),
                    StageSpec("Cavern Riddle", "Mid-Boss · Missing Ops", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 25, 88, OperationType.MISSING, 380, 540, "Target Direction", "Glance at '=' first to tell whether '?' must be bigger or smaller than the anchor.", "Check size first  →  apply inverse op", isBoss = true),
                    StageSpec("2-Digit Balance", "Rapid Medium missing +/−", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 20, 87, OperationType.MISSING, 300, 425, "Round-Jump Balance", "Bridge tens first, then adjust ones to balance 2-digit missing equations.", "? + 48 = 123  →  123 − 50 + 2 = 75"),
                    StageSpec("Algebra Precision", "92%+ on mixed ?= puzzles", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 92, OperationType.MISSING, 315, 450, "Substitute Back", "Mentally plug your units digit back into '?' before tapping submit.", "14 × ? = 168  →  4 × 2 = 8  →  12"),
                    StageSpec("Balance Relay", "10× streak with ?= in Mix", QuestRuleType.COMBO, Difficulty.MEDIUM, 120, 26, 88, OperationType.MIXED, 330, 470, "Mode Switching", "Pause a tiny beat whenever '?' appears mid-sprint so you don't add instead of subtract.", "Scan for '?' before typing", targetCombo = 10),
                    StageSpec("Obsidian Sphinx", "Chapter Boss · Inverse Mind", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 34, 88, OperationType.MIXED, 445, 630, "Reflex Inversion", "Missing-operand equations now train both forward and backward arithmetic.", "Inverse pairs: + ↔ −  and  × ↔ ÷", isBoss = true)
                )
            )
        )

        // Chapter 8: Frost Spire (9 Stages · Easy → Medium · Roots & Cubes)
        addAll(
            ch(
                chapter = 8, chapterName = "Frost Spire", arcName = ARC_2, startStageNumber = 54,
                specs = listOf(
                    StageSpec("Perfect Roots", "Decode √n² via 100s buckets", QuestRuleType.SPEED, Difficulty.EASY, 75, 18, 86, OperationType.ROOTS_CUBES, 260, 370, "Tens Bracketing", "Compare against 10² (100), 20² (400), 30² (900) to lock the tens digit immediately.", "√576  →  between 400 & 900 (20s), ends in 6 → 24"),
                    StageSpec("Core Cubes", "Master 2³ through 10³", QuestRuleType.SPEED, Difficulty.EASY, 75, 16, 85, OperationType.ROOTS_CUBES, 275, 390, "Core Cube Anchors", "Memorize 5³=125, 6³=216, 7³=343, 8³=512, 9³=729, 10³=1000.", "7³  →  7² (49) × 7 = 343"),
                    StageSpec("Midpoint Fence", "92%+ on √ disambiguation", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 92, OperationType.ROOTS_CUBES, 290, 415, "(n5)² Midpoint Test", "Torn between 23 and 27 for √729? Compare against 25² = 625 — higher means 27!", "√729 > 625 (25²)  →  27 (not 23)"),
                    StageSpec("Cube Mirror", "Instant ³√ via 2↔8 · 3↔7", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 87, OperationType.ROOTS_CUBES, 305, 435, "2↔8 and 3↔7 Flips", "All cube endings stay identical EXCEPT 2↔8 and 3↔7!", "³√1728  →  ends in 8→2, left 1→1  →  12", targetCombo = 10),
                    StageSpec("Frost Sentinel", "Mid-Boss · Roots & Cubes", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 24, 88, OperationType.ROOTS_CUBES, 410, 580, "Slice Last 3 Digits", "Drop the last 3 digits of any cube, bound the remaining left block, and attach the mapped digit.", "³√4913  →  left 4 (1³..2³)→1, ends 3→7  →  17", isBoss = true),
                    StageSpec("11³–15³ Climb", "Medium cubes & higher √", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 18, 86, OperationType.ROOTS_CUBES, 325, 460, "n² × n Split", "Compute 12³ via 144 × 10 + 144 × 2 = 1440 + 288 = 1728.", "11³ = 1331  ·  12³ = 1728"),
                    StageSpec("Symbol Sniper", "92%+ mixing √, ³√ & n³", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 18, 92, OperationType.ROOTS_CUBES, 340, 485, "Read Symbol First", "Spot √ vs ³√ vs n³ in the first instant so you never square instead of cube.", "√144 = 12  ·  ³√729 = 9  ·  6³ = 216"),
                    StageSpec("Frost Relay", "10× combo across Arc II mix", QuestRuleType.COMBO, Difficulty.MEDIUM, 120, 26, 88, OperationType.MIXED, 355, 505, "Power-Root Symmetry", "Pair every square and cube with its root to speed up mixed sprints.", "26² = 676  ↔  √676 = 26", targetCombo = 10),
                    StageSpec("Glacier Monarch", "Chapter Boss · Arc II Finale", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 36, 88, OperationType.MIXED, 480, 680, "Arc II Complete", "You've mastered all core shortcuts: ×/÷, Squares, Missing ?=, and Roots & Cubes!", "Use midpoint fences & 2↔8/3↔7 cube flips", isBoss = true)
                )
            )
        )

        // ------------------------------------------------------------------
        // ARC III · HARD ACCELERATION (Chapters 9–12 · Medium → Hard)
        // ------------------------------------------------------------------

        // Chapter 9: Volt Harbor (9 Stages · Easy/Medium → Hard · 2-Step Chains)
        addAll(
            ch(
                chapter = 9, chapterName = "Volt Harbor", arcName = ARC_3, startStageNumber = 63,
                specs = listOf(
                    StageSpec("Multiply First", "Clean a × b ± c chains", QuestRuleType.SPEED, Difficulty.EASY, 75, 16, 86, OperationType.CHAINS, 285, 405, "Precedence Rule", "Solve a×b completely first, hold that single number, then apply ± c.", "7 × 6 + 15  →  42 + 15 = 57"),
                    StageSpec("Divide & Shift", "Tackle A ÷ B ± c cleanly", QuestRuleType.SPEED, Difficulty.MEDIUM, 90, 18, 86, OperationType.CHAINS, 305, 435, "Quotient First", "Collapse the division into one crisp integer before looking at the tail.", "84 ÷ 7 − 5  →  12 − 5 = 7"),
                    StageSpec("Bracket Power", "92%+ on (hi ± lo) × mult", QuestRuleType.PRECISION, Difficulty.MEDIUM, 90, 16, 92, OperationType.CHAINS, 325, 460, "Collapse Parentheses", "Finish what's inside () cleanly before multiplying out.", "(23 − 8) × 6  →  15 × 6 = 90"),
                    StageSpec("Working Memory", "10× combo on 2-step tempo", QuestRuleType.COMBO, Difficulty.MEDIUM, 90, 18, 87, OperationType.CHAINS, 345, 490, "Silent Anchor Word", "Subvocalize the intermediate result once so the second step never erases it.", "12 × 5 = '60'  →  60 − 17 = 43", targetCombo = 10),
                    StageSpec("Harbor Turbine", "Mid-Boss · 2-Step Chains", QuestRuleType.BOSS, Difficulty.MEDIUM, 120, 24, 88, OperationType.CHAINS, 445, 630, "One-Pass Read", "Read the entire expression once left-to-right so you never re-scan.", "(18 + 9) × 4  →  27 × 4 = 108", isBoss = true),
                    StageSpec("Hard Circuits", "Step up to Hard 2-step chains", QuestRuleType.SPEED, Difficulty.HARD, 120, 20, 86, OperationType.CHAINS, 370, 525, "Split & Hold", "Break the priority product left-to-right, then apply the trailing ± immediately.", "16 × 7 + 29  →  112 + 29 = 141"),
                    StageSpec("Zero-Slip Brackets", "92%+ Hard nested chains", QuestRuleType.PRECISION, Difficulty.HARD, 120, 18, 92, OperationType.CHAINS, 390, 555, "Sign Double-Check", "Confirm + vs − inside brackets before scaling outside.", "(34 − 15) × 8  →  19 × 8 = 152"),
                    StageSpec("Volt Fever", "10× streak mixing chains", QuestRuleType.COMBO, Difficulty.HARD, 120, 24, 88, OperationType.MIXED, 415, 590, "Buffer Reset", "Flush your mental scratchpad right after each solve so old totals don't bleed over.", "Clean slate every question", targetCombo = 10),
                    StageSpec("Volt Leviathan", "Chapter Boss · High-Volt Mix", QuestRuleType.BOSS, Difficulty.HARD, 150, 34, 88, OperationType.MIXED, 535, 760, "Multi-Step Control", "You can now hold intermediate states across all 9 operations at Hard pace.", "Lock step 1  →  execute step 2 cleanly", isBoss = true)
                )
            )
        )

        // Chapter 10: Prism Peak (9 Stages · Hard · Full Hard Mastery & (50−d)² Vedic Squares)
        addAll(
            ch(
                chapter = 10, chapterName = "Prism Peak", arcName = ARC_3, startStageNumber = 72,
                specs = listOf(
                    StageSpec("Razor Products", "2-digit × 1-digit lightning", QuestRuleType.SPEED, Difficulty.HARD, 120, 22, 85, OperationType.MUL, 330, 470, "Distributive Split", "Split 47×6 into (40×6) + (7×6) = 240 + 42 = 282 left-to-right.", "47 × 6  →  240 + 42 = 282"),
                    StageSpec("Near-50 Mirror", "Vedic squares 36²–49²", QuestRuleType.SQUARES, Difficulty.HARD, 120, 20, 86, OperationType.SQUARES, 355, 505, "(50 − d)² Vedic Rule", "Let d = 50 − n: put (25 − d) in hundreds and d² in the last two digits!", "43² (d=7)  →  (25−7) | 7²  →  1849"),
                    StageSpec("Laser Precision", "Hold 92%+ accuracy on Hard", QuestRuleType.PRECISION, Difficulty.HARD, 120, 20, 92, OperationType.MIXED, 375, 535, "Units-Digit Audit", "Check the last digit mentally before tapping Submit to erase careless slips.", "38 × 7 ends in 6 (8×7=56)  →  266"),
                    StageSpec("Hard Exact Splits", "Fast Hard 2-digit divisors", QuestRuleType.SPEED, Difficulty.HARD, 120, 22, 86, OperationType.DIV, 395, 560, "Tens Quotient Bound", "Pin 10×, 20×, or 30× of the divisor first, then match the final digit.", "432 ÷ 18  →  360 (20×) + 72 (4×) = 24"),
                    StageSpec("Prism Titan", "Mid-Boss · Hard Mastery", QuestRuleType.BOSS, Difficulty.HARD, 120, 30, 88, OperationType.MIXED, 495, 705, "Hard Rhythm", "Use crisp additions and squares to hold Fever while Hard products roll in.", "Keep 5×+ Fever active for 2×–4× pts", isBoss = true),
                    StageSpec("Hard Compound %", "Master 12%, 16%, 24%, 65%", QuestRuleType.SPEED, Difficulty.HARD, 120, 20, 86, OperationType.PERCENT, 415, 590, "Anchor ± 1% or 2%", "Compute 24% as 25% − 1%, and 12% as 10% + 2%.", "24% of 300  →  75 − 3 = 72"),
                    StageSpec("Squares to 46²", "92%+ on Vedic squaring", QuestRuleType.PRECISION, Difficulty.HARD, 120, 20, 92, OperationType.SQUARES, 435, 620, "Two-Digit Pad on d²", "When d ≤ 3 (like 47², d=3), pad d² to two digits: 09 → 2209!", "47² (d=3)  →  22 | 09 = 2209"),
                    StageSpec("Prism Streak 12×", "12× combo on Hard Mix", QuestRuleType.COMBO, Difficulty.HARD, 120, 24, 88, OperationType.MIXED, 455, 645, "Streak Discipline", "Never gamble on try 1 — 0.2s extra thought saves your entire 12× streak.", "10× = 3× multiplier  ·  stay calm", targetCombo = 12),
                    StageSpec("Prism Sovereign", "Chapter Boss · Hard Crown", QuestRuleType.BOSS, Difficulty.HARD, 150, 36, 89, OperationType.MIXED, 590, 840, "Hard Fluency", "You now operate smoothly across Hard speed tiers without panicking.", "Blend (50−d)² + distributive × cleanly", isBoss = true)
                )
            )
        )

        // Chapter 11: Solar Bastion (9 Stages · Hard · Sniper Precision & Fever Combos)
        addAll(
            ch(
                chapter = 11, chapterName = "Solar Bastion", arcName = ARC_3, startStageNumber = 81,
                specs = listOf(
                    StageSpec("Calm Cadence", "93%+ accuracy on Hard sums", QuestRuleType.PRECISION, Difficulty.HARD, 120, 22, 93, OperationType.ADD, 375, 535, "Deliberate Pace", "Smooth 3s solves at 95% accuracy outscore frantic 2s guessing every time.", "248 + 175  →  418 + 5 = 423"),
                    StageSpec("Zero-Guess Mul", "93%+ on Hard products", QuestRuleType.PRECISION, Difficulty.HARD, 120, 22, 93, OperationType.MUL, 395, 560, "Scale Estimation", "Ballpark the product size first (e.g., 50×8 = 400) before locking exact digits.", "53 × 8  →  400 + 24 = 424"),
                    StageSpec("Laser Splits", "94%+ on Hard divisions", QuestRuleType.PRECISION, Difficulty.HARD, 120, 20, 94, OperationType.DIV, 415, 590, "Exact Back-Check", "Verify divisor_ones × quotient_ones matches the dividend's last digit.", "546 ÷ 21  →  20×(420) + 6×(126) = 26"),
                    StageSpec("Fever Ignition 12×", "Hold 12× streak cleanly", QuestRuleType.COMBO, Difficulty.HARD, 120, 24, 89, OperationType.MIXED, 435, 620, "Protect First Tries", "Every unbroken streak above 10× earns 3× points — protect it like gold.", "Steady rhythm > risky speed", targetCombo = 12),
                    StageSpec("Bastion Knight", "Mid-Boss · 92% Sniper Gate", QuestRuleType.BOSS, Difficulty.HARD, 120, 30, 92, OperationType.MIXED, 540, 765, "Accuracy Under Fire", "Hold 92%+ accuracy across 30+ solves — aim for 2 misses or fewer.", "Verify units digit on every big solve", isBoss = true),
                    StageSpec("Diamond Roots", "93%+ on Hard √ & ³√", QuestRuleType.PRECISION, Difficulty.HARD, 120, 20, 93, OperationType.ROOTS_CUBES, 460, 655, "Dual-Anchor Check", "Use 25²=625, 35²=1225, and 45²=2025 as instant midpoint fences.", "√1369 > 1225 (35²), ends 9  →  37"),
                    StageSpec("Sniper Percent", "93%+ on Hard % problems", QuestRuleType.PRECISION, Difficulty.HARD, 120, 20, 93, OperationType.PERCENT, 480, 680, "1% Unit Scaling", "For uneven rates, find 1% (÷100) or 10% first, then scale cleanly.", "16% of 250  →  25% of 160 = 40"),
                    StageSpec("Hyper Fever 15×", "Ignite ×4 Fever (15× streak)", QuestRuleType.COMBO, Difficulty.HARD, 150, 28, 90, OperationType.MIXED, 510, 725, "Hyper-Fever Zone", "At 15× consecutive clean solves, every answer scores 4× points!", "15× streak unlocks ×4 Hyper Fever", targetCombo = 15),
                    StageSpec("Solar Archon", "Chapter Boss · Sniper Apex", QuestRuleType.BOSS, Difficulty.HARD, 150, 38, 92, OperationType.MIXED, 650, 920, "Sniper Composure", "Real speed comes from eliminating wasted retries. Stay icy and clean.", "92%+ accuracy × fast cadence", isBoss = true)
                )
            )
        )

        // Chapter 12: Horizon Citadel (9 Stages · Hard · 3-Digit Arithmetic & Endurance)
        addAll(
            ch(
                chapter = 12, chapterName = "Horizon Citadel", arcName = ARC_3, startStageNumber = 90,
                specs = listOf(
                    StageSpec("Three-Digit Sweep", "Fast Hard 3-digit sums", QuestRuleType.SPEED, Difficulty.HARD, 120, 24, 87, OperationType.ADD, 410, 580, "Hundred-Chunk Stack", "Add hundreds, scan whether tens cross 100, then settle the last digit.", "346 + 278  →  546 + 70 = 616 → +8 = 624"),
                    StageSpec("Wide-Gap Sub", "Large 3-digit differences", QuestRuleType.SPEED, Difficulty.HARD, 120, 24, 87, OperationType.SUB, 430, 610, "Chunk Hundreds → Tens", "Subtract hundreds first, then apply round-up complement on the tail.", "614 − 268  →  414 − 70 + 2 = 346"),
                    StageSpec("Tight-Gap Sprint", "12× streak on 3-digit gaps", QuestRuleType.COMBO, Difficulty.HARD, 120, 22, 88, OperationType.SUB, 450, 640, "Hundred-Bridge Hop", "Jump from the subtrahend to the next clean 100, then leap to the top.", "423 − 378  →  (+22→400) + 23 = 45", targetCombo = 12),
                    StageSpec("Zero-Borrow Diff", "93%+ on 3-digit subtractions", QuestRuleType.PRECISION, Difficulty.HARD, 120, 22, 93, OperationType.SUB, 470, 670, "Complement Reflex", "Treat near-hundreds as exact rounds and refund the tiny difference.", "500 − 164  →  336 (all from 9, last 10)"),
                    StageSpec("Citadel Gate", "Mid-Boss · 3-Digit Quant", QuestRuleType.BOSS, Difficulty.HARD, 120, 32, 89, OperationType.MIXED, 590, 840, "Tempo Anchor", "Bank fast 2.5s solves on + and − to buy calm seconds for harder ops.", "Left-to-right carries stay effortless", isBoss = true),
                    StageSpec("Missing 3-Digit", "Hard missing +/− algebra", QuestRuleType.SPEED, Difficulty.HARD, 120, 22, 88, OperationType.MISSING, 495, 705, "Mental Ledger", "Count up by hundreds, then tens, then ones from the known operand.", "164 + ? = 312  →  +36(200) + 112 = 148"),
                    StageSpec("3-Min Rhythm", "180s sustained Hard focus", QuestRuleType.SPEED, Difficulty.HARD, 180, 42, 88, OperationType.MIXED, 525, 745, "Breathing Cadence", "Maintain relaxed 15 QPM pace across 3 minutes instead of burning out early.", "Steady breathing sustains focus"),
                    StageSpec("Endurance Precision", "92%+ over 180s Hard mix", QuestRuleType.PRECISION, Difficulty.HARD, 180, 40, 92, OperationType.MIXED, 555, 790, "Anti-Fatigue Check", "When tired at minute 2, glance once at the ones digit before confirming.", "Check units digit under fatigue"),
                    StageSpec("Horizon Warden", "Chapter Boss · Arc III Finale", QuestRuleType.BOSS, Difficulty.HARD, 150, 40, 90, OperationType.MIXED, 710, 1010, "Arc III Complete", "You've graduated from Hard Acceleration. Ready for Competitive Quant!", "Mastered all 9 operations at Hard speed", isBoss = true)
                )
            )
        )

        // ------------------------------------------------------------------
        // ARC IV · QUANT MASTERY (Chapters 13–16 · Hard → Expert)
        // ------------------------------------------------------------------

        // Chapter 13: Nimbus Spire (9 Stages · Hard → Expert · 2×2 Products, Divisors & Scaling %)
        addAll(
            ch(
                chapter = 13, chapterName = "Nimbus Spire", arcName = ARC_4, startStageNumber = 99,
                specs = listOf(
                    StageSpec("Heavy 2×1 Blitz", "Rapid Hard 2-digit × 1-digit", QuestRuleType.SPEED, Difficulty.HARD, 120, 26, 88, OperationType.MUL, 450, 640, "Instant Partials", "Multiply tens first without hesitation, then add the ones product.", "78 × 9  →  780 − 78 = 702"),
                    StageSpec("Two-by-Two Intro", "First Expert 2×2 products", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 18, 86, OperationType.MUL, 480, 680, "Round-Factor Pivot", "Round one factor to a clean ten and adjust by the leftover multiple.", "28 × 17  →  30×17 (510) − 34 = 476"),
                    StageSpec("Divisor Sweep", "92%+ on big Hard divisors", QuestRuleType.PRECISION, Difficulty.HARD, 120, 22, 92, OperationType.DIV, 505, 715, "Chunk 20× / 30×", "Jump straight to 20× or 30× of the divisor when the dividend is large.", "672 ÷ 24  →  480 (20×) + 192 (8×) = 28"),
                    StageSpec("Complement % Pro", "Fast 75%, 85%, 95% rates", QuestRuleType.SPEED, Difficulty.HARD, 120, 22, 88, OperationType.PERCENT, 530, 750, "100% − Residual", "Compute 85% by taking 100% − 15%, and 95% via 100% − 5%.", "85% of 400  →  400 − 60 = 340"),
                    StageSpec("Nimbus Duelist", "Mid-Boss · Quant Products", QuestRuleType.BOSS, Difficulty.EXPERT, 120, 22, 87, OperationType.MUL, 640, 910, "Crisscross 2×2", "Use 100(ac) + 10(ad+bc) + bd or round-factor pivot — whichever is cleaner.", "23 × 14  →  230 + 92 = 322", isBoss = true),
                    StageSpec("Factor Cancel %", "12× combo on Hard/Expert %", QuestRuleType.COMBO, Difficulty.EXPERT, 120, 20, 88, OperationType.PERCENT, 555, 790, "(pct × base) ÷ 100", "Cancel zeros and factors of 4 or 5 before multiplying pct × base.", "28% of 250  →  (28÷4) × (250÷25) = 70", targetCombo = 12),
                    StageSpec("Big Quotients", "93%+ on Expert exact ÷", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 20, 93, OperationType.DIV, 580, 825, "Eliminate Wrong Tens", "Bracket quotient tens cleanly, then nail the ones digit by parity.", "864 ÷ 27  →  810 (30×) + 54 (2×) = 32"),
                    StageSpec("Skyline Marathon", "3-min high-output Hard run", QuestRuleType.SPEED, Difficulty.HARD, 180, 46, 89, OperationType.MIXED, 610, 865, "Quant Cadence", "Keep your rhythm seamless as products, divisions, and percentages alternate.", "Maintain 15+ QPM calmly"),
                    StageSpec("Nimbus Emperor", "Chapter Boss · Quant Speed", QuestRuleType.BOSS, Difficulty.EXPERT, 150, 38, 89, OperationType.MIXED, 780, 1110, "Product Mastery", "2×2 pivoting turns the toughest Expert sprints into smooth flow.", "Round to nearest 10  →  compensate", isBoss = true)
                )
            )
        )

        // Chapter 14: Emerald Vault (9 Stages · Hard → Expert · 50² Club, High Roots & Cubes)
        addAll(
            ch(
                chapter = 14, chapterName = "Emerald Vault", arcName = ARC_4, startStageNumber = 108,
                specs = listOf(
                    StageSpec("Squares 50² Club", "Conquer every square to 50²", QuestRuleType.SQUARES, Difficulty.EXPERT, 120, 20, 86, OperationType.SQUARES, 490, 695, "Symmetry Around 50", "(50 − d)² = (25 − d)00 + d² turns 36²..49² into 1-second recall.", "48² (d=2)  →  23 | 04 = 2304"),
                    StageSpec("Square Sniper", "93%+ on Expert squares", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 20, 93, OperationType.SQUARES, 515, 730, "Check Hundreds + Tail", "Verify (25−d) AND d² carefully — watch 36²..40² where d² exceeds 99!", "38² (d=12)  →  1300 + 144 = 1444"),
                    StageSpec("High Roots √", "Fast Hard/Expert √ up to 55", QuestRuleType.SPEED, Difficulty.HARD, 120, 22, 88, OperationType.ROOTS_CUBES, 540, 765, "35² & 45² Fences", "Compare against 35² (1225) and 45² (2025) to pick the right ending instantly.", "√1849 < 2025 (45²), ends 9  →  43"),
                    StageSpec("13³–18³ Cubes", "Master larger cubes & ³√", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 20, 87, OperationType.ROOTS_CUBES, 565, 800, "Cubic Thresholds", "Anchor 10³=1000, 15³=3375, 20³=8000, 25³=15625 as range fences.", "³√13824  →  left 13 (2³..3³)→2, ends 4→4  →  24"),
                    StageSpec("Vault Guardian", "Mid-Boss · Powers & Roots", QuestRuleType.BOSS, Difficulty.EXPERT, 120, 24, 89, OperationType.SQUARES, 680, 965, "Full 2²–50² Map", "Every square 2..50 sits next to 10², 25², or 50² — pick the closest anchor.", "41² (d=9) = 1681  ·  39² (d=11) = 1521", isBoss = true),
                    StageSpec("Root Streak 12×", "12× combo on Expert √/³√", QuestRuleType.COMBO, Difficulty.EXPERT, 120, 22, 89, OperationType.ROOTS_CUBES, 595, 845, "Zero-Guess Roots", "Never guess between two square-root endings — always check n5²!", "√2304 > 2025 (45²), ends 4 → 48", targetCombo = 12),
                    StageSpec("Root Precision", "94%+ Expert √ & ³√ trial", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 20, 94, OperationType.ROOTS_CUBES, 620, 880, "Symbol + Fence Check", "Confirm √ vs ³√ vs n³ first, then verify the bucket bounds.", "³√9261  →  left 9→2, ends 1→1  →  21"),
                    StageSpec("Power Sprint", "14× Expert squares streak", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 26, 89, OperationType.SQUARES, 650, 920, "Zero-Hesitation 50²", "Rapid-fire recall across 16²–50² builds effortless pattern sight.", "44² = 1936  ·  46² = 2116", targetCombo = 14),
                    StageSpec("Emerald Monarch", "Chapter Boss · Power Vault", QuestRuleType.BOSS, Difficulty.EXPERT, 150, 40, 90, OperationType.MIXED, 840, 1190, "Power Mastery", "Squares, cubes, and roots are now your fastest scoring weapons.", "Pair √n² and ³√n³ instinctively", isBoss = true)
                )
            )
        )

        // Chapter 15: Titan Quarry (9 Stages · Hard → Expert · Advanced Topic Switching)
        addAll(
            ch(
                chapter = 15, chapterName = "Titan Quarry", arcName = ARC_4, startStageNumber = 117,
                specs = listOf(
                    StageSpec("Hard Algebra", "Fast Hard missing ?= ops", QuestRuleType.SPEED, Difficulty.HARD, 120, 24, 88, OperationType.MISSING, 535, 760, "Instant Inversion", "Translate every '?' expression into its direct inverse in one glance.", "? − 84 = 139  →  139 + 84 = 223"),
                    StageSpec("Expert Missing", "Step up to Expert ?= puzzles", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 20, 92, OperationType.MISSING, 565, 800, "Magnitude Guard", "Check whether your answer has the right number of digits before submitting.", "24 × ? = 432  →  24×20=480, −48(2×) → 18"),
                    StageSpec("Chain Factory", "12× combo on Hard chains", QuestRuleType.COMBO, Difficulty.HARD, 120, 22, 89, OperationType.CHAINS, 590, 840, "Working Buffer Hygiene", "Keep only the single intermediate value in mind; discard the original operands.", "14 × 9 − 37  →  126 − 37 = 89", targetCombo = 12),
                    StageSpec("Expert Circuits", "Conquer Expert 2-step chains", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 20, 88, OperationType.CHAINS, 620, 880, "Two-Beat Cadence", "Beat 1: collapse the priority step cleanly. Beat 2: apply ± without rushing.", "(46 − 19) × 7  →  27 × 7 = 189"),
                    StageSpec("Quarry Golem", "Mid-Boss · Expert Chains", QuestRuleType.BOSS, Difficulty.EXPERT, 120, 24, 89, OperationType.CHAINS, 735, 1045, "Bracket Discipline", "Never let outer × distract you before the inner parenthesis is locked.", "Finish () completely first", isBoss = true),
                    StageSpec("Percent Precision", "93%+ accuracy on Expert %", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 20, 93, OperationType.PERCENT, 645, 915, "Clean Decomposition", "Break odd rates cleanly: 18% = 20%−2%, 32% = 30%+2%, 65% = 50%+15%.", "18% of 300  →  60 − 6 = 54"),
                    StageSpec("Four-Digit Sums", "Expert heavy addition sprint", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 24, 89, OperationType.ADD, 675, 960, "Shift-Left Thousands", "Treat 1420 + 890 like 142 + 89 shifted left, then append the units digit.", "846 + 579  →  1346 + 70 + 9 = 1425"),
                    StageSpec("Quarry Ironman", "3-min all-9-ops Expert grind", QuestRuleType.SPEED, Difficulty.EXPERT, 180, 40, 89, OperationType.MIXED, 710, 1010, "Zero Tilt Reset", "If one cube or 2×2 takes 6 seconds, stay calm and recover on the next sum.", "Reset focus after every solve"),
                    StageSpec("Titan Sovereign", "Chapter Boss · 9-Op Forge", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 44, 90, OperationType.MIXED, 900, 1280, "Topic Agility", "You can now pivot effortlessly across every single operation at Expert tier.", "All 9 ops under one unified flow", isBoss = true)
                )
            )
        )

        // Chapter 16: Nova Summit (9 Stages · Hard → Expert · Expert Graduation & Marathon)
        addAll(
            ch(
                chapter = 16, chapterName = "Nova Summit", arcName = ARC_4, startStageNumber = 126,
                specs = listOf(
                    StageSpec("Nova Ignition", "Expert addition & gap speed", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 25, 89, OperationType.ADD, 580, 825, "Cascade Carries", "Scan adjacent columns for carries before typing left-to-right.", "1184 + 649  →  1784 + 49 = 1833"),
                    StageSpec("5-Min Marathon", "Endurance focus across 5 min", QuestRuleType.SPEED, Difficulty.HARD, 300, 64, 88, OperationType.MIXED, 640, 910, "Sustained Flow", "Aim for a steady 13+ QPM Hard rhythm — smooth breathing beats early bursts.", "Pace yourself evenly across 300s"),
                    StageSpec("Unbroken 12×", "Nail a 12× streak on Expert", QuestRuleType.COMBO, Difficulty.EXPERT, 120, 22, 88, OperationType.MIXED, 660, 940, "Streak Protection", "Give unfamiliar Expert items an extra half-beat so your streak stays unbroken.", "12× streak keeps 3× Fever lit", targetCombo = 12),
                    StageSpec("Expert Differences", "93%+ on Expert subtractions", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 22, 93, OperationType.SUB, 685, 975, "Hybrid Sub Method", "Use round-up for wide subtractions and count-up bridging for tight gaps.", "912 − 586  →  912 − 600 + 14 = 326"),
                    StageSpec("Apex Singularity", "Mid-Boss · Nova Gate", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 42, 90, OperationType.MIXED, 820, 1165, "Expert Consistency", "Bank a 10× combo early for 3× scoring, then guard your 90% accuracy floor.", "Hold 90%+ across 3 full minutes", isBoss = true),
                    StageSpec("Nova Products", "High-pace Expert 2×2 blitz", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 22, 88, OperationType.MUL, 710, 1010, "Anchor Factoring", "Spot factors near 20, 25, 30, 40, or 50 to slash mental steps in half.", "42 × 25  →  (42÷4)×100 = 1050"),
                    StageSpec("Nova Quotients", "93%+ on Expert divisions", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 22, 93, OperationType.DIV, 740, 1050, "Remainder Zero Audit", "Verify tens chunk + final digit multiplication hits the dividend exactly.", "1152 ÷ 32  →  960 (30×) + 192 (6×) = 36"),
                    StageSpec("Fever Surge 14×", "14× Expert mixed streak", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 28, 90, OperationType.MIXED, 775, 1100, "Approaching Hyper-Fever", "Stay relaxed past 10× — you are one breath away from 4× Hyper Fever!", "14 clean solves in a row", targetCombo = 14),
                    StageSpec("Nova Warden", "Chapter Boss · Arc IV Crown", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 46, 90, OperationType.MIXED, 960, 1365, "Arc IV Complete", "You've conquered Quant Mastery! Only the 4 Grandmaster Olympiad realms remain.", "Full Expert command achieved", isBoss = true)
                )
            )
        )

        // ------------------------------------------------------------------
        // ARC V · GRANDMASTER OLYMPIAD (Chapters 17–20 · Expert Mastery)
        // ------------------------------------------------------------------

        // Chapter 17: Eclipse Keep (9 Stages · Expert · Stamina & Hyper-Fever)
        addAll(
            ch(
                chapter = 17, chapterName = "Eclipse Keep", arcName = ARC_5, startStageNumber = 135,
                specs = listOf(
                    StageSpec("3-Min Arithmetic", "180s Expert addition stamina", QuestRuleType.SPEED, Difficulty.EXPERT, 180, 40, 89, OperationType.ADD, 640, 910, "Pace Economy", "Maintain a smooth, repeatable finger cadence over 3 full minutes.", "Keep 14+ QPM steady without rushing"),
                    StageSpec("3-Min Differences", "93%+ over 180s subtraction", QuestRuleType.PRECISION, Difficulty.EXPERT, 180, 38, 93, OperationType.SUB, 675, 960, "Zero Fatigue Slips", "Count-up bridging stays rock-solid even when working memory tires.", "1205 − 847  →  +53(900) + 305 = 358"),
                    StageSpec("Fever Engine 14×", "14× streak on Expert ×", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 26, 90, OperationType.MUL, 705, 1005, "Multiplier Leverage", "Each clean solve inside Fever pushes your score up 2× to 4× faster.", "39 × 24  →  40×24 (960) − 24 = 936", targetCombo = 14),
                    StageSpec("Deep Chains 180s", "3-min Expert 2-step focus", QuestRuleType.SPEED, Difficulty.EXPERT, 180, 36, 89, OperationType.CHAINS, 740, 1050, "Memory Chunking", "Convert every 2-step problem into one clean intermediate number immediately.", "22 × 8 − 49  →  176 − 50 + 1 = 127"),
                    StageSpec("Eclipse Sentinel", "Mid-Boss · 3-Min Expert", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 46, 90, OperationType.MIXED, 890, 1265, "Mid-Run Reset", "At 1:30 left, take one calm breath and lock in your second wind.", "Consistency beats panic every time", isBoss = true),
                    StageSpec("Streak Storm 16×", "16× Hyper-Fever on Expert Mix", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 30, 90, OperationType.MIXED, 775, 1100, "Hyper-Fever Lock", "Unlock 4× multiplier at 15× and hold your nerve through solve 16!", "15×+ triggers ×4 Hyper Fever", targetCombo = 16),
                    StageSpec("Precision Marathon", "93%+ across 3-min Expert mix", QuestRuleType.PRECISION, Difficulty.EXPERT, 180, 42, 93, OperationType.MIXED, 810, 1150, "Defensive Speed", "Operate at 85% top speed so your accuracy stays comfortably above 93%.", "85% effort = 94%+ clean rate"),
                    StageSpec("Four-Min Crucible", "240s Expert nonstop crucible", QuestRuleType.SPEED, Difficulty.EXPERT, 240, 54, 90, OperationType.MIXED, 850, 1210, "4-Min Stamina", "Pace cleanly across 4 minutes; aim for 14+ solved every single minute.", "Steady cadence across 240s"),
                    StageSpec("Eclipse Lord", "Chapter Boss · Stamina Apex", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 48, 91, OperationType.MIXED, 1040, 1480, "Endurance Mastery", "Fatigue no longer breaks your streaks — onward to Mirage Observatory.", "Calm breathing + instant shortcuts", isBoss = true)
                )
            )
        )

        // Chapter 18: Mirage Observatory (9 Stages · Expert · Algebra & Deep Chains)
        addAll(
            ch(
                chapter = 18, chapterName = "Mirage Observatory", arcName = ARC_5, startStageNumber = 144,
                specs = listOf(
                    StageSpec("Hidden Sums", "Fast Expert missing +/−", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 26, 90, OperationType.MISSING, 700, 995, "Inverse Reflex", "Read 'a + ? = S' and execute S − a left-to-right without pausing.", "284 + ? = 619  →  619 − 284 = 335"),
                    StageSpec("Sign Flippers", "94%+ Expert missing precision", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 24, 94, OperationType.MISSING, 735, 1045, "Zero Polarity Errors", "Verify '? − b = c' (add) vs 'a − ? = c' (subtract) on every single item.", "? − 178 = 245  →  245 + 180 − 2 = 423"),
                    StageSpec("Divisor Mirage", "14× combo on Expert ?=", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 28, 90, OperationType.MISSING, 770, 1095, "Division Inversion", "Spot unknown dividends (? ÷ d = q) fast and multiply d × q cleanly.", "? ÷ 18 = 23  →  460 − 46 = 414", targetCombo = 14),
                    StageSpec("Triple Tempo", "Rapid Expert 2-step chains", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 24, 90, OperationType.CHAINS, 805, 1145, "Two-Beat Flow", "Beat 1: finish the priority product/quotient/bracket. Beat 2: apply ±.", "24 × 9 + 57  →  216 + 57 = 273"),
                    StageSpec("Observatory Seer", "Mid-Boss · Algebra Trial", QuestRuleType.BOSS, Difficulty.EXPERT, 150, 32, 91, OperationType.MISSING, 950, 1350, "Balanced Sight", "Keep your mental scratchpad uncluttered when equations flip sides.", "Identify direction before computing", isBoss = true),
                    StageSpec("Bracket Blitz", "94%+ on Expert brackets", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 22, 94, OperationType.CHAINS, 840, 1195, "Tight Bracket Guard", "Double-check the sign inside (a ± b) before multiplying out.", "(52 − 27) × 11  →  25 × 11 = 275"),
                    StageSpec("Algebra Fever 15×", "15× Hyper-Fever on Missing", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 28, 91, OperationType.MISSING, 880, 1250, "Hyper-Fever Algebra", "15 consecutive zero-slip inversions prove true algebraic fluency.", "15× unbroken inverse streak", targetCombo = 15),
                    StageSpec("Chain Marathon", "3-min Expert 2-step grind", QuestRuleType.SPEED, Difficulty.EXPERT, 180, 38, 90, OperationType.CHAINS, 920, 1310, "Endurance Buffering", "Relax your shoulders and keep intermediate numbers crisp in working memory.", "Flush buffer after every solve"),
                    StageSpec("Mirage Astronomer", "Chapter Boss · Algebra & Mix", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 50, 91, OperationType.MIXED, 1120, 1590, "Olympiad Algebra", "Algebraic inversion + chain precedence are now effortless reflex.", "Zero re-reads across all 9 ops", isBoss = true)
                )
            )
        )

        // Chapter 19: Singularity Gate (9 Stages · Expert · 94–95% Pre-Apex Gates)
        addAll(
            ch(
                chapter = 19, chapterName = "Singularity Gate", arcName = ARC_5, startStageNumber = 153,
                specs = listOf(
                    StageSpec("94% Ignition", "Expert addition at 94%+", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 26, 94, OperationType.ADD, 770, 1095, "Clean Carry Scan", "Spot carries one column ahead so you type 4-digit sums in one sweep.", "1387 + 968  →  2287 + 68 = 2355"),
                    StageSpec("94% Subtraction", "Expert gaps at 94%+", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 26, 94, OperationType.SUB, 805, 1145, "Hybrid Sub Strategy", "Use round-up for wide subtractions and count-up for tight differences.", "1412 − 789  →  1412 − 800 + 11 = 623"),
                    StageSpec("2×2 Lightning", "Expert 2-digit multiplication", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 24, 90, OperationType.MUL, 845, 1200, "Crisscross 2×2", "Compute 100(ac) + 10(ad+bc) + bd or anchor-round whichever is faster.", "34 × 26  →  (30+4)(30−4) = 900 − 16 = 884"),
                    StageSpec("Surgical Splits", "94%+ large exact divisions", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 24, 94, OperationType.DIV, 880, 1250, "Residual Elimination", "Peel out 20×/30×/40× chunks, then solve the remaining two digits.", "1296 ÷ 36  →  1080 (30×) + 216 (6×) = 36"),
                    StageSpec("Gate Herald", "Mid-Boss · Gatekeeper", QuestRuleType.BOSS, Difficulty.EXPERT, 150, 38, 92, OperationType.MIXED, 1040, 1480, "Zero Free Misses", "92%+ accuracy at high throughput separates contenders from legends.", "Guard accuracy before chasing speed", isBoss = true),
                    StageSpec("Rate Precision", "94%+ odd Expert percentages", QuestRuleType.PRECISION, Difficulty.EXPERT, 120, 24, 94, OperationType.PERCENT, 920, 1310, "Clean Decomposition", "Build tricky rates smoothly: 32% = 30%+2%, 28% = 30%−2%, 95% = 100%−5%.", "32% of 450  →  135 + 9 = 144"),
                    StageSpec("Unbroken 18×", "Hold 18× Hyper-Fever streak", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 32, 92, OperationType.MIXED, 965, 1370, "Elite Consistency", "Eighteen clean first-try solves on Expert speed — stay in the zone.", "18× unbroken Expert combo", targetCombo = 18),
                    StageSpec("Apex Warmup", "4-min high-volume Expert push", QuestRuleType.SPEED, Difficulty.EXPERT, 240, 56, 90, OperationType.MIXED, 1020, 1450, "4-Min Tempo", "One deep breath every 30 seconds keeps focus crisp through 4 minutes.", "14+ QPM across 240s"),
                    StageSpec("Singularity Arbiter", "Chapter Boss · Final Gate", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 52, 92, OperationType.MIXED, 1240, 1765, "The Threshold", "Only Astral Crown remains — carry this precision straight into Chapter 20.", "92%+ mastery across all 9 ops", isBoss = true)
                )
            )
        )

        // Chapter 20: Astral Crown (9 Stages · Expert · Grandmaster Finale & Omega Boss)
        addAll(
            ch(
                chapter = 20, chapterName = "Astral Crown", arcName = ARC_5, startStageNumber = 162,
                specs = listOf(
                    StageSpec("Astral Sums", "Blazing Expert addition blitz", QuestRuleType.SPEED, Difficulty.EXPERT, 120, 28, 91, OperationType.ADD, 850, 1210, "Instant Cascade", "Read 4-digit totals straight off your visual number line.", "1648 + 976  →  2548 + 76 = 2624"),
                    StageSpec("Astral Gaps", "16× streak on Expert sub", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 30, 92, OperationType.SUB, 895, 1270, "Zero-Borrow Streak", "Blend complements and count-ups cleanly for 16 consecutive first tries.", "1803 − 948  →  1803 − 950 + 2 = 855", targetCombo = 16),
                    StageSpec("Astral Products", "94%+ Expert multiplication", QuestRuleType.PRECISION, Difficulty.EXPERT, 150, 28, 94, OperationType.MUL, 940, 1335, "Difference of Squares", "Spot symmetric pairs like 37×43 = 40² − 3² = 1591 whenever they appear!", "37 × 43  →  1600 − 9 = 1591"),
                    StageSpec("Astral Quotients", "High-speed Expert division", QuestRuleType.SPEED, Difficulty.EXPERT, 150, 30, 91, OperationType.DIV, 985, 1400, "Instant Quotient Lock", "Bracket the tens multiple, then match the final digit by table parity.", "1764 ÷ 42  →  1680 (40×) + 84 (2×) = 42"),
                    StageSpec("Crown Herald", "Mid-Boss · Astral Gauntlet", QuestRuleType.BOSS, Difficulty.EXPERT, 180, 48, 92, OperationType.MIXED, 1160, 1650, "Peak Rhythm", "Channel every Arc's shortcuts — speed without accuracy loses Fever.", "Stay locked at ×4 Hyper Fever", isBoss = true),
                    StageSpec("Crown Powers", "16× Expert squares mastery", QuestRuleType.COMBO, Difficulty.EXPERT, 150, 28, 92, OperationType.SQUARES, 1030, 1465, "Complete 50² Recall", "Spot (n5)², (50−d)², or neighbor steps instantaneously.", "49² = 2401  ·  37² = 1369", targetCombo = 16),
                    StageSpec("Astral Roots", "95%+ on Expert √ & ³√", QuestRuleType.PRECISION, Difficulty.EXPERT, 150, 26, 95, OperationType.ROOTS_CUBES, 1085, 1540, "Grandmaster Root Sight", "Every cube root digit maps cleanly and every square root bows to midpoint fencing.", "³√19683  →  left 19→2, ends 3→7  →  27"),
                    StageSpec("5-Min Olympiad", "300s Expert marathon trial", QuestRuleType.SPEED, Difficulty.EXPERT, 300, 64, 91, OperationType.MIXED, 1180, 1680, "Olympiad Endurance", "Five full minutes across all 9 operations — stay fluid, focused, and fearless.", "13+ QPM @ 91%+ for 5 full min"),
                    StageSpec("Omega Potato", "Final Boss · Grandmaster Crown", QuestRuleType.BOSS, Difficulty.EXPERT, 240, 56, 92, OperationType.MIXED, 1600, 2300, "Grandmaster Mastery", "Unite every technique from Chapter 1 to 20 and claim the Astral Crown!", "Every shortcut from Arc I–V united", isBoss = true)
                )
            )
        )
    }

    /**
     * 20 Chapter Milestone Chests (`chest_c1..chest_c20`).
     * `chest_c1..chest_c4` keep their legacy IDs and 8★ threshold for update compatibility;
     * Chapters 5–20 (27★ max each) unlock chests at 16★ (~60%).
     */
    val chests: List<ChapterChest> = listOf(
        ChapterChest("chest_c1", 1, "Spark Valley Chest", 8, 120, 150),
        ChapterChest("chest_c2", 2, "Cloud Foundry Chest", 8, 180, 220),
        ChapterChest("chest_c3", 3, "Cobalt Forge Chest", 8, 260, 320),
        ChapterChest("chest_c4", 4, "Jade Basin Chest", 8, 420, 500),
        ChapterChest("chest_c5", 5, "Amber Canyon Chest", 16, 480, 580),
        ChapterChest("chest_c6", 6, "Crimson Ridge Chest", 16, 540, 660),
        ChapterChest("chest_c7", 7, "Obsidian Cavern Chest", 16, 600, 740),
        ChapterChest("chest_c8", 8, "Frost Spire Chest", 16, 680, 840),
        ChapterChest("chest_c9", 9, "Volt Harbor Chest", 16, 740, 910),
        ChapterChest("chest_c10", 10, "Prism Peak Chest", 16, 800, 990),
        ChapterChest("chest_c11", 11, "Solar Bastion Chest", 16, 860, 1070),
        ChapterChest("chest_c12", 12, "Horizon Citadel Chest", 16, 940, 1160),
        ChapterChest("chest_c13", 13, "Nimbus Spire Chest", 16, 1020, 1260),
        ChapterChest("chest_c14", 14, "Emerald Vault Chest", 16, 1100, 1360),
        ChapterChest("chest_c15", 15, "Titan Quarry Chest", 16, 1180, 1460),
        ChapterChest("chest_c16", 16, "Nova Summit Chest", 16, 1280, 1580),
        ChapterChest("chest_c17", 17, "Eclipse Keep Chest", 16, 1380, 1700),
        ChapterChest("chest_c18", 18, "Mirage Observatory Chest", 16, 1500, 1850),
        ChapterChest("chest_c19", 19, "Singularity Gate Chest", 16, 1650, 2050),
        ChapterChest("chest_c20", 20, "Astral Crown Chest", 16, 2000, 2500)
    )
}
