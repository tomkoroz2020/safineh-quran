package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.model.PlanetStatus
import com.example.core.model.Surah
import com.example.core.model.SurahProgressSummary
import com.example.ui.components.draw3DPlanet
import com.example.ui.theme.QuranArabicFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalaxyMapScreen(
    surahs: List<Surah>,
    progressMap: Map<Int, SurahProgressSummary>,
    onBack: () -> Unit,
    onSelectSurah: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<PlanetStatus?>(null) }

    val filtered = remember(surahs, progressMap, searchQuery, selectedFilter) {
        surahs.filter { surah ->
            val status = progressMap[surah.number]?.planetStatus ?: PlanetStatus.NOT_STARTED
            val matchesFilter = selectedFilter == null || status == selectedFilter
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                surah.persianName.contains(q) ||
                surah.arabicName.contains(q) ||
                surah.planetTitle.contains(q) ||
                surah.number.toString() == q
            matchesFilter && matchesQuery
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("نقشه کهکشانی (۳۸ سیاره قرآنی)") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("galaxy_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "همه ۳۸ سوره از ابتدا باز هستند! هر سیاره‌ای را دوست داری انتخاب کن.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("جست‌وجوی نام سوره یا شماره (مثلاً: اخلاص، ناس، ۱۱۲)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("galaxy_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("همه (${surahs.size})") }
                )
                PlanetStatus.entries.forEach { status ->
                    val count = surahs.count { (progressMap[it.number]?.planetStatus ?: PlanetStatus.NOT_STARTED) == status }
                    FilterChip(
                        selected = selectedFilter == status,
                        onClick = { selectedFilter = if (selectedFilter == status) null else status },
                        label = { Text("${status.labelFa} ($count)") }
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.number }) { surah ->
                    val summary = progressMap[surah.number] ?: SurahProgressSummary(surah.number)
                    SurahPlanetCard(
                        surah = surah,
                        summary = summary,
                        onClick = { onSelectSurah(surah.number) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahPlanetCard(
    surah: Surah,
    summary: SurahProgressSummary,
    onClick: () -> Unit
) {
    val primaryColor = remember(surah.primaryColorHex) { parseHex(surah.primaryColorHex, Color(0xFF00B4D8)) }
    val accentColor = remember(surah.accentColorHex) { parseHex(surah.accentColorHex, Color(0xFFFFD166)) }

    val statusColor = when (summary.planetStatus) {
        PlanetStatus.NOT_STARTED -> Color(0xFF64748B)
        PlanetStatus.LEARNING -> Color(0xFF38BDF8)
        PlanetStatus.GAMES_IN_PROGRESS -> Color(0xFFF59E0B)
        PlanetStatus.ACTIVE_GAMES_COMPLETED -> Color(0xFFA855F7)
        PlanetStatus.QUIZ_PASSED -> Color(0xFF06D6A0)
        PlanetStatus.MEMORIZATION_VERIFIED -> Color(0xFFFFD166)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("planet_card_${surah.number}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    draw3DPlanet(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension * 0.30f,
                        primary = primaryColor,
                        accent = accentColor,
                        orbitAngle = (surah.number % 6) * 0.8f
                    )
                }
            }
            Text(
                text = "سوره ${surah.persianName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = surah.arabicName,
                fontFamily = QuranArabicFontFamily,
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${surah.planetTitle} • ${surah.ayahCount} آیه",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Surface(
                color = statusColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = summary.planetStatus.labelFa,
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

fun parseHex(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}
