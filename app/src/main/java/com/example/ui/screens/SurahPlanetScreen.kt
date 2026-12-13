package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlayerState
import com.example.audio.QuranPlaybackStatus
import com.example.core.model.Surah
import com.example.core.model.SurahProgressSummary
import com.example.data.local.GameStageProgressEntity
import com.example.domain.GameLibraryRegistry
import com.example.ui.components.CockpitGameVisualCard
import com.example.ui.components.draw3DPlanet
import com.example.ui.theme.QuranArabicFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahPlanetScreen(
    surah: Surah,
    summary: SurahProgressSummary,
    activeMemorizationGameIds: Set<String>,
    gameProgressList: List<GameStageProgressEntity>,
    audioState: AudioPlayerState,
    onBack: () -> Unit,
    onStartGame: (gameId: String) -> Unit,
    onStartStandardQuiz: () -> Unit,
    onStartFastPassQuiz: () -> Unit,
    onStartRecitationAssessment: () -> Unit,
    onPlaySurahAudio: (Int) -> Unit,
    onToggleAudioPause: () -> Unit,
    onRepeatAudio: () -> Unit
) {
    val activeGames = remember(activeMemorizationGameIds) {
        GameLibraryRegistry.allGames.filter { it.id in activeMemorizationGameIds }
    }
    val recreationalGames = remember { GameLibraryRegistry.recreationalGames.take(4) }
    val completedActiveCount = activeGames.count { game ->
        gameProgressList.any { it.surahNumber == surah.number && it.gameId == game.id && it.isCompleted } ||
            game.id in summary.completedAllGameIds
    }
    val canFastPass = completedActiveCount >= 2

    val pColor = remember(surah.primaryColorHex) { parseHex(surah.primaryColorHex, Color(0xFF00B4D8)) }
    val aColor = remember(surah.accentColorHex) { parseHex(surah.accentColorHex, Color(0xFFFFD166)) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("کابین سفینه سوره ${surah.persianName}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("surah_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A122E), Color(0xFF070C20))))
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cockpit Window Looking at the 3D Surah Planet
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF13204A))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.size(92.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                draw3DPlanet(
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.minDimension * 0.35f,
                                    primary = pColor,
                                    accent = aColor,
                                    orbitAngle = 0.7f
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = surah.arabicName,
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 26.sp,
                                color = aColor
                            )
                            Text(
                                text = "${surah.planetTitle} • ${surah.ayahCount} آیه",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "روی تصویر هر بازی بزن تا مستقیم وارد بازی شوی!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF4CC9F0)
                            )
                        }
                    }
                }
            }

            // Visual Illustrated Grid of the 5 Active Memorization Games Inside the Spaceship
            item {
                Text(
                    text = "بازی‌های داخل سفینه (${surah.ayahCount} مرحله هماهنگ با آیات)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            items(activeGames.chunked(2)) { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGames.forEach { game ->
                        val gp = gameProgressList.find { it.surahNumber == surah.number && it.gameId == game.id }
                        CockpitGameVisualCard(
                            game = game,
                            completedStages = gp?.completedStagesCount ?: 0,
                            totalStages = surah.ayahCount,
                            isCompleted = gp?.isCompleted == true,
                            surahPrimary = pColor,
                            surahAccent = aColor,
                            onClick = { onStartGame(game.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowGames.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Fast-Pass & Quizzes
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2754))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("آزمون و عبور سریع", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFFD166))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onStartFastPassQuiz,
                                enabled = canFastPass,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD166), contentColor = Color(0xFF1A1100)),
                                modifier = Modifier.weight(1f).testTag("fast_pass_button")
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null)
                                Spacer(Modifier.size(4.dp))
                                Text("عبور سریع ($completedActiveCount/2)")
                            }
                            Button(
                                onClick = onStartStandardQuiz,
                                modifier = Modifier.weight(1f).testTag("surah_quiz_button")
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null)
                                Spacer(Modifier.size(4.dp))
                                Text("آزمون سوره")
                            }
                        }
                        OutlinedButton(
                            onClick = onStartRecitationAssessment,
                            modifier = Modifier.fillMaxWidth().testTag("recite_assessment_button")
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text("ارزیابی تلاوت از حفظ (تأیید حفظ واقعی)")
                        }
                    }
                }
            }

            // Three Distinct Status Pillars
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPillRow("۱. بازی‌های فعال", if (summary.activeGamesCompleted) "تکمیل‌شده" else "$completedActiveCount/${activeGames.size}", summary.activeGamesCompleted)
                        StatusPillRow("۲. آزمون حفظ", if (summary.quizPassed) "قبول‌شده" else "در انتظار", summary.quizPassed)
                        StatusPillRow("۳. حفظ واقعی", if (summary.memorizationVerified) "تأییدشده" else "تأییدنشده", summary.memorizationVerified)
                    }
                }
            }

            // Audio Preview Bar (Hananeh Khalafi)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFF4CC9F0))
                            Text("تلاوت حنانه خلفی (آیه ${summary.currentAyahNumber})", style = MaterialTheme.typography.titleMedium)
                        }
                        Row {
                            IconButton(onClick = { onPlaySurahAudio(summary.currentAyahNumber) }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "پخش آیه")
                            }
                            if (audioState.playbackStatus == QuranPlaybackStatus.PLAYING || audioState.playbackStatus == QuranPlaybackStatus.PAUSED) {
                                IconButton(onClick = onToggleAudioPause) {
                                    Icon(if (audioState.playbackStatus == QuranPlaybackStatus.PLAYING) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "توقف")
                                }
                                IconButton(onClick = onRepeatAudio) {
                                    Icon(Icons.Rounded.Replay, contentDescription = "تکرار")
                                }
                            }
                        }
                    }
                }
            }

            // Recreational Visual Cards
            item {
                Text("بازی‌های تفریحی سیاره", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
            items(recreationalGames.chunked(2)) { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGames.forEach { game ->
                        CockpitGameVisualCard(
                            game = game,
                            completedStages = 0,
                            totalStages = 1,
                            isCompleted = game.id in summary.completedAllGameIds,
                            surahPrimary = pColor,
                            surahAccent = aColor,
                            onClick = { onStartGame(game.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowGames.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            // Complete Authentic Ayahs
            item {
                Text("متن کامل آیات سوره ${surah.persianName}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                if (!surah.bismillah.isNullOrBlank()) {
                    Text(
                        text = surah.bismillah,
                        fontFamily = QuranArabicFontFamily,
                        fontSize = 22.sp,
                        color = Color(0xFFFFD166),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                }
            }

            items(surah.ayahs, key = { "ayah_${it.numberInSurah}" }) { ayah ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = pColor.copy(alpha = 0.24f), shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "${ayah.numberInSurah}",
                                style = MaterialTheme.typography.labelLarge,
                                color = aColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = ayah.textUthmani,
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPillRow(label: String, valueText: String, done: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (done) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
            Text(valueText, style = MaterialTheme.typography.bodyMedium, color = if (done) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
