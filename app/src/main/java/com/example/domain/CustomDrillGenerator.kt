package com.example.domain

import com.example.data.model.MathQuestion
import com.example.data.model.OperationType
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

data class CustomDrillConfig(
    val title: String = "Custom Drill",
    val operations: Set<OperationType> = setOf(
        OperationType.ADD,
        OperationType.SUB,
        OperationType.MUL,
        OperationType.DIV
    ),
    val minA: Int = 2,
    val maxA: Int = 50,
    val minB: Int = 2,
    val maxB: Int = 12,
    val allowNegatives: Boolean = false,
    val durationSeconds: Int = 120
)

data class CustomDrillPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val config: CustomDrillConfig
)

object CustomDrillGenerator {

    private val idCounter = AtomicInteger(1000)

    val presets: List<CustomDrillPreset> = listOf(
        CustomDrillPreset(
            id = "zetamac",
            name = "Zetamac Classic",
            subtitle = "2m · (+/−/×/÷) Quant standard",
            config = CustomDrillConfig(
                title = "Zetamac Classic",
                operations = setOf(OperationType.ADD, OperationType.SUB, OperationType.MUL, OperationType.DIV),
                minA = 2, maxA = 100, minB = 2, maxB = 12,
                allowNegatives = false, durationSeconds = 120
            )
        ),
        CustomDrillPreset(
            id = "mul_2x1",
            name = "2-Digit × 1-Digit",
            subtitle = "60s · Fast mental products",
            config = CustomDrillConfig(
                title = "2-Digit × 1-Digit",
                operations = setOf(OperationType.MUL),
                minA = 12, maxA = 99, minB = 3, maxB = 9,
                allowNegatives = false, durationSeconds = 60
            )
        ),
        CustomDrillPreset(
            id = "squares_50",
            name = "Squares 11–50",
            subtitle = "60s · Exam recall sprint",
            config = CustomDrillConfig(
                title = "Squares 11–50",
                operations = setOf(OperationType.SQUARES),
                minA = 11, maxA = 50, minB = 2, maxB = 12,
                allowNegatives = false, durationSeconds = 60
            )
        ),
        CustomDrillPreset(
            id = "cat_pct",
            name = "CAT Percentages",
            subtitle = "2m · Mental % fluency",
            config = CustomDrillConfig(
                title = "CAT Percentages",
                operations = setOf(OperationType.PERCENT),
                minA = 10, maxA = 90, minB = 20, maxB = 400,
                allowNegatives = false, durationSeconds = 120
            )
        ),
        CustomDrillPreset(
            id = "neg_blitz",
            name = "Negative Blitz",
            subtitle = "60s · Signed arithmetic",
            config = CustomDrillConfig(
                title = "Negative Blitz",
                operations = setOf(OperationType.ADD, OperationType.SUB),
                minA = 5, maxA = 60, minB = 5, maxB = 60,
                allowNegatives = true, durationSeconds = 60
            )
        )
    )

    val supportedOperations: List<OperationType> = listOf(
        OperationType.ADD,
        OperationType.SUB,
        OperationType.MUL,
        OperationType.DIV,
        OperationType.SQUARES,
        OperationType.PERCENT
    )

    fun generateQuestion(
        config: CustomDrillConfig,
        rng: Random = Random.Default
    ): MathQuestion {
        val activeOps = config.operations.filter { it in supportedOperations }.ifEmpty { listOf(OperationType.ADD) }
        val op = activeOps.random(rng)
        val loA = minOf(config.minA, config.maxA).coerceAtLeast(1)
        val hiA = maxOf(config.minA, config.maxA).coerceAtLeast(loA)
        val loB = minOf(config.minB, config.maxB).coerceAtLeast(1)
        val hiB = maxOf(config.minB, config.maxB).coerceAtLeast(loB)
        val qId = idCounter.incrementAndGet()

        return when (op) {
            OperationType.ADD -> {
                val aRaw = rng.nextInt(loA, hiA + 1)
                val bRaw = rng.nextInt(loB, hiB + 1)
                val a = if (config.allowNegatives && rng.nextInt(3) == 0) -aRaw else aRaw
                val b = bRaw
                val ans = a + b
                MathQuestion(
                    id = qId,
                    expression = "$a + $b",
                    correctAnswer = ans,
                    operation = OperationType.ADD,
                    tier = 2,
                    shortcutHint = "Split tens and ones: $a + $b = $ans"
                )
            }

            OperationType.SUB -> {
                var a = rng.nextInt(loA, hiA + 1)
                var b = rng.nextInt(loB, hiB + 1)
                if (!config.allowNegatives && a < b) {
                    val tmp = a
                    a = b
                    b = tmp
                }
                val ans = a - b
                val hint = if (ans < 0) {
                    "Flip and negate: −($b − $a) = $ans"
                } else {
                    "Count up from $b to $a -> $ans"
                }
                MathQuestion(
                    id = qId,
                    expression = "$a − $b",
                    correctAnswer = ans,
                    operation = OperationType.SUB,
                    tier = 2,
                    shortcutHint = hint
                )
            }

            OperationType.MUL -> {
                val a = rng.nextInt(loA, hiA + 1)
                val b = rng.nextInt(loB, hiB + 1)
                val ans = a * b
                val tens = (a / 10) * 10
                val ones = a % 10
                val hint = if (tens > 0 && ones > 0) {
                    "Split: ($tens × $b) + ($ones × $b) = ${tens * b} + ${ones * b} = $ans"
                } else {
                    "$a × $b = $ans"
                }
                MathQuestion(
                    id = qId,
                    expression = "$a × $b",
                    correctAnswer = ans,
                    operation = OperationType.MUL,
                    tier = 2,
                    shortcutHint = hint
                )
            }

            OperationType.DIV -> {
                val divisor = rng.nextInt(loB.coerceAtLeast(2), hiB.coerceAtLeast(2) + 1)
                val quotient = rng.nextInt(loA.coerceAtLeast(2), hiA.coerceAtLeast(2) + 1)
                val dividend = divisor * quotient
                MathQuestion(
                    id = qId,
                    expression = "$dividend ÷ $divisor",
                    correctAnswer = quotient,
                    operation = OperationType.DIV,
                    tier = 2,
                    shortcutHint = "$divisor × $quotient = $dividend"
                )
            }

            OperationType.SQUARES -> {
                val n = rng.nextInt(loA.coerceAtLeast(2), hiA.coerceAtMost(99).coerceAtLeast(loA.coerceAtLeast(2)) + 1)
                val ans = n * n
                MathQuestion(
                    id = qId,
                    expression = "${n}²",
                    correctAnswer = ans,
                    operation = OperationType.SQUARES,
                    tier = 3,
                    shortcutHint = "${n}² = $n × $n = $ans"
                )
            }

            OperationType.PERCENT -> {
                val cleanPcts = listOf(5, 10, 15, 20, 25, 30, 40, 50, 60, 75, 80)
                    .filter { it in loA..hiA.coerceAtLeast(loA) }
                    .ifEmpty { listOf(10, 20, 25, 50) }
                val pct = cleanPcts.random(rng)
                val step = when {
                    pct % 25 == 0 -> 4
                    pct % 20 == 0 -> 5
                    pct % 10 == 0 -> 10
                    else -> 20
                }
                val minMult = (loB / step).coerceAtLeast(1)
                val maxMult = (hiB / step).coerceAtLeast(minMult + 2)
                val base = rng.nextInt(minMult, maxMult + 1) * step
                val ans = (pct * base) / 100
                val tenPctLabel = if (base % 10 == 0) "${base / 10}" else "${base / 10.0}"
                MathQuestion(
                    id = qId,
                    expression = "$pct% of $base",
                    correctAnswer = ans,
                    operation = OperationType.PERCENT,
                    tier = 3,
                    shortcutHint = "10% of $base = $tenPctLabel -> $pct% = $ans"
                )
            }

            else -> {
                val a = rng.nextInt(loA, hiA + 1)
                val b = rng.nextInt(loB, hiB + 1)
                MathQuestion(qId, "$a + $b", a + b, OperationType.ADD, 1, shortcutHint = "$a + $b = ${a + b}")
            }
        }
    }

    fun generatePreview(config: CustomDrillConfig, count: Int = 3): List<String> {
        val previewRng = Random(config.hashCode() * 31 + 7)
        return List(count) { generateQuestion(config, previewRng).expression }
    }
}
