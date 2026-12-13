package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.model.DifficultyLevel
import com.example.core.model.FamilyContestConfig
import com.example.core.model.QuizType
import com.example.core.model.Surah
import com.example.data.local.QuizAttemptEntity

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FamilyContestScreen(
    surahs: List<Surah>,
    pastAttempts: List<QuizAttemptEntity>,
    onStartContest: (FamilyContestConfig) -> Unit,
    onBack: () -> Unit
) {
    var selectedSurahNumber by remember { mutableIntStateOf(112) }
    val selectedSurah = surahs.find { it.number == selectedSurahNumber } ?: surahs.first()
    val selectedAyahs = remember(selectedSurahNumber) {
        mutableStateListOf<Int>().apply { addAll(selectedSurah.ayahs.map { it.numberInSurah }) }
    }
    var selectedQuizType by remember { mutableStateOf(QuizType.CHOOSE_CORRECT_AYAH) }
    var selectedDifficulty by remember { mutableStateOf(DifficultyLevel.AGE_6_9) }
    var parentName by remember { mutableStateOf("مامان و بابا") }

    val familyResults = pastAttempts.filter { it.isFamilyContest }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("مسابقه خانوادگی دوستانه") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("family_back_button")) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("طراحی مسابقه شاد والد و کودک", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = parentName,
                        onValueChange = { parentName = it },
                        label = { Text("نام همراه مسابقه (مثلاً مامان، بابا، خاله)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("انتخاب سوره:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        surahs.takeLast(10).forEach { s ->
                            FilterChip(
                                selected = s.number == selectedSurahNumber,
                                onClick = { selectedSurahNumber = s.number },
                                label = { Text(s.persianName) }
                            )
                        }
                    }

                    Text("انتخاب آیات سوره ${selectedSurah.persianName}:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        selectedSurah.ayahs.forEach { a ->
                            val picked = a.numberInSurah in selectedAyahs
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked && selectedAyahs.size > 1) selectedAyahs.remove(a.numberInSurah)
                                    else if (!picked) selectedAyahs.add(a.numberInSurah)
                                },
                                label = { Text("آیه ${a.numberInSurah}") }
                            )
                        }
                    }

                    Text("نوع آزمون:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        QuizType.entries.forEach { qt ->
                            FilterChip(
                                selected = selectedQuizType == qt,
                                onClick = { selectedQuizType = qt },
                                label = { Text(qt.labelFa) }
                            )
                        }
                    }

                    Text("سطح دشواری:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DifficultyLevel.entries.forEach { dl ->
                            FilterChip(
                                selected = selectedDifficulty == dl,
                                onClick = { selectedDifficulty = dl },
                                label = { Text(dl.labelFa) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onStartContest(
                                FamilyContestConfig(
                                    surahNumber = selectedSurahNumber,
                                    selectedAyahNumbers = selectedAyahs.toList(),
                                    quizType = selectedQuizType,
                                    difficultyLevel = selectedDifficulty,
                                    parentName = parentName
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("start_family_contest_button")
                    ) {
                        Text("شروع مسابقه با $parentName")
                    }
                }
            }

            if (familyResults.isNotEmpty()) {
                Text("تاریخچه مسابقات خانوادگی", style = MaterialTheme.typography.titleMedium)
                familyResults.take(5).forEach { attempt ->
                    val sName = surahs.find { it.number == attempt.surahNumber }?.persianName ?: "${attempt.surahNumber}"
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "سوره $sName • امتیاز: ${attempt.correctCount} از ${attempt.totalCount} • ${if (attempt.passed) "موفق" else "تمرین بیشتر"}",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
