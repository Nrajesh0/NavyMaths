package com.example.domain

import com.example.data.model.Difficulty
import com.example.data.model.MathQuestion
import com.example.data.model.OperationType
import kotlin.math.abs
import kotlin.random.Random

/**
 * Advanced anti-repetition mental arithmetic generator:
 * - Rolling 20-question canonical memory prevents repeats AND commutative duplicates (14+27 vs 27+14).
 * - Built-in Spaced Repetition queue: missed questions resurface 4–6 problems later marked as Review.
 * - Supports 9 mental math types: +, −, ×, ÷, Squares (to 50²), Percentages, Roots & Cubes, Missing-Operand, and 2-Step Chains.
 * - Computes a tailored 1-line mental math shortcut hint for every question (shown in post-run Mistake Review).
 * - Supports deterministic offline seeding for Daily Seeded Challenges.
 */
class MathQuestionGenerator(initialRandom: Random = Random.Default) {

    private var random: Random = initialRandom
    private var nextId = 1
    private var questionsServed = 0
    private val recentSignatures = ArrayDeque<String>(24)
    private val recentOps = ArrayDeque<OperationType>(4)

    private data class ScheduledReview(
        val dueAtIndex: Int,
        val question: MathQuestion
    )

    private val reviewQueue = mutableListOf<ScheduledReview>()

    fun resetHistory(seed: Long? = null) {
        random = if (seed != null) Random(seed) else Random.Default
        nextId = 1
        questionsServed = 0
        recentSignatures.clear()
        recentOps.clear()
        reviewQueue.clear()
    }

    /**
     * Spaced Repetition: schedule a missed question to resurface 4–6 problems later
     * so the student actively reinforces what tripped them up.
     */
    fun scheduleReview(question: MathQuestion) {
        if (question.isReview) return // Don't infinitely loop the same review item
        if (reviewQueue.any { it.question.expression == question.expression }) return
        val dueIn = random.nextInt(4, 7)
        reviewQueue.add(
            ScheduledReview(
                dueAtIndex = questionsServed + dueIn,
                question = question.copy(
                    id = nextId++,
                    isReview = true
                )
            )
        )
    }

    /**
     * Faster, duration-aware dynamic tier escalation so even 60s sprints smoothly reach Tier 4.
     */
    fun computeDynamicTier(
        correctCount: Int,
        currentCombo: Int,
        durationSeconds: Int = 120
    ): Int {
        val momentum = correctCount + (currentCombo / 2)
        return when {
            durationSeconds in 1..75 -> when {
                momentum >= 15 -> 4
                momentum >= 9 -> 3
                momentum >= 4 -> 2
                else -> 1
            }
            durationSeconds in 76..150 -> when {
                momentum >= 22 -> 4
                momentum >= 13 -> 3
                momentum >= 6 -> 2
                else -> 1
            }
            else -> when {
                momentum >= 30 -> 4
                momentum >= 18 -> 3
                momentum >= 8 -> 2
                else -> 1
            }
        }
    }

    fun nextQuestion(
        difficulty: Difficulty,
        operationFilter: OperationType = OperationType.MIXED,
        tier: Int = 1,
        allowReview: Boolean = true
    ): MathQuestion {
        questionsServed++

        // Serve due Spaced Repetition review problem first!
        if (allowReview && reviewQueue.isNotEmpty()) {
            val dueIdx = reviewQueue.indexOfFirst { it.dueAtIndex <= questionsServed }
            if (dueIdx >= 0) {
                val review = reviewQueue.removeAt(dueIdx).question.copy(id = nextId++)
                return review
            }
        }

        val clampedTier = tier.coerceIn(1, 4)
        var bestCandidate: MathQuestion? = null
        var bestSignature = ""

        for (attempt in 0 until 24) {
            val op = if (operationFilter == OperationType.MIXED) {
                pickBalancedMixedOperation(difficulty, clampedTier)
            } else {
                operationFilter
            }
            val (q, sig) = generateFor(difficulty, op, clampedTier)
            bestCandidate = q
            bestSignature = sig
            if (!recentSignatures.contains(sig)) {
                break
            }
        }

        val chosen = bestCandidate!!
        recentSignatures.addLast(bestSignature)
        if (recentSignatures.size > 20) recentSignatures.removeFirst()

        recentOps.addLast(chosen.operation)
        if (recentOps.size > 2) recentOps.removeFirst()

        return chosen
    }

    private fun pickBalancedMixedOperation(difficulty: Difficulty, tier: Int): OperationType {
        val blockedOp = if (recentOps.size >= 2 && recentOps[0] == recentOps[1]) recentOps[0] else null

        for (i in 0 until 12) {
            val roll = random.nextInt(100)
            val op = when (difficulty) {
                Difficulty.EASY -> when {
                    roll < 28 -> OperationType.ADD
                    roll < 54 -> OperationType.SUB
                    roll < 74 -> OperationType.MUL
                    roll < 86 -> OperationType.DIV
                    roll < 93 -> OperationType.SQUARES
                    else -> OperationType.MISSING
                }
                Difficulty.MEDIUM -> when {
                    roll < 20 -> OperationType.ADD
                    roll < 38 -> OperationType.SUB
                    roll < 60 -> OperationType.MUL
                    roll < 73 -> OperationType.DIV
                    roll < 82 -> OperationType.SQUARES
                    roll < 89 -> OperationType.PERCENT
                    roll < 95 -> OperationType.MISSING
                    else -> OperationType.CHAINS
                }
                Difficulty.HARD -> when {
                    roll < 15 -> OperationType.ADD
                    roll < 29 -> OperationType.SUB
                    roll < 50 -> OperationType.MUL
                    roll < 63 -> OperationType.DIV
                    roll < 73 -> OperationType.SQUARES
                    roll < 82 -> OperationType.PERCENT
                    roll < 89 -> OperationType.ROOTS_CUBES
                    roll < 95 -> OperationType.MISSING
                    else -> OperationType.CHAINS
                }
                Difficulty.EXPERT -> when {
                    roll < 12 -> OperationType.ADD
                    roll < 24 -> OperationType.SUB
                    roll < 44 -> OperationType.MUL
                    roll < 56 -> OperationType.DIV
                    roll < 67 -> OperationType.SQUARES
                    roll < 77 -> OperationType.PERCENT
                    roll < 86 -> OperationType.ROOTS_CUBES
                    roll < 93 -> OperationType.MISSING
                    else -> OperationType.CHAINS
                }
            }
            if (op != blockedOp) return op
        }
        return OperationType.MUL
    }

    private fun generateFor(
        difficulty: Difficulty,
        op: OperationType,
        tier: Int
    ): Pair<MathQuestion, String> {
        val id = nextId++
        return when (op) {
            OperationType.ADD -> generateAdd(id, difficulty, tier)
            OperationType.SUB -> generateSub(id, difficulty, tier)
            OperationType.MUL -> generateMul(id, difficulty, tier)
            OperationType.DIV -> generateDiv(id, difficulty, tier)
            OperationType.SQUARES -> generateSquare(id, difficulty, tier)
            OperationType.PERCENT -> generatePercent(id, difficulty, tier)
            OperationType.ROOTS_CUBES -> generateRootsOrCubes(id, difficulty, tier)
            OperationType.MISSING -> generateMissingOperand(id, difficulty, tier)
            OperationType.CHAINS -> generateChain(id, difficulty, tier)
            OperationType.MIXED -> generateAdd(id, difficulty, tier)
        }
    }

    private fun pickNonRound(min: Int, maxExclusive: Int): Int {
        var v = random.nextInt(min, maxExclusive)
        if (v % 10 == 0 && random.nextFloat() < 0.78f && maxExclusive - min > 3) {
            v = random.nextInt(min, maxExclusive)
        }
        return v
    }

    private fun generateAdd(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val (a, b) = when (difficulty) {
            Difficulty.EASY -> when (tier) {
                1 -> pickNonRound(4, 24) to pickNonRound(3, 19)
                2 -> pickNonRound(11, 44) to pickNonRound(7, 32)
                3 -> pickNonRound(17, 68) to pickNonRound(12, 48)
                else -> pickNonRound(26, 89) to pickNonRound(18, 64)
            }
            Difficulty.MEDIUM -> when (tier) {
                1 -> pickNonRound(24, 88) to pickNonRound(16, 68)
                2 -> pickNonRound(38, 129) to pickNonRound(24, 96)
                3 -> pickNonRound(56, 178) to pickNonRound(34, 134)
                else -> pickNonRound(78, 245) to pickNonRound(48, 179)
            }
            Difficulty.HARD -> when (tier) {
                1 -> pickNonRound(85, 295) to pickNonRound(47, 215)
                2 -> pickNonRound(135, 465) to pickNonRound(85, 345)
                3 -> pickNonRound(215, 685) to pickNonRound(135, 495)
                else -> pickNonRound(295, 895) to pickNonRound(195, 685)
            }
            Difficulty.EXPERT -> when (tier) {
                1 -> pickNonRound(245, 785) to pickNonRound(165, 595)
                2 -> pickNonRound(385, 1140) to pickNonRound(245, 895)
                3 -> pickNonRound(525, 1590) to pickNonRound(365, 1190)
                else -> pickNonRound(725, 2190) to pickNonRound(485, 1690)
            }
        }
        val ans = a + b
        val bRound = (b / 10) * 10
        val bRem = b % 10
        val hint = if (bRound > 0 && bRem > 0) {
            "Left-to-right: $a + $bRound = ${a + bRound}, then + $bRem = $ans"
        } else {
            "Add cleanly: $a + $b = $ans"
        }
        val sig = "ADD_${minOf(a, b)}_${maxOf(a, b)}"
        return MathQuestion(id, "$a + $b", ans, OperationType.ADD, tier, "Addition", hint) to sig
    }

    private fun generateSub(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val (rawA, rawB) = when (difficulty) {
            Difficulty.EASY -> when (tier) {
                1 -> pickNonRound(11, 34) to pickNonRound(3, 19)
                2 -> pickNonRound(21, 58) to pickNonRound(7, 34)
                3 -> pickNonRound(32, 84) to pickNonRound(12, 49)
                else -> pickNonRound(42, 99) to pickNonRound(17, 64)
            }
            Difficulty.MEDIUM -> when (tier) {
                1 -> pickNonRound(38, 112) to pickNonRound(14, 68)
                2 -> pickNonRound(64, 168) to pickNonRound(26, 98)
                3 -> pickNonRound(89, 224) to pickNonRound(37, 144)
                else -> pickNonRound(124, 295) to pickNonRound(49, 189)
            }
            Difficulty.HARD -> when (tier) {
                1 -> pickNonRound(135, 385) to pickNonRound(54, 225)
                2 -> pickNonRound(215, 585) to pickNonRound(86, 365)
                3 -> pickNonRound(315, 825) to pickNonRound(128, 545)
                else -> pickNonRound(425, 995) to pickNonRound(175, 695)
            }
            Difficulty.EXPERT -> when (tier) {
                1 -> pickNonRound(365, 945) to pickNonRound(155, 585)
                2 -> pickNonRound(545, 1390) to pickNonRound(235, 845)
                3 -> pickNonRound(745, 1790) to pickNonRound(315, 1145)
                else -> pickNonRound(945, 2390) to pickNonRound(425, 1590)
            }
        }
        val a = maxOf(rawA, rawB + 4)
        val b = minOf(rawA, rawB)
        val ans = a - b
        val nextTen = ((b + 9) / 10) * 10
        val pad = nextTen - b
        val hint = if (pad in 1..4) {
            "Round up $b → $nextTen: $a − $nextTen = ${a - nextTen}, then + $pad = $ans"
        } else {
            val bTens = (b / 10) * 10
            val bOnes = b % 10
            if (bTens > 0 && bOnes > 0) "Split $b: $a − $bTens = ${a - bTens}, then − $bOnes = $ans"
            else "$a − $b = $ans"
        }
        val sig = "SUB_${a}_$b"
        return MathQuestion(id, "$a − $b", ans, OperationType.SUB, tier, "Subtraction", hint) to sig
    }

    private fun generateMul(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val (a, b) = when (difficulty) {
            Difficulty.EASY -> when (tier) {
                1 -> random.nextInt(3, 10) to random.nextInt(2, 9)
                2 -> random.nextInt(4, 12) to random.nextInt(3, 10)
                3 -> random.nextInt(4, 13) to random.nextInt(4, 12)
                else -> random.nextInt(6, 14) to random.nextInt(4, 13)
            }
            Difficulty.MEDIUM -> when (tier) {
                1 -> random.nextInt(5, 14) to random.nextInt(4, 13)
                2 -> random.nextInt(7, 17) to random.nextInt(5, 13)
                3 -> pickNonRound(12, 26) to random.nextInt(4, 10)
                else -> pickNonRound(13, 34) to random.nextInt(5, 13)
            }
            Difficulty.HARD -> when (tier) {
                1 -> pickNonRound(13, 34) to random.nextInt(5, 13)
                2 -> pickNonRound(16, 49) to random.nextInt(6, 13)
                3 -> pickNonRound(19, 74) to random.nextInt(6, 13)
                else -> pickNonRound(13, 29) to pickNonRound(12, 26)
            }
            Difficulty.EXPERT -> when (tier) {
                1 -> pickNonRound(14, 38) to pickNonRound(12, 24)
                2 -> pickNonRound(18, 54) to pickNonRound(13, 32)
                3 -> pickNonRound(23, 74) to pickNonRound(14, 38)
                else -> pickNonRound(27, 94) to pickNonRound(16, 48)
            }
        }
        val ans = a * b
        val hint = when {
            b == 5 || a == 5 -> {
                val other = if (a == 5) b else a
                "×5 trick: $other × 10 = ${other * 10}, halve it → $ans"
            }
            b == 9 || a == 9 -> {
                val other = if (a == 9) b else a
                "×9 trick: $other × 10 − $other = ${other * 10} − $other = $ans"
            }
            a >= 12 -> {
                val tens = (a / 10) * 10
                val ones = a % 10
                if (ones > 0) "Split $a: ($tens×$b) + ($ones×$b) = ${tens * b} + ${ones * b} = $ans"
                else "$a × $b = $ans"
            }
            else -> "Anchor fact: $a × $b = $ans"
        }
        val sig = "MUL_${minOf(a, b)}_${maxOf(a, b)}"
        return MathQuestion(id, "$a × $b", ans, OperationType.MUL, tier, "Multiplication", hint) to sig
    }

    private fun generateDiv(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val (divisor, quotient) = when (difficulty) {
            Difficulty.EASY -> when (tier) {
                1 -> random.nextInt(2, 9) to random.nextInt(3, 10)
                2 -> random.nextInt(3, 11) to random.nextInt(4, 12)
                3 -> random.nextInt(3, 12) to random.nextInt(5, 13)
                else -> random.nextInt(4, 13) to random.nextInt(6, 15)
            }
            Difficulty.MEDIUM -> when (tier) {
                1 -> random.nextInt(4, 13) to random.nextInt(5, 14)
                2 -> random.nextInt(5, 14) to random.nextInt(7, 18)
                3 -> random.nextInt(6, 16) to random.nextInt(8, 23)
                else -> random.nextInt(7, 18) to random.nextInt(9, 27)
            }
            Difficulty.HARD -> when (tier) {
                1 -> random.nextInt(7, 17) to random.nextInt(11, 28)
                2 -> random.nextInt(8, 21) to random.nextInt(12, 35)
                3 -> random.nextInt(9, 25) to random.nextInt(14, 42)
                else -> random.nextInt(11, 29) to random.nextInt(16, 48)
            }
            Difficulty.EXPERT -> when (tier) {
                1 -> random.nextInt(11, 27) to random.nextInt(15, 44)
                2 -> random.nextInt(12, 33) to random.nextInt(18, 56)
                3 -> random.nextInt(13, 39) to random.nextInt(21, 68)
                else -> random.nextInt(15, 46) to random.nextInt(24, 82)
            }
        }
        val dividend = divisor * quotient
        val qTens = (quotient / 10) * 10
        val hint = if (qTens >= 10 && quotient % 10 != 0) {
            "Chunk it: $divisor×$qTens = ${divisor * qTens}, remainder ${dividend - divisor * qTens} ÷ $divisor = ${quotient % 10} → $quotient"
        } else {
            "Think reverse ×: $divisor × $quotient = $dividend"
        }
        val sig = "DIV_${dividend}_$divisor"
        return MathQuestion(id, "$dividend ÷ $divisor", quotient, OperationType.DIV, tier, "Division", hint) to sig
    }

    /**
     * Generates clean mental squaring problems up to 50² (2²..50²).
     */
    private fun generateSquare(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val base = when (difficulty) {
            Difficulty.EASY -> when (tier) {
                1 -> random.nextInt(2, 13)
                2 -> random.nextInt(5, 16)
                3 -> random.nextInt(8, 19)
                else -> random.nextInt(11, 22)
            }
            Difficulty.MEDIUM -> when (tier) {
                1 -> random.nextInt(8, 21)
                2 -> random.nextInt(11, 26)
                3 -> random.nextInt(13, 30)
                else -> random.nextInt(15, 34)
            }
            Difficulty.HARD -> when (tier) {
                1 -> random.nextInt(14, 32)
                2 -> random.nextInt(18, 38)
                3 -> random.nextInt(22, 43)
                else -> random.nextInt(25, 47)
            }
            Difficulty.EXPERT -> when (tier) {
                1 -> random.nextInt(21, 41)
                2 -> random.nextInt(25, 45)
                3 -> random.nextInt(29, 49)
                else -> random.nextInt(31, 51) // Up to 50² inclusive!
            }
        }
        val ans = base * base
        val hint = when {
            base % 10 == 0 -> {
                val n = base / 10
                "Multiple of 10: ${n}² = ${n * n}, attach 00 → $ans"
            }
            base % 10 == 5 -> {
                val n = base / 10
                "Ends in 5: $n × ${n + 1} = ${n * (n + 1)}, attach 25 → $ans"
            }
            base in 36..49 -> {
                val d = 50 - base
                "Near 50 (d=−$d): (25−$d)×100 + ${d}² = ${(25 - d) * 100} + ${d * d} = $ans"
            }
            base >= 13 -> {
                val prev = base - 1
                "Step from ${prev}² (${prev * prev}): + $prev + $base = $ans"
            }
            else -> "Core square: $base × $base = $ans"
        }
        val sig = "SQ_$base"
        return MathQuestion(id, "${base}²", ans, OperationType.SQUARES, tier, "Squares", hint) to sig
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = kotlin.math.abs(a)
        var y = kotlin.math.abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x.coerceAtLeast(1)
    }

    /**
     * Generates clean mental Percentage problems with mathematically guaranteed exact integer answers
     * (e.g. 15% of 240 = 36, 18% of 250 = 45) using step = 100 / gcd(pct, 100).
     */
    private fun generatePercent(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val (pctChoices, minMult, maxMult) = when (difficulty) {
            Difficulty.EASY -> Triple(
                if (tier <= 2) listOf(10, 20, 25, 50) else listOf(10, 20, 25, 30, 50, 75),
                2,
                8 + tier * 2
            )
            Difficulty.MEDIUM -> Triple(
                listOf(10, 15, 20, 25, 30, 40, 50, 60, 75),
                3,
                11 + tier * 3
            )
            Difficulty.HARD -> Triple(
                listOf(5, 12, 15, 25, 35, 45, 65, 75, 80),
                3,
                13 + tier * 3
            )
            Difficulty.EXPERT -> Triple(
                listOf(8, 12, 15, 18, 24, 35, 45, 65, 85),
                3,
                14 + tier * 3
            )
        }
        val pct = pctChoices[random.nextInt(pctChoices.size)]
        val exactStep = 100 / gcd(pct, 100)
        // Scale multiplier gently so very small steps (like 2 or 4) produce engaging bases without huge overflow
        val effectiveStep = if (exactStep <= 5) exactStep * 2 else exactStep
        val maxSafeMult = (900 / effectiveStep).coerceAtLeast(minMult + 2)
        val upperBound = maxMult.coerceAtMost(maxSafeMult).coerceAtLeast(minMult + 1)
        val mult = random.nextInt(minMult, upperBound + 1)
        val base = effectiveStep * mult
        val ans = (pct * base) / 100

        val tenPctStr = if (base % 10 == 0) "${base / 10}" else "${base / 10.0}"
        val hint = when (pct) {
            50 -> "50% = half of $base = $ans"
            25 -> "25% = divide $base by 4 = $ans"
            75 -> "75% = 3 × ($base ÷ 4) = 3 × ${base / 4} = $ans"
            15 -> "10% ($tenPctStr) + 5% (${base / 20}) = $ans"
            5 -> "Find 10% ($tenPctStr), then halve it → $ans"
            else -> "10% is $tenPctStr → scale to ${pct}% = $ans"
        }
        val sig = "PCT_${pct}_$base"
        return MathQuestion(id, "$pct% of $base", ans, OperationType.PERCENT, tier, "Percent", hint) to sig
    }

    /**
     * Generates Square Roots (√n²) and Mental Cubes (n³).
     */
    private fun generateRootsOrCubes(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val pickCube = random.nextFloat() < 0.38f
        return if (pickCube) {
            val base = when (difficulty) {
                Difficulty.EASY -> random.nextInt(2, 6 + (tier / 2))
                Difficulty.MEDIUM -> random.nextInt(3, 9 + (tier / 2))
                Difficulty.HARD -> random.nextInt(4, 12 + (tier / 2))
                Difficulty.EXPERT -> random.nextInt(6, 15 + (tier / 3)).coerceAtMost(16)
            }
            val ans = base * base * base
            val hint = "${base}² = ${base * base}, then × $base = $ans"
            MathQuestion(id, "${base}³", ans, OperationType.ROOTS_CUBES, tier, "Cubes", hint) to "CUBE_$base"
        } else {
            val root = when (difficulty) {
                Difficulty.EASY -> random.nextInt(3, 12 + tier * 2)
                Difficulty.MEDIUM -> random.nextInt(8, 20 + tier * 3)
                Difficulty.HARD -> random.nextInt(14, 30 + tier * 4)
                Difficulty.EXPERT -> random.nextInt(20, 39 + tier * 3).coerceAtMost(50)
            }
            val sq = root * root
            val lowTen = (root / 10) * 10
            val hint = if (root % 10 == 0) {
                "Exact multiple of 10: $root × $root = $sq"
            } else {
                "Between ${lowTen}² (${lowTen * lowTen}) & ${lowTen + 10}²; last digit ${sq % 10} → $root"
            }
            MathQuestion(id, "√$sq", root, OperationType.ROOTS_CUBES, tier, "Roots", hint) to "SQRT_$root"
        }
    }

    /**
     * Generates Missing-Operand mental algebra (e.g., ? × 7 = 91, 48 + ? = 113).
     */
    private fun generateMissingOperand(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val kind = random.nextInt(3) // 0=add, 1=sub, 2=mul
        return when (kind) {
            0 -> {
                val (a, x) = when (difficulty) {
                    Difficulty.EASY -> pickNonRound(8, 35) to pickNonRound(5, 25)
                    Difficulty.MEDIUM -> pickNonRound(22, 85) to pickNonRound(14, 65)
                    Difficulty.HARD -> pickNonRound(55, 210) to pickNonRound(35, 165)
                    Difficulty.EXPERT -> pickNonRound(125, 480) to pickNonRound(85, 360)
                }
                val sum = a + x
                val expr = if (random.nextBoolean()) "$a + ? = $sum" else "? + $a = $sum"
                val hint = "Reverse to subtraction: $sum − $a = $x"
                MathQuestion(id, expr, x, OperationType.MISSING, tier, "Missing", hint) to "MISS_ADD_${a}_$x"
            }
            1 -> {
                val (b, x) = when (difficulty) {
                    Difficulty.EASY -> pickNonRound(6, 28) to pickNonRound(5, 24)
                    Difficulty.MEDIUM -> pickNonRound(18, 74) to pickNonRound(14, 58)
                    Difficulty.HARD -> pickNonRound(45, 185) to pickNonRound(32, 145)
                    Difficulty.EXPERT -> pickNonRound(110, 420) to pickNonRound(75, 310)
                }
                val start = b + x
                val expr = "$start − ? = $b"
                val hint = "Find the gap: $start − $b = $x"
                MathQuestion(id, expr, x, OperationType.MISSING, tier, "Missing", hint) to "MISS_SUB_${start}_$b"
            }
            else -> {
                val (factor, x) = when (difficulty) {
                    Difficulty.EASY -> random.nextInt(3, 10) to random.nextInt(3, 11)
                    Difficulty.MEDIUM -> random.nextInt(4, 13) to random.nextInt(5, 17)
                    Difficulty.HARD -> random.nextInt(6, 17) to random.nextInt(8, 25)
                    Difficulty.EXPERT -> random.nextInt(8, 22) to random.nextInt(11, 34)
                }
                val prod = factor * x
                val expr = if (random.nextBoolean()) "? × $factor = $prod" else "$factor × ? = $prod"
                val hint = "Divide back: $prod ÷ $factor = $x"
                MathQuestion(id, expr, x, OperationType.MISSING, tier, "Missing", hint) to "MISS_MUL_${factor}_$x"
            }
        }
    }

    /**
     * Generates crisp 2-Step Mental Chains (e.g., 14 × 3 + 19, 84 ÷ 6 + 27).
     */
    private fun generateChain(id: Int, difficulty: Difficulty, tier: Int): Pair<MathQuestion, String> {
        val useSub = random.nextBoolean()
        val (a, b, c) = when (difficulty) {
            Difficulty.EASY -> Triple(random.nextInt(3, 9), random.nextInt(2, 8), random.nextInt(4, 16))
            Difficulty.MEDIUM -> Triple(random.nextInt(5, 14), random.nextInt(3, 10), random.nextInt(9, 34))
            Difficulty.HARD -> Triple(random.nextInt(8, 22), random.nextInt(4, 12), random.nextInt(14, 58))
            Difficulty.EXPERT -> Triple(random.nextInt(12, 32), random.nextInt(5, 15), random.nextInt(22, 88))
        }
        val prod = a * b
        val safeC = if (useSub && c >= prod) (prod / 2).coerceAtLeast(2) else c
        val ans = if (useSub) prod - safeC else prod + safeC
        val opSym = if (useSub) "−" else "+"
        val expr = "$a × $b $opSym $safeC"
        val hint = "Multiply first: $a × $b = $prod, then $opSym $safeC = $ans"
        val sig = "CHAIN_${a}_${b}_${opSym}_$safeC"
        return MathQuestion(id, expr, ans, OperationType.CHAINS, tier, "2-Step", hint) to sig
    }
}
