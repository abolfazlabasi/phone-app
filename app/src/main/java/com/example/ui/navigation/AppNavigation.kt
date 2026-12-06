package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.AppContainer
import com.example.domain.model.MatchResultSummary
import com.example.ui.screens.game.GameScreen
import com.example.ui.screens.game.GameViewModel
import com.example.ui.screens.levels.LevelSelectScreen
import com.example.ui.screens.result.DefeatScreen
import com.example.ui.screens.result.VictoryScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.settings.SettingsViewModel
import com.example.ui.screens.shop.ShopScreen
import com.example.ui.screens.shop.ShopViewModel
import com.example.ui.screens.start.HubViewModel
import com.example.ui.screens.start.StartScreen
import com.example.ui.screens.stats.StatsScreen
import com.example.ui.screens.stats.StatsViewModel
import com.example.ui.screens.tutorial.InteractiveTutorialDialog

object AppRoutes {
    const val SPLASH = "splash"
    const val START = "start"
    const val LEVELS = "levels"
    const val GAME_PATTERN = "game/{levelNumber}/{isDaily}/{forceNew}"
    const val VICTORY_PATTERN =
        "victory/{levelNumber}/{isDaily}/{secretCode}/{attemptsUsed}/{maxAttempts}/{elapsedSeconds}/{starsEarned}/{coinsEarned}/{scoreEarned}/{isNewRecord}"
    const val DEFEAT_PATTERN =
        "defeat/{levelNumber}/{isDaily}/{secretCode}/{attemptsUsed}/{maxAttempts}/{elapsedSeconds}/{isTimeout}"
    const val SHOP = "shop"
    const val STATS = "stats"
    const val SETTINGS = "settings"

    fun gameRoute(levelNumber: Int, isDaily: Boolean, forceNew: Boolean = false): String {
        return "game/$levelNumber/$isDaily/$forceNew"
    }

    fun victoryRoute(summary: MatchResultSummary): String {
        return "victory/${summary.levelNumber}/${summary.isDaily}/${summary.secretCode}/" +
            "${summary.attemptsUsed}/${summary.maxAttempts}/${summary.elapsedSeconds}/" +
            "${summary.starsEarned}/${summary.coinsEarned}/${summary.scoreEarned}/${summary.isNewRecord}"
    }

    fun defeatRoute(summary: MatchResultSummary): String {
        return "defeat/${summary.levelNumber}/${summary.isDaily}/${summary.secretCode}/" +
            "${summary.attemptsUsed}/${summary.maxAttempts}/${summary.elapsedSeconds}/${summary.isTimeout}"
    }
}

@Composable
fun CodeBreakerNavHost(container: AppContainer) {
    val navController = rememberNavController()

    val hubViewModel: HubViewModel = viewModel(
        factory = HubViewModel.Factory(
            repository = container.repository,
            settingsDataStore = container.settingsDataStore
        )
    )
    val hubState by hubViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(AppRoutes.SPLASH) {
            com.example.ui.screens.splash.SplashLoadingScreen(
                usePersianDigits = hubState.settings.persianDigitsEnabled,
                onLoadingComplete = {
                    navController.navigate(AppRoutes.START) {
                        popUpTo(AppRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.START) {
            StartScreen(
                uiState = hubState,
                onContinuePlay = { levelNumber, isDaily ->
                    navController.navigate(
                        AppRoutes.gameRoute(
                            levelNumber = levelNumber,
                            isDaily = isDaily,
                            forceNew = false
                        )
                    )
                },
                onOpenLevels = { navController.navigate(AppRoutes.LEVELS) },
                onOpenDaily = {
                    navController.navigate(
                        AppRoutes.gameRoute(levelNumber = 0, isDaily = true, forceNew = false)
                    )
                },
                onOpenShop = { navController.navigate(AppRoutes.SHOP) },
                onOpenStats = { navController.navigate(AppRoutes.STATS) },
                onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                onOpenTutorial = { hubViewModel.openTutorial() }
            )
        }

        composable(AppRoutes.LEVELS) {
            LevelSelectScreen(
                uiState = hubState,
                onSelectTier = hubViewModel::selectTier,
                onLevelSelected = { level ->
                    navController.navigate(
                        AppRoutes.gameRoute(levelNumber = level, isDaily = false, forceNew = false)
                    )
                },
                onDailySelected = {
                    navController.navigate(
                        AppRoutes.gameRoute(levelNumber = 0, isDaily = true, forceNew = false)
                    )
                },
                onOpenShop = { navController.navigate(AppRoutes.SHOP) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.GAME_PATTERN,
            arguments = listOf(
                navArgument("levelNumber") { type = NavType.IntType },
                navArgument("isDaily") { type = NavType.BoolType },
                navArgument("forceNew") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val levelNumber = backStackEntry.arguments?.getInt("levelNumber") ?: 1
            val isDaily = backStackEntry.arguments?.getBoolean("isDaily") ?: false
            val forceNew = backStackEntry.arguments?.getBoolean("forceNew") ?: false

            val gameViewModel: GameViewModel = viewModel(
                key = "game_${levelNumber}_${isDaily}_${forceNew}",
                factory = GameViewModel.Factory(
                    repository = container.repository,
                    settingsDataStore = container.settingsDataStore,
                    soundManager = container.soundManager,
                    hapticManager = container.hapticManager,
                    levelNumber = levelNumber,
                    isDaily = isDaily,
                    forceNew = forceNew
                )
            )

            GameScreen(
                viewModel = gameViewModel,
                onMatchFinished = { summary ->
                    val targetRoute = if (summary.isWin) {
                        AppRoutes.victoryRoute(summary)
                    } else {
                        AppRoutes.defeatRoute(summary)
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(AppRoutes.GAME_PATTERN) { inclusive = true }
                    }
                },
                onOpenShop = { navController.navigate(AppRoutes.SHOP) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.VICTORY_PATTERN,
            arguments = listOf(
                navArgument("levelNumber") { type = NavType.IntType },
                navArgument("isDaily") { type = NavType.BoolType },
                navArgument("secretCode") { type = NavType.StringType },
                navArgument("attemptsUsed") { type = NavType.IntType },
                navArgument("maxAttempts") { type = NavType.IntType },
                navArgument("elapsedSeconds") { type = NavType.IntType },
                navArgument("starsEarned") { type = NavType.IntType },
                navArgument("coinsEarned") { type = NavType.IntType },
                navArgument("scoreEarned") { type = NavType.IntType },
                navArgument("isNewRecord") { type = NavType.BoolType }
            )
        ) { entry ->
            val args = entry.arguments!!
            val summary = MatchResultSummary(
                isWin = true,
                isTimeout = false,
                isDaily = args.getBoolean("isDaily"),
                levelNumber = args.getInt("levelNumber"),
                secretCode = args.getString("secretCode").orEmpty(),
                attemptsUsed = args.getInt("attemptsUsed"),
                maxAttempts = args.getInt("maxAttempts"),
                elapsedSeconds = args.getInt("elapsedSeconds"),
                starsEarned = args.getInt("starsEarned"),
                coinsEarned = args.getInt("coinsEarned"),
                scoreEarned = args.getInt("scoreEarned"),
                isNewRecord = args.getBoolean("isNewRecord")
            )

            VictoryScreen(
                summary = summary,
                usePersianDigits = hubState.settings.persianDigitsEnabled,
                onNextLevel = { nextLevel ->
                    navController.navigate(
                        AppRoutes.gameRoute(levelNumber = nextLevel, isDaily = false, forceNew = true)
                    ) {
                        popUpTo(AppRoutes.VICTORY_PATTERN) { inclusive = true }
                    }
                },
                onReplay = {
                    navController.navigate(
                        AppRoutes.gameRoute(
                            levelNumber = summary.levelNumber,
                            isDaily = summary.isDaily,
                            forceNew = true
                        )
                    ) {
                        popUpTo(AppRoutes.VICTORY_PATTERN) { inclusive = true }
                    }
                },
                onBackToLevels = {
                    navController.navigate(AppRoutes.LEVELS) {
                        popUpTo(AppRoutes.START) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = AppRoutes.DEFEAT_PATTERN,
            arguments = listOf(
                navArgument("levelNumber") { type = NavType.IntType },
                navArgument("isDaily") { type = NavType.BoolType },
                navArgument("secretCode") { type = NavType.StringType },
                navArgument("attemptsUsed") { type = NavType.IntType },
                navArgument("maxAttempts") { type = NavType.IntType },
                navArgument("elapsedSeconds") { type = NavType.IntType },
                navArgument("isTimeout") { type = NavType.BoolType }
            )
        ) { entry ->
            val args = entry.arguments!!
            val summary = MatchResultSummary(
                isWin = false,
                isTimeout = args.getBoolean("isTimeout"),
                isDaily = args.getBoolean("isDaily"),
                levelNumber = args.getInt("levelNumber"),
                secretCode = args.getString("secretCode").orEmpty(),
                attemptsUsed = args.getInt("attemptsUsed"),
                maxAttempts = args.getInt("maxAttempts"),
                elapsedSeconds = args.getInt("elapsedSeconds"),
                starsEarned = 0,
                coinsEarned = 0,
                scoreEarned = 0,
                isNewRecord = false
            )

            DefeatScreen(
                summary = summary,
                usePersianDigits = hubState.settings.persianDigitsEnabled,
                onRetry = {
                    navController.navigate(
                        AppRoutes.gameRoute(
                            levelNumber = summary.levelNumber,
                            isDaily = summary.isDaily,
                            forceNew = true
                        )
                    ) {
                        popUpTo(AppRoutes.DEFEAT_PATTERN) { inclusive = true }
                    }
                },
                onOpenShop = { navController.navigate(AppRoutes.SHOP) },
                onBackToLevels = {
                    navController.navigate(AppRoutes.LEVELS) {
                        popUpTo(AppRoutes.START) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoutes.SHOP) {
            val shopViewModel: ShopViewModel = viewModel(
                factory = ShopViewModel.Factory(
                    repository = container.repository,
                    settingsDataStore = container.settingsDataStore,
                    soundManager = container.soundManager,
                    hapticManager = container.hapticManager,
                    billingGateway = container.billingGateway,
                    adGateway = container.adGateway
                )
            )
            ShopScreen(
                viewModel = shopViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.STATS) {
            val statsViewModel: StatsViewModel = viewModel(
                factory = StatsViewModel.Factory(
                    repository = container.repository,
                    settingsDataStore = container.settingsDataStore
                )
            )
            StatsScreen(
                viewModel = statsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.SETTINGS) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory(
                    settingsDataStore = container.settingsDataStore,
                    repository = container.repository,
                    soundManager = container.soundManager,
                    hapticManager = container.hapticManager
                )
            )
            SettingsScreen(
                viewModel = settingsViewModel,
                onReplayTutorial = {
                    hubViewModel.openTutorial()
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    if (hubState.showTutorialModal && currentRoute != null && currentRoute != AppRoutes.SPLASH) {
        InteractiveTutorialDialog(
            usePersianDigits = hubState.settings.persianDigitsEnabled,
            onDismiss = hubViewModel::dismissTutorial,
            onCompleted = hubViewModel::completeTutorial
        )
    }
}
