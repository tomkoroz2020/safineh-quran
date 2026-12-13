package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.DifficultyLevel
import com.example.core.model.GameDefinition
import com.example.core.model.SurahStageSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DecoderAndLogicGame(
    game: GameDefinition,
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    if (game.id == "spot_differences" || game.id == "unknown_planet") {
        SpotDifferencesCanvasGame(game, stageSpec, difficulty, retryCount, onMistake, onBurned, onStageWon)
        return
    }

    val rnd = remember(stageSpec.seed, retryCount) { Random(stageSpec.seed + retryCount * 41) }
    val maxHearts = 2
    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    val step = when (difficulty) {
        DifficultyLevel.AGE_3_5 -> 1
        DifficultyLevel.AGE_6_9 -> 2
        DifficultyLevel.AGE_10_14 -> 3 + (stageSpec.ayahNumber % 3)
    }
    val start = 2 + (stageSpec.ayahNumber % 5)
    val seq = listOf(start, start + step, start + step * 2)
    val answer = start + step * 3
    val options = remember(stageSpec.seed, retryCount) {
        listOf(answer, answer + 1, (answer - 2).coerceAtLeast(1), answer + step + 1)
            .distinct()
            .shuffled(rnd)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = "رمز صندوق ستاره‌ای ${stageSpec.biomeLabelFa}"
        )
        Text(
            text = "الگوی عددی زیر را حدس بزن و کد درست را وارد کن (اشتباه جان کم می‌کند!):",
            style = MaterialTheme.typography.bodyLarge
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF142152)),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                seq.forEach { n ->
                    Text("$n", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF4CC9F0), fontWeight = FontWeight.Bold)
                }
                Text("؟", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFFFD166), fontWeight = FontWeight.Bold)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { idx, opt ->
                Button(
                    onClick = {
                        if (ended) return@Button
                        if (opt == answer) {
                            ended = true
                            onStageWon()
                        } else {
                            hearts--
                            if (hearts <= 0) {
                                ended = true
                                onBurned()
                            } else {
                                onMistake()
                            }
                        }
                    },
                    enabled = !ended,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("logic_option_$idx")
                ) {
                    Text("$opt", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun SpotDifferencesCanvasGame(
    game: GameDefinition,
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    val maxHearts = 3
    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    val foundDiffs = remember(stageSpec.seed, retryCount) { mutableStateListOf<Int>() }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    // 3 normalized hotspot centers in the bottom scene
    val diffTargets = remember {
        listOf(
            Offset(0.22f, 0.35f), // Top-left planet/star diff
            Offset(0.54f, 0.62f), // Center rocket window / crystal diff
            Offset(0.82f, 0.38f)  // Right moon / ring diff
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = "${game.titleFa}: ${foundDiffs.size} از 3"
        )
        Text("دو تصویر را مقایسه کن و ۳ تفاوت را روی تصویر پایینی لمس کن:", style = MaterialTheme.typography.bodyMedium)

        // Top Reference Scene
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0A1433))
        ) {
            drawSpaceDiffScene(isModified = false, found = emptyList(), pCol = Color(stageSpec.primaryHex))
        }

        // Bottom Interactive Scene
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, Color(0xFF4CC9F0).copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .background(Color(0xFF0E1B47))
                .pointerInput(stageSpec.seed, retryCount) {
                    detectTapGestures { offset ->
                        if (ended || size.width == 0 || size.height == 0) return@detectTapGestures
                        val nx = offset.x / size.width
                        val ny = offset.y / size.height
                        val hitIdx = diffTargets.indexOfFirst { t -> hypot(nx - t.x, ny - t.y) < 0.16f }
                        if (hitIdx >= 0 && hitIdx !in foundDiffs) {
                            foundDiffs.add(hitIdx)
                            if (foundDiffs.size >= diffTargets.size) {
                                ended = true
                                onStageWon()
                            }
                        } else if (hitIdx < 0) {
                            hearts--
                            if (hearts <= 0) {
                                ended = true
                                onBurned()
                            } else {
                                onMistake()
                            }
                        }
                    }
                }
                .testTag("spot_diff_canvas")
        ) {
            drawSpaceDiffScene(isModified = true, found = foundDiffs, pCol = Color(stageSpec.primaryHex))
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpaceDiffScene(
    isModified: Boolean,
    found: List<Int>,
    pCol: Color
) {
    val w = size.width
    val h = size.height
    // Left Planet (Diff 0: color/extra ring)
    drawCircle(if (isModified) Color(0xFFFF6B9D) else Color(0xFF4CC9F0), 26f, Offset(w * 0.22f, h * 0.35f))
    if (isModified) {
        drawCircle(Color.White.copy(alpha = 0.7f), 34f, Offset(w * 0.22f, h * 0.35f), style = Stroke(3f))
    }
    // Center Spaceship (Diff 1: missing/golden crystal dome)
    drawRoundRect(pCol, Offset(w * 0.44f, h * 0.48f), Size(w * 0.20f, h * 0.28f), CornerRadius(14f, 14f))
    drawCircle(if (isModified) Color(0xFFFFD166) else Color(0xFF10B981), 12f, Offset(w * 0.54f, h * 0.62f))
    // Right Crescent Moon (Diff 2: flipped / extra star)
    drawCircle(Color(0xFFFFD166), 22f, Offset(w * 0.82f, h * 0.38f))
    if (!isModified) {
        drawCircle(Color(0xFF0A1433), 17f, Offset(w * 0.85f, h * 0.34f))
    }

    // Highlight rings for found differences
    val centers = listOf(Offset(w * 0.22f, h * 0.35f), Offset(w * 0.54f, h * 0.62f), Offset(w * 0.82f, h * 0.38f))
    found.forEach { idx ->
        drawCircle(Color(0xFF10B981), 36f, centers[idx], style = Stroke(5f))
    }
}

private data class FallingSpaceObject(
    var x: Float,
    var y: Float,
    var vy: Float,
    val isMeteor: Boolean,
    var active: Boolean = true
)

/**
 * Real-time 60fps Canvas Space Highway / Dodger!
 * Drag smoothly to pilot Safineh Noor, collect Golden Stars and dodge falling Meteorites!
 */
@Composable
fun PilotSpeedSkillGame(
    game: GameDefinition,
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    val targetStars = when (difficulty) {
        DifficultyLevel.AGE_3_5 -> 4
        DifficultyLevel.AGE_6_9 -> 5
        DifficultyLevel.AGE_10_14 -> 7
    }
    val maxHearts = if (difficulty == DifficultyLevel.AGE_3_5) 3 else 2
    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    var collectedStars by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }
    var shipX by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0.5f) }
    var targetX by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0.5f) }
    var invulnSec by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0f) }
    var frameCount by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    val objects = remember(stageSpec.seed, retryCount) {
        val rnd = Random(stageSpec.seed + retryCount * 101)
        val baseSpeed = when (difficulty) {
            DifficultyLevel.AGE_3_5 -> 0.25f
            DifficultyLevel.AGE_6_9 -> 0.34f
            DifficultyLevel.AGE_10_14 -> 0.43f
        }
        mutableStateListOf<FallingSpaceObject>().apply {
            repeat(5) { idx ->
                add(
                    FallingSpaceObject(
                        x = 0.12f + rnd.nextFloat() * 0.76f,
                        y = -0.15f - idx * 0.26f,
                        vy = baseSpeed + rnd.nextFloat() * 0.12f,
                        isMeteor = idx % 2 == 1
                    )
                )
            }
        }
    }

    LaunchedEffect(stageSpec.seed, retryCount) {
        var lastNs = 0L
        val rnd = Random(stageSpec.seed + retryCount * 303)
        while (!ended) {
            withFrameNanos { now ->
                if (lastNs == 0L) {
                    lastNs = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = now

                shipX += (targetX - shipX) * (dt * 14f).coerceAtMost(1f)
                shipX = shipX.coerceIn(0.09f, 0.91f)
                if (invulnSec > 0f) invulnSec = (invulnSec - dt).coerceAtLeast(0f)

                for (i in objects.indices) {
                    val o = objects[i]
                    o.y += o.vy * dt
                    if (o.y > 1.08f) {
                        o.y = -0.12f
                        o.x = 0.10f + rnd.nextFloat() * 0.80f
                        o.active = true
                    }
                    if (o.active && hypot(o.x - shipX, o.y - 0.84f) < 0.095f) {
                        o.active = false
                        o.y = -0.25f
                        o.x = 0.10f + rnd.nextFloat() * 0.80f
                        o.active = true
                        if (!o.isMeteor) {
                            collectedStars++
                            if (collectedStars >= targetStars) {
                                ended = true
                                onStageWon()
                            }
                        } else if (invulnSec <= 0f) {
                            hearts--
                            invulnSec = 1.15f
                            if (hearts <= 0) {
                                ended = true
                                onBurned()
                            } else {
                                onMistake()
                            }
                        }
                    }
                }
                frameCount++
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = "${game.titleFa}: $collectedStars از $targetStars ستاره"
        )
        LinearProgressIndicator(
            progress = { (collectedStars.toFloat() / targetStars).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
        Text("سفینه را به چپ و راست بکش، ستاره‌ها را بگیر و از شهاب‌های آتشین فرار کن!", style = MaterialTheme.typography.bodyMedium)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(2.dp, Color(stageSpec.accentHex).copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF060B22), Color(0xFF13204B))))
                .pointerInput(stageSpec.seed, retryCount) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (size.width > 0) targetX = (change.position.x / size.width).coerceIn(0.09f, 0.91f)
                    }
                }
                .pointerInput(stageSpec.seed, retryCount, "tap") {
                    detectTapGestures { offset ->
                        if (size.width > 0) targetX = (offset.x / size.width).coerceIn(0.09f, 0.91f)
                    }
                }
                .testTag("space_runner_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Scrolling star speed lines
                for (s in 0..14) {
                    val sx = ((s * 83 + stageSpec.ayahNumber * 19) % 100) / 100f * w
                    val sy = ((s * 61 + frameCount * 4) % 100) / 100f * h
                    drawLine(Color.White.copy(alpha = 0.25f), Offset(sx, sy), Offset(sx, sy + 14f), 2f)
                }

                objects.forEach { o ->
                    if (!o.active) return@forEach
                    val cx = o.x * w
                    val cy = o.y * h
                    if (o.isMeteor) {
                        drawCircle(Color(0xFFFF4D6D).copy(alpha = 0.35f), 28f, Offset(cx, cy))
                        drawCircle(Color(0xFFE63946), 20f, Offset(cx, cy))
                        drawCircle(Color(0xFFFFB703), 10f, Offset(cx - 4f, cy - 4f))
                    } else {
                        val path = Path()
                        for (i in 0 until 10) {
                            val r = if (i % 2 == 0) 22f else 10f
                            val ang = (-90.0 + i * 36.0) * PI / 180.0
                            val px = cx + (cos(ang) * r).toFloat()
                            val py = cy + (sin(ang) * r).toFloat()
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        path.close()
                        drawPath(path, Color(0xFFFFD166))
                    }
                }

                val showShip = invulnSec <= 0f || (frameCount / 4) % 2 == 0
                if (showShip) {
                    val sx = shipX * w
                    val sy = h * 0.84f
                    drawOval(Color(0xFF4CC9F0).copy(alpha = 0.55f), Offset(sx - 10f, sy + 20f), Size(20f, 26f))
                    val shipPath = Path().apply {
                        moveTo(sx, sy - 30f)
                        lineTo(sx + 26f, sy + 22f)
                        lineTo(sx - 26f, sy + 22f)
                        close()
                    }
                    drawPath(shipPath, Color(stageSpec.accentHex))
                    drawCircle(Color(0xFF4CC9F0), 9f, Offset(sx, sy + 2f))
                }
            }
        }
    }
}

/**
 * Interactive Vector Mandala / Rocket Coloring Studio
 */
@Composable
fun CreativeStudioAndMosaicGame(
    game: GameDefinition,
    stageSpec: SurahStageSpec,
    onStageWon: () -> Unit
) {
    val palette = listOf(
        Color(0xFF00B4D8),
        Color(0xFFFFD166),
        Color(0xFF10B981),
        Color(0xFFE56B9F),
        Color(0xFF9D4EDD)
    )
    var selectedColorIdx by remember { mutableIntStateOf(0) }
    val regionColors = remember(stageSpec.seed) { mutableStateListOf(-1, -1, -1, -1, -1, -1) }
    val filledCount = regionColors.count { it >= 0 }

    val centersNorm = remember {
        listOf(
            Offset(0.50f, 0.22f),
            Offset(0.24f, 0.42f),
            Offset(0.76f, 0.42f),
            Offset(0.24f, 0.72f),
            Offset(0.76f, 0.72f),
            Offset(0.50f, 0.54f)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${game.titleFa}: رنگ را انتخاب کن و بخش‌های طرح فضایی را لمس کن ($filledCount/6):",
            style = MaterialTheme.typography.bodyLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            palette.forEachIndexed { idx, color ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(if (selectedColorIdx == idx) 3.dp else 1.dp, Color.White, CircleShape)
                        .clickable { selectedColorIdx = idx }
                        .testTag("palette_color_$idx")
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0B1437))
                .border(1.5.dp, Color(stageSpec.accentHex).copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .pointerInput(stageSpec.seed) {
                    detectTapGestures { offset ->
                        if (size.width == 0 || size.height == 0) return@detectTapGestures
                        val nx = offset.x / size.width
                        val ny = offset.y / size.height
                        val nearestIdx = centersNorm.indices.minByOrNull { i ->
                            hypot(nx - centersNorm[i].x, ny - centersNorm[i].y)
                        }
                        if (nearestIdx != null) {
                            regionColors[nearestIdx] = selectedColorIdx
                        }
                    }
                }
                .testTag("creative_canvas")
        ) {
            val w = size.width
            val h = size.height
            centersNorm.forEachIndexed { i, c ->
                val col = if (regionColors[i] >= 0) palette[regionColors[i]] else Color(0xFF1F3066)
                val cx = c.x * w
                val cy = c.y * h
                if (i == 5) {
                    drawCircle(col, 42f, Offset(cx, cy))
                    drawCircle(Color.White, 42f, Offset(cx, cy), style = Stroke(3f))
                } else {
                    drawRoundRect(col, Offset(cx - 46f, cy - 28f), Size(92f, 56f), CornerRadius(18f, 18f))
                    drawRoundRect(Color.White.copy(alpha = 0.6f), Offset(cx - 46f, cy - 28f), Size(92f, 56f), CornerRadius(18f, 18f), style = Stroke(2.5f))
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { for (i in regionColors.indices) regionColors[i] = -1 },
                modifier = Modifier.weight(1f)
            ) {
                Text("پاک کردن")
            }
            Button(
                onClick = onStageWon,
                enabled = filledCount >= 4,
                modifier = Modifier
                    .weight(2f)
                    .testTag("creative_finish_button")
            ) {
                Text("ثبت اثر هنری (${filledCount}/6)")
            }
        }
    }
}
