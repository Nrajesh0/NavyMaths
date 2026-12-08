package com.example.domain

/**
 * Fast, allocation-light parser that extracts integer answers from live on-device
 * speech recognition transcripts (both numeric digits like "42" and spoken English
 * words like "forty two", "a hundred twenty", "negative seven", or common short
 * speech homophones like "to"/"too" -> 2, "for"/"floor" -> 4, "ate" -> 8, "won" -> 1).
 */
object SpokenNumberParser {

    private val onesMap = mapOf(
        "zero" to 0, "oh" to 0,
        "one" to 1, "won" to 1,
        "two" to 2, "to" to 2, "too" to 2,
        "three" to 3, "tree" to 3, "free" to 3,
        "four" to 4, "for" to 4, "fore" to 4, "floor" to 4,
        "five" to 5,
        "six" to 6, "sex" to 6, "sicks" to 6,
        "seven" to 7,
        "eight" to 8, "ate" to 8,
        "nine" to 9, "nein" to 9,
        "ten" to 10, "tin" to 10,
        "eleven" to 11,
        "twelve" to 12,
        "thirteen" to 13,
        "fourteen" to 14,
        "fifteen" to 15,
        "sixteen" to 16,
        "seventeen" to 17,
        "eighteen" to 18,
        "nineteen" to 19
    )

    private val tensMap = mapOf(
        "twenty" to 20,
        "thirty" to 30,
        "forty" to 40, "fourty" to 40,
        "fifty" to 50,
        "sixty" to 60,
        "seventy" to 70,
        "eighty" to 80,
        "ninety" to 90
    )

    private val negativeMarkers = setOf("minus", "negative")

    /**
     * Parses a transcript into an ordered list of integer candidates (in speech order).
     * Example: "forty two and 18" -> [42, 18]
     * Example: "one hundred twenty five" -> [125]
     * Example: "a hundred twenty" -> [120]
     * Example: "minus seven" -> [-7]
     */
    fun extractNumbers(transcript: String): List<Int> {
        if (transcript.isBlank()) return emptyList()
        val rawTokens = transcript
            .lowercase()
            .replace("-", " ")
            .replace(",", "")
            .split(Regex("\\s+"))
            .map { it.trim { ch -> !ch.isLetterOrDigit() && ch != '-' } }
            .filter { it.isNotEmpty() }

        val results = mutableListOf<Int>()
        var idx = 0
        while (idx < rawTokens.size) {
            val token = rawTokens[idx]

            // Case 1: Direct integer token like "42" or "-7"
            val directInt = token.toIntOrNull()
            if (directInt != null) {
                results.add(directInt)
                idx++
                continue
            }

            // Case 2: Negative prefix followed by digit or spoken words
            var isNegative = false
            var cursor = idx
            if (token in negativeMarkers && cursor + 1 < rawTokens.size) {
                isNegative = true
                cursor++
                val negDirect = rawTokens[cursor].toIntOrNull()
                if (negDirect != null) {
                    results.add(-negDirect)
                    idx = cursor + 1
                    continue
                }
            }

            // Case 3: Compound English spoken number ("one hundred twenty five", "a hundred", "thirty six")
            val parsed = parseWordNumberAt(rawTokens, cursor)
            if (parsed != null) {
                val (value, nextIdx) = parsed
                results.add(if (isNegative) -value else value)
                idx = nextIdx
            } else {
                idx++
            }
        }
        return results
    }

    /**
     * Matches spoken candidates against the currently active target answers on screen.
     * Uses [alreadyConsumedCount] to skip earlier numbers already consumed within the
     * same continuous recognition session (preventing a growing partial transcript like
     * "12 36" from re-triggering "12" on a newly spawned block).
     *
     * Returns Pair(matchedAnswer, newConsumedCount) or null if no unconsumed candidate matches.
     */
    fun matchNextActiveAnswer(
        transcript: String,
        activeAnswers: Set<Int>,
        alreadyConsumedCount: Int
    ): Pair<Int, Int>? {
        if (activeAnswers.isEmpty()) return null
        val numbers = extractNumbers(transcript)
        if (numbers.isEmpty()) return null
        val start = alreadyConsumedCount.coerceIn(0, numbers.size)
        for (i in start until numbers.size) {
            val candidate = numbers[i]
            if (candidate in activeAnswers) {
                return candidate to (i + 1)
            }
        }
        return null
    }

    /**
     * Resilient prefix-aware matcher for live streaming partial transcripts.
     * Only skips earlier numbers when [numbers] still starts with [consumedPrefix]; if the
     * speech engine revises or replaces a partial (e.g. "for" -> "42" or a fresh utterance),
     * it cleanly matches from index 0 instead of getting stuck behind a stale token count.
     *
     * Returns Pair(matchedAnswer, updatedConsumedPrefix) or null if no unconsumed candidate matches.
     */
    fun matchNextActiveAnswerWithPrefix(
        numbers: List<Int>,
        activeAnswers: Set<Int>,
        consumedPrefix: List<Int>
    ): Pair<Int, List<Int>>? {
        if (activeAnswers.isEmpty() || numbers.isEmpty()) return null
        val prefixMatches = consumedPrefix.isNotEmpty() &&
            numbers.size >= consumedPrefix.size &&
            consumedPrefix.indices.all { numbers[it] == consumedPrefix[it] }
        val start = if (prefixMatches) consumedPrefix.size else 0
        for (i in start until numbers.size) {
            val candidate = numbers[i]
            if (candidate in activeAnswers) {
                return candidate to numbers.subList(0, i + 1).toList()
            }
        }
        return null
    }

    private fun parseWordNumberAt(tokens: List<String>, startIdx: Int): Pair<Int, Int>? {
        var i = startIdx
        var total = 0
        var current = 0
        var consumedAny = false
        var lastWasTens = false
        var lastWasOnes = false

        // Support "a hundred" / "a thousand"
        if (i + 1 < tokens.size && tokens[i] == "a" && (tokens[i + 1] == "hundred" || tokens[i + 1] == "thousand")) {
            current = 1
            consumedAny = true
            i++
        }

        while (i < tokens.size) {
            val w = tokens[i]
            when {
                w == "and" && consumedAny -> {
                    i++
                }
                w == "hundred" && (!consumedAny || current in 1..99) -> {
                    current = if (!consumedAny) 100 else current * 100
                    consumedAny = true
                    lastWasTens = false
                    lastWasOnes = false
                    i++
                }
                w == "thousand" && (!consumedAny || current in 1..999) -> {
                    total += (if (!consumedAny) 1 else current) * 1000
                    current = 0
                    consumedAny = true
                    lastWasTens = false
                    lastWasOnes = false
                    i++
                }
                w in tensMap -> {
                    val v = tensMap.getValue(w)
                    // Two consecutive tens/ones like "twenty thirty" are separate answers
                    if (lastWasTens || lastWasOnes) break
                    current += v
                    consumedAny = true
                    lastWasTens = true
                    lastWasOnes = false
                    i++
                }
                w in onesMap -> {
                    val v = onesMap.getValue(w)
                    // Two consecutive ones like "five eight" are separate answers (not 13)
                    if (lastWasOnes) break
                    // "twenty twelve" -> separate answers; only 1..9 combine after tens
                    if (lastWasTens && v >= 10) break
                    current += v
                    consumedAny = true
                    lastWasOnes = true
                    lastWasTens = false
                    i++
                }
                else -> break
            }
        }

        if (!consumedAny) return null
        return (total + current) to i
    }
}
