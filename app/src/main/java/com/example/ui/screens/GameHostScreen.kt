package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.audio.QuranPlaybackStatus
import com.example.core.model.DifficultyLevel
import com.example.core.model.GameCategory
import com.example.core.model.GameDefinition
import com.example.core.model.GameMechanic
import com.example.core.model.Surah
import com.example.domain.GameLibraryRegistry
import com.example.ui.components.NooriAssistantBanner
import com.example.ui.games.AssemblyAndOrderingGame
import com.example.ui.games.CollectAndExploreGame
import com.example.ui.games.CreativeStudioAndMosaicGame
import com.example.ui.games.DecoderAndLogicGame
import com.example.ui.games.GridMazeNavigatorGame
import com.example.ui.games.PilotSpeedSkillGame
import com.example.ui.games.VisualMemoryPairsGame
import com.example.ui.theme.QuranArabicFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameHostScreen(
    surah: Surah,
    game: GameDefinition,
    initialStageAyah: Int,
    difficulty: DifficultyLevel,
    audioState: AudioPlayerState,
    nooriMessage: String,
    onStartStageAudio: (Int) -> Unit,
    onRetryCurrentStageAyah: (Int) -> Unit,
    onPauseAudioOnExit: () -> Unit,
    onTogglePauseAudio: () -> Unit,
    onRepeatAudio: () -> Unit,
    onConfirmAyahReadWhenMissingAudio: () -> Unit,
    onSoftMistakeSfx: () -> Unit,
    onCompleteStage: (ayahNumber: Int, onDone: (gameCompleted: Boolean) -> Unit) -> Unit,
    onSetActiveSurahTimer: (Int?) -> Unit,
    onBack: () -> Unit
) {
    val totalStages = if (game.category == GameCategory.MEMORIZATION) surah.ayahCount else 1
    var currentStage by remember(surah.number, game.id) {
        mutableIntStateOf(initialStageAyah.coerceIn(1, totalStages))
    }
    var stageGameWon by remember(currentStage, game.id) { mutableStateOf(false) }
    var entireGameCompleted by remember { mutableStateOf(false) }
    var retryCount by remember(currentStage, game.id) { mutableIntStateOf(0) }
    var burnedBannerVisible by remember(currentStage, game.id) { mutableStateOf(false) }

    val currentAyah = surah.ayahs.find { it.numberInSurah == currentStage } ?: surah.ayahs.first()
    val stageSpec = remember(surah.number, currentStage, game.id) {
        GameLibraryRegistry.buildStageSpec(surah, currentStage, game)
    }

    val handleStageBurned = {
        onSoftMistakeSfx()
        burnedBannerVisible = true
        retryCount++
        if (game.category == GameCategory.MEMORIZATION) {
            onRetryCurrentStageAyah(currentStage)
        }
    }

    LaunchedEffect(burnedBannerVisible) {
        if (burnedBannerVisible) {
            kotlinx.coroutines.delay(3200L)
            burnedBannerVisible = false
        }
    }

    DisposableEffect(surah.number) {
        onSetActiveSurahTimer(surah.number)
        onDispose {
            onSetActiveSurahTimer(null)
            onPauseAudioOnExit()
        }
    }

    LaunchedEffect(surah.number, currentStage) {
        if (game.category == GameCategory.MEMORIZATION) {
            onStartStageAudio(currentStage)
        }
    }

    // Core Rule: Never cut off Ayah recitation when the game completes early!
    // Next stage unlocks ONLY when BOTH stageGameWon == true AND Ayah recitation finished (or user confirmed read when MP3 is missing).
    val audioConditionMet = if (game.category == GameCategory.RECREATIONAL) {
        true
    } else {
        audioState.ayahFinishedForStage ||
            audioState.playbackStatus == QuranPlaybackStatus.AYAH_COMPLETED
    }

    val canAdvanceStage = stageGameWon && audioConditionMet

    LaunchedEffect(canAdvanceStage) {
        if (canAdvanceStage && !entireGameCompleted) {
            onCompleteStage(currentStage) { completedAll ->
                if (completedAll || currentStage >= totalStages) {
                    entireGameCompleted = true
                } else {
                    currentStage += 1
                    stageGameWon = false
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("${game.titleFa} • سوره ${surah.persianName}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stage Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (game.category == GameCategory.MEMORIZATION) {
                        "مرحله آیه $currentStage از $totalStages"
                    } else {
                        "بازی تفریحی در ${surah.biomeName}"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "+${game.rewardPerStage} امتیاز هر مرحله",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            LinearProgressIndicator(
                progress = { currentStage.toFloat() / totalStages.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth()
            )

            // Current Ayah Display & Central Audio Bar (Synchronized with stage!)
            if (game.category == GameCategory.MEMORIZATION) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF192854))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "آیه $currentStage سوره ${surah.persianName} (${audioState.reciterName})",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFD166)
                            )
                            Row {
                                IconButton(onClick = onTogglePauseAudio, modifier = Modifier.testTag("audio_pause_resume")) {
                                    Icon(
                                        if (audioState.playbackStatus == QuranPlaybackStatus.PLAYING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "توقف یا ادامه تلاوت"
                                    )
                                }
                                IconButton(onClick = onRepeatAudio, modifier = Modifier.testTag("audio_repeat")) {
                                    Icon(Icons.Rounded.Replay, contentDescription = "تکرار آیه")
                                }
                            }
                        }

                        Text(
                            text = currentAyah.textUthmani,
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 40.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("current_ayah_text")
                        )

                        Surface(
                            color = Color.Black.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFF4CC9F0), modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${audioState.statusMessageFa} • ${audioState.smartMode.labelFa}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if ((audioState.playbackStatus == QuranPlaybackStatus.ASSET_MISSING ||
                                audioState.playbackStatus == QuranPlaybackStatus.ERROR ||
                                audioState.timingStatus == com.example.core.model.TimingVerificationStatus.UNVERIFIED) &&
                            !audioState.ayahFinishedForStage
                        ) {
                            OutlinedButton(
                                onClick = onConfirmAyahReadWhenMissingAudio,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_ayah_read_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(Modifier.size(6.dp))
                                Text("آیه $currentStage را خواندم و گوش دادم")
                            }
                        }
                    }
                }
            }

            if (entireGameCompleted) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("آفرین قهرمان! 🎉", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFFFD166))
                        Text(
                            text = "تمام $totalStages مرحله بازی «${game.titleFa}» در سیاره سوره ${surah.persianName} با موفقیت کامل شد!",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier.testTag("game_completed_back_button")
                        ) {
                            Text("بازگشت به سیاره سوره")
                        }
                    }
                }
            } else if (stageGameWon && !audioConditionMet) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF233875))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("آفرین! بخش بازی مرحله $currentStage کامل شد!", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFFD166))
                        Text(
                            text = if (audioState.timingStatus == com.example.core.model.TimingVerificationStatus.VERIFIED) {
                                "برای احترام به کلام خدا، تا پایان تلاوت آیه صبر می‌کنیم و بعد به آیه بعدی می‌رویم..."
                            } else {
                                "تلاوت حنانه خلفی در حال پخش است. پس از خواندن و گوش‌دادن به این آیه، دکمه تأیید بالا را بزن تا بدون قطع تلاوت به آیه بعدی برویم."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                if (burnedBannerVisible) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE63946).copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "اوه سوختی قهرمان! ❤️ دوباره تلاش کن؛ همین آیه $currentStage دوباره پخش شد!",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFCCD5),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .testTag("burn_retry_banner")
                        )
                    }
                }
                // Active Interactive Game Area
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        when (game.mechanic) {
                            GameMechanic.UNDERWATER_TREASURE,
                            GameMechanic.SMART_FISHING,
                            GameMechanic.ISLAND_DISCOVERY,
                            GameMechanic.COLLECT_STARS,
                            GameMechanic.HIDDEN_OBJECTS -> CollectAndExploreGame(
                                game = game,
                                stageSpec = stageSpec,
                                difficulty = difficulty,
                                retryCount = retryCount,
                                onMistake = onSoftMistakeSfx,
                                onBurned = handleStageBurned,
                                onStageWon = { stageGameWon = true }
                            )

                            GameMechanic.SPACE_MAZE,
                            GameMechanic.SPACE_CAVE_NAV,
                            GameMechanic.GUIDE_ROBOT,
                            GameMechanic.ALIEN_RESCUE,
                            GameMechanic.BUILD_OBSTACLE_PATH -> GridMazeNavigatorGame(
                                stageSpec = stageSpec,
                                difficulty = difficulty,
                                retryCount = retryCount,
                                onMistake = onSoftMistakeSfx,
                                onBurned = handleStageBurned,
                                onStageWon = { stageGameWon = true }
                            )

                            GameMechanic.QURAN_JIGSAW,
                            GameMechanic.SORT_ITEMS,
                            GameMechanic.BUILD_SPACE_BRIDGE,
                            GameMechanic.REPAIR_SPACESHIP,
                            GameMechanic.BUILD_SPACE_BASE,
                            GameMechanic.BUILD_ISLAND -> AssemblyAndOrderingGame(
                                game = game,
                                stageSpec = stageSpec,
                                difficulty = difficulty,
                                retryCount = retryCount,
                                onMistake = onSoftMistakeSfx,
                                onBurned = handleStageBurned,
                                onStageWon = { stageGameWon = true }
                            )

                            GameMechanic.VISUAL_MEMORY,
                            GameMechanic.CONNECT_PIECES,
                            GameMechanic.PLANET_GARDEN -> VisualMemoryPairsGame(
                                stageSpec = stageSpec,
                                difficulty = difficulty,
                                retryCount = retryCount,
                                onMistake = onSoftMistakeSfx,
                                onBurned = handleStageBurned,
                                onStageWon = { stageGameWon = true }
                            )

                            GameMechanic.CODE_DECODER,
                            GameMechanic.LOGIC_PUZZLE,
                            GameMechanic.SPOT_DIFFERENCES,
                            GameMechanic.UNKNOWN_PLANET_EXPLORE -> DecoderAndLogicGame(
                                game = game,
                                stageSpec = stageSpec,
                                difficulty = difficulty,
                                retryCount = retryCount,
                                onMistake = onSoftMistakeSfx,
                                onBurned = handleStageBurned,
                                onStageWon = { stageGameWon = true }
                            )

                            GameMechanic.SPACESHIP_RACE,
                            GameMechanic.DODGE_OBSTACLES,
                            GameMechanic.PRECISION_THROW,
                            GameMechanic.PRECISION_LANDING -> PilotSpeedSkillGame(
                                game = game,
                                stageSpec = stageSpec,
                                difficulty = difficulty,
                                retryCount = retryCount,
                                onMistake = onSoftMistakeSfx,
                                onBurned = handleStageBurned,
                                onStageWon = { stageGameWon = true }
                            )

                            GameMechanic.COLORING_STUDIO,
                            GameMechanic.DECORATE_SHIP,
                            GameMechanic.MOSAIC_BUILDER -> CreativeStudioAndMosaicGame(
                                game = game,
                                stageSpec = stageSpec,
                                onStageWon = { stageGameWon = true }
                            )
                        }
                    }
                }
            }

            NooriAssistantBanner(message = nooriMessage)
        }
    }
}
