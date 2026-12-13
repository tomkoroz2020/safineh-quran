package com.example.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.model.DifficultyLevel
import com.example.core.model.GameDefinition
import com.example.core.model.SurahStageSpec
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
internal fun GameHeartsHud(
    hearts: Int,
    maxHearts: Int,
    statusText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = statusText,
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFFFFD166),
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(maxHearts) { idx ->
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "جان",
                    tint = if (idx < hearts) Color(0xFFFF5A79) else Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private data class ArcadeEntity(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val isHazard: Boolean,
    var active: Boolean = true,
    val colorIndex: Int = 0
)

/**
 * Real-time 60fps 2D Canvas Arcade Game for Underwater Treasure, Smart Fishing, Collect Stars,
 * Island Discovery & Hidden Objects. Drag or tap anywhere to steer and dodge hazards!
 */
@Composable
fun CollectAndExploreGame(
    game: GameDefinition,
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    val targetGoal = when (difficulty) {
        DifficultyLevel.AGE_3_5 -> 4
        DifficultyLevel.AGE_6_9 -> 5
        DifficultyLevel.AGE_10_14 -> 6
    }
    val maxHearts = if (difficulty == DifficultyLevel.AGE_3_5) 3 else 2
    val hazardCount = when (difficulty) {
        DifficultyLevel.AGE_3_5 -> 2
        DifficultyLevel.AGE_6_9 -> 3
        DifficultyLevel.AGE_10_14 -> 4
    }

    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    var collected by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }
    var playerX by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0.5f) }
    var playerY by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0.75f) }
    var targetPointerX by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0.5f) }
    var targetPointerY by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0.75f) }
    var invulnerableSec by remember(stageSpec.seed, retryCount) { mutableFloatStateOf(0f) }
    var frameTick by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }
    var gameEnded by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    val entities = remember(stageSpec.seed, retryCount) {
        val rnd = Random(stageSpec.seed + retryCount * 997)
        val list = mutableStateListOf<ArcadeEntity>()
        val speedScale = when (difficulty) {
            DifficultyLevel.AGE_3_5 -> 0.14f
            DifficultyLevel.AGE_6_9 -> 0.21f
            DifficultyLevel.AGE_10_14 -> 0.28f
        }
        repeat(targetGoal + 1) { i ->
            list.add(
                ArcadeEntity(
                    x = 0.12f + rnd.nextFloat() * 0.76f,
                    y = 0.12f + rnd.nextFloat() * 0.48f,
                    vx = (if (rnd.nextBoolean()) 1f else -1f) * speedScale * (0.6f + rnd.nextFloat() * 0.6f),
                    vy = (if (rnd.nextBoolean()) 1f else -1f) * speedScale * (0.4f + rnd.nextFloat() * 0.5f),
                    radius = 0.055f,
                    isHazard = false,
                    colorIndex = i % 3
                )
            )
        }
        repeat(hazardCount) { i ->
            list.add(
                ArcadeEntity(
                    x = if (i % 2 == 0) 0.15f else 0.85f,
                    y = 0.20f + (i * 0.15f).coerceAtMost(0.50f),
                    vx = (if (i % 2 == 0) 1f else -1f) * speedScale * 1.15f,
                    vy = (if (rnd.nextBoolean()) 1f else -1f) * speedScale * 0.65f,
                    radius = 0.058f,
                    isHazard = true,
                    colorIndex = i
                )
            )
        }
        list
    }

    LaunchedEffect(stageSpec.seed, retryCount) {
        var lastNs = 0L
        while (!gameEnded) {
            withFrameNanos { now ->
                if (lastNs == 0L) {
                    lastNs = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = now

                // Smoothly steer player toward pointer
                playerX += (targetPointerX - playerX) * (dt * 12f).coerceAtMost(1f)
                playerY += (targetPointerY - playerY) * (dt * 12f).coerceAtMost(1f)
                playerX = playerX.coerceIn(0.07f, 0.93f)
                playerY = playerY.coerceIn(0.10f, 0.90f)

                if (invulnerableSec > 0f) {
                    invulnerableSec = (invulnerableSec - dt).coerceAtLeast(0f)
                }

                for (i in entities.indices) {
                    val e = entities[i]
                    if (!e.active) continue
                    e.x += e.vx * dt
                    e.y += e.vy * dt
                    if (e.x < 0.07f || e.x > 0.93f) {
                        e.vx = -e.vx
                        e.x = e.x.coerceIn(0.07f, 0.93f)
                    }
                    if (e.y < 0.09f || e.y > 0.88f) {
                        e.vy = -e.vy
                        e.y = e.y.coerceIn(0.09f, 0.88f)
                    }

                    val dist = hypot(e.x - playerX, e.y - playerY)
                    if (dist < e.radius + 0.06f) {
                        if (!e.isHazard) {
                            e.active = false
                            collected++
                            if (collected >= targetGoal) {
                                gameEnded = true
                                onStageWon()
                            }
                        } else if (invulnerableSec <= 0f) {
                            hearts--
                            invulnerableSec = 1.15f
                            if (hearts <= 0) {
                                gameEnded = true
                                onBurned()
                            } else {
                                onMistake()
                            }
                        }
                    }
                }
                frameTick++
            }
        }
    }

    val isOcean = game.id == "underwater_treasure" || game.id == "smart_fishing"
    val bgTop = if (isOcean) Color(0xFF0077B6) else Color(stageSpec.primaryHex).copy(alpha = 0.45f)
    val bgBot = if (isOcean) Color(0xFF03045E) else Color(0xFF070D24)

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = "${game.titleFa}: $collected از $targetGoal"
        )
        LinearProgressIndicator(
            progress = { (collected.toFloat() / targetGoal).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = if (isOcean) "انگشتت را بکش تا زیردریایی گنج‌ها را جمع کند و به عروس‌دریایی نخورد!"
            else "کاوشگر را حرکت بده، ستاره‌ها را بگیر و از شهاب‌های خطرناک دوری کن!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(2.dp, Color(stageSpec.accentHex).copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
                .pointerInput(stageSpec.seed, retryCount) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (size.width > 0 && size.height > 0) {
                            targetPointerX = (change.position.x / size.width).coerceIn(0.07f, 0.93f)
                            targetPointerY = (change.position.y / size.height).coerceIn(0.10f, 0.90f)
                        }
                    }
                }
                .pointerInput(stageSpec.seed, retryCount, "tap") {
                    detectTapGestures { offset ->
                        if (size.width > 0 && size.height > 0) {
                            targetPointerX = (offset.x / size.width).coerceIn(0.07f, 0.93f)
                            targetPointerY = (offset.y / size.height).coerceIn(0.10f, 0.90f)
                        }
                    }
                }
                .testTag("arcade_collect_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = frameTick * 0.06f
                val w = size.width
                val h = size.height

                // Ambient bubbles or stars
                for (b in 0..11) {
                    val bx = ((b * 97 + stageSpec.ayahNumber * 17) % 100) / 100f * w
                    val by = ((b * 53 + (frameTick / 2)) % 100) / 100f * h
                    drawCircle(Color.White.copy(alpha = 0.16f), radius = if (isOcean) 6f else 3f, center = Offset(bx, by))
                }

                // Draw collectibles & hazards
                entities.forEach { e ->
                    if (!e.active) return@forEach
                    val cx = e.x * w
                    val cy = e.y * h
                    val r = e.radius * minOf(w, h)
                    if (e.isHazard) {
                        // Moving Spiky Hazard (Jellyfish / Spiky Mine)
                        drawCircle(Color(0xFFFF4D6D).copy(alpha = 0.25f), r * 1.45f, Offset(cx, cy))
                        drawCircle(Color(0xFFFF4D6D), r * 0.95f, Offset(cx, cy))
                        for (sp in 0..5) {
                            val ang = t + sp * (PI.toFloat() / 3f)
                            drawLine(
                                Color(0xFFFFCCD5),
                                Offset(cx, cy),
                                Offset(cx + cos(ang) * r * 1.3f, cy + sin(ang) * r * 1.3f),
                                strokeWidth = 4f
                            )
                        }
                        drawCircle(Color.White, r * 0.22f, Offset(cx - r * 0.25f, cy - r * 0.15f))
                        drawCircle(Color.White, r * 0.22f, Offset(cx + r * 0.25f, cy - r * 0.15f))
                    } else {
                        when (game.id) {
                            "smart_fishing" -> {
                                val fishCol = when (e.colorIndex) {
                                    0 -> Color(0xFFFFB703)
                                    1 -> Color(0xFF4CC9F0)
                                    else -> Color(0xFFFF70A6)
                                }
                                drawOval(fishCol, Offset(cx - r, cy - r * 0.65f), Size(r * 2f, r * 1.3f))
                                val dir = if (e.vx >= 0f) -1f else 1f
                                val tail = Path().apply {
                                    moveTo(cx + dir * r * 0.9f, cy)
                                    lineTo(cx + dir * r * 1.55f, cy - r * 0.65f)
                                    lineTo(cx + dir * r * 1.55f, cy + r * 0.65f)
                                    close()
                                }
                                drawPath(tail, fishCol.copy(alpha = 0.85f))
                                drawCircle(Color(0xFF03045E), r * 0.18f, Offset(cx - dir * r * 0.45f, cy - r * 0.15f))
                            }
                            "underwater_treasure" -> {
                                // Glowing Pearl Shell
                                drawCircle(Color(0xFF90E0EF).copy(alpha = 0.28f), r * 1.35f, Offset(cx, cy))
                                drawCircle(Color(0xFFFFD166), r * 0.9f, Offset(cx, cy))
                                drawCircle(Color.White, r * 0.42f, Offset(cx - r * 0.2f, cy - r * 0.2f))
                            }
                            else -> {
                                // Glowing Golden Star
                                drawStarShape(Offset(cx, cy), r * 1.15f, Color(0xFFFFD166))
                            }
                        }
                    }
                }

                // Draw Player Character (blink if invulnerable)
                val showPlayer = invulnerableSec <= 0f || (frameTick / 4) % 2 == 0
                if (showPlayer) {
                    val px = playerX * w
                    val py = playerY * h
                    val pr = 0.075f * minOf(w, h)
                    drawCircle(Color(0xFF06D6A0).copy(alpha = 0.25f), pr * 1.55f, Offset(px, py))
                    if (isOcean) {
                        // Cute Yellow Submarine
                        drawOval(Color(0xFFFFB703), Offset(px - pr * 1.25f, py - pr * 0.85f), Size(pr * 2.5f, pr * 1.7f))
                        drawRoundRect(Color(0xFFFB8500), Offset(px - pr * 0.35f, py - pr * 1.3f), Size(pr * 0.7f, pr * 0.55f), CornerRadius(6f, 6f))
                        drawCircle(Color(0xFF72EFDD), pr * 0.42f, Offset(px, py))
                    } else {
                        // Cute Space Scout Ship
                        val ship = Path().apply {
                            moveTo(px, py - pr * 1.25f)
                            lineTo(px + pr * 1.05f, py + pr * 0.9f)
                            lineTo(px - pr * 1.05f, py + pr * 0.9f)
                            close()
                        }
                        drawPath(ship, Color(0xFF4CC9F0))
                        drawCircle(Color(0xFFFFD166), pr * 0.42f, Offset(px, py + pr * 0.1f))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStarShape(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.48f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

/**
 * Interactive Maze with Golden Key + Moving Laser Patrol Drone + Hearts.
 * Hitting patrol drone or laser walls twice burns & restarts stage (replaying current Ayah).
 */
@Composable
fun GridMazeNavigatorGame(
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    val gridSize = if (difficulty == DifficultyLevel.AGE_3_5) 4 else 5
    val maxHearts = 2
    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    var posR by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }
    var posC by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }
    var hasKey by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    val keyPos = (gridSize - 1) to 0
    val goalPos = (gridSize - 1) to (gridSize - 1)

    // Guaranteed solvable walls (leaves column 0 down to keyPos AND bottom row across to goalPos + top/right open)
    val obstacles = remember(stageSpec.seed, gridSize, retryCount) {
        val r = Random(stageSpec.seed + retryCount * 17)
        val set = mutableSetOf<Pair<Int, Int>>()
        val candidatePool = mutableListOf<Pair<Int, Int>>()
        for (row in 1 until gridSize - 1) {
            for (col in 1 until gridSize - 1) {
                candidatePool.add(row to col)
            }
        }
        candidatePool.shuffled(r).take((gridSize - 1).coerceAtLeast(2)).forEach { set.add(it) }
        set.toSet()
    }

    // Live Moving Patrol Drone on row 1 (or 2) across open corridor
    val droneRow = 1
    var droneCol by remember(stageSpec.seed, retryCount) { mutableIntStateOf(gridSize - 1) }
    var droneDir by remember(stageSpec.seed, retryCount) { mutableIntStateOf(-1) }

    fun triggerHit() {
        if (ended) return
        hearts--
        if (hearts <= 0) {
            ended = true
            onBurned()
        } else {
            onMistake()
            posR = 0
            posC = 0
        }
    }

    LaunchedEffect(stageSpec.seed, retryCount) {
        val periodMs = when (difficulty) {
            DifficultyLevel.AGE_3_5 -> 950L
            DifficultyLevel.AGE_6_9 -> 720L
            DifficultyLevel.AGE_10_14 -> 540L
        }
        while (!ended) {
            delay(periodMs)
            val nextC = droneCol + droneDir
            if (nextC !in 0 until gridSize || (droneRow to nextC) in obstacles) {
                droneDir = -droneDir
            } else {
                droneCol = nextC
            }
            if (posR == droneRow && posC == droneCol) {
                triggerHit()
            }
        }
    }

    fun tryMove(dr: Int, dc: Int) {
        if (ended) return
        val nr = (posR + dr).coerceIn(0, gridSize - 1)
        val nc = (posC + dc).coerceIn(0, gridSize - 1)
        if ((nr to nc) in obstacles || (nr == droneRow && nc == droneCol)) {
            triggerHit()
            return
        }
        posR = nr
        posC = nc
        if (posR to posC == keyPos) {
            hasKey = true
        }
        if (posR to posC == goalPos) {
            if (hasKey) {
                ended = true
                onStageWon()
            } else {
                onMistake()
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = if (!hasKey) "اول کلید طلایی 🔑 را بردار!" else "حالا برو به ستاره مقصد ⭐!"
        )

        var swipeAccumX by remember { mutableFloatStateOf(0f) }
        var swipeAccumY by remember { mutableFloatStateOf(0f) }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0A1433))
                    .padding(10.dp)
                    .pointerInput(stageSpec.seed, retryCount) {
                        detectDragGestures(
                            onDragStart = {
                                swipeAccumX = 0f
                                swipeAccumY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                swipeAccumX += dragAmount.x
                                swipeAccumY += dragAmount.y
                                val threshold = 48f
                                if (abs(swipeAccumX) > threshold || abs(swipeAccumY) > threshold) {
                                    if (abs(swipeAccumX) > abs(swipeAccumY)) {
                                        tryMove(0, if (swipeAccumX > 0) 1 else -1)
                                    } else {
                                        tryMove(if (swipeAccumY > 0) 1 else -1, 0)
                                    }
                                    swipeAccumX = 0f
                                    swipeAccumY = 0f
                                }
                            }
                        )
                    }
            ) {
                for (r in 0 until gridSize) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        for (c in 0 until gridSize) {
                            val cell = r to c
                            val isPlayer = r == posR && c == posC
                            val isDrone = r == droneRow && c == droneCol
                            val isKey = !hasKey && cell == keyPos
                            val isGoal = cell == goalPos
                            val isObs = cell in obstacles
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isPlayer -> Color(0xFF06D6A0)
                                            isDrone -> Color(0xFFFF4D6D)
                                            isKey -> Color(0xFFFFB703).copy(alpha = 0.4f)
                                            isGoal -> if (hasKey) Color(0xFFFFD166).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.1f)
                                            isObs -> Color(0xFF432359)
                                            else -> Color(0xFF172755)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (isObs) Color(0xFFFF6B6B).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        isPlayer -> "🤖"
                                        isDrone -> "👾"
                                        isKey -> "🔑"
                                        isGoal -> if (hasKey) "⭐" else "🔒"
                                        isObs -> "⚡"
                                        else -> ""
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }

            // Explicit LTR D-Pad so arrows always match physical grid directions!
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { tryMove(0, -1) },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF233875)),
                    modifier = Modifier.size(48.dp).testTag("maze_left")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "چپ", tint = Color.White)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { tryMove(-1, 0) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF233875)),
                        modifier = Modifier.size(48.dp).testTag("maze_up")
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "بالا", tint = Color.White)
                    }
                    IconButton(
                        onClick = { tryMove(1, 0) },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF233875)),
                        modifier = Modifier.size(48.dp).testTag("maze_down")
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "پایین", tint = Color.White)
                    }
                }
                IconButton(
                    onClick = { tryMove(0, 1) },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF233875)),
                    modifier = Modifier.size(48.dp).testTag("maze_right")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "راست", tint = Color.White)
                }
            }
        }
    }
}

/**
 * Real Visual Jigsaw Swap Puzzle (for quran_jigsaw) OR Animated Rocket/Bridge Assembly with Hearts.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssemblyAndOrderingGame(
    game: GameDefinition,
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    if (game.id == "quran_jigsaw") {
        VisualCanvasJigsawGame(stageSpec, difficulty, retryCount, onMistake, onBurned, onStageWon)
        return
    }

    val count = when (difficulty) {
        DifficultyLevel.AGE_3_5 -> 3
        DifficultyLevel.AGE_6_9 -> 4
        DifficultyLevel.AGE_10_14 -> 5
    }
    val maxHearts = 3
    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    val labels = remember(game.id, stageSpec.seed, count) {
        when (game.id) {
            "repair_spaceship" -> listOf("۱. بدنه اصلی", "۲. موتور پلاسما", "۳. بال چپ", "۴. بال راست", "۵. سپر نورانی").take(count)
            "build_space_bridge" -> listOf("۱. پایه پل", "۲. عرشه نور", "۳. ستون ایمنی", "۴. چراغ راهنما", "۵. دروازه عبور").take(count)
            else -> (1..count).map { "$it. قطعه شماره $it" }
        }
    }
    val shuffled = remember(game.id, stageSpec.seed, retryCount) { labels.shuffled(Random(stageSpec.seed + retryCount)) }
    var nextExpectedIndex by remember(stageSpec.seed, retryCount) { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = "نصب قطعات به ترتیب ($nextExpectedIndex از $count)"
        )

        // Live Animated Visual Blueprint of Spaceship / Bridge Being Assembled!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0A1433))
                .border(1.5.dp, Color(0xFF4CC9F0).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Blueprint Grid
                for (gx in 1..4) drawLine(Color(0xFF4CC9F0).copy(alpha = 0.14f), Offset(w * gx / 5f, 0f), Offset(w * gx / 5f, h), 1.5f)
                for (gy in 1..3) drawLine(Color(0xFF4CC9F0).copy(alpha = 0.14f), Offset(0f, h * gy / 4f), Offset(w, h * gy / 4f), 1.5f)

                val cx = w * 0.5f
                val cy = h * 0.52f
                // Part 1: Hull
                val hullColor = if (nextExpectedIndex >= 1) Color(0xFFFFB703) else Color.White.copy(alpha = 0.16f)
                val hull = Path().apply {
                    moveTo(cx, cy - 52f)
                    lineTo(cx + 28f, cy + 28f)
                    lineTo(cx - 28f, cy + 28f)
                    close()
                }
                drawPath(hull, hullColor)
                // Part 2: Engine Flame
                val engCol = if (nextExpectedIndex >= 2) Color(0xFF4CC9F0) else Color.White.copy(alpha = 0.12f)
                drawOval(engCol, Offset(cx - 14f, cy + 28f), Size(28f, 34f))
                // Part 3: Left Wing
                val lwCol = if (nextExpectedIndex >= 3) Color(0xFF10B981) else Color.White.copy(alpha = 0.12f)
                val lw = Path().apply {
                    moveTo(cx - 20f, cy - 4f)
                    lineTo(cx - 64f, cy + 32f)
                    lineTo(cx - 24f, cy + 26f)
                    close()
                }
                drawPath(lw, lwCol)
                // Part 4: Right Wing
                val rwCol = if (nextExpectedIndex >= 4) Color(0xFF10B981) else Color.White.copy(alpha = 0.12f)
                val rw = Path().apply {
                    moveTo(cx + 20f, cy - 4f)
                    lineTo(cx + 64f, cy + 32f)
                    lineTo(cx + 24f, cy + 26f)
                    close()
                }
                drawPath(rw, rwCol)
                // Part 5: Energy Shield Halo
                if (count >= 5) {
                    drawCircle(
                        color = if (nextExpectedIndex >= 5) Color(0xFFFFD166) else Color.White.copy(alpha = 0.14f),
                        radius = 66f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4f)
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shuffled.forEachIndexed { idx, label ->
                val expectedIdx = labels.indexOf(label)
                val placed = expectedIdx < nextExpectedIndex
                Button(
                    onClick = {
                        if (ended) return@Button
                        if (expectedIdx == nextExpectedIndex) {
                            nextExpectedIndex++
                            if (nextExpectedIndex >= count) {
                                ended = true
                                onStageWon()
                            }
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
                    enabled = !placed && !ended,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (placed) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("assemble_piece_$idx")
                ) {
                    Icon(
                        if (placed) Icons.Rounded.CheckCircle else Icons.Rounded.Build,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(label)
                }
            }
        }
    }
}

@Composable
private fun VisualCanvasJigsawGame(
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    val totalPieces = if (difficulty == DifficultyLevel.AGE_3_5) 4 else 6
    val cols = if (totalPieces == 4) 2 else 3
    val rows = 2
    val maxMoves = if (totalPieces == 4) 8 else 14

    val slots = remember(stageSpec.seed, retryCount, totalPieces) {
        val ordered = (0 until totalPieces).toList()
        var s = ordered.shuffled(Random(stageSpec.seed + retryCount * 13))
        if (s == ordered) s = ordered.reversed()
        mutableStateListOf<Int>().apply { addAll(s) }
    }
    var selectedSlot by remember(stageSpec.seed, retryCount) { mutableStateOf<Int?>(null) }
    var movesLeft by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxMoves) }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("دو قطعه را انتخاب کن تا جابجا شوند و تصویر کامل شود!", style = MaterialTheme.typography.bodyMedium)
            Text("حرکت باقی‌مانده: $movesLeft", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFD166))
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0 until cols) {
                        val slotIdx = r * cols + c
                        val pieceId = slots[slotIdx]
                        val isSelected = selectedSlot == slotIdx
                        val isCorrect = pieceId == slotIdx

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(94.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (isSelected) 3.dp else if (isCorrect) 2.dp else 1.dp,
                                    color = when {
                                        isSelected -> Color(0xFFFFD166)
                                        isCorrect -> Color(0xFF10B981)
                                        else -> Color.White.copy(alpha = 0.3f)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = !ended) {
                                    val first = selectedSlot
                                    if (first == null) {
                                        selectedSlot = slotIdx
                                    } else if (first == slotIdx) {
                                        selectedSlot = null
                                    } else {
                                        val tmp = slots[first]
                                        slots[first] = slots[slotIdx]
                                        slots[slotIdx] = tmp
                                        selectedSlot = null
                                        movesLeft--

                                        if (slots.indices.all { slots[it] == it }) {
                                            ended = true
                                            onStageWon()
                                        } else if (movesLeft <= 0) {
                                            ended = true
                                            onBurned()
                                        } else if (slots[slotIdx] != slotIdx && slots[first] != first) {
                                            onMistake()
                                        }
                                    }
                                }
                                .testTag("jigsaw_slot_$slotIdx")
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val tileColors = listOf(
                                    Color(0xFF1B3B6F),
                                    Color(0xFF065A82),
                                    Color(0xFF1C7293),
                                    Color(0xFF21295C),
                                    Color(0xFF0E4D64),
                                    Color(0xFF2B2D42)
                                )
                                drawRect(tileColors[pieceId % tileColors.size])
                                val w = size.width
                                val h = size.height
                                when (pieceId) {
                                    0 -> {
                                        drawCircle(Color(0xFFFFD166), minOf(w, h) * 0.25f, Offset(w * 0.6f, h * 0.4f))
                                        drawCircle(tileColors[0], minOf(w, h) * 0.22f, Offset(w * 0.68f, h * 0.34f))
                                    }
                                    1 -> drawStarShape(Offset(w * 0.5f, h * 0.45f), minOf(w, h) * 0.28f, Color(0xFF4CC9F0))
                                    2 -> {
                                        // Mosque / Dome Top
                                        drawArc(Color(0xFFFFB703), 180f, 180f, true, Offset(w * 0.2f, h * 0.3f), Size(w * 0.6f, h * 0.8f))
                                    }
                                    3 -> {
                                        drawRect(Color(0xFF10B981), Offset(w * 0.2f, h * 0.25f), Size(w * 0.6f, h * 0.5f))
                                        drawCircle(Color(0xFFFFD166), 10f, Offset(w * 0.5f, h * 0.5f))
                                    }
                                    4 -> {
                                        val rocket = Path().apply {
                                            moveTo(w * 0.5f, h * 0.15f)
                                            lineTo(w * 0.72f, h * 0.8f)
                                            lineTo(w * 0.28f, h * 0.8f)
                                            close()
                                        }
                                        drawPath(rocket, Color(0xFFFF6B6B))
                                    }
                                    else -> drawCircle(Color(0xFFE56B9F), minOf(w, h) * 0.28f, Offset(w * 0.5f, h * 0.5f))
                                }
                            }
                            Surface(
                                color = Color.Black.copy(alpha = 0.5f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = "${pieceId + 1}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisualMemoryPairsGame(
    stageSpec: SurahStageSpec,
    difficulty: DifficultyLevel,
    retryCount: Int,
    onMistake: () -> Unit,
    onBurned: () -> Unit,
    onStageWon: () -> Unit
) {
    val pairCount = if (difficulty == DifficultyLevel.AGE_3_5) 3 else 4
    val maxHearts = if (difficulty == DifficultyLevel.AGE_3_5) 4 else 3
    var hearts by remember(stageSpec.seed, retryCount) { mutableIntStateOf(maxHearts) }
    val symbols = remember(stageSpec.seed, pairCount, retryCount) {
        val base = listOf("🌙", "⭐", "🚀", "🕌", "💎", "☀️").take(pairCount)
        (base + base).shuffled(Random(stageSpec.seed + retryCount * 29))
    }
    var firstPick by remember(stageSpec.seed, retryCount) { mutableStateOf<Int?>(null) }
    var secondPick by remember(stageSpec.seed, retryCount) { mutableStateOf<Int?>(null) }
    val matched = remember(stageSpec.seed, retryCount) { mutableStateListOf<Int>() }
    var ended by remember(stageSpec.seed, retryCount) { mutableStateOf(false) }

    LaunchedEffect(secondPick) {
        val f = firstPick
        val s = secondPick
        if (f != null && s != null) {
            delay(500)
            if (symbols[f] == symbols[s]) {
                matched.add(f)
                matched.add(s)
                if (matched.size >= symbols.size) {
                    ended = true
                    onStageWon()
                }
            } else {
                hearts--
                if (hearts <= 0) {
                    ended = true
                    onBurned()
                } else {
                    onMistake()
                }
            }
            firstPick = null
            secondPick = null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GameHeartsHud(
            hearts = hearts,
            maxHearts = maxHearts,
            statusText = "جفت‌های هم‌شکل: ${matched.size / 2} از $pairCount"
        )
        symbols.chunked(4).forEachIndexed { rowIdx, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEachIndexed { colIdx, sym ->
                    val index = rowIdx * 4 + colIdx
                    val revealed = index in matched || index == firstPick || index == secondPick
                    val scaleAnim by animateFloatAsState(if (revealed) 1.0f else 0.94f, label = "cardFlip")
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .graphicsLayer { scaleX = scaleAnim; scaleY = scaleAnim }
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                1.5.dp,
                                if (index in matched) Color(0xFF10B981) else Color(0xFF4CC9F0).copy(alpha = 0.45f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable(enabled = !revealed && secondPick == null && !ended) {
                                if (firstPick == null) firstPick = index else secondPick = index
                            }
                            .testTag("memory_card_$index"),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                index in matched -> Color(0xFF10B981).copy(alpha = 0.35f)
                                revealed -> Color(0xFF233875)
                                else -> Color(0xFF13204A)
                            }
                        )
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (revealed) sym else "✨",
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
