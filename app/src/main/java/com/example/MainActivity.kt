package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.model.AppThemeStyle
import com.example.core.model.QuizType
import com.example.domain.GameLibraryRegistry
import com.example.domain.QuizGenerator
import com.example.ui.SafinehViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.FamilyContestScreen
import com.example.ui.screens.GalaxyMapScreen
import com.example.ui.screens.GameHostScreen
import com.example.ui.screens.GameLibraryScreen
import com.example.ui.screens.HomeSpaceHubScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentPanelScreen
import com.example.ui.screens.ProgressTreasuryScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SpaceshipCustomizeScreen
import com.example.ui.screens.SurahPlanetScreen
import com.example.ui.theme.SafinehTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafinehQoraniApp()
        }
    }
}

@Composable
fun SafinehQoraniApp(vm: SafinehViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val notice by vm.uiNotice.collectAsStateWithLifecycle()

    val themeStyle = uiState.activeProfile?.themeStyle ?: AppThemeStyle.COSMIC_TEAL
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(notice) {
        val msg = notice
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearNotice()
        }
    }

    SafinehTheme(themeStyle = themeStyle) {
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@SafinehTheme
        }

        val navController = rememberNavController()
        val startDest = if (uiState.profiles.isEmpty()) "onboarding/false" else "home"

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding() * 0f)) {
                NavHost(
                    navController = navController,
                    startDestination = startDest
                ) {
                    composable(
                        route = "onboarding/{addingSecondary}",
                        arguments = listOf(navArgument("addingSecondary") { type = NavType.BoolType })
                    ) { backStack ->
                        val addingSecondary = backStack.arguments?.getBoolean("addingSecondary") ?: false
                        OnboardingScreen(
                            isAddingSecondaryProfile = addingSecondary,
                            onBack = if (addingSecondary) { { navController.popBackStack() } } else null,
                            onCreateProfile = { name, gender, theme, difficulty ->
                                vm.createProfile(name, gender, theme, difficulty)
                                navController.navigate("home") {
                                    popUpTo("onboarding/false") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("home") {
                        HomeSpaceHubScreen(
                            state = uiState,
                            onOpenGalaxyMap = { navController.navigate("galaxy") },
                            onOpenGameLibrary = { navController.navigate("library") },
                            onOpenCustomizeShip = { navController.navigate("customize") },
                            onOpenProgress = { navController.navigate("progress") },
                            onOpenFamilyContest = { navController.navigate("family_contest") },
                            onOpenParentPanel = { navController.navigate("parent_panel") },
                            onOpenAbout = { navController.navigate("about") },
                            onOpenSurah = { surahNum -> navController.navigate("surah/$surahNum") },
                            onSwitchProfile = { vm.switchProfile(it) },
                            onAddProfile = { navController.navigate("onboarding/true") }
                        )
                    }

                    composable("galaxy") {
                        GalaxyMapScreen(
                            surahs = uiState.surahs,
                            progressMap = uiState.surahProgress,
                            onBack = { navController.popBackStack() },
                            onSelectSurah = { surahNum -> navController.navigate("surah/$surahNum") }
                        )
                    }

                    composable(
                        route = "surah/{surahNumber}",
                        arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
                    ) { backStack ->
                        val sNum = backStack.arguments?.getInt("surahNumber") ?: 1
                        val surah = uiState.surahs.find { it.number == sNum } ?: return@composable
                        val summary = uiState.surahProgress[sNum] ?: com.example.core.model.SurahProgressSummary(sNum)
                        val diff = uiState.activeProfile?.difficultyLevel ?: com.example.core.model.DifficultyLevel.AGE_6_9

                        SurahPlanetScreen(
                            surah = surah,
                            summary = summary,
                            activeMemorizationGameIds = uiState.settings.activeMemorizationGameIds,
                            gameProgressList = uiState.gameProgressList,
                            audioState = audioState,
                            onBack = { navController.popBackStack() },
                            onStartGame = { gameId -> navController.navigate("game/$sNum/$gameId") },
                            onStartStandardQuiz = { navController.navigate("quiz/$sNum/AUTO/false/false/all") },
                            onStartFastPassQuiz = {
                                val randomType = QuizGenerator.pickRandomFastPassQuizType(diff, System.currentTimeMillis())
                                navController.navigate("quiz/$sNum/${randomType.name}/true/false/all")
                            },
                            onStartRecitationAssessment = {
                                navController.navigate("quiz/$sNum/${QuizType.RECITE_FROM_MEMORY.name}/false/false/all")
                            },
                            onPlaySurahAudio = { ayahNum ->
                                vm.startOrResumeGameStage(sNum, "surah_preview", ayahNum)
                            },
                            onToggleAudioPause = { vm.audioService.togglePauseResume() },
                            onRepeatAudio = { vm.audioService.repeatCurrentAyah() }
                        )
                    }

                    composable(
                        route = "game/{surahNumber}/{gameId}",
                        arguments = listOf(
                            navArgument("surahNumber") { type = NavType.IntType },
                            navArgument("gameId") { type = NavType.StringType }
                        )
                    ) { backStack ->
                        val sNum = backStack.arguments?.getInt("surahNumber") ?: 112
                        val gameId = backStack.arguments?.getString("gameId") ?: "underwater_treasure"
                        val surah = uiState.surahs.find { it.number == sNum } ?: return@composable
                        val game = GameLibraryRegistry.findById(gameId) ?: GameLibraryRegistry.allGames.first()
                        val gp = uiState.gameProgressList.find { it.surahNumber == sNum && it.gameId == gameId }
                        val savedAyah = gp?.currentStageAyah ?: uiState.surahProgress[sNum]?.currentAyahNumber ?: 1
                        val diff = uiState.activeProfile?.difficultyLevel ?: com.example.core.model.DifficultyLevel.AGE_6_9

                        GameHostScreen(
                            surah = surah,
                            game = game,
                            initialStageAyah = savedAyah,
                            difficulty = diff,
                            audioState = audioState,
                            nooriMessage = uiState.nooriMessage,
                            onStartStageAudio = { ayahNum -> vm.startOrResumeGameStage(sNum, gameId, ayahNum, forceRestart = true) },
                            onRetryCurrentStageAyah = { ayahNum -> vm.replayCurrentStageAyah(sNum, ayahNum) },
                            onPauseAudioOnExit = { vm.pauseAudioOnExit() },
                            onTogglePauseAudio = { vm.audioService.togglePauseResume() },
                            onRepeatAudio = { vm.audioService.repeatCurrentAyah() },
                            onConfirmAyahReadWhenMissingAudio = { vm.audioService.confirmAyahReadWhenAssetMissing() },
                            onSoftMistakeSfx = { vm.audioService.playSoftSfx(isSuccess = false) },
                            onCompleteStage = { ayahNum, onDone ->
                                vm.completeCurrentGameStage(
                                    surah = surah,
                                    gameId = gameId,
                                    ayahNumber = ayahNum,
                                    rewardPoints = game.rewardPerStage,
                                    completionBonus = game.completionBonus,
                                    onResult = onDone
                                )
                            },
                            onSetActiveSurahTimer = { vm.setActiveSurahForTimer(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "quiz/{surahNumber}/{quizTypeName}/{isFastPass}/{isFamily}/{ayahsCsv}",
                        arguments = listOf(
                            navArgument("surahNumber") { type = NavType.IntType },
                            navArgument("quizTypeName") { type = NavType.StringType },
                            navArgument("isFastPass") { type = NavType.BoolType },
                            navArgument("isFamily") { type = NavType.BoolType },
                            navArgument("ayahsCsv") { type = NavType.StringType }
                        )
                    ) { backStack ->
                        val sNum = backStack.arguments?.getInt("surahNumber") ?: 112
                        val typeName = backStack.arguments?.getString("quizTypeName") ?: "AUTO"
                        val isFastPass = backStack.arguments?.getBoolean("isFastPass") ?: false
                        val isFamily = backStack.arguments?.getBoolean("isFamily") ?: false
                        val ayahsCsv = backStack.arguments?.getString("ayahsCsv") ?: "all"
                        val surah = uiState.surahs.find { it.number == sNum } ?: return@composable
                        val diff = uiState.activeProfile?.difficultyLevel ?: com.example.core.model.DifficultyLevel.AGE_6_9
                        val qType = if (typeName == "AUTO") null else runCatching { QuizType.valueOf(typeName) }.getOrNull()
                        val selectedAyahs = if (ayahsCsv == "all") null else ayahsCsv.split(",").mapNotNull { it.toIntOrNull() }

                        QuizScreen(
                            surah = surah,
                            allSurahs = uiState.surahs,
                            difficulty = diff,
                            preferredQuizType = qType,
                            selectedAyahNumbers = selectedAyahs,
                            isFastPassAttempt = isFastPass,
                            isFamilyContest = isFamily,
                            onQuizFinished = { vm.recordQuizResult(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("library") {
                        GameLibraryScreen(
                            activeMemorizationIds = uiState.settings.activeMemorizationGameIds,
                            gamesLockedByParent = uiState.settings.gamesLockedByParent,
                            onToggleMemorizationGame = { vm.updateActiveMemorizationGames(it) },
                            onPlayGame = { gameId, sNum -> navController.navigate("game/$sNum/$gameId") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("customize") {
                        val profile = uiState.activeProfile ?: return@composable
                        SpaceshipCustomizeScreen(
                            profile = profile,
                            unlockedUpgradeIds = uiState.unlockedUpgrades,
                            onPurchaseOrEquip = { vm.purchaseOrEquipUpgrade(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("progress") {
                        ProgressTreasuryScreen(
                            state = uiState,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("family_contest") {
                        FamilyContestScreen(
                            surahs = uiState.surahs,
                            pastAttempts = uiState.quizAttempts,
                            onStartContest = { cfg ->
                                val csv = cfg.selectedAyahNumbers.joinToString(",").ifBlank { "all" }
                                navController.navigate("quiz/${cfg.surahNumber}/${cfg.quizType.name}/false/true/$csv")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("parent_panel") {
                        ParentPanelScreen(
                            state = uiState,
                            onUpdateProfile = { id, name, gender, theme, diff ->
                                vm.updateProfile(id, name, gender, theme, diff)
                            },
                            onAddNewProfile = { navController.navigate("onboarding/true") },
                            onSwitchProfile = { vm.switchProfile(it) },
                            onUpdateActiveMemGames = { vm.updateActiveMemorizationGames(it) },
                            onUpdateParentSettings = { locked, q, m, s, limit, pin ->
                                vm.updateParentSettings(locked, q, m, s, limit, pin)
                            },
                            onToggleMemorizationVerified = { childId, surahNum, verified ->
                                vm.setParentMemorizationVerified(childId, surahNum, verified)
                            },
                            onImportAudioMp3 = { sNum, uri -> vm.importSurahAudioMp3(sNum, uri) },
                            onSaveAyahTiming = { sNum, timings -> vm.saveAyahTimings(sNum, timings) },
                            onExportBackupJson = { vm.exportBackupJson() },
                            onRestoreBackupJson = { vm.restoreBackupJson(it) },
                            onOpenFamilyContest = { navController.navigate("family_contest") },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("about") {
                        AboutScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
