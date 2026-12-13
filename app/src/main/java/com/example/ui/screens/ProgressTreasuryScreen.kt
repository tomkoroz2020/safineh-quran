package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.PlanetStatus
import com.example.domain.GameLibraryRegistry
import com.example.ui.SafinehUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressTreasuryScreen(
    state: SafinehUiState,
    onBack: () -> Unit
) {
    val profile = state.activeProfile ?: return
    val startedSurahs = state.surahProgress.values.count { it.planetStatus != PlanetStatus.NOT_STARTED }
    val gameCompletedSurahs = state.surahProgress.values.count { it.activeGamesCompleted }
    val completedGamesTotal = state.gameProgressList.count { it.isCompleted }
    val passedQuizzes = state.quizAttempts.count { it.passed }
    val verifiedSurahs = state.surahProgress.values.count { it.memorizationVerified }
    val minutesSpent = (profile.totalUsageSeconds / 60L).coerceAtLeast(0L)

    val latestSurah = state.surahProgress.values.maxByOrNull { it.currentAyahNumber }
    val latestSurahName = latestSurah?.let { sp ->
        val sName = state.surahs.find { it.number == sp.surahNumber }?.persianName ?: ""
        "سوره $sName (آیه ${sp.currentAyahNumber})"
    } ?: "هنوز مرحله‌ای ثبت نشده"

    val favGameCounts = state.gameProgressList
        .groupBy { it.gameId }
        .mapValues { (_, list) -> list.sumOf { it.completedStagesCount } }
        .entries
        .sortedByDescending { it.value }
        .take(3)
        .mapNotNull { GameLibraryRegistry.findById(it.key)?.titleFa }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("گنجینه و کارنامه فضایی ${profile.name}") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("progress_back_button")) {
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard("امتیاز گنجینه", "${profile.points} ⭐", Color(0xFFFFD166), Modifier.weight(1f))
                StatMetricCard("سیاره‌های کشف‌شده", "$startedSurahs از ۳۸", Color(0xFF4CC9F0), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard("سوره‌های بازی‌کامل", "$gameCompletedSurahs سوره", Color(0xFFA855F7), Modifier.weight(1f))
                StatMetricCard("بازی‌های تکمیل‌شده", "$completedGamesTotal بازی", Color(0xFF38BDF8), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard("آزمون‌های موفق", "$passedQuizzes آزمون", Color(0xFF10B981), Modifier.weight(1f))
                StatMetricCard("حفظ تأییدشده", "$verifiedSurahs سوره", Color(0xFFFBBF24), Modifier.weight(1f))
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("خلاصه سفر یادگیری", style = MaterialTheme.typography.titleMedium)
                    Text("زمان صرف‌شده برای یادگیری: $minutesSpent دقیقه", style = MaterialTheme.typography.bodyLarge)
                    Text("آخرین مرحله انجام‌شده: $latestSurahName", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "بازی‌های محبوب: ${if (favGameCounts.isEmpty()) "به زودی با بازی کردن مشخص می‌شود" else favGameCounts.joinToString(" • ")}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}
