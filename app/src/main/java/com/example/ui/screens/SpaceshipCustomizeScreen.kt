package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.core.model.ChildProfile
import com.example.core.model.UpgradeCategory
import com.example.domain.SpaceshipCatalog
import com.example.ui.components.Space3DViewport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceshipCustomizeScreen(
    profile: ChildProfile,
    unlockedUpgradeIds: Set<String>,
    onPurchaseOrEquip: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(UpgradeCategory.BODY_COLOR) }
    val items = remember(selectedCategory) {
        SpaceshipCatalog.allItems.filter { it.category == selectedCategory }
    }

    val equippedIds = setOf(
        profile.spaceshipConfig.bodyColorId,
        profile.spaceshipConfig.wingStyleId,
        profile.spaceshipConfig.engineStyleId,
        profile.spaceshipConfig.lightStyleId,
        profile.spaceshipConfig.interiorDecorId,
        profile.spaceshipConfig.robotSkinId,
        profile.spaceshipConfig.flagStyleId,
        profile.spaceshipConfig.badgeStyleId
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("شخصی‌سازی سفینه نور") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("customize_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFF2B2106),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD166), modifier = Modifier.size(18.dp))
                            Text("${profile.points}", color = Color(0xFFFFD166))
                        }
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Space3DViewport(
                    shipConfig = profile.spaceshipConfig,
                    planetPrimaryColor = MaterialTheme.colorScheme.primary,
                    planetAccentColor = MaterialTheme.colorScheme.tertiary,
                    showPlanet = false
                )
            }

            Text(
                text = "همه ارتقاها با امتیاز شفاف و بدون شانس تصادفی باز می‌شوند!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UpgradeCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.labelFa) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    val unlocked = item.id in unlockedUpgradeIds
                    val equipped = item.id in equippedIds
                    Card(
                        shape = RoundedCornerShape(18.dp),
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
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.colorHex))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.titleFa, style = MaterialTheme.typography.titleMedium)
                                Text(item.descriptionFa, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            when {
                                equipped -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981))
                                        Text("نصب‌شده", color = Color(0xFF10B981))
                                    }
                                }
                                unlocked -> {
                                    OutlinedButton(
                                        onClick = { onPurchaseOrEquip(item.id) },
                                        modifier = Modifier.testTag("equip_${item.id}")
                                    ) {
                                        Text("نصب")
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onPurchaseOrEquip(item.id) },
                                        enabled = profile.points >= item.costPoints,
                                        modifier = Modifier.testTag("buy_${item.id}")
                                    ) {
                                        Text("${item.costPoints} ⭐")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
