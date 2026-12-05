package com.example.data.model

import java.util.Calendar

/**
 * Offline personality-driven companion voice engine.
 * Each mascot speaks with an unmistakable temperament and style:
 * - Pip (Spark Fox): Hyper, kinetic speedster
 * - Mochi (Cloud Bunny): Warm, dreamy cheerleader
 * - Kibo (Scholar Owl): Dry, analytical tactician
 * - Capy (Chill Capybara): Unbothered, lo-fi yuzu-onsen legend with maximum cozy aura
 * - Byte (8-Bit Bot): Chaotic retro arcade gamer
 * - Lumi (Starlight Axolotl): Neon bioluminescent axolotl with effortless main-character energy
 * - Nyx (Abyssal Demon): Wicked, sinister dark-evil void overlord
 * - Shen (Celestial Dragon): Poetic, regal Chinese imperial jade & ink dragon
 * - Aether (Astral Winged Kirin): Noble, cosmic mythical winged beast of starlight
 */
object CompanionVoice {

    private fun timeOfDayGreeting(hour: Int): String = when (hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Hey"
        in 17..21 -> "Evening"
        else -> "Late night"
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
        if (streak >= 5 && totalSolved % 3 == 0) {
            return when (mascotId) {
                "mascot_mochi" -> "$streak days together, $firstName! Soft & steady!"
                "mascot_kibo" -> "$streak-day cadence, $firstName. Statistically rare."
                "mascot_pebble" -> "$streak days locked in, $firstName. Zero stress, all aura."
                "mascot_bloop" -> "${streak}X DAY STREAK!! DON'T DROP THE COMBO, ${firstName.uppercase()}!"
                "mascot_astro" -> "$streak-day glow streak, $firstName! Main character unlocked~"
                "mascot_kuro" -> "$streak constellations aligned, $firstName. The astral wings carry us higher."
                "mascot_nyx" -> "$streak days of pure mathematical carnage, $firstName. Delicious."
                "mascot_shen" -> "$streak unbroken dawns, $firstName. Your discipline carves jade."
                else -> "$streak-day streak, $firstName! Feet barely touching the ground!"
            }
        }

        return when (mascotId) {
            "mascot_mochi" -> when (hour) {
                in 5..11 -> "Soft morning, $firstName~ Ready for a cozy round?"
                in 22..23, in 0..4 -> "Midnight clouds, $firstName. One gentle sprint?"
                else -> "Hiii $firstName! I saved us a lucky streak!"
            }
            "mascot_kibo" -> when (hour) {
                in 5..11 -> "$greet, $firstName. Sharp mind, zero wasted taps."
                in 22..23, in 0..4 -> "Late hours suit clear logic, $firstName."
                else -> "$greet, $firstName. Let's tighten reaction time."
            }
            "mascot_pebble" -> when (hour) {
                in 5..11 -> "Morning soak, $firstName. Sip some tea, tap some math."
                in 22..23, in 0..4 -> "Late night lo-fi vibes, $firstName. Keep it chill."
                else -> "Yo $firstName. Yuzu balanced, brain unbothered."
            }
            "mascot_bloop" -> when (hour) {
                in 5..11 -> "BOOTING UP!! MORNING ${firstName.uppercase()}!"
                in 22..23, in 0..4 -> "LATE NIGHT ARCADE GRIND, ${firstName.uppercase()}!"
                else -> "PLAYER 1 READY!! LET'S SHRED THIS CLOCK!"
            }
            "mascot_astro" -> when (hour) {
                in 20..23, in 0..4 -> "Neon glow hours, $firstName! Let's cook a new PB~"
                else -> "Heyyy $firstName! Gills glowing, brain flowing!"
            }
            "mascot_kuro" -> when (hour) {
                in 5..11 -> "Dawn starlight, $firstName. Spread your wings and ascend."
                in 22..23, in 0..4 -> "The night sky is ours, $firstName. Let the constellations guide every sum."
                else -> "Astral winds are favorable, $firstName. Ready to soar?"
            }
            "mascot_nyx" -> when (hour) {
                in 5..11 -> "Ugh, sunlight. Quick, $firstName — let's ruin a bot's morning."
                in 22..23, in 0..4 -> "Ah, the witching hour, $firstName... time to haunt the leaderboard."
                else -> "Mwahaha... ready to make the timer beg for mercy, $firstName?"
            }
            "mascot_shen" -> when (hour) {
                in 5..11 -> "Morning mist rises, $firstName. Let ink and numbers flow."
                in 22..23, in 0..4 -> "Still waters reflect the moon, $firstName. Strike cleanly."
                else -> "Breathe like mountain wind, $firstName. Ten thousand sums await."
            }
            else -> when (hour) {
                in 5..11 -> "Up already, $firstName?! Let's race the sunrise!"
                in 22..23, in 0..4 -> "Still awake, $firstName? Quick blitz before sleep!"
                else -> "C'mon $firstName! That clock isn't gonna beat itself!"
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
            "mascot_mochi" -> "Yay, wardrobe time, $firstName! Pastel mood today?"
            "mascot_kibo" -> "Select precision gear, $firstName."
            "mascot_pebble" -> "Cozy fit check, $firstName. Don't knock the yuzu off."
            "mascot_bloop" -> "CHARACTER SELECT!! PICK MY SKIN, ${firstName.uppercase()}!"
            "mascot_astro" -> "Glow-up check, $firstName! Let's pick an iconic look~"
            "mascot_kuro" -> "Adorn these astral wings in starlight, $firstName."
            "mascot_nyx" -> "Dressing a nightmare, $firstName? Make it properly sinister."
            "mascot_shen" -> "Adorn the dragon in gold and silk, $firstName."
            else -> if (hour in 5..11) "Morning makeover, $firstName! Make me look fast!"
            else "Ooh, gear swap! Pick something electric, $firstName!"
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
                    "Do fluffy ears go with everything?",
                    "Cloud colors feel extra lucky today~",
                    "Thanks for hanging out, $firstName.",
                    "Sparkles + pastel = peak vibes!"
                )
                "mascot_kibo" -> listOf(
                    "29² = 841. Mental recall intact.",
                    "Form follows clarity.",
                    "Take your measure, $firstName.",
                    "A clean aesthetic lowers cognitive drag."
                )
                "mascot_pebble" -> listOf(
                    "Head empty, yuzu balanced, math solved.",
                    "100% cozy aura, 0% panic.",
                    "A warm towel adds +10 chill.",
                    "We're just vibing at the top, $firstName."
                )
                "mascot_bloop" -> listOf(
                    "ZERO ANTI-ALIASING!! PURE PIXELS!!",
                    "8-BIT DRIP INCREASES FPS BY +40%!",
                    "HEY $firstName, GOT ANY COINS FOR SKINS?",
                    "SCANLINES LOOKING EXTRA CRISPY!"
                )
                "mascot_astro" -> listOf(
                    "Bioluminescence hits different in dark mode~",
                    "47² = 2209. Effortless.",
                    "Wait, this color combo is actually iconic, $firstName!",
                    "Bubble check: immaculate."
                )
                "mascot_kuro" -> listOf(
                    "Whole galaxies drift inside this mane.",
                    "37 × 3 = 111. Clear as the North Star.",
                    "Feathers preened, horn radiant, $firstName.",
                    "Mythic poise turns pressure into grace."
                )
                "mascot_nyx" -> listOf(
                    "Hmm... needs more existential dread.",
                    "Who needs cute when you have cursed aura, $firstName?",
                    "My soul-flames match literally everything.",
                    "666 ÷ 9 = 74. Heh. Poetic."
                )
                "mascot_shen" -> listOf(
                    "A single brushstroke holds an entire mountain.",
                    "Jade endures; haste fades.",
                    "Your aura grows steadier, $firstName.",
                    "Even dragons admire fine craftsmanship."
                )
                else -> listOf(
                    "Wait — does a visor make me 10% faster?",
                    "18 × 5 = 90! Bet I said it first!",
                    "Okay okay, less dressing, more sprinting!",
                    "Lightning bolt stays crisp, $firstName!"
                )
            }
        } else {
            when (mascotId) {
                "mascot_mochi" -> listOf(
                    "Tiny breath in, crisp tap out~",
                    "Even 60 seconds blooms a streak!",
                    "You've got soft-speed magic, $firstName.",
                    "Ready whenever your thumbs are!"
                )
                "mascot_kibo" -> listOf(
                    "19 × 21 = 400 − 1 = 399. Instant.",
                    "Compute left-to-right; carry less.",
                    "Aim for 96% accuracy first. Speed follows.",
                    "Observe the last digit before multiplying."
                )
                "mascot_pebble" -> listOf(
                    "Slow is smooth, smooth is 35 QPM.",
                    "No sweat, $firstName. Just tap what feels right.",
                    "Split big sums in half and keep floating.",
                    "Unbothered. Moisturized. Crushing mental math."
                )
                "mascot_bloop" -> listOf(
                    "NO LAG DETECTED!! LET'S SPEEDRUN!",
                    "625 / 25 = 25!! CRIT HIT!",
                    "SMASH THAT FEVER BAR TO 100%!",
                    "INSERT FOCUS -> OUTPUT HIGH SCORE!"
                )
                "mascot_astro" -> listOf(
                    "48² = 2304! We didn't even blink~",
                    "Catch the wave and let the combos stack, $firstName!",
                    "Every tricky number has a shortcut hiding inside.",
                    "Your brain is literally glowing right now!"
                )
                "mascot_kuro" -> listOf(
                    "Ascend above the clock—see the pattern from on high.",
                    "98 × 97 = 9506. Swift as a falling star.",
                    "Even Quantum Apex bows before astral precision, $firstName.",
                    "Let your intuition fly ahead of your fingers."
                )
                "mascot_nyx" -> listOf(
                    "Crush the bots. Leave zero mercy in the arena.",
                    "One more Endless Surge... let the chaos escalate, $firstName.",
                    "Wrong answers feed the abyss. Don't feed me—yet.",
                    "Heh... your thumbs are dangerously fast today."
                )
                "mascot_shen" -> listOf(
                    "Numbers flow like ink across silk, $firstName.",
                    "Strike with thunder; breathe with stillness.",
                    "Master one trick deeply, and ten gates open.",
                    "99² = 9801. Effortless as falling rain."
                )
                else -> listOf(
                    "17 × 4 = 68! Boom! Your turn!",
                    "Warm-up? Who needs a warm-up, GO!",
                    "Left-to-right addition shaves half a second!",
                    "Tap fast, trust the first flash!"
                )
            }
        }
        return pool[Math.floorMod(seed, pool.size)]
    }

    fun playfulReply(
        mascotId: String,
        userName: String,
        nonce: Int
    ): String {
        val firstName = userName.trim().ifEmpty { "friend" }
        val pool = when (mascotId) {
            "mascot_mochi" -> listOf(
                "Eep! That tickles, $firstName~",
                "Sending marshmallow luck!",
                "You make math feel cozy!",
                "10/10 head-pat!"
            )
            "mascot_kibo" -> listOf(
                "Hoo. Reflexes verified, $firstName.",
                "Maintain composure.",
                "Noted. Ready for timed drills.",
                "Focus remains unbroken."
            )
            "mascot_pebble" -> listOf(
                "Boop accepted. Yuzu didn't even wobble.",
                "Peak chill achieved, $firstName.",
                "*happy capybara ear wiggle*",
                "Zero thoughts, only dubs."
            )
            "mascot_bloop" -> listOf(
                "BLEEP-BLOOP!! TURBO BOOST!!",
                "BUTTON MASHING DETECTED!!",
                "9999 COMBO ENERGY!!",
                "OVERCLOCKED AND READY!!"
            )
            "mascot_astro" -> listOf(
                "Bloop~ gills at full neon!",
                "Stoppp, you're making me glow brighter, $firstName!",
                "Certified main-character boop!",
                "Let's go make the leaderboard sparkle!"
            )
            "mascot_kuro" -> listOf(
                "*wings shimmer with stardust*",
                "A blessing of starlight upon your next run, $firstName.",
                "The Kirin's horn resonates with your focus.",
                "Soar higher, $firstName!"
            )
            "mascot_nyx" -> listOf(
                "Bold mortal, poking a Void Reaper...",
                "Careful, $firstName — the abyss pokes back.",
                "Mwahaha! Fine, that was mildly amusing.",
                "My curse now grants you +100% menace."
            )
            "mascot_shen" -> listOf(
                "A gentle salute to the skies, $firstName.",
                "The dragon's pearl shines brighter at your touch.",
                "May golden fortune bless your next sprint.",
                "Swift hand, calm spirit."
            )
            else -> listOf(
                "Whoa!! Fast reflexes, $firstName!",
                "Tag! You're it — race you to 30 QPM!",
                "ZAP! Full battery!",
                "Can't catch me!"
            )
        }
        return pool[Math.floorMod((nonce - 1).coerceAtLeast(0), pool.size)]
    }

    fun outfitReaction(
        mascotId: String,
        itemName: String,
        nonce: Int
    ): String {
        return when (mascotId) {
            "mascot_mochi" -> listOf(
                "Ooh, $itemName feels so soft and pretty!",
                "Yay!! Look how cute $itemName is!",
                "Best studio styling ever~"
            )[Math.floorMod(nonce, 3)]
            "mascot_kibo" -> listOf(
                "$itemName — austere and practical.",
                "Optimal fit. Proceed.",
                "Clean silhouette."
            )[Math.floorMod(nonce, 3)]
            "mascot_pebble" -> listOf(
                "$itemName is pure cozy aura.",
                "Maximum chill unlocked.",
                "Looks effortless."
            )[Math.floorMod(nonce, 3)]
            "mascot_bloop" -> listOf(
                "EQUIPPED [$itemName]!! +50 SWAG STATS!",
                "PIXEL LOADOUT UPDATED!!",
                "S-TIER GEAR EQUIPPED!!"
            )[Math.floorMod(nonce, 3)]
            "mascot_astro" -> listOf(
                "$itemName is literally iconic~",
                "Wait, $itemName goes crazy with my gills!",
                "10/10 glow-up!"
            )[Math.floorMod(nonce, 3)]
            "mascot_kuro" -> listOf(
                "$itemName shimmers like a new constellation.",
                "Worthy of the astral realm.",
                "A resplendent celestial choice."
            )[Math.floorMod(nonce, 3)]
            "mascot_nyx" -> listOf(
                "$itemName? Oh, delightfully menacing.",
                "Now THAT screams dark overlord.",
                "The void approves of $itemName."
            )[Math.floorMod(nonce, 3)]
            "mascot_shen" -> listOf(
                "$itemName carries celestial grace.",
                "Worthy of imperial skies.",
                "Balanced in form and spirit."
            )[Math.floorMod(nonce, 3)]
            else -> listOf(
                "$itemName looks FAST!",
                "Whoa, $itemName gives me sprint energy!",
                "New gear, new personal best!"
            )[Math.floorMod(nonce, 3)]
        }
    }

    fun unlockWelcomeLine(mascotId: String): String = when (mascotId) {
        "mascot_mochi" -> "\"Let's float through every combo!\""
        "mascot_kibo" -> "\"Precision precedes velocity.\""
        "mascot_pebble" -> "\"Zero stress. Yuzu balanced. Let's roll.\""
        "mascot_bloop" -> "\"NEW CHALLENGER LOADED!! READY!\""
        "mascot_astro" -> "\"Gills glowing! Ready to make every run iconic~\" "
        "mascot_kuro" -> "\"Spread your astral wings — the stars await.\""
        "mascot_nyx" -> "\"Mwahaha... let the mathematical chaos begin.\""
        "mascot_shen" -> "\"Ink flows, thunder strikes. Let us ascend.\""
        else -> "\"Clock's ticking — let's fly!\""
    }
}
