package com.example

import com.example.data.model.Difficulty
import com.example.domain.Rational
import com.example.domain.SpokenNumberParser
import com.example.domain.Target24Engine
import com.example.domain.Target24Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Pure-JVM unit tests for [SpokenNumberParser] (Math Drop On-Device Voice Mode)
 * and [Target24Engine] (Target 24 / Equation Builder exact rational solver & generator).
 */
class SpokenNumberParserAndTarget24Test {

    // -------------------------------------------------------------------------
    // 1. SpokenNumberParser
    // -------------------------------------------------------------------------

    @Test
    fun spokenNumberParser_extractsDirectDigitsAndNegatives() {
        assertEquals(listOf(42), SpokenNumberParser.extractNumbers("42"))
        assertEquals(listOf(0, 7, 128), SpokenNumberParser.extractNumbers("0, 7, 128"))
        assertEquals(listOf(-7), SpokenNumberParser.extractNumbers("minus 7"))
        assertEquals(listOf(-15), SpokenNumberParser.extractNumbers("negative 15"))
    }

    @Test
    fun spokenNumberParser_extractsCompoundEnglishWords() {
        assertEquals(listOf(42), SpokenNumberParser.extractNumbers("forty two"))
        assertEquals(listOf(42), SpokenNumberParser.extractNumbers("forty-two"))
        assertEquals(listOf(125), SpokenNumberParser.extractNumbers("one hundred twenty five"))
        assertEquals(listOf(108), SpokenNumberParser.extractNumbers("one hundred and eight"))
        assertEquals(listOf(-7), SpokenNumberParser.extractNumbers("minus seven"))
        assertEquals(listOf(2015), SpokenNumberParser.extractNumbers("two thousand fifteen"))
    }

    @Test
    fun spokenNumberParser_handlesSpeechHomophonesAndSeparateAnswers() {
        assertEquals(listOf(2), SpokenNumberParser.extractNumbers("to"))
        assertEquals(listOf(2), SpokenNumberParser.extractNumbers("too"))
        assertEquals(listOf(4), SpokenNumberParser.extractNumbers("for"))
        assertEquals(listOf(8), SpokenNumberParser.extractNumbers("ate"))
        assertEquals(listOf(1), SpokenNumberParser.extractNumbers("won"))
        // Consecutive ones or tens must stay separate answers
        assertEquals(listOf(5, 8), SpokenNumberParser.extractNumbers("five eight"))
        assertEquals(listOf(20, 30), SpokenNumberParser.extractNumbers("twenty thirty"))
    }

    @Test
    fun spokenNumberParser_matchNextActiveAnswer_deduplicatesGrowingPartials() {
        // Partial #1: player says "seven" -> blasts 7 and consumes index 0
        val firstMatch = SpokenNumberParser.matchNextActiveAnswer(
            transcript = "seven",
            activeAnswers = setOf(7, 12, 36),
            alreadyConsumedCount = 0
        )
        assertEquals(7 to 1, firstMatch)

        // Partial #2: recognizer grows transcript to "seven twelve" while a new block with 7 spawns.
        // Because alreadyConsumedCount = 1, it skips the old "seven" and matches "twelve".
        val secondMatch = SpokenNumberParser.matchNextActiveAnswer(
            transcript = "seven twelve",
            activeAnswers = setOf(7, 12, 36),
            alreadyConsumedCount = 1
        )
        assertEquals(12 to 2, secondMatch)

        // Partial #3: no new numbers yet -> returns null without double-blasting
        val noMatch = SpokenNumberParser.matchNextActiveAnswer(
            transcript = "seven twelve",
            activeAnswers = setOf(7, 12, 36),
            alreadyConsumedCount = 2
        )
        assertNull(noMatch)
    }

    @Test
    fun spokenNumberParser_handlesStandaloneHundredAndPrefixRevisions() {
        assertEquals(listOf(100), SpokenNumberParser.extractNumbers("a hundred"))
        assertEquals(listOf(120), SpokenNumberParser.extractNumbers("hundred twenty"))
        assertEquals(listOf(1000), SpokenNumberParser.extractNumbers("a thousand"))
        assertEquals(listOf(3, 4, 6), SpokenNumberParser.extractNumbers("free floor sicks"))

        // Partial revision: recognizer initially heard [4] and blasted 4, then revised partial to [42]
        val revised = SpokenNumberParser.matchNextActiveAnswerWithPrefix(
            numbers = listOf(42),
            activeAnswers = setOf(42, 19),
            consumedPrefix = listOf(4)
        )
        assertEquals(42 to listOf(42), revised)

        // Growing partial: [42] already consumed, next partial is [42, 19] -> matches 19
        val grown = SpokenNumberParser.matchNextActiveAnswerWithPrefix(
            numbers = listOf(42, 19),
            activeAnswers = setOf(42, 19),
            consumedPrefix = listOf(42)
        )
        assertEquals(19 to listOf(42, 19), grown)
    }

    // -------------------------------------------------------------------------
    // 2. Target24Engine & Exact Rational Arithmetic
    // -------------------------------------------------------------------------

    @Test
    fun rational_reducesProperlyAndHandlesDivisionByZero() {
        val sixEighths = Rational.fromLong(6, 8)
        assertEquals(Rational(3, 4), sixEighths)

        val negDen = Rational.fromLong(6, -8)
        assertEquals(Rational(-3, 4), negDen)

        assertNull(Rational.of(5) / Rational.of(0))

        // Classic 8 / (3 - 8/3) = 24 exact without floating-point error
        val eightOverThree = Rational.of(8) / Rational.of(3)
        assertNotNull(eightOverThree)
        val diff = Rational.of(3) - eightOverThree!!
        assertEquals(Rational(1, 3), diff)
        val result = Rational.of(8) / diff!!
        assertNotNull(result)
        assertTrue(result!!.matchesInt(24))
    }

    @Test
    fun target24Solver_solvesClassicFractionHandsAndReplaysTo24() {
        val classicHands = listOf(
            listOf(3, 3, 8, 8),
            listOf(1, 3, 4, 6),
            listOf(1, 5, 5, 5),
            listOf(3, 3, 7, 7)
        )
        for (hand in classicHands) {
            val steps = Target24Engine.findSolutionForInts(
                numbers = hand,
                target = 24,
                allowFractions = true
            )
            assertNotNull("Expected fraction solution for $hand", steps)
            assertValidSolutionChain(hand, 24, steps!!, allowFractions = true)
        }
    }

    @Test
    fun target24Solver_returnsNullForUnsolvableHands() {
        assertNull(Target24Engine.findSolutionForInts(listOf(1, 1, 1, 1), 24, allowFractions = true))
        assertNull(Target24Engine.findSolutionForInts(listOf(1, 1, 1, 2), 24, allowFractions = true))
    }

    @Test
    fun target24Generator_producesGuaranteedSolvablePuzzlesAcrossDifficulties() {
        val rng = Random(42_024)
        for (difficulty in listOf(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD)) {
            repeat(20) {
                val puzzle = Target24Engine.generatePuzzle(difficulty = difficulty, rng = rng)
                assertEquals(4, puzzle.numbers.size)
                assertEquals(difficulty == Difficulty.HARD, puzzle.allowFractions)
                assertTrue(
                    "Generated puzzle must include a non-empty verified solution",
                    puzzle.sampleSolution.isNotEmpty()
                )
                assertValidSolutionChain(
                    startNumbers = puzzle.numbers,
                    target = puzzle.target,
                    steps = puzzle.sampleSolution,
                    allowFractions = puzzle.allowFractions
                )
            }
        }
    }

    private fun assertValidSolutionChain(
        startNumbers: List<Int>,
        target: Int,
        steps: List<Target24Step>,
        allowFractions: Boolean
    ) {
        val pool = startNumbers.map { Rational.of(it) }.toMutableList()
        assertEquals(startNumbers.size - 1, steps.size)
        for (step in steps) {
            assertTrue("Left operand ${step.left} missing from pool $pool", pool.remove(step.left))
            assertTrue("Right operand ${step.right} missing from pool $pool", pool.remove(step.right))
            val computed = step.op.apply(step.left, step.right, allowFractions)
            assertEquals("Step result mismatch for ${step.format()}", step.result, computed)
            pool.add(step.result)
        }
        assertEquals(1, pool.size)
        assertTrue(
            "Final value ${pool[0].format()} did not reach target $target",
            pool[0].matchesInt(target)
        )
    }
}
