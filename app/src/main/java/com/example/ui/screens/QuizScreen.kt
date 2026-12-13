package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.model.DifficultyLevel
import com.example.core.model.QuizQuestion
import com.example.core.model.QuizSessionResult
import com.example.core.model.QuizType
import com.example.core.model.Surah
import com.example.domain.QuizGenerator
import com.example.ui.theme.QuranArabicFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    surah: Surah,
    allSurahs: List<Surah>,
    difficulty: DifficultyLevel,
    preferredQuizType: QuizType?,
    selectedAyahNumbers: List<Int>?,
    isFastPassAttempt: Boolean,
    isFamilyContest: Boolean,
    onQuizFinished: (QuizSessionResult) -> Unit,
    onBack: () -> Unit
) {
    var attemptSeed by remember { mutableStateOf(System.currentTimeMillis()) }
    val questions = remember(surah.number, attemptSeed, preferredQuizType, difficulty) {
        QuizGenerator.generateQuiz(
            surah = surah,
            allSurahs = allSurahs,
            difficulty = difficulty,
            preferredType = preferredQuizType,
            selectedAyahNumbers = selectedAyahNumbers,
            seed = attemptSeed
        )
    }

    var currentIndex by remember(attemptSeed) { mutableIntStateOf(0) }
    var correctCount by remember(attemptSeed) { mutableIntStateOf(0) }
    var evaluatedByParentOrSpeech by remember(attemptSeed) { mutableStateOf(false) }
    var finishedResult by remember(attemptSeed) { mutableStateOf<QuizSessionResult?>(null) }
    var feedbackMessage by remember(currentIndex, attemptSeed) { mutableStateOf<String?>(null) }

    val currentQuestion = questions.getOrNull(currentIndex)

    fun submitAnswer(isCorrect: Boolean, verifiedEvaluator: Boolean = false) {
        val nextCorrect = correctCount + if (isCorrect) 1 else 0
        if (isCorrect) correctCount = nextCorrect
        if (verifiedEvaluator) evaluatedByParentOrSpeech = true

        if (currentIndex + 1 >= questions.size) {
            val passThreshold = ((questions.size * 0.6f).toInt()).coerceAtLeast(1)
            val passed = nextCorrect >= passThreshold
            val points = if (passed) nextCorrect * 15 + 20 else nextCorrect * 5
            val res = QuizSessionResult(
                surahNumber = surah.number,
                quizType = currentQuestion?.quizType ?: QuizType.CHOOSE_CORRECT_AYAH,
                correctCount = nextCorrect,
                totalCount = questions.size,
                passed = passed,
                earnedPoints = points,
                isFastPassAttempt = isFastPassAttempt,
                isFamilyContest = isFamilyContest,
                verifiedByParentOrSpeech = evaluatedByParentOrSpeech
            )
            finishedResult = res
            onQuizFinished(res)
        } else {
            currentIndex++
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            isFastPassAttempt -> "آزمون عبور سریع • سوره ${surah.persianName}"
                            isFamilyContest -> "مسابقه خانوادگی • سوره ${surah.persianName}"
                            else -> "آزمون قرآنی • سوره ${surah.persianName}"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_button")) {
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
            val res = finishedResult
            if (res != null) {
                QuizResultCard(
                    result = res,
                    surah = surah,
                    onRetry = { attemptSeed = System.currentTimeMillis() + 77L },
                    onBack = onBack
                )
            } else if (currentQuestion != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("سؤال ${currentIndex + 1} از ${questions.size}", style = MaterialTheme.typography.titleMedium)
                    Text(currentQuestion.quizType.labelFa, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                }
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (feedbackMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackMessage ?: "",
                            modifier = Modifier.padding(12.dp),
                            color = Color(0xFFFFD166)
                        )
                    }
                }

                when (currentQuestion) {
                    is QuizQuestion.MultipleChoiceAyah -> MultipleChoiceQuestionView(
                        q = currentQuestion,
                        onSelect = { chosenIdx ->
                            submitAnswer(chosenIdx == currentQuestion.correctIndex)
                        }
                    )

                    is QuizQuestion.WordOrdering -> WordOrderingQuestionView(
                        q = currentQuestion,
                        onSubmit = { isCorrect -> submitAnswer(isCorrect) }
                    )

                    is QuizQuestion.StartEndMatching -> StartEndMatchingQuestionView(
                        q = currentQuestion,
                        onSubmit = { isCorrect -> submitAnswer(isCorrect) }
                    )

                    is QuizQuestion.AyahOrdering -> AyahOrderingQuestionView(
                        q = currentQuestion,
                        onSubmit = { isCorrect -> submitAnswer(isCorrect) }
                    )

                    is QuizQuestion.ReciteFromMemory -> ReciteFromMemoryView(
                        q = currentQuestion,
                        onEvaluate = { passed, isVerifiedEvaluator ->
                            submitAnswer(passed, isVerifiedEvaluator)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MultipleChoiceQuestionView(
    q: QuizQuestion.MultipleChoiceAyah,
    onSelect: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(q.promptFa, style = MaterialTheme.typography.titleMedium)
            if (!q.cueArabic.isNullOrBlank()) {
                Text(
                    text = q.cueArabic,
                    fontFamily = QuranArabicFontFamily,
                    fontSize = 24.sp,
                    color = Color(0xFFFFD166),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            q.optionsArabic.forEachIndexed { idx, opt ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(idx) }
                        .testTag("quiz_option_$idx"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = opt,
                        fontFamily = QuranArabicFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 34.sp,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordOrderingQuestionView(
    q: QuizQuestion.WordOrdering,
    onSubmit: (Boolean) -> Unit
) {
    val chosenIndices = remember(q.id) { mutableStateListOf<Int>() }
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(q.promptFa, style = MaterialTheme.typography.titleMedium)
            Surface(
                color = Color(0xFF0E1A40),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (chosenIndices.isEmpty()) "کلمات را به ترتیب انتخاب کن..."
                    else chosenIndices.joinToString(" ") { q.shuffledWords[it] },
                    fontFamily = QuranArabicFontFamily,
                    fontSize = 22.sp,
                    color = Color(0xFFFFD166),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                q.shuffledWords.forEachIndexed { idx, word ->
                    val used = idx in chosenIndices
                    FilterChip(
                        selected = used,
                        onClick = {
                            if (used) chosenIndices.remove(idx) else chosenIndices.add(idx)
                        },
                        label = {
                            Text(word, fontFamily = QuranArabicFontFamily, fontSize = 20.sp)
                        },
                        modifier = Modifier.testTag("word_chip_$idx")
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { chosenIndices.clear() }, modifier = Modifier.weight(1f)) {
                    Text("پاک‌کردن")
                }
                Button(
                    onClick = {
                        val assembled = chosenIndices.map { q.shuffledWords[it] }
                        onSubmit(assembled == q.correctWords)
                    },
                    enabled = chosenIndices.size == q.shuffledWords.size,
                    modifier = Modifier.weight(2f).testTag("submit_word_order")
                ) {
                    Text("ثبت ترتیب")
                }
            }
        }
    }
}

@Composable
private fun StartEndMatchingQuestionView(
    q: QuizQuestion.StartEndMatching,
    onSubmit: (Boolean) -> Unit
) {
    var selectedStart by remember(q.id) { mutableIntStateOf(0) }
    val matches = remember(q.id) { mutableStateMapOf<Int, Int>() }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(q.promptFa, style = MaterialTheme.typography.titleMedium)
            Text("ابتدا یک بخش شروع را لمس کن و سپس پایان متناظرش را بزن:", style = MaterialTheme.typography.bodyMedium)
            q.startsArabic.forEachIndexed { idx, startText ->
                val matchedEndIdx = matches[idx]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedStart = idx },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedStart == idx) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(startText, fontFamily = QuranArabicFontFamily, fontSize = 20.sp, color = Color(0xFFFFD166))
                        if (matchedEndIdx != null) {
                            Text(
                                text = "⟵ ${q.shuffledEndsArabic[matchedEndIdx]}",
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 18.sp,
                                color = Color(0xFF4CC9F0)
                            )
                        }
                    }
                }
            }
            Text("پایان‌های موجود:", style = MaterialTheme.typography.labelLarge)
            q.shuffledEndsArabic.forEachIndexed { endIdx, endText ->
                OutlinedButton(
                    onClick = {
                        matches[selectedStart] = endIdx
                        if (selectedStart + 1 < q.startsArabic.size) selectedStart++
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(endText, fontFamily = QuranArabicFontFamily, fontSize = 19.sp)
                }
            }
            Button(
                onClick = {
                    val allRight = q.correctEndIndexForStart.all { (sIdx, eIdx) -> matches[sIdx] == eIdx }
                    onSubmit(allRight)
                },
                enabled = matches.size == q.startsArabic.size,
                modifier = Modifier.fillMaxWidth().testTag("submit_matching")
            ) {
                Text("بررسی اتصال آیات")
            }
        }
    }
}

@Composable
private fun AyahOrderingQuestionView(
    q: QuizQuestion.AyahOrdering,
    onSubmit: (Boolean) -> Unit
) {
    val pickedOrder = remember(q.id) { mutableStateListOf<Int>() }
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(q.promptFa, style = MaterialTheme.typography.titleMedium)
            q.shuffledAyahs.forEachIndexed { idx, ayah ->
                val orderPos = pickedOrder.indexOf(ayah.numberInSurah)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (orderPos >= 0) pickedOrder.remove(ayah.numberInSurah)
                            else pickedOrder.add(ayah.numberInSurah)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (orderPos >= 0) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (orderPos >= 0) "#${orderPos + 1}" else "؟",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFD166)
                        )
                        Text(ayah.textUthmani, fontFamily = QuranArabicFontFamily, fontSize = 20.sp)
                    }
                }
            }
            Button(
                onClick = { onSubmit(pickedOrder.toList() == q.correctAyahNumbers) },
                enabled = pickedOrder.size == q.shuffledAyahs.size,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ثبت ترتیب آیات")
            }
        }
    }
}

@Composable
private fun ReciteFromMemoryView(
    q: QuizQuestion.ReciteFromMemory,
    onEvaluate: (passed: Boolean, isVerifiedEvaluator: Boolean) -> Unit
) {
    val context = LocalContext.current
    val speechSupported = remember { SpeechRecognizer.isRecognitionAvailable(context) }
    var revealAnswer by remember(q.id) { mutableStateOf(false) }
    var recognizedText by remember(q.id) { mutableStateOf<String?>(null) }
    var listening by remember(q.id) { mutableStateOf(false) }
    var speechNote by remember(q.id) { mutableStateOf<String?>(null) }

    val speechRecognizer = remember {
        if (speechSupported) runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull() else null
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { speechRecognizer?.destroy() } }
    }

    fun startArabicSpeech() {
        val sr = speechRecognizer ?: run {
            speechNote = "تشخیص گفتار عربی روی این دستگاه در دسترس نیست؛ لطفاً با والدین ارزیابی کنید."
            return
        }
        listening = true
        speechNote = "در حال گوش دادن به تلاوت شما..."
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) {
                listening = false
                speechNote = "صدای واضح دریافت نشد یا موتور عربی آفلاین فعال نیست. از ارزیابی والدین استفاده کنید."
            }
            override fun onResults(results: Bundle?) {
                listening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                recognizedText = matches?.firstOrNull()
                speechNote = if (recognizedText.isNullOrBlank()) {
                    "متنی تشخیص داده نشد؛ ارزیابی توسط والدین انجام شود."
                } else {
                    "متن شنیده‌شده: $recognizedText (تطبیق نهایی توسط والدین تأیید شود)"
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
        }
        runCatching { sr.startListening(intent) }.onFailure {
            listening = false
            speechNote = "امکان شروع میکروفون وجود ندارد؛ از ارزیابی والدین استفاده کنید."
        }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startArabicSpeech()
        else speechNote = "دسترسی میکروفون داده نشد؛ لطفاً از ارزیابی والدین استفاده کنید."
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(q.promptFa, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "راهنمایی شروع آیه: «${q.hintFirstWord} ...»",
                fontFamily = QuranArabicFontFamily,
                fontSize = 22.sp,
                color = Color(0xFFFFD166)
            )
            if (speechSupported) {
                OutlinedButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasPerm) startArabicSpeech()
                        else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text(if (listening) "در حال شنیدن تلاوت..." else "تلاوت با تشخیص گفتار عربی (کمکی)")
                }
            } else {
                Text(
                    text = "تشخیص گفتار عربی در این دستگاه پشتیبانی نمی‌شود؛ برنامه بدون تکیه بر حدس خودکار، ارزیابی دقیق توسط والدین را ارائه می‌دهد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (speechNote != null) {
                Text(speechNote ?: "", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4CC9F0))
            }

            OutlinedButton(
                onClick = { revealAnswer = !revealAnswer },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (revealAnswer) "مخفی‌کردن متن آیه" else "نمایش متن صحیح آیه برای بررسی والدین")
            }

            if (revealAnswer) {
                Surface(color = Color(0xFF0E1A40), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = q.expectedTextUthmani,
                        fontFamily = QuranArabicFontFamily,
                        fontSize = 22.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onEvaluate(false, false) },
                    modifier = Modifier.weight(1f).testTag("recite_needs_practice")
                ) {
                    Text("نیاز به تمرین بیشتر")
                }
                Button(
                    onClick = { onEvaluate(true, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    modifier = Modifier.weight(1f).testTag("recite_parent_verified")
                ) {
                    Text("تأیید والدین: صحیح خواند")
                }
            }
        }
    }
}

@Composable
private fun QuizResultCard(
    result: QuizSessionResult,
    surah: Surah,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (result.passed) Color(0xFF10B981).copy(alpha = 0.22f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (result.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Replay,
                contentDescription = null,
                tint = if (result.passed) Color(0xFF10B981) else Color(0xFFFFD166),
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = if (result.passed) "آفرین قهرمان! آزمون سوره ${surah.persianName} قبول شد!" else "عالی تلاش کردی! بیایید دوباره با سؤال‌های جدید تمرین کنیم!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "پاسخ صحیح: ${result.correctCount} از ${result.totalCount} • امتیاز دریافتی: +${result.earnedPoints}",
                style = MaterialTheme.typography.bodyLarge
            )
            if (result.isFastPassAttempt && result.passed) {
                Text(
                    text = "عبور سریع با موفقیت ثبت شد! بازی‌های باقی‌مانده سوره همچنان برای دریافت امتیاز باز هستند.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFD166),
                    textAlign = TextAlign.Center
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier.weight(1f).testTag("quiz_retry_button")
                ) {
                    Text("تلاش مجدد با سؤال جدید")
                }
                Button(
                    onClick = onBack,
                    modifier = Modifier.weight(1f).testTag("quiz_done_button")
                ) {
                    Text("بازگشت")
                }
            }
        }
    }
}
