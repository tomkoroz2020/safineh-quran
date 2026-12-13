package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.example.R
import com.example.core.model.Gender
import com.example.core.model.PlanetStatus
import com.example.ui.SafinehUiState
import com.example.ui.components.NooriAssistantBanner
import com.example.ui.components.Space3DViewport
import com.example.ui.components.draw3DPlanet
import com.example.ui.components.draw3DSpaceship
import com.example.ui.theme.QuranArabicFontFamily
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun HomeSpaceHubScreen(
    state: SafinehUiState,
    onOpenGalaxyMap: () -> Unit,
    onOpenGameLibrary: () -> Unit,
    onOpenCustomizeShip: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenFamilyContest: () -> Unit,
    onOpenParentPanel: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onAddProfile: () -> Unit
) {
    val profile = state.activeProfile ?: return
    val surahs = state.surahs
    if (surahs.isEmpty()) return

    var showProfileSwitcher by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val initialSurahIndex = remember(surahs) {
        val resumeNum = state.surahProgress.values
            .firstOrNull { it.planetStatus == PlanetStatus.LEARNING || it.planetStatus == PlanetStatus.GAMES_IN_PROGRESS }
            ?.surahNumber ?: 112
        surahs.indexOfFirst { it.number == resumeNum }.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(initialPage = initialSurahIndex, pageCount = { surahs.size })
    val activeSurah = surahs[pagerState.currentPage]
    val activeSummary = state.surahProgress[activeSurah.number]
    val planetColor = parseHex(activeSurah.primaryColorHex, MaterialTheme.colorScheme.primary)
    val accentColor = parseHex(activeSurah.accentColorHex, MaterialTheme.colorScheme.tertiary)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A1B))
    ) {
        // Full-Screen Interactive 3D Space Background (drag/rotate anytime!)
        Space3DViewport(
            shipConfig = profile.spaceshipConfig,
            planetPrimaryColor = planetColor,
            planetAccentColor = accentColor,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD: Explorer Avatar, Points & Quick Cosmic Dock
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = Color(0xBB0C1638),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { showProfileSwitcher = true }
                            .testTag("profile_switcher_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (profile.gender == Gender.GIRL) R.drawable.img_girl_explorer else R.drawable.img_boy_explorer
                                ),
                                contentDescription = profile.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color(0xFFFFD166), CircleShape)
                            )
                            Column {
                                Text(
                                    text = "${profile.name} جان",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "کهکشان سفینه نور",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF4CC9F0)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.size(8.dp))

                    Surface(
                        color = Color(0xDD2B2106),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.border(1.5.dp, Color(0xFFFFD166), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = "امتیاز", tint = Color(0xFFFFD166))
                            Text(
                                text = "${profile.points}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFD166),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Compact Icon Navigation Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpaceDockPill("نقشه ۳۸ سوره", Icons.Rounded.Explore, onOpenGalaxyMap, "open_galaxy_map_card")
                    SpaceDockPill("بازی‌ها", Icons.Rounded.SportsEsports, onOpenGameLibrary, "open_game_library_card")
                    SpaceDockPill("سفینه من", Icons.Rounded.RocketLaunch, onOpenCustomizeShip, "open_customize_ship_card")
                    SpaceDockPill("گنجینه", Icons.Rounded.EmojiEvents, onOpenProgress, "open_progress_card")
                    SpaceDockPill("مسابقه خانواده", Icons.Rounded.FamilyRestroom, onOpenFamilyContest, "open_family_contest_card")
                    SpaceDockPill("والدین", Icons.Rounded.Settings, onOpenParentPanel, "open_parent_panel_card")
                    SpaceDockPill("درباره ما", Icons.Rounded.Info, onOpenAbout, "open_about_card")
                }
            }

            // Center-Bottom: Interactive 3D Surah Spaceship Carousel (Swipe or click arrows with mouse/touch!)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            scope.launch {
                                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                pagerState.animateScrollToPage(prev)
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x990D183D))
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "سفینه قبلی", tint = Color.White)
                    }

                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(268.dp)
                    ) { page ->
                        val surah = surahs[page]
                        val sSummary = state.surahProgress[surah.number]
                        val pCol = parseHex(surah.primaryColorHex, Color(0xFF00B4D8))
                        val aCol = parseHex(surah.accentColorHex, Color(0xFFFFD166))
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        val scale = (1f - pageOffset * 0.14f).coerceIn(0.84f, 1f)
                        var pointerTiltX by remember { mutableStateOf(0.25f) }
                        var pointerTiltY by remember { mutableStateOf(-0.1f) }

                        Surface(
                            color = Color(0xD90E1B46),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    rotationY = pointerTiltX * 8f
                                    rotationX = -pointerTiltY * 6f
                                    alpha = (1f - pageOffset * 0.35f).coerceIn(0.6f, 1f)
                                }
                                .pointerInput(surah.number) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            if (event.type == PointerEventType.Move || event.type == PointerEventType.Enter) {
                                                val pos = event.changes.firstOrNull()?.position
                                                if (pos != null && size.width > 0 && size.height > 0) {
                                                    pointerTiltX = ((pos.x / size.width) - 0.5f) * 1.4f
                                                    pointerTiltY = ((pos.y / size.height) - 0.5f) * 1.2f
                                                }
                                            }
                                        }
                                    }
                                }
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(listOf(aCol, pCol)),
                                    shape = RoundedCornerShape(28.dp)
                                )
                                .clip(RoundedCornerShape(28.dp))
                                .clickable { onOpenSurah(surah.number) }
                                .testTag("spaceship_surah_card_${surah.number}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = pCol.copy(alpha = 0.28f), shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            text = "سفینه سوره ${surah.number}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = aCol,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = sSummary?.planetStatus?.labelFa ?: PlanetStatus.NOT_STARTED.labelFa,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF4CC9F0)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // 3D Miniature Surah Spaceship & Planet Preview
                                    Canvas(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0x66060C24))
                                    ) {
                                        draw3DPlanet(
                                            center = Offset(size.width * 0.72f, size.height * 0.30f),
                                            radius = size.minDimension * 0.22f,
                                            primary = pCol,
                                            accent = aCol,
                                            orbitAngle = 0.8f + surah.number * 0.3f
                                        )
                                        draw3DSpaceship(
                                            center = Offset(size.width * 0.38f, size.height * 0.56f),
                                            scale = 0.48f,
                                            yaw = pointerTiltX,
                                            pitch = pointerTiltY,
                                            enginePulse = 1.05f,
                                            bodyColor = aCol,
                                            wingColor = pCol,
                                            engineColor = Color(0xFF4CC9F0),
                                            lightColor = Color(0xFFFFD166),
                                            flagColor = pCol,
                                            isCrescentWing = surah.number % 2 == 0
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = surah.arabicName,
                                            fontFamily = QuranArabicFontFamily,
                                            fontSize = 25.sp,
                                            color = aCol,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "سوره ${surah.persianName} • ${surah.ayahCount} آیه",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = surah.planetTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFB8C7E0),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onOpenSurah(surah.number) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = aCol,
                                        contentColor = Color(0xFF1A1100)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("enter_surah_cockpit_${surah.number}")
                                ) {
                                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("ورود به داخل سفینه (۵ بازی)")
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            scope.launch {
                                val next = (pagerState.currentPage + 1).coerceAtMost(surahs.size - 1)
                                pagerState.animateScrollToPage(next)
                            }
                        },
                        enabled = pagerState.currentPage < surahs.size - 1,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x990D183D))
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "سفینه بعدی", tint = Color.White)
                    }
                }

                NooriAssistantBanner(
                    message = state.nooriMessage,
                    subtitle = "صفحه را بکش و سفینه هر سوره‌ای را دوست داری انتخاب کن!"
                )
            }
        }
    }

    if (showProfileSwitcher) {
        AlertDialog(
            onDismissRequest = { showProfileSwitcher = false },
            title = { Text("انتخاب کاوشگر سفینه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.profiles.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (item.id == profile.id) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    onSwitchProfile(item.id)
                                    showProfileSwitcher = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (item.gender == Gender.GIRL) R.drawable.img_girl_explorer else R.drawable.img_boy_explorer
                                ),
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text("${item.points} ستاره • ${item.difficultyLevel.ageRangeFa}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showProfileSwitcher = false
                    onAddProfile()
                }) {
                    Text("افزودن پروفایل کودک جدید")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileSwitcher = false }) {
                    Text("بستن")
                }
            }
        )
    }
}

@Composable
private fun SpaceDockPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        color = Color(0xCC13204B),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF4CC9F0), modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}
