package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.model.GameCategory
import com.example.core.model.GameDefinition
import com.example.core.model.GameGroup
import com.example.domain.GameLibraryRegistry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameLibraryScreen(
    activeMemorizationIds: Set<String>,
    gamesLockedByParent: Boolean,
    onToggleMemorizationGame: (Set<String>) -> Unit,
    onPlayGame: (gameId: String, surahNumber: Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedGroup by remember { mutableStateOf<GameGroup?>(null) }
    var selectedCategory by remember { mutableStateOf<GameCategory?>(null) }

    val filteredGames = remember(selectedGroup, selectedCategory) {
        GameLibraryRegistry.allGames.filter { game ->
            (selectedGroup == null || game.group == selectedGroup) &&
                (selectedCategory == null || game.category == selectedCategory)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("کتابخانه بزرگ بازی‌ها (${GameLibraryRegistry.allGames.size} بازی)") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_button")) {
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
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (gamesLockedByParent) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFFFD166))
                    } else {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = if (gamesLockedByParent) {
                            "انتخاب بازی‌های حفظ توسط والدین قفل شده است (${activeMemorizationIds.size} بازی فعال برای همه سوره‌ها)."
                        } else {
                            "بازی‌های تیک‌خورده در تمام ۳۸ سیاره فعال می‌شوند (حداقل ۲ بازی حفظ باید فعال بماند: اکنون ${activeMemorizationIds.size} بازی)."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("همه دسته‌ها") }
                )
                GameCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.labelFa) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedGroup == null,
                    onClick = { selectedGroup = null },
                    label = { Text("همه ژانرها") }
                )
                GameGroup.entries.forEach { grp ->
                    FilterChip(
                        selected = selectedGroup == grp,
                        onClick = { selectedGroup = if (selectedGroup == grp) null else grp },
                        label = { Text(grp.labelFa) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredGames, key = { it.id }) { game ->
                    val isActiveMem = game.id in activeMemorizationIds
                    GameCatalogCard(
                        game = game,
                        isSelectedForMemorization = isActiveMem,
                        canToggle = !gamesLockedByParent && game.category == GameCategory.MEMORIZATION &&
                            (!isActiveMem || activeMemorizationIds.size > 2),
                        onToggle = {
                            val next = activeMemorizationIds.toMutableSet()
                            if (isActiveMem) next.remove(game.id) else next.add(game.id)
                            onToggleMemorizationGame(next)
                        },
                        onQuickPlay = { onPlayGame(game.id, 112) } // Quick preview launch on Al-Ikhlas
                    )
                }
            }
        }
    }
}

@Composable
private fun GameCatalogCard(
    game: GameDefinition,
    isSelectedForMemorization: Boolean,
    canToggle: Boolean,
    onToggle: () -> Unit,
    onQuickPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onQuickPlay)
            .testTag("catalog_game_${game.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(game.titleFa, style = MaterialTheme.typography.titleMedium)
                Text(game.descriptionFa, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "${game.category.labelFa} • ${game.group.labelFa} • +${game.rewardPerStage} امتیاز",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            if (game.category == GameCategory.MEMORIZATION) {
                Checkbox(
                    checked = isSelectedForMemorization,
                    onCheckedChange = { if (canToggle) onToggle() },
                    enabled = canToggle,
                    modifier = Modifier.testTag("toggle_mem_game_${game.id}")
                )
            }
        }
    }
}
