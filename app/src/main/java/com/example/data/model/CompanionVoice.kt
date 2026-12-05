package com.example.data.model

import java.util.Calendar

/**
 * Offline personality-driven companion voice engine.
 * Gives each of the 6 mascots natural, contextual, AI-like greetings, ambient thoughts,
 * outfit reactions, and playful replies without ever instructing users to tap
 * or narrating animation names.
 */
object CompanionVoice {

    private fun timeOfDayGreeting(hour: Int): String = when (hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Hey"
        in 17..21 -> "Evening"
        else -> "Hey night owl"
    }

    fun homeGreeting(
        mascotId: String,
        userName: String,
        streak: Int,
        totalSolved: Int,
        hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): String {
        val greet = timeOfDayGreeting(hour)
        val firstName = userName.trim().ifEmpty { "friend" }
        val streakLine = when {
            streak >= 7 -> "$greet, $firstName! $streak days straight — your brain's basically turbo-charged."
            streak >= 2 -> "$greet, $firstName! $streak-day streak going strong. Ready for a quick warm-up?"
            totalSolved == 0 -> "$greet, $firstName! Ready to see how fast our brains can go?"
            else -> null
        }
        if (streakLine != null && (totalSolved % 2 == 0)) return streakLine

        return when (mascotId) {
            "mascot_mochi" -> when (hour) {
                in 5..11 -> "Good morning, $firstName! Wanna wake up with a cozy sprint?"
                in 22..23, in 0..4 -> "Still up, $firstName? Let's do one chill round together."
                else -> "Hiii $firstName! Missed you — ready to chase a combo?"
            }
            "mascot_kibo" -> when (hour) {
                in 5..11 -> "Morning, $firstName. Quiet mind, crisp numbers — let's begin."
                in 17..23, in 0..4 -> "Evening, $firstName. Prime hours for razor-sharp mental math."
                else -> "Hey $firstName. Your mental tempo looks sharp today."
            }
            "mascot_pebble" -> when (hour) {
                in 5..11 -> "Morning, $firstName! Grab something cozy and let's roll."
                else -> "Yo $firstName! Good to see you — one quick round?"
            }
            "mascot_bloop" -> when (hour) {
                in 5..11 -> "Blub morning, $firstName! Brain bubbles are fully charged!"
                else -> "Hiii $firstName! Wanna splash through some fast math?"
            }
            "mascot_astro" -> when (hour) {
                in 20..23, in 0..4 -> "Good evening, $firstName. The stars are lined up for a PB."
                else -> "Hey $firstName! Ready to bend spacetime with speed?"
            }
            else -> when (hour) {
                in 5..11 -> "Morning, $firstName! My whiskers say today's a personal best."
                in 22..23, in 0..4 -> "Late-night math session, $firstName? I'm wide awake!"
                else -> "Hey $firstName! Ready to crush a few numbers?"
            }
        }
    }

    fun studioGreeting(
        mascotId: String,
        userName: String,
        hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): String {
        val firstName = userName.trim().ifEmpty { "friend" }
        return when (mascotId) {
            "mascot_mochi" -> "Hiii $firstName! Picking out something cute today?"
            "mascot_kibo" -> "Hey $firstName. Looking for a sharper look?"
            "mascot_pebble" -> "Yo $firstName! What vibe are we going with today?"
            "mascot_bloop" -> "Hi $firstName! Ooh, are we trying on new styles?"
            "mascot_astro" -> "Hey $firstName! Ready for a cosmic glow-up?"
            else -> if (hour in 5..11) "Morning, $firstName! Feeling a fresh look today?"
            else "Hey $firstName! Switching up our style today?"
        }
    }

    fun ambientThought(
        mascotId: String,
        userName: String,
        seed: Int,
        inStudio: Boolean
    ): String {
        val firstName = userName.trim().ifEmpty { "friend" }
        val pool = if (inStudio) {
            when (mascotId) {
                "mascot_mochi" -> listOf(
                    "Wait… do I look good in pastel or gold?",
                    "Hehe, I love hanging out here with you, $firstName.",
                    "A new aura would make our combos feel extra sparkly!",
                    "Wonder who else is waiting to join our squad…",
                    "You've got great taste, honestly."
                )
                "mascot_kibo" -> listOf(
                    "Style and precision go hand in hand.",
                    "Take your time, $firstName. Every detail counts.",
                    "Mental check: 16²? …256. Just keeping sharp.",
                    "A clean look helps keep the mind calm.",
                    "Ready whenever you want to head back to training."
                )
                "mascot_pebble" -> listOf(
                    "Anything cozy gets a 10/10 from me.",
                    "No rush, $firstName — I'm just vibing.",
                    "Honestly, a beanie makes every math problem easier.",
                    "Feels nice taking a breather between sprints.",
                    "You think we'll hit a new streak today?"
                )
                "mascot_bloop" -> listOf(
                    "Ooh, shiny things!! My favorite!",
                    "Blub… what if we match our aura to the theme?",
                    "Hi again, $firstName! Still thinking about 25 × 25.",
                    "Everything looks cooler with sparkles, right?",
                    "I'm ready to show off a new look in Arcade!"
                )
                "mascot_astro" -> listOf(
                    "Cosmic elegance never goes out of style.",
                    "Every constellation has its own aura, $firstName.",
                    "Quick thought: 49² is just 2401. Clean, right?",
                    "We look unstoppable already.",
                    "Whenever you're ready, the arena awaits."
                )
                else -> listOf(
                    "Hey $firstName, think I can pull off a crown?",
                    "Quick check — 18 × 5? …90! Still got it.",
                    "I kinda love just hanging out here with you.",
                    "New gear always gives +100 confidence.",
                    "Ready to test our luck in a sprint soon?"
                )
            }
        } else {
            when (mascotId) {
                "mascot_mochi" -> listOf(
                    "Psst, $firstName — quick warm-up: what's 14 + 29?",
                    "I've got a good feeling about our next round!",
                    "Even a 1-minute sprint keeps your reflexes glowing.",
                    "Hey! Remember: calm breath, fast fingers.",
                    "Let's snag a few coins together today!"
                )
                "mascot_kibo" -> listOf(
                    "Quick mental check: 25 × 12 = 300. Effortless.",
                    "Add left-to-right — tens first, ones second.",
                    "Consistency beats speed alone. You're building both.",
                    "Ready for a clean 95%+ accuracy run, $firstName?",
                    "Numbers feel lighter once you spot the pattern."
                )
                "mascot_pebble" -> listOf(
                    "One cozy sprint and we're already ahead of yesterday.",
                    "Hey $firstName, no pressure — just smooth rhythm.",
                    "Half the secret is trusting your first instinct!",
                    "Wanna sneak in a quick Arcade game too?",
                    "Proud of you for showing up today."
                )
                "mascot_bloop" -> listOf(
                    "Ooh! Quick riddle: 15²? …225! Blub!",
                    "I'm hyped — pick any mode and I'm right beside you!",
                    "Fever Mode feels SO good once a streak kicks in.",
                    "Hey $firstName! Bet we beat your last score.",
                    "Math Drop is calling our name later!"
                )
                "mascot_astro" -> listOf(
                    "Mental spark: 48² → (25−2)00 + 4 = 2304.",
                    "Every fast answer rewires your intuition, $firstName.",
                    "Shall we push into Expert territory today?",
                    "Focus locked. Let's make the clock blink first.",
                    "A 5-streak ignites pure momentum."
                )
                else -> listOf(
                    "Quick spark, $firstName: 17 × 4? Bet you nailed 68!",
                    "I'm warmed up whenever you are!",
                    "Left-to-right addition feels like a cheat code.",
                    "One 2-minute sprint and your brain's in flow state.",
                    "Let's see how high we can push that streak today!"
                )
            }
        }
        return pool[Math.floorMod(seed, pool.size)]
    }

    /**
     * Playful first-person reply when the user discovers interacting with the mascot.
     * Never narrates the animation name and never asks the user to tap.
     */
    fun playfulReply(
        mascotId: String,
        userName: String,
        nonce: Int
    ): String {
        val firstName = userName.trim().ifEmpty { "friend" }
        val pool = when (mascotId) {
            "mascot_mochi" -> listOf(
                "Hehe, hey $firstName! That tickles!",
                "Hi hi!! You caught me daydreaming about combos!",
                "Aww, you're the best, $firstName!",
                "Wait—are we doing a sprint right now? I'm ready!",
                "Sending you maximum lucky math vibes!",
                "Okay, now I'm officially hyped!"
            )
            "mascot_kibo" -> listOf(
                "Aha! Sharp reflexes, $firstName.",
                "Hey! Just running a quick calculation in my head.",
                "You've got great energy today.",
                "Ready when you are — let's outpace the clock.",
                "Hoo—that caught me off guard! I like it.",
                "Focus is at 100%. Let's go!"
            )
            "mascot_pebble" -> listOf(
                "Haha, hey $firstName! High-five!",
                "Whoa, careful — I'm full of cozy energy!",
                "You always know how to hype me up.",
                "Alright alright, I'm awake! Let's crush a round!",
                "Best team on the planet right here.",
                "Hehe, feeling unstoppable now!"
            )
            "mascot_bloop" -> listOf(
                "Blub!! Hey $firstName, that tickled!",
                "Wooo! Instant speed boost activated!",
                "Hi!! Did someone say math party?!",
                "Hehe, you're fun to hang out with!",
                "Splash! My brain is 1000% ready!",
                "Ooh, I'm buzzing with energy now!"
            )
            "mascot_astro" -> listOf(
                "Haha, greetings $firstName! Cosmic energy received.",
                "Whoa—stardust everywhere! I'm fired up!",
                "You've got serious grandmaster aura today.",
                "Ready to break a record together?",
                "My sensors say you're about to go on a tear!",
                "That's the spark! Let's launch!"
            )
            else -> listOf(
                "Hey $firstName! Hehe, that tickles!",
                "Oh! Hi there — ready to race the clock?",
                "Whoa, energy check passed! Let's go!",
                "You're kinda unstoppable today, you know that?",
                "Wait—bet you can't beat your best streak right now!",
                "Haha, okay I'm officially hyped!"
            )
        }
        return pool[Math.floorMod((nonce - 1).coerceAtLeast(0), pool.size)]
    }

    fun outfitReaction(
        mascotId: String,
        itemName: String,
        nonce: Int
    ): String {
        val lines = listOf(
            "Ooh, $itemName feels SO fresh!",
            "Okay wait — I actually love $itemName on me!",
            "$itemName? You've got elite taste.",
            "New look, new personal best. Let's go!",
            "Feeling extra sharp in $itemName!"
        )
        return when (mascotId) {
            "mascot_kibo" -> listOf(
                "$itemName — clean, sharp, refined.",
                "An excellent choice. $itemName suits me well.",
                "Wearing $itemName with quiet confidence."
            )[Math.floorMod(nonce, 3)]
            "mascot_astro" -> listOf(
                "$itemName radiates pure cosmic style.",
                "Stellar choice — $itemName feels legendary.",
                "The universe approves of $itemName."
            )[Math.floorMod(nonce, 3)]
            else -> lines[Math.floorMod(nonce, lines.size)]
        }
    }

    fun unlockWelcomeLine(mascotId: String): String = when (mascotId) {
        "mascot_mochi" -> "\"Hiii! Can't wait to cheer on your combos!\""
        "mascot_kibo" -> "\"Pleasure to meet you. Let's sharpen our speed.\""
        "mascot_pebble" -> "\"Hey! Ready to build an epic streak together?\""
        "mascot_bloop" -> "\"Blub hi!! Let's make waves in every mode!\""
        "mascot_astro" -> "\"Greetings! Ready to reach cosmic speed?\""
        else -> "\"Hey! Ready to crush some numbers together?\""
    }
}
