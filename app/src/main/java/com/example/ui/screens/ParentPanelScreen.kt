package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.model.AppThemeStyle
import com.example.core.model.AyahTiming
import com.example.core.model.DifficultyLevel
import com.example.core.model.Gender
import com.example.domain.GameLibraryRegistry
import com.example.ui.SafinehUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ParentPanelScreen(
    state: SafinehUiState,
    onUpdateProfile: (Long, String, Gender, AppThemeStyle, DifficultyLevel) -> Unit,
    onAddNewProfile: () -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onUpdateActiveMemGames: (Set<String>) -> Unit,
    onUpdateParentSettings: (
        gamesLocked: Boolean?,
        quranVol: Int?,
        musicVol: Int?,
        sfxVol: Int?,
        dailyLimitMinutes: Int?,
        newPin: String?
    ) -> Unit,
    onToggleMemorizationVerified: (Long, Int, Boolean) -> Unit,
    onImportAudioMp3: (Int, Uri) -> Unit,
    onSaveAyahTiming: (Int, List<AyahTiming>) -> Unit,
    onExportBackupJson: suspend () -> String,
    onRestoreBackupJson: (String) -> Unit,
    onOpenFamilyContest: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    val profile = state.activeProfile

    var audioSurahNumber by remember { mutableIntStateOf(112) }
    val mp3Launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportAudioMp3(audioSurahNumber, uri)
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!json.isNullOrBlank()) onRestoreBackupJson(json)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("پنل والدین و مدیریت") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("parent_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (!unlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFFFD166), modifier = Modifier.size(56.dp))
                Text("ورود به بخش والدین", style = MaterialTheme.typography.headlineMedium)
                Text("رمز پیش‌فرض والدین: 1234 (قابل تغییر در داخل پنل)", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        pinError = false
                    },
                    label = { Text("رمز ۴ رقمی والدین") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = pinError,
                    supportingText = if (pinError) {
                        { Text("رمز واردشده نادرست است") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("parent_pin_input")
                )
                Button(
                    onClick = {
                        if (pinInput == state.settings.parentPin) {
                            unlocked = true
                        } else {
                            pinError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("parent_unlock_button")
                ) {
                    Text("ورود به پنل والدین")
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Profile Edit & Management
            if (profile != null) {
                var editName by remember(profile.id) { mutableStateOf(profile.name) }
                var editGender by remember(profile.id) { mutableStateOf(profile.gender) }
                var editTheme by remember(profile.id) { mutableStateOf(profile.themeStyle) }
                var editDifficulty by remember(profile.id) { mutableStateOf(profile.difficultyLevel) }

                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("مدیریت پروفایل کودکان (${state.profiles.size} پروفایل)", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.profiles.forEach { p ->
                                FilterChip(
                                    selected = p.id == profile.id,
                                    onClick = { onSwitchProfile(p.id) },
                                    label = { Text(p.name) }
                                )
                            }
                            OutlinedButton(onClick = onAddNewProfile) { Text("+ افزودن کودک") }
                        }

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("نام کودک") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Gender.entries.forEach { g ->
                                FilterChip(
                                    selected = editGender == g,
                                    onClick = { editGender = g },
                                    label = { Text(g.labelFa) }
                                )
                            }
                        }
                        Text("انتخاب تم (مستقل از جنسیت):", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppThemeStyle.entries.forEach { th ->
                                FilterChip(
                                    selected = editTheme == th,
                                    onClick = { editTheme = th },
                                    label = { Text(th.labelFa) }
                                )
                            }
                        }
                        Text("سطح دشواری هوشمند:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DifficultyLevel.entries.forEach { dl ->
                                FilterChip(
                                    selected = editDifficulty == dl,
                                    onClick = { editDifficulty = dl },
                                    label = { Text("${dl.labelFa} (${dl.ageRangeFa})") }
                                )
                            }
                        }
                        Button(
                            onClick = { onUpdateProfile(profile.id, editName, editGender, editTheme, editDifficulty) },
                            modifier = Modifier.fillMaxWidth().testTag("parent_save_profile_button")
                        ) {
                            Text("ذخیره تغییرات پروفایل")
                        }
                    }
                }
            }

            // 2. Active Memorization Games & Lock
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("قفل‌کردن تنظیم بازی‌ها برای کودک", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = state.settings.gamesLockedByParent,
                            onCheckedChange = { locked -> onUpdateParentSettings(locked, null, null, null, null, null) },
                            modifier = Modifier.testTag("parent_lock_games_switch")
                        )
                    }
                    Text(
                        text = "بازی‌های فعال بخش حفظ در تمام سوره‌ها (حداقل ۲ بازی باید فعال بماند):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    GameLibraryRegistry.memorizationGames.forEach { game ->
                        val checked = game.id in state.settings.activeMemorizationGameIds
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(game.titleFa, style = MaterialTheme.typography.bodyLarge)
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    val next = state.settings.activeMemorizationGameIds.toMutableSet()
                                    if (checked && next.size > 2) next.remove(game.id)
                                    else if (!checked) next.add(game.id)
                                    onUpdateActiveMemGames(next)
                                }
                            )
                        }
                    }
                }
            }

            // 3. Audio Levels & Usage Limit
            var qVol by remember(state.settings.quranVolumePercent) { mutableIntStateOf(state.settings.quranVolumePercent) }
            var mVol by remember(state.settings.musicVolumePercent) { mutableIntStateOf(state.settings.musicVolumePercent) }
            var sVol by remember(state.settings.sfxVolumePercent) { mutableIntStateOf(state.settings.sfxVolumePercent) }
            var limitMin by remember(state.settings.dailyLimitMinutes) { mutableIntStateOf(state.settings.dailyLimitMinutes) }

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تنظیم صدا و زمان استفاده", style = MaterialTheme.typography.titleMedium)
                    Text("صدای تلاوت قرآن: $qVol٪")
                    Slider(value = qVol.toFloat(), onValueChange = { qVol = it.toInt() }, valueRange = 20f..100f)
                    Text("صدای موسیقی پس‌زمینه (حالت بعد از آیه): $mVol٪")
                    Slider(value = mVol.toFloat(), onValueChange = { mVol = it.toInt() }, valueRange = 0f..20f)
                    Text("صدای افکت بازی: $sVol٪")
                    Slider(value = sVol.toFloat(), onValueChange = { sVol = it.toInt() }, valueRange = 0f..50f)
                    Text("محدودیت زمان استفاده روزانه: $limitMin دقیقه (استفاده کل کودک: ${(profile?.totalUsageSeconds ?: 0L) / 60} دقیقه)")
                    Slider(value = limitMin.toFloat(), onValueChange = { limitMin = it.toInt() }, valueRange = 10f..120f)
                    Button(
                        onClick = { onUpdateParentSettings(null, qVol, mVol, sVol, limitMin, null) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ذخیره تنظیمات صدا و زمان")
                    }
                }
            }

            // 4. Surah Progress Audit & Parent Memorization Verification
            if (profile != null) {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("گزارش تفکیکی سوره‌ها و تأیید حفظ واقعی", style = MaterialTheme.typography.titleMedium)
                        val startedList = state.surahs.filter { s ->
                            val p = state.surahProgress[s.number]
                            p != null && (p.currentAyahNumber > 1 || p.completedAllGameIds.isNotEmpty() || p.quizPassed || p.memorizationVerified)
                        }.ifEmpty { listOfNotNull(state.surahs.find { it.number == 112 }, state.surahs.find { it.number == 1 }) }

                        startedList.forEach { s ->
                            val sp = state.surahProgress[s.number]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("سوره ${s.persianName}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "بازی‌ها: ${if (sp?.activeGamesCompleted == true) "کامل" else "جاری"} • آزمون: ${if (sp?.quizPassed == true) "قبول" else "ندارد"}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("حفظ تأییدشده", style = MaterialTheme.typography.bodyMedium)
                                    Switch(
                                        checked = sp?.memorizationVerified == true,
                                        onCheckedChange = { checked ->
                                            onToggleMemorizationVerified(profile.id, s.number, checked)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Offline Hananeh Khalafi MP3 Importer & Timing Verification
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اتصال فایل صوتی حنانه خلفی (آفلاین)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "اگر فایل MP3 سوره با صدای حنانه خلفی روی دستگاه دارید، آن را متصل کنید تا کاملاً آفلاین ذخیره شود.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 108, 112, 113, 114).forEach { sNum ->
                            val sName = state.surahs.find { it.number == sNum }?.persianName ?: "$sNum"
                            FilterChip(
                                selected = audioSurahNumber == sNum,
                                onClick = { audioSurahNumber = sNum },
                                label = { Text("سوره $sName") }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { mp3Launcher.launch(arrayOf("audio/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("انتخاب فایل MP3 سوره $audioSurahNumber")
                    }
                }
            }

            // 6. Family Contest + Backup & Restore + Change PIN
            var newPin by remember { mutableStateOf("") }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مسابقه خانوادگی، پشتیبان‌گیری و امنیت", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = onOpenFamilyContest, modifier = Modifier.fillMaxWidth()) {
                        Text("مدیریت مسابقه خانوادگی")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { backupExportLauncher.launch("safineh_backup.json") },
                            modifier = Modifier.weight(1f).testTag("backup_export_button")
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null)
                            Spacer(Modifier.size(4.dp))
                            Text("پشتیبان‌گیری")
                        }
                        OutlinedButton(
                            onClick = { backupRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f).testTag("backup_restore_button")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null)
                            Spacer(Modifier.size(4.dp))
                            Text("بازیابی")
                        }
                    }
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it },
                        label = { Text("تغییر رمز والدین (حداقل ۴ رقم)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (newPin.length >= 4) {
                                onUpdateParentSettings(null, null, null, null, null, newPin)
                                newPin = ""
                            }
                        },
                        enabled = newPin.length >= 4,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ثبت رمز جدید")
                    }
                }
            }
        }
    }
}
