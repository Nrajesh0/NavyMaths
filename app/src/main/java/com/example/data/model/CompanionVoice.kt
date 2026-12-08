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
 * - Aurelia (Sun-Lantern Princess): Warm fairy-tale princess radiating golden sky-lantern wonder & curiosity
 */
object CompanionVoice {

    private fun resolveVisibleMascotId(mascotId: String): String = when {
        mascotId == GameCatalog.AURELIA_MASCOT_ID && !GameCatalog.isAureliaEventActive -> "mascot_pip"
        mascotId == GameCatalog.CINDERELLA_MASCOT_ID && !GameCatalog.isCinderellaEventActive -> "mascot_pip"
        else -> mascotId
    }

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
        val visibleMascotId = resolveVisibleMascotId(mascotId)
        val greet = timeOfDayGreeting(hour)
        val firstName = userName.trim().ifEmpty { "friend" }
        if (streak >= 5 && totalSolved % 3 == 0) {
            return when (visibleMascotId) {
                "mascot_mochi" -> "$streak days together, $firstName! Soft & steady!"
                "mascot_kibo" -> "$streak-day cadence, $firstName. Statistically rare."
                "mascot_pebble" -> "$streak days at Mach speed, $firstName! Arc core at 100%!"
                "mascot_bloop" -> "${streak}X DAY STREAK!! DON'T DROP THE COMBO, ${firstName.uppercase()}!"
                "mascot_astro" -> "$streak-day glow streak, $firstName! Main character unlocked~"
                "mascot_frost_queen" -> "$streak days of glacial poise, $firstName. Unstoppable grace!"
                "mascot_cinderella" -> "$streak days shining brighter than a glass slipper, $firstName! Every stroke of midnight brings a new record!"
                "mascot_aurelia" -> "$streak glowing days together, $firstName! Every lantern shines brighter!"
                "mascot_solenne" -> "$streak days of stained-glass radiance, $firstName! The cathedral rose shines for you!"
                "mascot_lyra" -> "$streak-DAY PAINT STREAK, $firstName!! Pascal and I painted a golden trophy on the wall!"
                "mascot_seraphina" -> "$streak starlit nights on the kingdom lake, $firstName. The Sundrop blooms brighter~"
                else -> "$streak-day streak, $firstName! Feet barely touching the ground!"
            }
        }

        return when (visibleMascotId) {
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
            "mascot_cinderella" -> when (hour) {
                in 5..11 -> "Morning bells chime, $firstName! A kind heart and sharp mind beat any clock!"
                in 12..16 -> "Welcome to the palace ballroom, $firstName~ Ready for a sparkling run?"
                in 17..20 -> "Golden twilight before the ball, $firstName! Glass slippers laced and ready!"
                else -> "Nearly twelve midnight, $firstName — let's claim one final crystal victory!"
            }
            "mascot_aurelia" -> when (hour) {
                in 5..11 -> "Golden sunrise, $firstName! Let's light up a brand-new day!"
                in 12..16 -> "Ooh, you're back, $firstName! Ready to chase a sparkling new record?"
                in 17..20 -> "Twilight lanterns are rising, $firstName — let's make every answer shine!"
                else -> "Starlight and warm lanterns tonight, $firstName. One dreamy run?"
            }
            "mascot_solenne" -> when (hour) {
                in 5..11 -> "Dawn light streams through the stained-glass rose, $firstName. Shall we illuminate today?"
                in 12..16 -> "Every prism catches the noon sun, $firstName! Let's turn numbers into art."
                in 17..20 -> "Amber vespers glow across the mosaic window, $firstName. Ready to shine?"
                else -> "Cathedral starlight and golden cloisonné tonight, $firstName. Let's begin~"
            }
            "mascot_lyra" -> when (hour) {
                in 5..11 -> "7:00 AM chores done, tower walls painted — hi $firstName!! Ready for a fast round?!"
                in 12..16 -> "Ooh $firstName! My chameleon buddy just mixed fresh gold paint for your next high score!"
                in 17..20 -> "Evening gallery time, $firstName! Let's splatter the scoreboard with stars!"
                else -> "Midnight tower sketching with my brush and palette, $firstName! One quick blitz?"
            }
            "mascot_seraphina" -> when (hour) {
                in 5..11 -> "Morning mist over the kingdom lake, $firstName. Let the Sundrop awaken your focus~"
                in 12..16 -> "The gondola drifts on golden ripples, $firstName. Ready for a serene streak?"
                in 17..20 -> "Flower, gleam and glow, $firstName... twilight lanterns are reflecting on the water."
                else -> "Starlight on the royal lagoon, $firstName. Let my glowing hair light our way~"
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
        val visibleMascotId = resolveVisibleMascotId(mascotId)
        val firstName = userName.trim().ifEmpty { "friend" }
        return when (visibleMascotId) {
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
            "mascot_cinderella" -> when (hour) {
                in 5..11 -> "Morning sunlight in the royal dressing room, $firstName! Shall we style our gown?"
                in 20..23, in 0..4 -> "Midnight stardust fills the ballroom mirror, $firstName~ Tap me to dance!"
                else -> "Welcome to the ballroom atelier, $firstName! Pick our tiara or glass-slipper theme!"
            }
            "mascot_aurelia" -> when (hour) {
                in 5..11 -> "Sunlight through the studio window, $firstName! Let's try a fairy-tale look~"
                in 20..23, in 0..4 -> "Lantern light in the dressing room, $firstName! Pick something dreamy!"
                else -> "Welcome to my lantern atelier, $firstName! Tap me to see all 8 dances!"
            }
            "mascot_solenne" -> "Welcome to the stained-glass gallery, $firstName! Every jewel tone refracts the sun~"
            "mascot_lyra" -> "Palette ready, brushes loaded, $firstName!! Let's remix my tower studio look!"
            "mascot_seraphina" -> "Step aboard the royal gondola, $firstName~ Let's weave Sundrop light and lanterns!"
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
        val visibleMascotId = resolveVisibleMascotId(mascotId)
        val firstName = userName.trim().ifEmpty { "friend" }
        val pool = if (inStudio) {
            when (visibleMascotId) {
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
                "mascot_cinderella" -> listOf(
                    "Even before midnight strikes twelve, a calm mind finishes well ahead of the clock!",
                    "Bibbidi-Bobbidi-Boo! Watch golden wand sparks weave around our ballroom gown~",
                    "Try Midnight Ball UI or Crystal Slipper UI in Themes — both transform the whole app!",
                    "Notice my crystal glass slippers peeking out whenever I leap? Tap me to see!",
                    "Poise in the first second makes every answer glide like a waltz, $firstName.",
                    "Tap me again — I've practiced 8 royal dances just for this studio!"
                )
                "mascot_aurelia" -> listOf(
                    "Watch my golden braid sway — I wove fresh wildflowers in just for today!",
                    "Every floating lantern holds a tiny math wish, $firstName~",
                    "Try unlocking Lantern Night UI or Sundrop Bloom UI in Effects — they transform the ENTIRE app!",
                    "Tap me again! I practiced 8 whole twilight dances with my chameleon buddy!",
                    "Warm lantern light makes every gown color shimmer like satin.",
                    "A curious heart solves faster than a worried mind, $firstName!"
                )
                "mascot_solenne" -> listOf(
                    "Notice how the 12-petal cathedral rose window rotates behind my golden hair~",
                    "Gold-leaf cloisonné lines hold every ruby, amethyst, and emerald glass pane in harmony.",
                    "When cathedral sunbeams cross the stained glass, every equation becomes crystal clear!",
                    "Tap me to watch the rose window flare with prismatic light, $firstName~"
                )
                "mascot_lyra" -> listOf(
                    "Hehe, my little emerald chameleon is trying to blend in with my hair flowers!",
                    "I painted the golden Sun Crest right across the air — did you see the brush trail?!",
                    "Who needs shoes in the tower studio? Barefoot painting gives +100 creativity, $firstName!",
                    "Tap me again! My paintbrush has 8 different mural tricks ready!"
                )
                "mascot_seraphina" -> listOf(
                    "Flower, gleam and glow... watch my seven golden hair streams levitate in the incantation~",
                    "The royal gondola rocks gently on the starlit lake while the prow lantern sways.",
                    "Cradling the Sundrop Miracle Flower fills every calculation with calm golden light.",
                    "Tap me to awaken the Sundrop healing aura across the water, $firstName~"
                )
                else -> listOf(
                    "Wait — does a visor make me 10% faster?",
                    "18 × 5 = 90! Bet I said it first!",
                    "Okay okay, less dressing, more sprinting!",
                    "Lightning bolt stays crisp, $firstName!"
                )
            }
        } else {
            when (visibleMascotId) {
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
                "mascot_cinderella" -> listOf(
                    "Beat the stroke of midnight with crisp rhythmic taps, $firstName!",
                    "12² = 144 — twelve chimes at midnight, twelve hours in gold~",
                    "A gentle waltz beat keeps your focus steady under pressure.",
                    "Every +25% coin and XP blessing adds royal stardust to your streak!",
                    "Believe in the magic of practice — one crisp step at a time, $firstName!",
                    "Crystal slipper precision: zero panic, pure confidence!"
                )
                "mascot_aurelia" -> listOf(
                    "Follow the golden glow, $firstName — every step lights the next!",
                    "15 × 15 = 225! Bright as a lantern in the twilight sky~",
                    "Breathe easy, trust your spark, and watch those streaks rise!",
                    "Every big number breaks into warm little pieces when you look closely.",
                    "Your +20% trial blessing is glowing — let's gather a sky full of stars!",
                    "Ready to step outside the tower and chase a brand-new personal best, $firstName?"
                )
                "mascot_solenne" -> listOf(
                    "12 petals in the cathedral rose, 12² = 144 — sacred geometry in every answer!",
                    "Let your focus shine like sunlight through stained glass, $firstName.",
                    "Your +20% trial blessing illuminates every coin and XP drop!",
                    "Each correct answer adds another jewel pane to our mosaic~"
                )
                "mascot_lyra" -> listOf(
                    "Splash the canvas with big combos, $firstName!! 16 × 16 = 256!",
                    "My chameleon buddy is cheering from my shoulder — don't drop the brush!",
                    "Fast strokes, bright colors, zero hesitation — let's paint a new record!",
                    "+20% trial bonus active! More coins for fresh tower paint!"
                )
                "mascot_seraphina" -> listOf(
                    "Let the Sundrop's golden calm steady your hands, $firstName~",
                    "Like lanterns mirrored on still water, symmetry makes mental math effortless.",
                    "35² = 1225 — smooth as our gondola gliding across the starlit lake.",
                    "Your +20% Sundrop trial blessing is glowing softly on the water~"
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
        val visibleMascotId = resolveVisibleMascotId(mascotId)
        val firstName = userName.trim().ifEmpty { "friend" }
        val pool = when (visibleMascotId) {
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
            "mascot_cinderella" -> listOf(
                "A royal ballroom pirouette just for you, $firstName!",
                "A graceful crystal curtsy — see how the glass slippers gleam?",
                "Bibbidi-Bobbidi-Boo!! Pure fairy-wand stardust everywhere~",
                "Eleven chimes... almost twelve! Hovering in midnight starlight!",
                "Sweep the ballroom floor! Care to waltz to our next personal best?",
                "Starlight wand twirl!! Golden magic ribbons across the hall!",
                "Click-click! Even mid-air, glass slippers never lose their rhythm~",
                "Stroke-of-Midnight Grand Finale!! Twelve golden chimes of triumph!"
            )
            "mascot_aurelia" -> listOf(
                "Make a wish, $firstName! Watch our golden sky lanterns rise into twilight~",
                "Whoa — my braid is glowing! Sunlit magic is wide awake!",
                "Care to waltz beneath the lanterns, $firstName? Spin with me!",
                "A royal sunbeam curtsey for the brightest mind in the kingdom~",
                "Look! Twin lanterns dancing right around us!",
                "Wildflowers on the evening breeze — smells like a winning streak!",
                "I wished on the sun crest for your next personal best, $firstName!",
                "Festival finale!! A whole sky of golden lanterns just for you!"
            )
            "mascot_solenne" -> listOf(
                "Watch the cathedral rose window flare in ruby, amethyst, and gold for you, $firstName!",
                "Sunbeams through stained glass! My golden hair spirals in Art Nouveau light~",
                "A luminous cloisonné arch — lifting our lantern toward the cathedral vault!",
                "Every faceted glass shard chimes like a crystal bell when you tap!",
                "Look how the 12-petal rose mandala turns in golden symmetry~",
                "Prismatic refraction! Amethyst and emerald light dancing across my gown!",
                "A stained-glass benediction for your swiftest streak yet, $firstName!",
                "Cathedral Solstice Finale!! The entire rose window blazes with golden sunbeams!"
            )
            "mascot_lyra" -> listOf(
                "SWOOSH!! I just painted a giant golden Sun Crest in mid-air for you, $firstName!",
                "Hehe! Look at my little emerald chameleon doing a happy tail-curl on my shoulder!",
                "Splash of magenta, swirl of gold — tower mural masterpiece in progress!!",
                "Double braid-wing hop!! My twin flower braids have their own bounce physics!",
                "Careful, $firstName — fresh lavender paint on my smock, don't get splattered~",
                "Brush twirl combo!! Watch the rainbow paint ribbons spiral around us!",
                "My chameleon buddy says your math reflexes are 100% Master Artist tier!",
                "Grand Mural Finale!! Golden stars, paint splatters, and flowers everywhere!"
            )
            "mascot_seraphina" -> listOf(
                "\"Flower, gleam and glow...\" Watch my seven golden hair streams rise like a solar corona!",
                "Feel the royal gondola rock gently across the starlit kingdom lake, $firstName~",
                "The Sundrop Miracle Flower pulses in my hands — pure golden healing light!",
                "Look at the water below our boat — glowing lanterns are mirrored in every ripple~",
                "Zero-gravity hair incantation! Every golden strand floats on starlight!",
                "Our gondola prow lantern swings softly to guide your next personal best~",
                "A serene twilight wave across the lagoon — calm heart, radiant speed!",
                "Sundrop Incantation Finale!! Bioluminescent gold illuminates the entire lake!"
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
        val visibleMascotId = resolveVisibleMascotId(mascotId)
        return when (visibleMascotId) {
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
                "Snowflake Coronet" -> "Look closely — crystal-braid snowflakes and a hovering glacier halo!"
                "Borealis Snowfall", "Borealis Night UI" -> "Let the northern winds dance — the whole app is shimmering with aurora snowfall!"
                "Glacier Prism Aura", "Liquid Ice Glass", "Glacier Palace UI" -> "Crystal clarity unlocked! Every screen now gleams in frosted Liquid Ice Glass."
                "Borealis Gown" -> "Emerald northern-lights silk spun from pure glacial starlight!"
                "Sapphire Solstice" -> "Royal obsidian ice velvet and cyan filigree — sovereign through every run."
                "Frost Sovereign" -> "Frost Sovereign equipped — the North Mountain crown and title are ours!"
                else -> listOf(
                    "$itemName shimmers like freshly spun frost!",
                    "Regal perfection — $itemName catches the aurora beautifully.",
                    "Enchanting choice! $itemName feels sculpted from starlight.",
                    "Crisp, luminous, and unmistakably sovereign — $itemName fits right in.",
                    "Ooh, $itemName brings out my glacial sparkle!",
                    "Now this is palace-worthy styling with $itemName!"
                )[Math.floorMod(nonce, 6)]
            }
            "mascot_cinderella" -> when (itemName) {
                "Glass Slipper Tiara" -> "Oh, look how the sapphire diamond heart catches the chandelier light!"
                "Bibbidi Silk Bow" -> "Crisp sapphire silk and champagne pearl — ready for the royal carriage!"
                "Bibbidi Sparkle" -> "Bibbidi-Bobbidi-Boo! Fairy stardust and golden ribbons everywhere~"
                "Midnight XII Chime" -> "Listen closely — twelve golden chimes and orbiting glass slippers!"
                "Midnight Ball UI" -> "The whole palace just turned midnight sapphire and champagne gold!"
                "Crystal Slipper UI" -> "Frosted pearl glass across every screen — clear and radiant as crystal!"
                "Midnight Velvet" -> "Deep royal sapphire velvet with champagne filigree — pure midnight majesty!"
                "Ballroom Rose Silk" -> "A rose-pink gown spun with love and ribbon — straight from a fairytale!"
                "Midnight Royalty" -> "Midnight Royalty unlocked — star of the royal crystal ballroom!"
                else -> listOf(
                    "$itemName feels straight out of the royal ballroom!",
                    "Ooh, $itemName catches every wand sparkle beautifully~",
                    "Graceful, luminous, and timeless — $itemName suits us!",
                    "Glass slippers + $itemName? Unbeatable fairytale style!"
                )[Math.floorMod(nonce, 4)]
            }
            "mascot_aurelia" -> when (itemName) {
                "Solstice Tiara" -> "Ooh, the Solstice Tiara! Look how the amethyst catches the golden glow!"
                "Wildflower Garland" -> "Wisteria, sakura, and a golden butterfly — fresh out of Corona's meadow!"
                "Crownling Pal" -> "Hehe! My little emerald chameleon insists on wearing his own tiny crown!"
                "Lantern Flotilla" -> "Ooh, floating golden sky lanterns drifting right around us!"
                "Sundrop Blossoms" -> "Flower, gleam and glow! Golden Sundrop petals swirling in the breeze~"
                "Lantern Night UI", "Lantern Festival" -> "Whoa!! Look around — the entire app just turned into a twilight sky lantern festival!"
                "Sundrop Bloom UI" -> "Flower, gleam and glow!! Every screen across the app is blooming in Sundrop gold!"
                "Corona Sun-Gown" -> "Royal magenta and champagne silk — ready for the Corona lantern parade!"
                "Lantern Velvet" -> "Deep twilight indigo velvet! Every lantern glows twice as bright against it~"
                "Sundrop Luminary" -> "Sundrop Luminary equipped — keeper of Corona's golden sky lanterns!"
                else -> listOf(
                    "$itemName glows so warmly in the lantern light!",
                    "Ooh, I love $itemName — it feels straight out of a fairy tale!",
                    "Satin, gold, and $itemName? Pure royal magic~",
                    "Look how $itemName brings out my golden hair!"
                )[Math.floorMod(nonce, 4)]
            }
            else -> listOf(
                "$itemName looks FAST!",
                "Whoa, $itemName gives me sprint energy!",
                "New gear, new personal best!"
            )[Math.floorMod(nonce, 3)]
        }
    }

    fun unlockWelcomeLine(mascotId: String): String = when (resolveVisibleMascotId(mascotId)) {
        "mascot_mochi" -> "\"Let's float through every combo!\""
        "mascot_kibo" -> "\"Precision precedes velocity.\""
        "mascot_pebble" -> "\"Arc core online — let's fly past every limit!\""
        "mascot_bloop" -> "\"NEW CHALLENGER LOADED!! READY!\""
        "mascot_astro" -> "\"Gills glowing! Ready to make every run iconic~\" "
        "mascot_frost_queen" -> "\"Let the frost awaken — crystal clarity is ours!\""
        "mascot_cinderella" -> "\"Glass slippers laced, starlight awake — before midnight strikes, every goal is ours!\""
        "mascot_aurelia" -> "\"Look up — every glowing lantern is a new adventure waiting for us!\""
        "mascot_solenne" -> "\"Through stained glass and golden sunbeams, our story shines forever!\""
        "mascot_lyra" -> "\"Brushes up, chameleon ready — let's paint the whole tower in gold!\""
        "mascot_seraphina" -> "\"Flower, gleam and glow — let the Sundrop illuminate every run~\""
        else -> "\"Clock's ticking — let's fly!\""
    }
}
