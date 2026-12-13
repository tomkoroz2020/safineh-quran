package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.core.model.SpaceshipConfig
import com.example.domain.SpaceshipCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Star3D(val x: Float, val y: Float, val z: Float, val size: Float, val gold: Boolean)

@Composable
fun Space3DViewport(
    shipConfig: SpaceshipConfig,
    planetPrimaryColor: Color,
    planetAccentColor: Color,
    modifier: Modifier = Modifier,
    showPlanet: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "space3d")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )
    val hoverOffset by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hover"
    )
    val enginePulse by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    var yawOffset by remember { mutableFloatStateOf(0.25f) }
    var pitchOffset by remember { mutableFloatStateOf(0.15f) }

    val stars = remember {
        List(75) { idx ->
            val angle = idx * 2.39996f
            val r = 0.35f + ((idx * 17) % 100) / 110f
            Star3D(
                x = cos(angle) * r,
                y = sin(angle * 1.3f) * r * 0.7f,
                z = 0.2f + ((idx * 29) % 100) / 100f,
                size = 1.2f + (idx % 3),
                gold = idx % 4 == 0
            )
        }
    }

    val bodyColor = Color(SpaceshipCatalog.findById(shipConfig.bodyColorId)?.colorHex ?: 0xFFFFB703)
    val wingColor = Color(SpaceshipCatalog.findById(shipConfig.wingStyleId)?.colorHex ?: 0xFF4CC9F0)
    val engineColor = Color(SpaceshipCatalog.findById(shipConfig.engineStyleId)?.colorHex ?: 0xFF4CC9F0)
    val lightColor = Color(SpaceshipCatalog.findById(shipConfig.lightStyleId)?.colorHex ?: 0xFFFFD166)
    val flagColor = Color(SpaceshipCatalog.findById(shipConfig.flagStyleId)?.colorHex ?: 0xFF00B4D8)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    yawOffset = (yawOffset + dragAmount.x * 0.008f).coerceIn(-1.2f, 1.2f)
                    pitchOffset = (pitchOffset + dragAmount.y * 0.008f).coerceIn(-0.6f, 0.6f)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Cosmic background gradient
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    planetPrimaryColor.copy(alpha = 0.28f),
                    Color(0xFF0B1437),
                    Color(0xFF060B1E)
                ),
                center = Offset(cx, cy * 0.85f),
                radius = maxOf(w, h) * 0.85f
            )
        )

        // 3D Starfield with rotation projection
        val cosY = cos(yawOffset * 0.5f + orbitAngle * 0.15f)
        val sinY = sin(yawOffset * 0.5f + orbitAngle * 0.15f)
        stars.forEach { star ->
            val rx = star.x * cosY - star.z * sinY
            val rz = star.x * sinY + star.z * cosY + 1.4f
            val proj = 1f / rz.coerceAtLeast(0.4f)
            val sx = cx + rx * w * 0.55f * proj
            val sy = cy + (star.y + pitchOffset * 0.3f) * h * 0.55f * proj
            if (sx in 0f..w && sy in 0f..h) {
                drawCircle(
                    color = if (star.gold) Color(0xFFFFD166).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.72f),
                    radius = star.size * proj,
                    center = Offset(sx, sy)
                )
            }
        }

        // 3D Shaded Planet in background right
        if (showPlanet) {
            val planetCenter = Offset(w * 0.74f + yawOffset * 28f, h * 0.36f + pitchOffset * 20f)
            val planetRadius = minOf(w, h) * 0.22f
            draw3DPlanet(
                center = planetCenter,
                radius = planetRadius,
                primary = planetPrimaryColor,
                accent = planetAccentColor,
                orbitAngle = orbitAngle
            )
        }

        // Orbiting 3D Crescent Satellite
        val satX = cx + cos(orbitAngle) * (w * 0.32f)
        val satY = cy + sin(orbitAngle) * (h * 0.12f) - h * 0.14f
        drawCircle(
            color = lightColor.copy(alpha = 0.3f),
            radius = 16f,
            center = Offset(satX, satY)
        )
        drawCircle(
            color = Color(0xFFFFD166),
            radius = 8f,
            center = Offset(satX, satY)
        )

        // 3D Perspective Spaceship
        val shipCenter = Offset(cx - yawOffset * 24f, cy + h * 0.08f + hoverOffset)
        draw3DSpaceship(
            center = shipCenter,
            scale = minOf(w, h) / 420f,
            yaw = yawOffset,
            pitch = pitchOffset,
            enginePulse = enginePulse,
            bodyColor = bodyColor,
            wingColor = wingColor,
            engineColor = engineColor,
            lightColor = lightColor,
            flagColor = flagColor,
            isCrescentWing = shipConfig.wingStyleId == "wing_crescent"
        )
    }
}

fun DrawScope.draw3DPlanet(
    center: Offset,
    radius: Float,
    primary: Color,
    accent: Color,
    orbitAngle: Float
) {
    // Outer atmosphere halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.35f), Color.Transparent),
            center = center,
            radius = radius * 1.55f
        ),
        radius = radius * 1.55f,
        center = center
    )

    // Back half of ring
    drawArc(
        color = accent.copy(alpha = 0.45f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 1.48f, center.y - radius * 0.36f),
        size = Size(radius * 2.96f, radius * 0.72f),
        style = Stroke(width = radius * 0.14f)
    )

    // Sphere with 3D directional lighting
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accent.copy(alpha = 0.95f),
                primary,
                Color(0xFF0A1433)
            ),
            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )

    // Rotating surface continents / bands projected onto sphere
    for (i in 0..2) {
        val phase = orbitAngle + i * 2.1f
        val bandX = center.x + sin(phase) * radius * 0.48f
        val bandY = center.y + (i - 1) * radius * 0.32f
        val bandAlpha = ((cos(phase) + 1f) * 0.5f * 0.32f).coerceIn(0.05f, 0.35f)
        drawOval(
            color = Color.White.copy(alpha = bandAlpha),
            topLeft = Offset(bandX - radius * 0.25f, bandY - radius * 0.11f),
            size = Size(radius * 0.5f, radius * 0.22f)
        )
    }

    // Front half of ring
    drawArc(
        color = accent.copy(alpha = 0.8f),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 1.48f, center.y - radius * 0.36f),
        size = Size(radius * 2.96f, radius * 0.72f),
        style = Stroke(width = radius * 0.14f)
    )
}

fun DrawScope.draw3DSpaceship(
    center: Offset,
    scale: Float,
    yaw: Float,
    pitch: Float,
    enginePulse: Float,
    bodyColor: Color,
    wingColor: Color,
    engineColor: Color,
    lightColor: Color,
    flagColor: Color,
    isCrescentWing: Boolean
) {
    val s = scale.coerceIn(0.55f, 1.5f)
    val tiltX = yaw * 18f * s
    val tiltY = pitch * 14f * s

    // Engine plasma exhaust flame
    val flameLen = 58f * s * enginePulse
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White, engineColor, engineColor.copy(alpha = 0f))
        ),
        topLeft = Offset(center.x - 16f * s + tiltX * 0.4f, center.y + 44f * s + tiltY * 0.3f),
        size = Size(32f * s, flameLen)
    )

    // Left & Right 3D Wings
    val wingSpread = if (isCrescentWing) 86f * s else 74f * s
    val leftWing = Path().apply {
        moveTo(center.x - 26f * s, center.y + 4f * s)
        lineTo(center.x - wingSpread + tiltX * 0.5f, center.y + 42f * s + tiltY)
        lineTo(center.x - 20f * s, center.y + 40f * s)
        close()
    }
    val rightWing = Path().apply {
        moveTo(center.x + 26f * s, center.y + 4f * s)
        lineTo(center.x + wingSpread + tiltX * 0.5f, center.y + 42f * s + tiltY)
        lineTo(center.x + 20f * s, center.y + 40f * s)
        close()
    }
    drawPath(leftWing, color = wingColor)
    drawPath(rightWing, color = wingColor.copy(alpha = 0.85f))

    // Main 3D Hull Fuselage
    val hullPath = Path().apply {
        moveTo(center.x + tiltX * 0.2f, center.y - 76f * s + tiltY * 0.2f)
        cubicTo(
            center.x + 42f * s, center.y - 36f * s,
            center.x + 38f * s, center.y + 24f * s,
            center.x + 22f * s, center.y + 48f * s
        )
        lineTo(center.x - 22f * s, center.y + 48f * s)
        cubicTo(
            center.x - 38f * s, center.y + 24f * s,
            center.x - 42f * s, center.y - 36f * s,
            center.x + tiltX * 0.2f, center.y - 76f * s + tiltY * 0.2f
        )
        close()
    }
    drawPath(
        path = hullPath,
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), bodyColor, bodyColor.copy(alpha = 0.72f)),
            start = Offset(center.x - 36f * s, center.y - 60f * s),
            end = Offset(center.x + 36f * s, center.y + 50f * s)
        )
    )

    // Cockpit Dome Glass
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, Color(0xFF72EFDD), Color(0xFF0077B6)),
            center = Offset(center.x - 5f * s + tiltX * 0.3f, center.y - 24f * s),
            radius = 22f * s
        ),
        radius = 19f * s,
        center = Offset(center.x + tiltX * 0.3f, center.y - 18f * s)
    )

    // Cosmic Lights & Flag Accent
    drawCircle(lightColor, radius = 5f * s, center = Offset(center.x - 22f * s, center.y + 18f * s))
    drawCircle(lightColor, radius = 5f * s, center = Offset(center.x + 22f * s, center.y + 18f * s))
    drawRect(
        color = flagColor,
        topLeft = Offset(center.x - 10f * s, center.y + 14f * s),
        size = Size(20f * s, 10f * s)
    )
}
