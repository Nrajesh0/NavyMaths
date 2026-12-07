package com.example

import com.example.data.model.Difficulty
import com.example.data.model.ExamTrickTier
import com.example.data.model.ExamTricksCatalog
import com.example.data.model.GameCatalog
import com.example.data.model.OperationType
import com.example.domain.CustomDrillConfig
import com.example.domain.CustomDrillGenerator
import com.example.domain.MathQuestionGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathQuestionGeneratorTest {

    @Test
    fun `all generated percentages are exact integers with clean hints`() {
        val gen = MathQuestionGenerator(Random(42))
        val regex = Regex("""^(\d+)% of (\d+)$""")
        for (diff in Difficulty.entries) {
            for (tier in 1..4) {
                repeat(200) {
                    val q = gen.nextQuestion(diff, OperationType.PERCENT, tier)
                    val match = regex.matchEntire(q.expression)
                    assertTrue("Unexpected percent expression: ${q.expression}", match != null)
                    val pct = match!!.groupValues[1].toInt()
                    val base = match.groupValues[2].toInt()
                    assertEquals(
                        "Percentage must divide evenly for ${q.expression}",
                        0,
                        (pct * base) % 100
                    )
                    assertEquals((pct * base) / 100, q.correctAnswer)
                    assertTrue("Answer must be positive for ${q.expression}", q.correctAnswer > 0)
                    assertFalse("Hint should not contain .0: ${q.shortcutHint}", q.shortcutHint.contains(".0"))
                }
            }
        }
    }

    @Test
    fun `all operations across all difficulties and tiers produce valid positive answers and hints`() {
        val gen = MathQuestionGenerator(Random(1337))
        for (diff in Difficulty.entries) {
            for (op in OperationType.entries) {
                for (tier in 1..4) {
                    repeat(40) {
                        val q = gen.nextQuestion(diff, op, tier)
                        assertTrue("Expression blank for $diff/$op/$tier", q.expression.isNotBlank())
                        assertTrue("Hint blank for ${q.expression}", q.shortcutHint.isNotBlank())
                        assertTrue(
                            "Expected positive answer for ${q.expression}, got ${q.correctAnswer}",
                            q.correctAnswer > 0
                        )
                        assertFalse("Square hint must not show d=−0: ${q.shortcutHint}", q.shortcutHint.contains("d=−0"))
                    }
                }
            }
        }
    }

    @Test
    fun `squares stay within 1 to 50 squared and verify exact answer`() {
        val gen = MathQuestionGenerator(Random(99))
        val regex = Regex("""^(\d+)²$""")
        for (diff in Difficulty.entries) {
            for (tier in 1..4) {
                repeat(100) {
                    val q = gen.nextQuestion(diff, OperationType.SQUARES, tier)
                    val match = regex.matchEntire(q.expression)
                    assertTrue("Unexpected square expression: ${q.expression}", match != null)
                    val n = match!!.groupValues[1].toInt()
                    assertTrue("Base out of range: $n", n in 2..50)
                    assertEquals(n * n, q.correctAnswer)
                }
            }
        }
    }

    @Test
    fun `daily challenge seeding is deterministic for the same day`() {
        val g1 = MathQuestionGenerator()
        val g2 = MathQuestionGenerator()
        g1.resetHistory(seed = 20261204L)
        g2.resetHistory(seed = 20261204L)

        repeat(25) { idx ->
            val q1 = g1.nextQuestion(Difficulty.MEDIUM, OperationType.MIXED, (1 + idx / 6).coerceAtMost(4))
            val q2 = g2.nextQuestion(Difficulty.MEDIUM, OperationType.MIXED, (1 + idx / 6).coerceAtMost(4))
            assertEquals(q1.expression, q2.expression)
            assertEquals(q1.correctAnswer, q2.correctAnswer)
        }
    }

    @Test
    fun `spaced repetition re-serves missed question after cooldown`() {
        val gen = MathQuestionGenerator(Random(7))
        val missed = gen.nextQuestion(Difficulty.MEDIUM, OperationType.MUL, 1)
        gen.scheduleReview(missed)
        val served = (1..8).map { gen.nextQuestion(Difficulty.MEDIUM, OperationType.MUL, 1) }
        assertTrue(
            "Expected missed expression '${missed.expression}' to be re-served as a review",
            served.any { it.isReview && it.expression == missed.expression && it.correctAnswer == missed.correctAnswer }
        )
    }

    @Test
    fun `catalog level bond and daily medal calculations are consistent`() {
        val (lv1, p1) = GameCatalog.calculateLevelFromXp(0)
        assertEquals(1, lv1)
        assertEquals(0f, p1, 0.0001f)

        val (lv2, p2) = GameCatalog.calculateLevelFromXp(120)
        assertEquals(2, lv2)
        assertEquals(0f, p2, 0.0001f)

        val (bondMax, bondProg) = GameCatalog.calculateMascotBond(9999)
        assertEquals(10, bondMax)
        assertEquals(1f, bondProg, 0.0001f)

        assertEquals("", GameCatalog.dailyChallengeMedalForScore(200))
        assertEquals("BRONZE", GameCatalog.dailyChallengeMedalForScore(350))
        assertEquals("SILVER", GameCatalog.dailyChallengeMedalForScore(750))
        assertEquals("GOLD", GameCatalog.dailyChallengeMedalForScore(1300))
        assertEquals("DIAMOND", GameCatalog.dailyChallengeMedalForScore(2000))
        assertEquals(25, GameCatalog.dailyGoalSolvedTarget(5))
        assertEquals(45, GameCatalog.dailyGoalSolvedTarget(10))
        assertEquals(70, GameCatalog.dailyGoalSolvedTarget(15))
        assertEquals(110, GameCatalog.dailyGoalSolvedTarget(25))
    }

    @Test
    fun `all 16 exam dojo lessons generate valid practice questions and scale coins by tier`() {
        val rng = Random(2026)
        assertEquals(16, ExamTricksCatalog.lessons.size)
        ExamTricksCatalog.lessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have 3 steps", lesson.steps.size == 3)
            when (lesson.tier) {
                ExamTrickTier.CORE -> assertTrue("Core reward out of range", lesson.rewardCoins in 60..75)
                ExamTrickTier.TACTICAL -> assertTrue("Tactical reward out of range", lesson.rewardCoins in 85..110)
                ExamTrickTier.MASTER -> assertTrue("Master reward out of range", lesson.rewardCoins in 130..160)
            }
            repeat(80) {
                val p = lesson.generatePractice(rng)
                assertTrue("Blank expression in ${lesson.id}", p.expression.isNotBlank())
                assertTrue("Blank hint in ${lesson.id}", p.stepHint.isNotBlank())
                assertTrue("Expected positive answer in ${lesson.id} for ${p.expression}", p.answer > 0)

                if (lesson.id == "trick_cuberoot") {
                    val cube = p.expression.removePrefix("³√").toInt()
                    assertEquals(cube, p.answer * p.answer * p.answer)
                }
                if (lesson.id == "trick_divisibility") {
                    val filled = p.expression.substringBefore(" ÷").replace("x", p.answer.toString()).toInt()
                    val divisor = if (p.expression.contains("÷ 9")) 9 else 11
                    assertEquals("Failed divisibility for ${p.expression}", 0, filled % divisor)
                }
            }
        }
    }

    @Test
    fun `custom drill generator handles presets exact division and negative answers`() {
        val rng = Random(77)
        CustomDrillGenerator.presets.forEach { preset ->
            repeat(30) {
                val q = CustomDrillGenerator.generateQuestion(preset.config, rng)
                assertTrue("Expression blank for ${preset.id}", q.expression.isNotBlank())
                assertTrue("Hint blank for ${preset.id}", q.shortcutHint.isNotBlank())
            }
        }

        // Verify exact integer division
        val divConfig = CustomDrillConfig(
            operations = setOf(OperationType.DIV),
            minA = 4, maxA = 20, minB = 3, maxB = 12
        )
        val divRegex = Regex("""^(\d+) ÷ (\d+)$""")
        repeat(50) {
            val q = CustomDrillGenerator.generateQuestion(divConfig, rng)
            val m = divRegex.matchEntire(q.expression)
            assertTrue("Unexpected division: ${q.expression}", m != null)
            val dividend = m!!.groupValues[1].toInt()
            val divisor = m.groupValues[2].toInt()
            assertEquals(0, dividend % divisor)
            assertEquals(dividend / divisor, q.correctAnswer)
        }

        // Verify negative answers are produced when allowNegatives = true
        val negConfig = CustomDrillConfig(
            operations = setOf(OperationType.SUB),
            minA = 2, maxA = 10, minB = 20, maxB = 40,
            allowNegatives = true
        )
        repeat(20) {
            val q = CustomDrillGenerator.generateQuestion(negConfig, rng)
            assertTrue("Expected negative answer for ${q.expression}, got ${q.correctAnswer}", q.correctAnswer < 0)
        }
    }

    @Test
    fun `quest campaign has 20 chapters 170 educational stages and preserves legacy ids`() {
        val nodes = GameCatalog.questNodes
        val chests = GameCatalog.chapterChests

        assertEquals(170, nodes.size)
        assertEquals(20, chests.size)
        assertEquals((1..20).toList(), nodes.map { it.chapter }.distinct().sorted())
        assertEquals((1..170).toList(), nodes.map { it.stageNumber })
        assertEquals(nodes.size, nodes.map { it.id }.toSet().size)
        assertEquals(chests.size, chests.map { it.chestId }.toSet().size)

        // Chapters 1 and 2 must remain completely intact (4 stages each)
        val ch1 = nodes.filter { it.chapter == 1 }
        val ch2 = nodes.filter { it.chapter == 2 }
        assertEquals(listOf("q_1_1", "q_1_2", "q_1_3", "q_1_4"), ch1.map { it.id })
        assertEquals(listOf("q_2_1", "q_2_2", "q_2_3", "q_2_4"), ch2.map { it.id })
        assertEquals("Valley Guardian", ch1.last().title)
        assertEquals("Foundry Overlord", ch2.last().title)

        // Chapters 3..20 each expand to 9 stages while preserving legacy Ch 3 & 4 IDs
        for (ch in 3..20) {
            val chNodes = nodes.filter { it.chapter == ch }
            assertEquals("Chapter $ch must have 9 stages", 9, chNodes.size)
            assertTrue("Chapter $ch must end with a boss", chNodes.last().isBoss)
        }
        val allIds = nodes.map { it.id }.toSet()
        for (legacyId in listOf("q_3_1", "q_3_2", "q_3_3", "q_3_4", "q_4_1", "q_4_2", "q_4_3", "q_4_4")) {
            assertTrue("Missing legacy quest ID $legacyId", legacyId in allIds)
        }

        // Verify focused recall sheets, genuinely useful shortcuts, and clean pure-speed drills
        val recallStages = nodes.filter { it.tipKind == com.example.data.model.QuestTipKind.RECALL }
        val shortcutStages = nodes.filter { it.tipKind == com.example.data.model.QuestTipKind.SHORTCUT }
        val pureDrillStages = nodes.filter { it.tipKind == com.example.data.model.QuestTipKind.NONE }

        assertTrue("Expected at least 10 recall sheets", recallStages.size >= 10)
        assertTrue("Keep shortcuts focused and practical (10..20)", shortcutStages.size in 10..20)
        assertTrue("Most stages should be pure speed/accuracy/streak drills", pureDrillStages.size >= 120)

        nodes.forEach { n ->
            assertTrue("Missing arcName on ${n.id}", n.arcName.isNotBlank())
            assertTrue("Missing drill/concept tag on ${n.id}", n.conceptTag.isNotBlank())
            if (n.tipKind != com.example.data.model.QuestTipKind.NONE) {
                assertTrue("Missing tip text on ${n.id}", n.learningTip.isNotBlank())
                assertTrue("Missing recall/example line on ${n.id}", n.exampleWalkthrough.isNotBlank())
            }
            assertTrue("Accuracy target out of sane range on ${n.id}", n.targetAccuracy in 80..95)
            assertTrue("Target solved must be positive on ${n.id}", n.targetCorrect > 0)
            assertTrue("Rewards must be positive on ${n.id}", n.rewardCoins > 0 && n.rewardXp > 0)
            assertTrue("3-star target must exceed 2-star target on ${n.id}", n.threeStarTarget > n.twoStarTarget)
            assertTrue("3-star accuracy must be <= 98% on ${n.id}", n.threeStarAccuracy <= 98)
        }

        // Verify true Beginner -> Pro difficulty curve across the 5 Learning Arcs (no Ch 3-4 cliff!)
        val arc1 = nodes.filter { it.chapter in 1..4 }
        val arc2 = nodes.filter { it.chapter in 5..8 }
        val arc3 = nodes.filter { it.chapter in 9..12 }
        val arc4 = nodes.filter { it.chapter in 13..16 }
        val arc5 = nodes.filter { it.chapter in 17..20 }

        assertTrue("Arc I (Ch 1-4) should stay Easy/Medium", arc1.all { it.difficulty == Difficulty.EASY || it.difficulty == Difficulty.MEDIUM })
        assertTrue("Arc II (Ch 5-8) should stay Easy/Medium", arc2.all { it.difficulty == Difficulty.EASY || it.difficulty == Difficulty.MEDIUM })
        assertTrue("Arc III (Ch 9-12) should not jump to Expert", arc3.none { it.difficulty == Difficulty.EXPERT })
        assertTrue("Arc III (Ch 9-12) should introduce Hard", arc3.any { it.difficulty == Difficulty.HARD })
        assertTrue("Arc IV (Ch 13-16) should stay Hard/Expert", arc4.all { it.difficulty == Difficulty.HARD || it.difficulty == Difficulty.EXPERT })
        assertTrue("Arc V (Ch 17-20) should be pure Expert", arc5.all { it.difficulty == Difficulty.EXPERT })

        // Verify Campaign Rank milestones, Next Stage helper, and Star evaluation
        val r0 = com.example.data.model.QuestCampaignCatalog.rankForStars(0)
        val rMid = com.example.data.model.QuestCampaignCatalog.rankForStars(180)
        val rMax = com.example.data.model.QuestCampaignCatalog.rankForStars(510)
        assertEquals("Spark Apprentice", r0.title)
        val nextStars = r0.nextRankStars
        assertTrue(nextStars != null && nextStars > 0)
        assertTrue(rMid.title != r0.title)
        assertEquals("Astral Legend", rMax.title)
        assertEquals(null, rMax.nextRankStars)

        assertEquals("q_1_2", com.example.data.model.QuestCampaignCatalog.nextNodeAfter("q_1_1")?.id)
        assertEquals(null, com.example.data.model.QuestCampaignCatalog.nextNodeAfter(nodes.last().id))

        val sampleNode = nodes.first()
        assertEquals(0, sampleNode.evaluateStars(sampleNode.targetCorrect - 1, 100, 10))
        assertEquals(0, sampleNode.evaluateStars(sampleNode.targetCorrect, sampleNode.targetAccuracy - 1, 10))
        assertEquals(1, sampleNode.evaluateStars(sampleNode.targetCorrect, sampleNode.targetAccuracy, 10))
        assertEquals(2, sampleNode.evaluateStars(sampleNode.twoStarTarget, sampleNode.twoStarAccuracy, 10))
        assertEquals(3, sampleNode.evaluateStars(sampleNode.threeStarTarget, sampleNode.threeStarAccuracy, 10))

        // Verify chapter chest IDs and star thresholds remain achievable
        chests.forEach { c ->
            val maxChapterStars = nodes.count { it.chapter == c.chapter } * 3
            assertTrue("Chest ${c.chestId} requires more stars than chapter max", c.requiredStars <= maxChapterStars)
            if (c.chapter <= 4) {
                assertEquals(8, c.requiredStars)
            }
        }
        assertTrue(com.example.data.local.NumSparkDatabase.ALL_MIGRATIONS.size >= 2)
    }
}
