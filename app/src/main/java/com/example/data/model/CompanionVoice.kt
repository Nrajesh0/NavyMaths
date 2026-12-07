package com.example.data.model

import java.util.Calendar

/**
 * Offline personality-driven companion voice engine.
 * Each mascot speaks with an unmistakable temperament and style:
 * - Pip (Spark Fox): Hyper, kinetic speedster
 * - Mochi (Cloud Bunny): Warm, dreamy cheerleader
 * - Kibo (Scholar Owl): Dry, analytical tactician
 * - Aero (Arc-Suit Hero): Confident, witty crimson-and-gold jet-suit ace powered by a cyan arc core
 * - Byte (8-Bit Bot): Chaotic retro arcade gamer
 * - Lumi (Starlight Axolotl): Neon bioluminescent axolotl with effortless main-character energy
 * - Freya (Frost Sovereign): Regal glacial princess commanding aurora frost & crystal serenity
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
                "mascot_pebble" -> "$streak days at Mach speed, $firstName! Arc core at 100%!"
                "mascot_bloop" -> "${streak}X DAY STREAK!! DON'T DROP THE COMBO, ${firstName.uppercase()}!"
                "mascot_astro" -> "$streak-day glow streak, $firstName! Main character unlocked~"
                "mascot_frost_queen" -> "$streak days of glacial poise, $firstName. Unstoppable grace!"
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
                in 5..11 -> "Morning flight check, $firstName! Thrusters online!"
                in 22..23, in 0..4 -> "Midnight suit test, $firstName? HUD is crystal clear."
                else -> "Suit powered up, $firstName! Ready to break the clock?"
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
            "mascot_frost_queen" -> when (hour) {
                in 5..11 -> "Crisp morning frost, $firstName. Let clarity guide every answer."
                in 12..16 -> "Welcome back, $firstName. Poise, precision, and crystal speed."
                in 17..20 -> "Twilight frost settles in, $firstName. Ready for a radiant run?"
                else -> "The aurora dances bright tonight, $firstName. Shall we begin?"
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
            "mascot_pebble" -> "Armor bay open, $firstName! Which paint job are we flying?"
            "mascot_bloop" -> "CHARACTER SELECT!! PICK MY SKIN, ${firstName.uppercase()}!"
            "mascot_astro" -> "Glow-up check, $firstName! Let's pick an iconic look~"
            "mascot_frost_queen" -> when (hour) {
                in 5..11 -> "Morning light in the ice atelier, $firstName. Shall we weave a new look?"
                in 20..23, in 0..4 -> "Starlight shimmers across the crystal hall, $firstName. Pick our regalia."
                else -> "The ice palace atelier awaits, $firstName. Ready for frost couture?"
            }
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
                    "Arc core humming at peak output!",
                    "Crimson & gold never goes out of style, $firstName.",
                    "Repulsors calibrated — zero recoil, pure speed.",
                    "HUD says our next personal best is right ahead!"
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
                "mascot_frost_queen" -> listOf(
                    "Every snowflake is pure symmetry — just like clean math.",
                    "Crystal clarity turns hard numbers effortless, $firstName.",
                    "Aurora shimmer suits a true grandmaster.",
                    "Let the cold sharpen your focus to diamond brilliance.",
                    "Glacier Diadem + Borealis Snowfall? Pure northern majesty~",
                    "Not a single snowflake rushes, yet every crystal lands right on time.",
                    "You unlocked a 30-day sovereign, $firstName — let's shine forever!",
                    "Tap me again if you want to see another frost spell!"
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
                    "Lock onto the pattern and fire the answer!",
                    "Suit HUD tip: split big numbers left-to-right, $firstName.",
                    "Zero hesitation — full throttle through every wave!",
                    "Thrusters steady, mind sharp. Let's fly!"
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
                "mascot_frost_queen" -> listOf(
                    "Breathe in stillness, strike with glacial speed, $firstName.",
                    "Freeze the noise — let every answer crystallize instantly.",
                    "25² = 625. Effortless as drifting snow.",
                    "Even the tallest peak falls one crisp step at a time.",
                    "Cool nerves win tight timers — I've got your back, $firstName!",
                    "Let's paint the leaderboard in frost and starlight!",
                    "12.5% is simply dividing by 8 — clean as cut diamond.",
                    "A calm mind calculates twice as fast as a rushed one.",
                    "Your +25% sovereign blessing is active — go claim those coins!",
                    "Ready for a flurry of perfect streaks, $firstName?"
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
                "Haha! Careful, you'll trigger the boot thrusters, $firstName!",
                "Arc core boosted — feeling unstoppable!",
                "*happy repulsor hum & HUD chime*",
                "Systems green! Let's crush a new record!"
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
            "mascot_frost_queen" -> listOf(
                "A glacial pirouette — sparkling just for you, $firstName!",
                "Feel the aurora rise! Clarity makes every problem weightless.",
                "Care to waltz on frost? Watch the diamond trails shimmer!",
                "Snowstorm finale! *crystalline snowflakes burst into starlight*",
                "Twin ice spires — summoned at your command, $firstName!",
                "Look up — I wove the northern lights across the sky!",
                "A sovereign's curtsy for my favorite speedster~",
                "Crystal supernova! Not even the fastest clock can melt our focus!"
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
                "$itemName looks like a brand-new Mark upgrade!",
                "Titanium-grade drip! $itemName fits right in!",
                "Ready for takeoff in $itemName!"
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
            "mascot_frost_queen" -> when (itemName) {
                "Glacier Diadem" -> "My true crown returns! Look how the diamond prism catches the aurora."
                "Borealis Snowfall" -> "Let the northern winds dance — my signature snowfall is complete!"
                else -> listOf(
                    "$itemName shimmers like freshly spun frost!",
                    "Regal perfection — $itemName catches the aurora beautifully.",
                    "Enchanting choice! $itemName feels sculpted from starlight.",
                    "Crisp, luminous, and unmistakably sovereign — $itemName fits right in.",
                    "Ooh, $itemName brings out my glacial sparkle!",
                    "Now this is palace-worthy styling with $itemName!"
                )[Math.floorMod(nonce, 6)]
            }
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
        "mascot_pebble" -> "\"Arc core online — let's fly past every limit!\""
        "mascot_bloop" -> "\"NEW CHALLENGER LOADED!! READY!\""
        "mascot_astro" -> "\"Gills glowing! Ready to make every run iconic~\" "
        "mascot_frost_queen" -> "\"Let the frost awaken — crystal clarity is ours!\""
        else -> "\"Clock's ticking — let's fly!\""
    }
}
