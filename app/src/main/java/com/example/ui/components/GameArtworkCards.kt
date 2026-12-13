package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.GameDefinition
import com.example.core.model.GameMechanic

@Composable
fun CockpitGameVisualCard(
    game: GameDefinition,
    completedStages: Int,
    totalStages: Int,
    isCompleted: Boolean,
    surahPrimary: Color,
    surahAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = if (isCompleted) 2.5.dp else 1.5.dp,
                color = if (isCompleted) Color(0xFF10B981) else surahAccent.copy(alpha = 0.7f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .testTag("launch_game_${game.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131F48)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Illustrated Game Preview Scene
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    when (game.id) {
                        "underwater_treasure" -> {
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF0096C7), Color(0xFF023E8A), Color(0xFF03045E))))
                            // Light rays
                            drawLine(Color.White.copy(alpha = 0.14f), Offset(w * 0.25f, 0f), Offset(w * 0.45f, h), 22f)
                            drawLine(Color.White.copy(alpha = 0.10f), Offset(w * 0.65f, 0f), Offset(w * 0.78f, h), 18f)
                            // Cute yellow submarine
                            drawOval(Color(0xFFFFB703), Offset(w * 0.20f, h * 0.26f), Size(w * 0.34f, h * 0.28f))
                            drawRoundRect(Color(0xFFFB8500), Offset(w * 0.32f, h * 0.16f), Size(w * 0.10f, h * 0.12f), CornerRadius(6f, 6f))
                            drawCircle(Color(0xFF90E0EF), 9f, Offset(w * 0.36f, h * 0.40f))
                            // Glowing Treasure Chest + Pearl
                            drawRoundRect(Color(0xFF8D5524), Offset(w * 0.56f, h * 0.54f), Size(w * 0.28f, h * 0.30f), CornerRadius(8f, 8f))
                            drawRoundRect(Color(0xFFFFD166), Offset(w * 0.56f, h * 0.54f), Size(w * 0.28f, h * 0.09f), CornerRadius(4f, 4f))
                            drawCircle(Color(0xFFCAF0F8), 11f, Offset(w * 0.70f, h * 0.48f))
                            drawCircle(Color.White, 5f, Offset(w * 0.68f, h * 0.45f))
                        }

                        "smart_fishing" -> {
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF48CAE4), Color(0xFF0077B6), Color(0xFF023E8A))))
                            // Water surface waves
                            drawRect(Color(0xFF90E0EF).copy(alpha = 0.22f), Offset(0f, 0f), Size(w, h * 0.22f))
                            // Fishing hook line
                            drawLine(Color.White, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h * 0.44f), 4f)
                            drawArc(Color(0xFFFFD166), 0f, 200f, false, Offset(w * 0.46f, h * 0.40f), Size(22f, 22f), style = Stroke(5f))
                            // Golden Fish
                            drawOval(Color(0xFFFFB703), Offset(w * 0.22f, h * 0.50f), Size(w * 0.28f, h * 0.26f))
                            val tail = Path().apply {
                                moveTo(w * 0.24f, h * 0.63f)
                                lineTo(w * 0.11f, h * 0.49f)
                                lineTo(w * 0.11f, h * 0.77f)
                                close()
                            }
                            drawPath(tail, Color(0xFFFB8500))
                            drawCircle(Color(0xFF03045E), 4.5f, Offset(w * 0.43f, h * 0.60f))
                            // Pink Fish
                            drawOval(Color(0xFFFF6B9D), Offset(w * 0.60f, h * 0.62f), Size(w * 0.22f, h * 0.20f))
                            drawCircle(Color(0xFF03045E), 3.5f, Offset(w * 0.66f, h * 0.70f))
                        }

                        "space_maze" -> {
                            drawRect(Brush.linearGradient(listOf(Color(0xFF1A103D), Color(0xFF2B1E5C))))
                            val stroke = Stroke(width = 7f)
                            drawRoundRect(Color(0xFF4CC9F0), Offset(w * 0.12f, h * 0.14f), Size(w * 0.76f, h * 0.72f), CornerRadius(14f, 14f), style = stroke)
                            drawLine(Color(0xFF4CC9F0), Offset(w * 0.12f, h * 0.50f), Offset(w * 0.54f, h * 0.50f), 7f)
                            drawLine(Color(0xFF4CC9F0), Offset(w * 0.48f, h * 0.14f), Offset(w * 0.48f, h * 0.68f), 7f)
                            drawLine(Color(0xFF4CC9F0), Offset(w * 0.66f, h * 0.34f), Offset(w * 0.66f, h * 0.86f), 7f)
                            // Companion orb, Key, Enemy spark & Star Goal
                            drawCircle(Color(0xFF06D6A0), 13f, Offset(w * 0.28f, h * 0.31f))
                            drawCircle(Color(0xFFFF6B6B), 10f, Offset(w * 0.30f, h * 0.69f))
                            drawCircle(Color(0xFFFFD166), 15f, Offset(w * 0.77f, h * 0.66f))
                        }

                        "quran_jigsaw" -> {
                            drawRect(Brush.linearGradient(listOf(surahPrimary.copy(alpha = 0.55f), Color(0xFF142152))))
                            val tileColors = listOf(Color(0xFFFFD166), Color(0xFF4CC9F0), Color(0xFF10B981), Color(0xFFE56B9F))
                            for (i in 0..3) {
                                val x = w * 0.18f + (i % 2) * (w * 0.34f)
                                val y = h * 0.14f + (i / 2) * (h * 0.38f)
                                drawRoundRect(tileColors[i], Offset(x, y), Size(w * 0.29f, h * 0.32f), CornerRadius(12f, 12f))
                                drawCircle(Color.White.copy(alpha = 0.45f), 8f, Offset(x + w * 0.145f, y + h * 0.16f))
                            }
                        }

                        "repair_spaceship" -> {
                            drawRect(Brush.verticalGradient(listOf(Color(0xFF101D42), Color(0xFF1E326E))))
                            // Blueprint grid lines
                            drawLine(Color(0xFF4CC9F0).copy(alpha = 0.25f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2f)
                            drawLine(Color(0xFF4CC9F0).copy(alpha = 0.25f), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), 2f)
                            // Disconnected Wing & Rocket Core
                            val hull = Path().apply {
                                moveTo(w * 0.45f, h * 0.16f)
                                lineTo(w * 0.56f, h * 0.68f)
                                lineTo(w * 0.34f, h * 0.68f)
                                close()
                            }
                            drawPath(hull, Color(0xFFFFD166))
                            drawCircle(Color(0xFF4CC9F0), 10f, Offset(w * 0.45f, h * 0.46f))
                            drawRoundRect(Color(0xFF10B981), Offset(w * 0.66f, h * 0.42f), Size(w * 0.18f, h * 0.24f), CornerRadius(8f, 8f))
                            drawCircle(Color(0xFFFF6B6B), 9f, Offset(w * 0.24f, h * 0.52f))
                        }

                        else -> when (game.mechanic) {
                            GameMechanic.UNDERWATER_TREASURE,
                            GameMechanic.SMART_FISHING,
                            GameMechanic.ISLAND_DISCOVERY,
                            GameMechanic.COLLECT_STARS,
                            GameMechanic.HIDDEN_OBJECTS -> {
                                drawRect(Brush.verticalGradient(listOf(Color(0xFF0E2954), surahPrimary.copy(alpha = 0.55f))))
                                drawCircle(Color(0xFFFFD166), 16f, Offset(w * 0.28f, h * 0.42f))
                                drawCircle(Color(0xFF4CC9F0), 13f, Offset(w * 0.68f, h * 0.34f))
                                drawCircle(Color(0xFF10B981), 14f, Offset(w * 0.50f, h * 0.68f))
                            }

                            GameMechanic.SPACE_MAZE,
                            GameMechanic.SPACE_CAVE_NAV,
                            GameMechanic.GUIDE_ROBOT,
                            GameMechanic.ALIEN_RESCUE,
                            GameMechanic.BUILD_OBSTACLE_PATH -> {
                                drawRect(Brush.linearGradient(listOf(Color(0xFF1A103D), Color(0xFF2B1E5C))))
                                drawRoundRect(Color(0xFF4CC9F0), Offset(w * 0.15f, h * 0.16f), Size(w * 0.70f, h * 0.68f), CornerRadius(14f, 14f), style = Stroke(6f))
                                drawCircle(Color(0xFF06D6A0), 14f, Offset(w * 0.30f, h * 0.36f))
                                drawCircle(Color(0xFFFFD166), 16f, Offset(w * 0.70f, h * 0.66f))
                            }

                            else -> {
                                drawRect(Brush.verticalGradient(listOf(Color(0xFF0A1433), surahPrimary.copy(alpha = 0.45f))))
                                drawCircle(Color.White, 3f, Offset(w * 0.15f, h * 0.22f))
                                drawCircle(Color(0xFFFFD166), 5f, Offset(w * 0.82f, h * 0.26f))
                                val rocket = Path().apply {
                                    moveTo(w * 0.5f, h * 0.14f)
                                    lineTo(w * 0.62f, h * 0.66f)
                                    lineTo(w * 0.38f, h * 0.66f)
                                    close()
                                }
                                drawPath(rocket, surahAccent)
                                drawCircle(Color(0xFF4CC9F0), 10f, Offset(w * 0.5f, h * 0.45f))
                                drawOval(Color(0xFFFF6B6B), Offset(w * 0.44f, h * 0.66f), Size(w * 0.12f, h * 0.22f))
                            }
                        }
                    }
                }

                // Play badge overlay
                Surface(
                    color = if (isCompleted) Color(0xFF10B981) else surahAccent,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                            contentDescription = "شروع بازی",
                            tint = Color(0xFF061024),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = game.titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = if (isCompleted) "کامل شده ✓" else "مرحله $completedStages از $totalStages",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCompleted) Color(0xFF10B981) else surahAccent
                )
            }
        }
    }
}
