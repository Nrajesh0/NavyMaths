package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.MusicEngine
import com.example.audio.MusicScene
import com.example.audio.SoundEffectEngine
import com.example.data.model.Difficulty
import com.example.data.model.ExamTricksCatalog
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.OperationType
import com.example.data.repository.NumSparkRepository
import com.example.ui.components.GuidedAppTourOverlay
import com.example.ui.components.UnlockCelebrationOverlay
import com.example.ui.screens.BotArenaScreen
import com.example.ui.screens.CustomDrillLabScreen
import com.example.ui.screens.ExamDojoScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MathDropGameScreen
import com.example.ui.screens.OnboardingTourScreen
import com.example.ui.screens.OperatorRushScreen
import com.example.ui.screens.QuestMapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplitDuelGameScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TargetMatrixScreen
import com.example.ui.screens.TrueFalseBlitzScreen
import com.example.ui.screens.VaultProfileScreen
import com.example.ui.theme.LocalNumSparkPalette
import com.example.ui.theme.NumSparkTheme
import com.example.ui.theme.SurfaceThemePreset
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.GameSessionViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_QUESTS = "quests"
private const val ROUTE_GAMES = "games"
private const val ROUTE_STATS = "stats"
private const val ROUTE_VAULT = "vault"

private const val ROUTE_BOT_ARENA = "sub/bot_arena"
private const val ROUTE_SETTINGS = "sub/settings"
private const val ROUTE_EXAM_DOJO = "sub/exam_dojo"
private const val ROUTE_CUSTOM_LAB = "sub/custom_lab"
private const val ROUTE_SPLIT_DUEL = "arcade/split_duel"
private const val ROUTE_GAME_DROP = "arcade/drop/{difficulty}"
private const val ROUTE_GAME_TF = "arcade/tf/{difficulty}"
private const val ROUTE_GAME_MATRIX = "arcade/matrix/{difficulty}"
private const val ROUTE_GAME_OPERATOR = "arcade/operator/{difficulty}"
private const val ROUTE_PLAY_PATTERN = "play/{mode}/{difficulty}/{duration}/{operation}/{paramId}"

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    BottomTab(ROUTE_HOME, "Train", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(ROUTE_QUESTS, "Quests", Icons.Rounded.Explore, Icons.Outlined.Explore),
    BottomTab(ROUTE_GAMES, "Games", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    BottomTab(ROUTE_STATS, "Stats", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    BottomTab(ROUTE_VAULT, "Studio", Icons.Rounded.Style, Icons.Outlined.Style)
)

@Composable
fun NumSparkApp(
    repository: NumSparkRepository,
    onDarkThemeChanged: (Boolean) -> Unit = {}
) {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory(repository))
    val loadedProfile by appViewModel.loadedProfile.collectAsStateWithLifecycle()
    val profile by appViewModel.profile.collectAsStateWithLifecycle()
    val recentSessions by appViewModel.recentSessions.collectAsStateWithLifecycle()
    val modeRecords by appViewModel.modeRecords.collectAsStateWithLifecycle()
    val beatenBotNames by appViewModel.beatenBotNames.collectAsStateWithLifecycle()
    val questProgress by appViewModel.questProgress.collectAsStateWithLifecycle()
    val unlockedRewards by appViewModel.unlockedRewardIds.collectAsStateWithLifecycle()
    val claimedChests by appViewModel.claimedChestIds.collectAsStateWithLifecycle()
    val dailyMissions by appViewModel.dailyMissions.collectAsStateWithLifecycle()
    val weeklyMissions by appViewModel.weeklyMissions.collectAsStateWithLifecycle()
    val operationStats by appViewModel.operationStats.collectAsStateWithLifecycle()
    val heatmapActivity by appViewModel.heatmapActivity.collectAsStateWithLifecycle()
    val quickConfig by appViewModel.quickConfig.collectAsStateWithLifecycle()
    val toastMessage by appViewModel.toastMessage.collectAsStateWithLifecycle()
    val unlockEvent by appViewModel.unlockEvent.collectAsStateWithLifecycle()
    val showStreakBanner by appViewModel.showStreakBannerThisSession.collectAsStateWithLifecycle()
    val showAppTour by appViewModel.showAppTour.collectAsStateWithLifecycle()

    val activeSurfacePreset = SurfaceThemePreset.fromId(
        id = profile.surfaceThemeId,
        fallbackDark = profile.darkThemeEnabled
    )

    LaunchedEffect(activeSurfacePreset.isDark) {
        onDarkThemeChanged(activeSurfacePreset.isDark)
    }

    LaunchedEffect(
        profile.soundEnabled,
        profile.sfxVolume,
        profile.mascotVoicesEnabled,
        profile.musicEnabled,
        profile.musicVolume,
        profile.musicStyleId
    ) {
        SoundEffectEngine.enabled = profile.soundEnabled
        SoundEffectEngine.sfxVolume = profile.sfxVolume
        SoundEffectEngine.mascotVoicesEnabled = profile.mascotVoicesEnabled
        MusicEngine.setEnabled(profile.musicEnabled)
        MusicEngine.setVolume(profile.musicVolume)
        MusicEngine.setStylePreset(profile.musicStyleId)
    }

    val bestScoreByMode = remember(modeRecords) {
        modeRecords.mapValues { (_, summary) -> summary.bestScore }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            appViewModel.clearToast()
        }
    }

    NumSparkTheme(
        surfaceThemeId = profile.surfaceThemeId,
        accentColorId = profile.accentColorId,
        darkThemeFallback = profile.darkThemeEnabled
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val isFullScreenRoute = currentRoute?.startsWith("play/") == true ||
            currentRoute?.startsWith("arcade/") == true ||
            currentRoute?.startsWith("sub/") == true

        // Adaptive Scene Soundtrack Driver — automatically shifts atmosphere across tabs & game modes
        val playModeArg = navBackStackEntry?.arguments?.getString("mode")
        val playParamArg = navBackStackEntry?.arguments?.getString("paramId")
        LaunchedEffect(currentRoute, playModeArg, playParamArg) {
            val scene = when (currentRoute) {
                ROUTE_HOME, ROUTE_STATS, ROUTE_VAULT, ROUTE_SETTINGS, null -> MusicScene.AMBIENT_LOBBY
                ROUTE_QUESTS -> MusicScene.QUEST_ADVENTURE
                ROUTE_EXAM_DOJO -> MusicScene.DOJO_FOCUS
                ROUTE_GAMES,
                ROUTE_GAME_DROP,
                ROUTE_GAME_TF,
                ROUTE_GAME_MATRIX,
                ROUTE_GAME_OPERATOR,
                ROUTE_SPLIT_DUEL -> MusicScene.ARCADE_PLAY
                ROUTE_BOT_ARENA -> MusicScene.BOSS_DUEL
                ROUTE_CUSTOM_LAB -> MusicScene.SPEED_SPRINT
                ROUTE_PLAY_PATTERN -> {
                    when (playModeArg) {
                        GameMode.BOT_DUEL.name -> MusicScene.BOSS_DUEL
                        GameMode.QUEST.name -> {
                            val questNode = playParamArg?.let { GameCatalog.getQuestById(it) }
                            if (questNode?.isBoss == true) MusicScene.BOSS_DUEL else MusicScene.QUEST_ADVENTURE
                        }
                        else -> MusicScene.SPEED_SPRINT
                    }
                }
                else -> MusicScene.AMBIENT_LOBBY
            }
            MusicEngine.setScene(scene)
        }

        fun launchGame(
            mode: GameMode,
            difficulty: Difficulty,
            durationSeconds: Int,
            operation: OperationType = OperationType.MIXED,
            paramId: String = "none"
        ) {
            navController.navigate(
                "play/${mode.name}/${difficulty.name}/$durationSeconds/${operation.name}/$paramId"
            )
        }

        val openSettings: () -> Unit = {
            SoundEffectEngine.playTap()
            navController.navigate(ROUTE_SETTINGS)
        }

        fun navigateTab(route: String) {
            if (currentRoute != route) {
                SoundEffectEngine.playTap()
            }
            if (route != ROUTE_HOME) {
                appViewModel.dismissStreakBanner()
            }
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp && !isFullScreenRoute
            val palette = LocalNumSparkPalette.current

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isFullScreenRoute && !useRail) {
                        Column {
                            HorizontalDivider(color = palette.border.copy(alpha = 0.65f))
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = palette.emeraldDeep,
                                            selectedTextColor = palette.emeraldDeep,
                                            indicatorColor = palette.emeraldSoft,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            primaryTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    val primaryRouteSet = remember { primaryTabs.map { it.route }.toSet() }
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.weight(1f),
                        enterTransition = {
                            val isTabSwitch = initialState.destination.route in primaryRouteSet &&
                                targetState.destination.route in primaryRouteSet
                            if (isTabSwitch) {
                                fadeIn(animationSpec = tween(160, easing = FastOutSlowInEasing))
                            } else {
                                slideInHorizontally(
                                    animationSpec = tween(230, easing = FastOutSlowInEasing),
                                    initialOffsetX = { (it * 0.14f).toInt() }
                                ) + fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing))
                            }
                        },
                        exitTransition = {
                            val isTabSwitch = initialState.destination.route in primaryRouteSet &&
                                targetState.destination.route in primaryRouteSet
                            if (isTabSwitch) {
                                fadeOut(animationSpec = tween(120, easing = FastOutSlowInEasing))
                            } else {
                                fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
                            }
                        },
                        popEnterTransition = {
                            val isTabSwitch = initialState.destination.route in primaryRouteSet &&
                                targetState.destination.route in primaryRouteSet
                            if (isTabSwitch) {
                                fadeIn(animationSpec = tween(160, easing = FastOutSlowInEasing))
                            } else {
                                slideInHorizontally(
                                    animationSpec = tween(210, easing = FastOutSlowInEasing),
                                    initialOffsetX = { -(it * 0.08f).toInt() }
                                ) + fadeIn(animationSpec = tween(180, easing = FastOutSlowInEasing))
                            }
                        },
                        popExitTransition = {
                            val isTabSwitch = initialState.destination.route in primaryRouteSet &&
                                targetState.destination.route in primaryRouteSet
                            if (isTabSwitch) {
                                fadeOut(animationSpec = tween(120, easing = FastOutSlowInEasing))
                            } else {
                                slideOutHorizontally(
                                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                                    targetOffsetX = { (it * 0.16f).toInt() }
                                ) + fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
                            }
                        }
                    ) {
                        composable(ROUTE_HOME) {
                            val completedLessons = remember(profile.completedLessonIds) {
                                ExamTricksCatalog.parseCompletedIds(profile.completedLessonIds).size
                            }
                            HomeScreen(
                                profile = profile,
                                quickConfig = quickConfig,
                                dailyMissions = dailyMissions,
                                weeklyMissions = weeklyMissions,
                                operationStats = operationStats,
                                heatmapActivity = heatmapActivity,
                                claimedChestIds = claimedChests,
                                completedLessonCount = completedLessons,
                                totalLessonCount = ExamTricksCatalog.lessons.size,
                                todayEpochDay = appViewModel.todayEpochDay,
                                showStreakPulse = showStreakBanner && !showAppTour && (loadedProfile?.onboardingCompleted == true),
                                onDismissStreakPulse = appViewModel::dismissStreakBanner,
                                onOpenSettings = openSettings,
                                onSelectDifficulty = appViewModel::selectDifficulty,
                                onSelectDuration = appViewModel::selectDuration,
                                onSelectOperation = appViewModel::selectOperation,
                                onStartSpeedDrill = {
                                    launchGame(
                                        mode = GameMode.SPEED_DRILL,
                                        difficulty = quickConfig.difficulty,
                                        durationSeconds = quickConfig.durationSeconds,
                                        operation = quickConfig.operation
                                    )
                                },
                                onStartSurvival = {
                                    launchGame(
                                        mode = GameMode.SURVIVAL,
                                        difficulty = quickConfig.difficulty,
                                        durationSeconds = 0,
                                        operation = OperationType.MIXED
                                    )
                                },
                                onStartDailyChallenge = {
                                    launchGame(
                                        mode = GameMode.DAILY_CHALLENGE,
                                        difficulty = Difficulty.MEDIUM,
                                        durationSeconds = 120,
                                        operation = OperationType.MIXED
                                    )
                                },
                                onStartSmartDrill = { targetOp ->
                                    launchGame(
                                        mode = GameMode.SPEED_DRILL,
                                        difficulty = quickConfig.difficulty,
                                        durationSeconds = 60,
                                        operation = targetOp
                                    )
                                },
                                onOpenExamDojo = { navController.navigate(ROUTE_EXAM_DOJO) },
                                onOpenCustomLab = { navController.navigate(ROUTE_CUSTOM_LAB) },
                                onOpenGamesTab = { navigateTab(ROUTE_GAMES) },
                                onClaimDailyChest = appViewModel::claimDailyMilestoneChest,
                                onHighFiveMascot = appViewModel::highFiveMascot,
                                onClaimMission = appViewModel::claimMission
                            )
                        }

                        composable(ROUTE_EXAM_DOJO) {
                            ExamDojoScreen(
                                profile = profile,
                                onCompleteLesson = appViewModel::completeExamLesson,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_CUSTOM_LAB) {
                            CustomDrillLabScreen(
                                profile = profile,
                                onToggleSound = { appViewModel.toggleSound(!profile.soundEnabled) },
                                onToggleMusic = { appViewModel.toggleMusic(!profile.musicEnabled) },
                                onToggleHaptics = { appViewModel.toggleHaptics(!profile.hapticsEnabled) },
                                onRecordSession = appViewModel::recordArcadeSession,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_QUESTS) {
                            QuestMapScreen(
                                questProgress = questProgress,
                                claimedChestIds = claimedChests,
                                equippedMascotId = profile.equippedMascotId,
                                equippedHatId = profile.equippedHatId,
                                equippedColorId = profile.equippedColorId,
                                equippedFxId = profile.equippedFxId,
                                onStartQuest = { node ->
                                    launchGame(
                                        mode = GameMode.QUEST,
                                        difficulty = node.difficulty,
                                        durationSeconds = node.durationSeconds,
                                        operation = node.operation,
                                        paramId = node.id
                                    )
                                },
                                onClaimChest = appViewModel::claimChapterChest,
                                onOpenSettings = openSettings
                            )
                        }

                        composable(ROUTE_GAMES) {
                            GamesHubScreen(
                                profile = profile,
                                modeRecords = modeRecords,
                                onOpenBotArena = { navController.navigate(ROUTE_BOT_ARENA) },
                                onLaunchMathDrop = { diff -> navController.navigate("arcade/drop/${diff.name}") },
                                onLaunchTrueFalse = { diff -> navController.navigate("arcade/tf/${diff.name}") },
                                onLaunchTargetMatrix = { diff -> navController.navigate("arcade/matrix/${diff.name}") },
                                onLaunchOperatorRush = { diff -> navController.navigate("arcade/operator/${diff.name}") },
                                onLaunchSplitDuel = { navController.navigate(ROUTE_SPLIT_DUEL) },
                                onOpenSettings = openSettings
                            )
                        }

                        composable(ROUTE_SPLIT_DUEL) {
                            SplitDuelGameScreen(
                                hapticsEnabled = profile.hapticsEnabled,
                                onMatchComplete = appViewModel::markSplitDuelPlayed,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_BOT_ARENA) {
                            BotArenaScreen(
                                profile = profile,
                                recentSessions = recentSessions,
                                beatenBotNames = beatenBotNames,
                                todayEpochDay = appViewModel.todayEpochDay,
                                onChallengeBot = { bot ->
                                    launchGame(
                                        mode = GameMode.BOT_DUEL,
                                        difficulty = bot.difficulty,
                                        durationSeconds = bot.durationSeconds,
                                        operation = OperationType.MIXED,
                                        paramId = bot.id
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_GAME_DROP,
                            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                        ) { entry ->
                            val diff = Difficulty.entries.firstOrNull {
                                it.name == entry.arguments?.getString("difficulty")
                            } ?: Difficulty.MEDIUM
                            MathDropGameScreen(
                                difficulty = diff,
                                highScore = bestScoreByMode[GameMode.ARCADE_DROP.name] ?: 0,
                                mascotId = profile.equippedMascotId,
                                hatId = profile.equippedHatId,
                                colorId = profile.equippedColorId,
                                fxId = profile.equippedFxId,
                                soundEnabled = profile.soundEnabled,
                                musicEnabled = profile.musicEnabled,
                                hapticsEnabled = profile.hapticsEnabled,
                                onToggleSound = { appViewModel.toggleSound(!profile.soundEnabled) },
                                onToggleMusic = { appViewModel.toggleMusic(!profile.musicEnabled) },
                                onToggleHaptics = { appViewModel.toggleHaptics(!profile.hapticsEnabled) },
                                onRecordSession = appViewModel::recordArcadeSession,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_GAME_TF,
                            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                        ) { entry ->
                            val diff = Difficulty.entries.firstOrNull {
                                it.name == entry.arguments?.getString("difficulty")
                            } ?: Difficulty.MEDIUM
                            TrueFalseBlitzScreen(
                                difficulty = diff,
                                highScore = bestScoreByMode[GameMode.ARCADE_TRUE_FALSE.name] ?: 0,
                                mascotId = profile.equippedMascotId,
                                hatId = profile.equippedHatId,
                                colorId = profile.equippedColorId,
                                fxId = profile.equippedFxId,
                                soundEnabled = profile.soundEnabled,
                                musicEnabled = profile.musicEnabled,
                                hapticsEnabled = profile.hapticsEnabled,
                                onToggleSound = { appViewModel.toggleSound(!profile.soundEnabled) },
                                onToggleMusic = { appViewModel.toggleMusic(!profile.musicEnabled) },
                                onToggleHaptics = { appViewModel.toggleHaptics(!profile.hapticsEnabled) },
                                onRecordSession = appViewModel::recordArcadeSession,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_GAME_MATRIX,
                            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                        ) { entry ->
                            val diff = Difficulty.entries.firstOrNull {
                                it.name == entry.arguments?.getString("difficulty")
                            } ?: Difficulty.MEDIUM
                            TargetMatrixScreen(
                                difficulty = diff,
                                highScore = bestScoreByMode[GameMode.ARCADE_MATRIX.name] ?: 0,
                                mascotId = profile.equippedMascotId,
                                hatId = profile.equippedHatId,
                                colorId = profile.equippedColorId,
                                fxId = profile.equippedFxId,
                                soundEnabled = profile.soundEnabled,
                                musicEnabled = profile.musicEnabled,
                                hapticsEnabled = profile.hapticsEnabled,
                                onToggleSound = { appViewModel.toggleSound(!profile.soundEnabled) },
                                onToggleMusic = { appViewModel.toggleMusic(!profile.musicEnabled) },
                                onToggleHaptics = { appViewModel.toggleHaptics(!profile.hapticsEnabled) },
                                onRecordSession = appViewModel::recordArcadeSession,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_GAME_OPERATOR,
                            arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
                        ) { entry ->
                            val diff = Difficulty.entries.firstOrNull {
                                it.name == entry.arguments?.getString("difficulty")
                            } ?: Difficulty.MEDIUM
                            OperatorRushScreen(
                                difficulty = diff,
                                highScore = bestScoreByMode[GameMode.ARCADE_OPERATOR.name] ?: 0,
                                mascotId = profile.equippedMascotId,
                                hatId = profile.equippedHatId,
                                colorId = profile.equippedColorId,
                                fxId = profile.equippedFxId,
                                soundEnabled = profile.soundEnabled,
                                musicEnabled = profile.musicEnabled,
                                hapticsEnabled = profile.hapticsEnabled,
                                onToggleSound = { appViewModel.toggleSound(!profile.soundEnabled) },
                                onToggleMusic = { appViewModel.toggleMusic(!profile.musicEnabled) },
                                onToggleHaptics = { appViewModel.toggleHaptics(!profile.hapticsEnabled) },
                                onRecordSession = appViewModel::recordArcadeSession,
                                onExit = { navController.popBackStack() }
                            )
                        }

                        composable(ROUTE_STATS) {
                            StatsScreen(
                                profile = profile,
                                recentSessions = recentSessions,
                                modeRecords = modeRecords,
                                operationStats = operationStats,
                                heatmapActivity = heatmapActivity,
                                todayEpochDay = appViewModel.todayEpochDay,
                                onTrainOperation = { targetOp ->
                                    launchGame(
                                        mode = GameMode.SPEED_DRILL,
                                        difficulty = quickConfig.difficulty,
                                        durationSeconds = 60,
                                        operation = targetOp
                                    )
                                },
                                onOpenSettings = openSettings
                            )
                        }

                        composable(ROUTE_VAULT) {
                            VaultProfileScreen(
                                profile = profile,
                                unlockedRewardIds = unlockedRewards,
                                onBuyOrEquipMascot = appViewModel::buyOrEquipMascot,
                                onBuyOrEquipReward = appViewModel::buyOrEquipReward,
                                onBuyStreakFreeze = appViewModel::buyStreakFreeze,
                                onBuyPrestigeStar = appViewModel::buyPrestigeStar,
                                onUpdateDisplayName = appViewModel::updateDisplayName,
                                onOpenSettings = openSettings
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                profile = profile,
                                onSelectSurfaceTheme = appViewModel::selectSurfaceTheme,
                                onSelectAccentColor = appViewModel::selectAccentColor,
                                onToggleAutoSubmit = appViewModel::toggleAutoSubmit,
                                onToggleSound = appViewModel::toggleSound,
                                onToggleMusic = appViewModel::toggleMusic,
                                onUpdateMusicVolume = appViewModel::updateMusicVolume,
                                onUpdateSfxVolume = appViewModel::updateSfxVolume,
                                onToggleMascotVoices = appViewModel::toggleMascotVoices,
                                onSelectMusicStyle = appViewModel::selectMusicStyle,
                                onToggleHaptics = appViewModel::toggleHaptics,
                                onUpdateDailyGoalMinutes = appViewModel::updateDailyGoalMinutes,
                                onUpdateReminderSettings = appViewModel::updateReminderSettings,
                                onStartAppTour = {
                                    navController.popBackStack()
                                    appViewModel.startAppTour()
                                },
                                onReplayGuidedTour = {
                                    navController.popBackStack()
                                    appViewModel.replayGuidedTour()
                                },
                                onRedeemCode = appViewModel::redeemCode,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = ROUTE_PLAY_PATTERN,
                            arguments = listOf(
                                navArgument("mode") { type = NavType.StringType },
                                navArgument("difficulty") { type = NavType.StringType },
                                navArgument("duration") { type = NavType.IntType },
                                navArgument("operation") { type = NavType.StringType },
                                navArgument("paramId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val modeArg = entry.arguments?.getString("mode") ?: GameMode.SPEED_DRILL.name
                            val diffArg = entry.arguments?.getString("difficulty") ?: Difficulty.MEDIUM.name
                            val durArg = entry.arguments?.getInt("duration") ?: 120
                            val opArg = entry.arguments?.getString("operation") ?: OperationType.MIXED.name
                            val paramArg = entry.arguments?.getString("paramId") ?: "none"

                            val mode = GameMode.entries.firstOrNull { it.name == modeArg } ?: GameMode.SPEED_DRILL
                            val diff = Difficulty.entries.firstOrNull { it.name == diffArg } ?: Difficulty.MEDIUM
                            val op = OperationType.entries.firstOrNull { it.name == opArg } ?: OperationType.MIXED
                            val resolvedParam = paramArg.takeIf { it != "none" }

                            val sessionVm: GameSessionViewModel = viewModel(
                                viewModelStoreOwner = entry,
                                factory = GameSessionViewModel.Factory(repository)
                            )

                            LaunchedEffect(entry.id) {
                                sessionVm.startSession(
                                    mode = mode,
                                    difficulty = diff,
                                    durationSeconds = durArg,
                                    operation = op,
                                    autoSubmit = profile.autoSubmitEnabled,
                                    questNodeId = if (mode == GameMode.QUEST) resolvedParam else null,
                                    botId = if (mode == GameMode.BOT_DUEL) resolvedParam else null
                                )
                            }

                            GamePlayScreen(
                                viewModel = sessionVm,
                                highScore = bestScoreByMode[mode.name] ?: 0,
                                soundEnabled = profile.soundEnabled,
                                musicEnabled = profile.musicEnabled,
                                hapticsEnabled = profile.hapticsEnabled,
                                equippedMascotId = profile.equippedMascotId,
                                equippedHatId = profile.equippedHatId,
                                equippedColorId = profile.equippedColorId,
                                equippedFxId = profile.equippedFxId,
                                onToggleSound = { appViewModel.toggleSound(!profile.soundEnabled) },
                                onToggleMusic = { appViewModel.toggleMusic(!profile.musicEnabled) },
                                onToggleHaptics = { appViewModel.toggleHaptics(!profile.hapticsEnabled) },
                                onExit = { navController.popBackStack() },
                                onPlayAgain = {
                                    sessionVm.startSession(
                                        mode = mode,
                                        difficulty = diff,
                                        durationSeconds = durArg,
                                        operation = op,
                                        autoSubmit = profile.autoSubmitEnabled,
                                        questNodeId = if (mode == GameMode.QUEST) resolvedParam else null,
                                        botId = if (mode == GameMode.BOT_DUEL) resolvedParam else null
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Full-Screen Modern Mascot-Guided Onboarding Tour (shown only after Room emits profile)
            val currentLoaded = loadedProfile
            if (currentLoaded != null && !currentLoaded.onboardingCompleted) {
                OnboardingTourScreen(
                    profile = currentLoaded,
                    onComplete = appViewModel::completeOnboarding
                )
            }

            // Live 5-tab Mascot Walkthrough Overlay
            GuidedAppTourOverlay(
                visible = showAppTour,
                profile = profile,
                onNavigateTab = ::navigateTab,
                onFinish = appViewModel::dismissAppTour
            )

            // Full-Screen Celebratory Unlock Showcase Overlay (Sunburst + Confetti + Fanfare)
            UnlockCelebrationOverlay(
                event = unlockEvent,
                hapticsEnabled = profile.hapticsEnabled,
                onDismiss = appViewModel::dismissUnlockEvent
            )
        }
    }
}
