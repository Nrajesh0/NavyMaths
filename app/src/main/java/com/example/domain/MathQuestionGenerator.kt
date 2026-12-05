package com.example.domain

import com.example.data.model.Difficulty
import com.example.data.model.MathQuestion
import com.example.data.model.OperationType
import kotlin.random.Random

/**
 * Refined anti-repetition mental arithmetic generator:
 * - Rolling 20-question canonical memory prevents repeats AND commutative duplicates (e.g. 14+27 vs 27+14).
 * - Prevents consecutive operation monotony in Mixed mode (never >2 identical ops in a row).
 * - Supports Squares up to 50² (2²..50²) scaled cleanly across Easy/Medium/Hard/Expert & live Speed Tiers.
 * - Filters out trivial round-only spam (like 20+10 or 10×5 repeatedly) so practice always feels sharp.
 */
class MathQuestionGenerator(private val random: Random = Random.Default) {

    private var nextId = 1
    private val recentSignatures = ArrayDeque<String>(24)
    private val recentOps = ArrayDeque<OperationType>(4)

    fun resetHistory() {
        recentSignatures.clear()
        recentOps.clear()
    }

    fun computeDynamicTier(correctCount: Int, currentCombo: Int): Int {
        val momentum = correctCount + (currentCombo / 2)
        return when {
            momentum >= 28 -> 4
            momentum >= 16 -> 3
            momentum >= 7 -> 2
            else -> 1
        }
    }

    fun nextQuestion(
        difficulty: Difficulty,
        operationFilter: OperationType = OperationType.MIXED,
        tier: Int = 1
    ): MathQuestion {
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
        // Avoid repeating the same operation 3 times in a row
        val blockedOp = if (recentOps.size >= 2 && recentOps[0] == recentOps[1]) recentOps[0] else null

        for (i in 0 until 10) {
            val roll = random.nextInt(100)
            val op = when (difficulty) {
                Difficulty.EASY -> when {
                    roll < 30 -> OperationType.ADD
                    roll < 58 -> OperationType.SUB
                    roll < 80 -> OperationType.MUL
                    roll < 92 -> OperationType.DIV
                    else -> OperationType.SQUARES
                }
                Difficulty.MEDIUM -> when {
                    roll < 24 -> OperationType.ADD
                    roll < 46 -> OperationType.SUB
                    roll < 72 -> OperationType.MUL
                    roll < 88 -> OperationType.DIV
                    else -> OperationType.SQUARES
                }
                Difficulty.HARD -> when {
                    roll < 20 -> OperationType.ADD
                    roll < 40 -> OperationType.SUB
                    roll < 66 -> OperationType.MUL
                    roll < 84 -> OperationType.DIV
                    else -> OperationType.SQUARES
                }
                Difficulty.EXPERT -> when {
                    roll < 18 -> OperationType.ADD
                    roll < 36 -> OperationType.SUB
                    roll < 64 -> OperationType.MUL
                    roll < 82 -> OperationType.DIV
                    else -> OperationType.SQUARES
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
        val sig = "ADD_${minOf(a, b)}_${maxOf(a, b)}"
        return MathQuestion(id, "$a + $b", a + b, OperationType.ADD, tier, "Addition") to sig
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
        val sig = "SUB_${a}_$b"
        return MathQuestion(id, "$a − $b", a - b, OperationType.SUB, tier, "Subtraction") to sig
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
        val sig = "MUL_${minOf(a, b)}_${maxOf(a, b)}"
        return MathQuestion(id, "$a × $b", a * b, OperationType.MUL, tier, "Multiplication") to sig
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
        val sig = "DIV_${dividend}_$divisor"
        return MathQuestion(id, "$dividend ÷ $divisor", quotient, OperationType.DIV, tier, "Division") to sig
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
        val sig = "SQ_$base"
        return MathQuestion(id, "${base}²", base * base, OperationType.SQUARES, tier, "Squares") to sig
    }
}
