package com.example.data.model

object GameCatalog {

    const val FROST_QUEEN_MASCOT_ID = "mascot_frost_queen"
    const val CINDERELLA_MASCOT_ID = "mascot_cinderella"
    const val AURELIA_MASCOT_ID = "mascot_aurelia"

    // Feature toggles to keep Aurelia (Limited #2) and Ella (Limited #3) hidden from user-facing UI until ready to launch
    const val SHOW_AURELIA_EVENT = false
    const val SHOW_CINDERELLA_EVENT = false

    const val FROST_EVENT_DURATION_DAYS = 30
    const val FROST_PROMO_MAX_POPUPS = 3
    const val FROST_PROMO_CODE = "GETFREYA"
    const val LIMITED_2_PROMO_CODE = "GETLIMITED2"
    const val LIMITED_3_PROMO_CODE = "GETLIMITED3"
    const val UNHIDE_LIMITED_2_MARKER = "secret_unhide_limited_2"
    const val UNHIDE_LIMITED_3_MARKER = "secret_unhide_limited_3"

    @Volatile
    var aureliaUnhiddenByCode: Boolean = false

    @Volatile
    var cinderellaUnhiddenByCode: Boolean = false

    val isAureliaEventActive: Boolean
        get() = SHOW_AURELIA_EVENT || aureliaUnhiddenByCode

    val isCinderellaEventActive: Boolean
        get() = SHOW_CINDERELLA_EVENT || cinderellaUnhiddenByCode

    fun resetHiddenEventOverridesForTesting() {
        aureliaUnhiddenByCode = false
        cinderellaUnhiddenByCode = false
    }
    const val DEFAULT_THEME_ID = "theme_default"
    const val FROST_THEME_BOREALIS_ID = "fx_frost_blizzard"
    const val FROST_THEME_GLACIER_ID = "fx_glacier_palace"
    const val CINDERELLA_THEME_MIDNIGHT_BALL_ID = "theme_midnight_ball"
    const val CINDERELLA_THEME_GLASS_SLIPPER_ID = "theme_glass_slipper"
    val frostGiftThemeIds: List<String> = listOf(FROST_THEME_BOREALIS_ID, FROST_THEME_GLACIER_ID)
    val fullAppThemeRewardIds: Set<String> = setOf(
        FROST_THEME_BOREALIS_ID,
        FROST_THEME_GLACIER_ID,
        CINDERELLA_THEME_MIDNIGHT_BALL_ID,
        CINDERELLA_THEME_GLASS_SLIPPER_ID,
        "fx_sky_lanterns",
        "fx_sundrop_bloom"
    )

    val timedDurationsSeconds = listOf(60, 120, 300) // 1 min, 2 min, 5 min

    val mascots: List<MascotDefinition> = listOf(
        MascotDefinition(
            id = "mascot_pip",
            name = "Pip",
            speciesLabel = "Spark Fox",
            personality = "Hyper speed-freak who treats every second like a sprint",
            perkLabel = "+10% Sprint XP",
            costCoins = 0,
            defaultColorHex = 0xFF2ED48F,
            accentHex = 0xFF18B86A
        ),
        MascotDefinition(
            id = "mascot_mochi",
            name = "Mochi",
            speciesLabel = "Cloud Bunny",
            personality = "Warm, dreamy cheerleader who celebrates every combo",
            perkLabel = "+15% Combo Coins",
            costCoins = 400,
            defaultColorHex = 0xFFF9A8D4,
            accentHex = 0xFFEC4899
        ),
        MascotDefinition(
            id = "mascot_kibo",
            name = "Kibo",
            speciesLabel = "Scholar Owl",
            personality = "Cool, analytical tactician obsessed with clean patterns",
            perkLabel = "+20% Squares XP",
            costCoins = 950,
            defaultColorHex = 0xFF38BDF8,
            accentHex = 0xFF0284C7
        ),
        MascotDefinition(
            id = "mascot_astro",
            name = "Lumi",
            speciesLabel = "Starlight Axolotl",
            personality = "Neon bioluminescent axolotl radiating effortless main-character energy",
            perkLabel = "+15% Quest Coins",
            costCoins = 1650,
            defaultColorHex = 0xFFFF7EB6,
            accentHex = 0xFFEC4899
        ),
        MascotDefinition(
            id = "mascot_bloop",
            name = "Byte",
            speciesLabel = "8-Bit Bot",
            personality = "Chaotic retro arcade glitch-hunter chasing top scores",
            perkLabel = "+20% Arcade Coins",
            costCoins = 2600,
            defaultColorHex = 0xFF06B6D4,
            accentHex = 0xFF0891B2
        ),
        MascotDefinition(
            id = "mascot_pebble",
            name = "Aero",
            speciesLabel = "Arc-Suit Hero",
            personality = "Sleek crimson-and-gold jet-suit ace powered by a glowing cyan arc core",
            perkLabel = "+20% All Rewards",
            costCoins = 4200,
            defaultColorHex = 0xFFDC2626,
            accentHex = 0xFFDC2626
        ),
        MascotDefinition(
            id = FROST_QUEEN_MASCOT_ID,
            name = "Freya",
            speciesLabel = "Frost Sovereign",
            personality = "Regal glacial princess commanding aurora frost, crystal weaves & starlit blizzards",
            perkLabel = "+25% All Rewards",
            costCoins = 6000,
            defaultColorHex = 0xFF38BDF8,
            accentHex = 0xFF38BDF8,
            isLimitedTime = true,
            limitedDurationDays = FROST_EVENT_DURATION_DAYS,
            limitedTagline = "30-Day Limited Event · Keep Forever Once Unlocked"
        ),
        MascotDefinition(
            id = CINDERELLA_MASCOT_ID,
            name = "Ella",
            speciesLabel = "Midnight Princess",
            personality = "Graceful ballroom dreamer with twinkling glass slippers & Bibbidi-Bobbidi starlight",
            perkLabel = "+25% All Rewards",
            costCoins = 5500,
            defaultColorHex = 0xFF60A5FA,
            accentHex = 0xFF3B82F6,
            isLimitedTime = true,
            limitedDurationDays = FROST_EVENT_DURATION_DAYS,
            limitedTagline = "30-Day Limited Event · Keep Forever Once Unlocked"
        ),
        MascotDefinition(
            id = AURELIA_MASCOT_ID,
            name = "Aurelia",
            speciesLabel = "Sun-Lantern Princess",
            personality = "Golden-braided storybook dreamer who lifts glowing sky lanterns with her tiny emerald chameleon buddy",
            perkLabel = "+20% All Rewards",
            costCoins = 0,
            defaultColorHex = 0xFFA855F7,
            accentHex = 0xFFF59E0B,
            isLimitedTime = true,
            limitedDurationDays = FROST_EVENT_DURATION_DAYS,
            limitedTagline = "Limited Edition · Free Trial Preview",
            isTrial = true,
            trialTagline = "LIMITED EDITION · FREE TRIAL"
        )
    )

    val bots: List<BotOpponent> = listOf(
        BotOpponent(
            id = "bot_beeper",
            name = "Beeper",
            title = "Rookie Spark",
            tagline = "Steady warm-up bot. Great for building rhythm!",
            elo = 800,
            difficulty = Difficulty.EASY,
            durationSeconds = 60,
            avgSecondsPerQuestion = 4.6,
            varianceSeconds = 1.1,
            accuracyRate = 0.88,
            rewardCoins = 55,
            rewardXp = 70,
            badgeSymbol = "B1",
            accentHex = 0xFF18B86A,
            playStyle = BotPlayStyle.STEADY
        ),
        BotOpponent(
            id = "bot_zappy",
            name = "Zappy",
            title = "Bolt Runner",
            tagline = "Sprints blazing fast early, then slips under fatigue.",
            elo = 1100,
            difficulty = Difficulty.EASY,
            durationSeconds = 90,
            avgSecondsPerQuestion = 3.5,
            varianceSeconds = 0.9,
            accuracyRate = 0.91,
            rewardCoins = 80,
            rewardXp = 100,
            badgeSymbol = "Z2",
            accentHex = 0xFF0EA5E9,
            playStyle = BotPlayStyle.FAST_OPENER
        ),
        BotOpponent(
            id = "bot_prism",
            name = "Prism-7",
            title = "Grid Tactician",
            tagline = "Strikes in sharp 3-question bursts with calm resets.",
            elo = 1400,
            difficulty = Difficulty.MEDIUM,
            durationSeconds = 120,
            avgSecondsPerQuestion = 3.1,
            varianceSeconds = 0.7,
            accuracyRate = 0.93,
            rewardCoins = 115,
            rewardXp = 145,
            badgeSymbol = "P7",
            accentHex = 0xFF6366F1,
            playStyle = BotPlayStyle.BURST_WAVE
        ),
        BotOpponent(
            id = "bot_nova",
            name = "Nova Core",
            title = "Turbo Solver",
            tagline = "Ignites Overdrive in the final 30 seconds. Hold your combo!",
            elo = 1750,
            difficulty = Difficulty.HARD,
            durationSeconds = 120,
            avgSecondsPerQuestion = 2.7,
            varianceSeconds = 0.6,
            accuracyRate = 0.94,
            rewardCoins = 155,
            rewardXp = 210,
            badgeSymbol = "NC",
            accentHex = 0xFFF59E0B,
            playStyle = BotPlayStyle.LATE_SURGE
        ),
        BotOpponent(
            id = "bot_cipher",
            name = "Cipher X",
            title = "Speed Architect",
            tagline = "Ice-cold mental sniper with near-zero misses.",
            elo = 2100,
            difficulty = Difficulty.HARD,
            durationSeconds = 120,
            avgSecondsPerQuestion = 2.25,
            varianceSeconds = 0.45,
            accuracyRate = 0.96,
            rewardCoins = 200,
            rewardXp = 290,
            badgeSymbol = "CX",
            accentHex = 0xFFEF4444,
            playStyle = BotPlayStyle.PRECISION
        ),
        BotOpponent(
            id = "bot_quantum",
            name = "Quantum Apex",
            title = "Grandmaster AI",
            tagline = "Adapts live and overclocks whenever you take the lead.",
            elo = 2450,
            difficulty = Difficulty.EXPERT,
            durationSeconds = 120,
            avgSecondsPerQuestion = 1.9,
            varianceSeconds = 0.35,
            accuracyRate = 0.97,
            rewardCoins = 260,
            rewardXp = 420,
            badgeSymbol = "QA",
            accentHex = 0xFFD97706,
            playStyle = BotPlayStyle.ADAPTIVE_BOSS
        )
    )

    val questNodes: List<QuestNode> get() = QuestCampaignCatalog.nodes

    val chapterChests: List<ChapterChest> get() = QuestCampaignCatalog.chests

    val rewards: List<RewardItem> = listOf(
        // Universal + Mascot-Exclusive Hats (Balanced for 5-6 week progression)
        RewardItem("hat_none", "Classic Crest", "Natural signature mascot look", RewardCategory.HAT, 0, 0xFF18B86A, "sprout"),
        RewardItem("hat_headphones", "Focus Pods", "Crisp studio headphones for deep flow", RewardCategory.HAT, 150, 0xFF6366F1, "headphones"),
        RewardItem("hat_beanie", "Cozy Beanie", "Soft coral knit beanie with pom-pom", RewardCategory.HAT, 280, 0xFFF43F5E, "beanie"),
        RewardItem("hat_visor", "Aero Visor", "Sleek sky-blue speed visor", RewardCategory.HAT, 450, 0xFF0EA5E9, "visor"),
        RewardItem("hat_halo", "Solar Halo", "Floating golden streak halo", RewardCategory.HAT, 720, 0xFFF59E0B, "halo"),
        RewardItem("hat_crown", "Royal Crown", "Grandmaster jeweled golden crown", RewardCategory.HAT, 1200, 0xFFEAB308, "crown"),
        // Mascot-Exclusive Signature Hats!
        RewardItem("hat_mochi_bow", "Sakura Ribbon", "Mochi Exclusive · Pastel ribbon bow", RewardCategory.HAT, 380, 0xFFEC4899, "bow", exclusiveMascotId = "mascot_mochi"),
        RewardItem("hat_kibo_wizard", "Star Wizard Hat", "Kibo Exclusive · Enchanted scholar cap", RewardCategory.HAT, 650, 0xFF4F46E5, "wizard", exclusiveMascotId = "mascot_kibo"),
        RewardItem("hat_astro_supernova", "Cyber Pearl Halo", "Lumi Exclusive · Iridescent Y2K bubble crown", RewardCategory.HAT, 750, 0xFFEC4899, "supernova", exclusiveMascotId = "mascot_astro"),
        RewardItem("hat_bloop_tiara", "Pixel Crown", "Byte Exclusive · 8-bit golden arcade crown", RewardCategory.HAT, 950, 0xFF0891B2, "tiara", exclusiveMascotId = "mascot_bloop"),
        RewardItem("hat_pebble_chef", "Holo HUD Crest", "Aero Exclusive · Holographic cyan HUD & golden ear-fins", RewardCategory.HAT, 1600, 0xFFDC2626, "chef", exclusiveMascotId = "mascot_pebble"),
        RewardItem("hat_frost_tiara", "Glacier Diadem", "Freya Exclusive · Sculpted diamond-ice crown with hovering crystal prism", RewardCategory.HAT, 1800, 0xFF38BDF8, "frost_tiara", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("hat_frost_veil_crown", "Snowflake Coronet", "Freya Exclusive · Woven crystal-braid snowflakes & floating ice halo", RewardCategory.HAT, 950, 0xFF7DD3FC, "frost_veil_crown", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("hat_glass_tiara", "Glass Slipper Tiara", "Ella Exclusive · Faceted diamond crystal crown with sapphire heart crest", RewardCategory.HAT, 1400, 0xFF60A5FA, "glass_tiara", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem("hat_bibbidi_fascinator", "Bibbidi Silk Bow", "Ella Exclusive · Velvet sapphire satin ribbon bow with pearl clasp", RewardCategory.HAT, 850, 0xFFFDE68A, "bibbidi_bow", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem("hat_sun_diadem", "Solstice Tiara", "Aurelia Exclusive · Golden filigree diadem with amethyst jewel (Free Trial)", RewardCategory.HAT, 0, 0xFFFBBF24, "sun_diadem", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("hat_floral_braid_crown", "Wildflower Garland", "Aurelia Exclusive · Woven blossom flower crown & perched golden butterfly", RewardCategory.HAT, 650, 0xFFC084FC, "floral_crown", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("hat_pascal_pal", "Crownling Pal", "Aurelia Exclusive · Tiny crowned emerald chameleon perched on her hair", RewardCategory.HAT, 980, 0xFF10B981, "pascal_pal", exclusiveMascotId = AURELIA_MASCOT_ID),

        // Live Animated Canvas FX around your Mascot!
        RewardItem("fx_none", "Clean Minimal", "Zero distraction pure canvas", RewardCategory.FX, 0, 0xFF94A3B8, "none"),
        RewardItem("fx_sparkles", "Soft Sparkles", "Gentle twinkling pastel stars", RewardCategory.FX, 280, 0xFFF59E0B, "sparkles"),
        RewardItem("fx_bubbles", "Floating Bubbles", "Dreamy rising pastel bubbles", RewardCategory.FX, 480, 0xFF38BDF8, "bubbles"),
        RewardItem("fx_orbit", "Starlight Orbit", "Twin planets orbiting your mascot", RewardCategory.FX, 780, 0xFF6366F1, "orbit"),
        RewardItem("fx_lightning", "Volt Surge", "High-speed golden sparks pulsing", RewardCategory.FX, 1150, 0xFF18B86A, "lightning"),
        RewardItem("fx_aurora", "Aurora Ring", "Prismatic rotating grandmaster halo", RewardCategory.FX, 1850, 0xFFEC4899, "aurora"),
        RewardItem("fx_borealis_flurry", "Borealis Snowfall", "Freya Exclusive · Ribboning northern lights & crystalline snowflakes", RewardCategory.FX, 900, 0xFF67E8F9, "borealis_flurry", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("fx_glacier_prisms", "Glacier Prism Aura", "Freya Exclusive · Orbiting diamond-ice prisms & glacial halo", RewardCategory.FX, 1250, 0xFF38BDF8, "glacier_prisms", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("fx_lantern_flotilla", "Lantern Flotilla", "Aurelia Exclusive · Rising golden sky lanterns & warm twilight embers", RewardCategory.FX, 850, 0xFFF59E0B, "lantern_flotilla", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("fx_sundrop_petals", "Sundrop Blossoms", "Aurelia Exclusive · Drifting golden flower petals & solar halo", RewardCategory.FX, 1180, 0xFFC084FC, "sundrop_petals", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("fx_fairy_godmother", "Bibbidi Sparkle", "Ella Exclusive · Golden fairy-wand ribbons & rising ballroom stardust", RewardCategory.FX, 800, 0xFFFDE68A, "fairy_godmother", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem("fx_midnight_chime", "Midnight XII Chime", "Ella Exclusive · Rotating golden XII clockwork mandala & crystal slippers", RewardCategory.FX, 1150, 0xFF60A5FA, "midnight_chime", exclusiveMascotId = CINDERELLA_MASCOT_ID),

        // Full-App UI Themes (Separate from Mascot Effects!)
        RewardItem(DEFAULT_THEME_ID, "Standard UI", "Uses your Settings palette & accent color", RewardCategory.THEME, 0, 0xFF94A3B8, "default"),
        RewardItem(FROST_THEME_BOREALIS_ID, "Borealis Night UI", "Freya Gift · Full-app northern lights theme, aurora veil & crystal snowfall", RewardCategory.THEME, 0, 0xFF67E8F9, "frost_blizzard", exclusiveMascotId = FROST_QUEEN_MASCOT_ID, isGift = true),
        RewardItem(FROST_THEME_GLACIER_ID, "Liquid Ice Glass", "Freya Gift · North Mountain Ice Palace spires, crystalline ice staircase, frost-stamp mandalas & frosted glass cards", RewardCategory.THEME, 0, 0xFF38BDF8, "glacier_palace", exclusiveMascotId = FROST_QUEEN_MASCOT_ID, isGift = true),
        RewardItem(CINDERELLA_THEME_MIDNIGHT_BALL_ID, "Midnight Ball UI", "Ella Exclusive · Royal palace chandeliers, XII clockwork dials, gilded card filigree & gliding pumpkin coach", RewardCategory.THEME, 1200, 0xFFFDE68A, "midnight_ball", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem(CINDERELLA_THEME_GLASS_SLIPPER_ID, "Crystal Slipper UI", "Ella Exclusive · Grand palace staircase prisms, crystal slipper watermarks & rising fairy starlight", RewardCategory.THEME, 1400, 0xFF60A5FA, "glass_slipper", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem("fx_sky_lanterns", "Lantern Night UI", "Aurelia Exclusive · Full-app twilight amethyst theme & floating sky lanterns", RewardCategory.THEME, 950, 0xFFF59E0B, "sky_lanterns", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("fx_sundrop_bloom", "Sundrop Bloom UI", "Aurelia Exclusive · Full-app sunlit ivory & violet theme with drifting blossoms", RewardCategory.THEME, 1450, 0xFFC084FC, "sundrop_bloom", exclusiveMascotId = AURELIA_MASCOT_ID),

        // Coats / Color Styles
        RewardItem("color_default", "Signature Coat", "Each mascot's original studio colors", RewardCategory.COLOR, 0, 0xFF2ED48F, "default"),
        RewardItem("color_sky", "Cloud Sky", "Cool cerulean sky studio finish", RewardCategory.COLOR, 0, 0xFF38BDF8, "sky"),
        RewardItem("color_peach", "Warm Peach", "Sunny apricot pastel coat", RewardCategory.COLOR, 320, 0xFFFB923C, "peach"),
        RewardItem("color_lavender", "Soft Lilac", "Dreamy modern lavender coat", RewardCategory.COLOR, 520, 0xFFA78BFA, "lavender"),
        RewardItem("color_gold", "Championship Gold", "Precious warm honey-gold finish", RewardCategory.COLOR, 980, 0xFFFBBF24, "gold"),
        RewardItem("color_midnight", "Obsidian Star", "Sleek midnight indigo collector coat", RewardCategory.COLOR, 1450, 0xFF334155, "midnight"),
        RewardItem("color_aurora_emerald", "Borealis Gown", "Freya Exclusive · Shimmering northern-lights emerald & amethyst frost silk", RewardCategory.COLOR, 850, 0xFF2DD4BF, "aurora_emerald", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("color_midnight_glacier", "Sapphire Solstice", "Freya Exclusive · Deep royal obsidian ice velvet & silver-cyan lattice", RewardCategory.COLOR, 1350, 0xFF0284C7, "midnight_glacier", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("color_midnight_waltz", "Midnight Velvet", "Ella Exclusive · Deep royal sapphire velvet gown with spun champagne-gold filigree", RewardCategory.COLOR, 950, 0xFF2563EB, "midnight_waltz", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem("color_pink_blossom_gown", "Ballroom Rose Silk", "Ella Exclusive · Fairytale pastel blush-rose silk gown with pearl sash", RewardCategory.COLOR, 750, 0xFFF472B6, "pink_blossom_gown", exclusiveMascotId = CINDERELLA_MASCOT_ID),
        RewardItem("color_sundrop_silk", "Corona Sun-Gown", "Aurelia Exclusive · Royal magenta corset with spun champagne-gold silk", RewardCategory.COLOR, 780, 0xFFF59E0B, "sundrop_silk", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("color_twilight_lagoon", "Lantern Velvet", "Aurelia Exclusive · Midnight twilight indigo velvet & glowing lilac trim", RewardCategory.COLOR, 1100, 0xFF6D28D9, "twilight_lagoon", exclusiveMascotId = AURELIA_MASCOT_ID),

        // Profile Titles
        RewardItem("title_spark", "Spark Rookie", "Starting profile title", RewardCategory.TITLE, 0, 0xFF18B86A, "bolt"),
        RewardItem("title_flash", "Flash Solver", "Clean rapid mental pace", RewardCategory.TITLE, 220, 0xFF0EA5E9, "flash"),
        RewardItem("title_squares", "Square Savant", "Master of squares up to 50²", RewardCategory.TITLE, 480, 0xFF6366F1, "squares"),
        RewardItem("title_bot_slayer", "Arena Champion", "Conqueror of the Bot Arena", RewardCategory.TITLE, 850, 0xFFF43F5E, "bot"),
        RewardItem("title_grandmaster", "Grandmaster Mind", "Peak mental calculation legend", RewardCategory.TITLE, 1600, 0xFFF59E0B, "crown"),
        RewardItem("title_frost_sovereign", "Frost Sovereign", "Freya Exclusive · Queen of the North Mountain Glacier", RewardCategory.TITLE, 900, 0xFF38BDF8, "frost_sovereign", exclusiveMascotId = FROST_QUEEN_MASCOT_ID),
        RewardItem("title_sundrop_luminary", "Sundrop Luminary", "Aurelia Exclusive · Keeper of the Golden Sky Lanterns", RewardCategory.TITLE, 900, 0xFFF59E0B, "sundrop_luminary", exclusiveMascotId = AURELIA_MASCOT_ID),
        RewardItem("title_midnight_royalty", "Midnight Royalty", "Ella Exclusive · Star of the Royal Crystal Ballroom", RewardCategory.TITLE, 900, 0xFF60A5FA, "midnight_royalty", exclusiveMascotId = CINDERELLA_MASCOT_ID)
    )

    const val STREAK_FREEZE_COST = 350
    const val STREAK_FREEZE_MAX = 5
    const val PRESTIGE_STAR_COST = 1500

    fun dailyChallengeMedalForScore(score: Int): String = when {
        score >= 2000 -> "DIAMOND"
        score >= 1300 -> "GOLD"
        score >= 750 -> "SILVER"
        score >= 350 -> "BRONZE"
        else -> ""
    }

    fun dailyChallengeMedalRank(medal: String): Int = when (medal) {
        "DIAMOND" -> 4
        "GOLD" -> 3
        "SILVER" -> 2
        "BRONZE" -> 1
        else -> 0
    }

    fun dailyChallengeMedalBonus(medal: String): Int = when (medal) {
        "DIAMOND" -> 160
        "GOLD" -> 110
        "SILVER" -> 65
        "BRONZE" -> 35
        else -> 0
    }

    fun dailyGoalSolvedTarget(minutes: Int): Int = when {
        minutes <= 5 -> 25
        minutes <= 10 -> 45
        minutes <= 15 -> 70
        else -> 110
    }

    fun getBotById(id: String): BotOpponent = bots.firstOrNull { it.id == id } ?: bots.first()
    fun getQuestById(id: String): QuestNode = questNodes.firstOrNull { it.id == id } ?: questNodes.first()
    fun getMascotById(id: String): MascotDefinition = mascots.firstOrNull { it.id == id } ?: mascots.first()

    /**
     * Returns how many days remain in the 30-day limited-time mascot window starting from
     * the day the user first updated to v3.7+ ([firstSeenEpochDay]).
     */
    fun limitedEventDaysRemaining(
        firstSeenEpochDay: Long,
        todayEpochDay: Long,
        durationDays: Int = FROST_EVENT_DURATION_DAYS
    ): Int {
        if (durationDays <= 0) return 0
        if (firstSeenEpochDay <= 0L) return durationDays
        val elapsedDays = (todayEpochDay - firstSeenEpochDay).coerceAtLeast(0L)
        return (durationDays.toLong() - elapsedDays).coerceIn(0L, durationDays.toLong()).toInt()
    }

    /**
     * Limited-time mascots remain permanently available if unlocked, and remain purchasable
     * while days remain in their 30-day window. After 30 days, unowned limited mascots leave the shop.
     */
    fun isMascotVisibleInShop(
        mascot: MascotDefinition,
        isOwned: Boolean,
        firstSeenEpochDay: Long,
        todayEpochDay: Long
    ): Boolean {
        if (!isAureliaEventActive && mascot.id == AURELIA_MASCOT_ID) return false
        if (!isCinderellaEventActive && mascot.id == CINDERELLA_MASCOT_ID) return false
        if (!mascot.isLimitedTime) return true
        if (isOwned) return true
        return limitedEventDaysRemaining(firstSeenEpochDay, todayEpochDay, mascot.limitedDurationDays) > 0
    }

    /**
     * Exclusive gear for a limited-time mascot disappears with that mascot after 30 days
     * if unowned, but remains permanently available for owners.
     */
    fun isRewardVisibleInShop(
        item: RewardItem,
        unlockedRewardIds: Set<String>,
        firstSeenEpochDay: Long,
        todayEpochDay: Long
    ): Boolean {
        val requiredMascotId = item.exclusiveMascotId ?: return true
        if (!isAureliaEventActive && requiredMascotId == AURELIA_MASCOT_ID) return false
        if (!isCinderellaEventActive && requiredMascotId == CINDERELLA_MASCOT_ID) return false
        if (unlockedRewardIds.contains(item.id)) return true
        val mascot = mascots.firstOrNull { it.id == requiredMascotId } ?: return true
        val ownsMascot = unlockedRewardIds.contains(requiredMascotId)
        return isMascotVisibleInShop(mascot, ownsMascot, firstSeenEpochDay, todayEpochDay)
    }

    /**
     * Launch promotional popup banner for the 30-day limited-time Freya mascot:
     * - Shown on app open at most [FROST_PROMO_MAX_POPUPS] (3) times after updating.
     * - Immediately hidden once Freya is owned.
     * - Never shown once the 30-day event window has expired.
     */
    fun shouldShowFrostPromoPopup(
        isOwned: Boolean,
        shownCount: Int,
        firstSeenEpochDay: Long,
        todayEpochDay: Long
    ): Boolean {
        if (isOwned) return false
        if (shownCount >= FROST_PROMO_MAX_POPUPS) return false
        return limitedEventDaysRemaining(firstSeenEpochDay, todayEpochDay) > 0
    }

    /**
     * Promo code [FROST_PROMO_CODE] ("GETFREYA") can unlock Freya for free
     * strictly while the 30-day limited-time window is active.
     */
    fun canRedeemFrostGiveaway(
        firstSeenEpochDay: Long,
        todayEpochDay: Long
    ): Boolean = limitedEventDaysRemaining(firstSeenEpochDay, todayEpochDay) > 0

    fun xpForLevel(level: Int): Int = 120 + (level - 1) * 80

    fun calculateLevelFromXp(totalXp: Int): Pair<Int, Float> {
        var remaining = totalXp
        var level = 1
        while (remaining >= xpForLevel(level)) {
            remaining -= xpForLevel(level)
            level++
        }
        val progress = remaining.toFloat() / xpForLevel(level).toFloat()
        return level to progress.coerceIn(0f, 1f)
    }

    fun calculateMascotBond(bondXp: Int): Pair<Int, Float> {
        // Level 1..10 companion bond
        val clamped = bondXp.coerceAtLeast(0)
        val perLevel = 80
        val level = ((clamped / perLevel) + 1).coerceAtMost(10)
        val progress = if (level >= 10) 1f else (clamped % perLevel).toFloat() / perLevel.toFloat()
        return level to progress
    }
}
