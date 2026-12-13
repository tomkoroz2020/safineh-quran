package com.example.domain

import com.example.core.model.Ayah
import com.example.core.model.DifficultyLevel
import com.example.core.model.QuizQuestion
import com.example.core.model.QuizType
import com.example.core.model.Surah
import kotlin.random.Random

object QuizGenerator {

    fun generateQuiz(
        surah: Surah,
        allSurahs: List<Surah>,
        difficulty: DifficultyLevel,
        preferredType: QuizType? = null,
        selectedAyahNumbers: List<Int>? = null,
        seed: Long = System.currentTimeMillis()
    ): List<QuizQuestion> {
        val random = Random(seed)
        val poolAyahs = if (!selectedAyahNumbers.isNullOrEmpty()) {
            surah.ayahs.filter { it.numberInSurah in selectedAyahNumbers }.ifEmpty { surah.ayahs }
        } else {
            surah.ayahs
        }

        val distractorPool = (surah.ayahs + allSurahs
            .filter { it.number != surah.number }
            .flatMap { it.ayahs })
            .distinctBy { it.textUthmani }

        val allowedTypes = when {
            preferredType != null -> listOf(preferredType)
            difficulty == DifficultyLevel.AGE_3_5 -> listOf(
                QuizType.CHOOSE_CORRECT_AYAH,
                QuizType.LISTEN_AND_COMPLETE
            )
            difficulty == DifficultyLevel.AGE_6_9 -> listOf(
                QuizType.CHOOSE_CORRECT_AYAH,
                QuizType.ORDER_WORDS,
                QuizType.LISTEN_AND_COMPLETE,
                QuizType.MATCH_START_TO_END
            )
            else -> listOf(
                QuizType.CHOOSE_CORRECT_AYAH,
                QuizType.ORDER_WORDS,
                QuizType.MATCH_START_TO_END,
                QuizType.ORDER_SURAH_AYAHS,
                QuizType.RECITE_FROM_MEMORY
            )
        }

        val questionCount = when (difficulty) {
            DifficultyLevel.AGE_3_5 -> minOf(3, poolAyahs.size)
            DifficultyLevel.AGE_6_9 -> minOf(4, poolAyahs.size)
            DifficultyLevel.AGE_10_14 -> minOf(5, poolAyahs.size)
        }.coerceAtLeast(1)

        val chosenAyahs = poolAyahs.shuffled(random).take(questionCount)

        return chosenAyahs.mapIndexed { idx, ayah ->
            val qType = allowedTypes[(idx + random.nextInt(allowedTypes.size)) % allowedTypes.size]
            buildQuestion(
                type = qType,
                surah = surah,
                targetAyah = ayah,
                distractorPool = distractorPool,
                difficulty = difficulty,
                random = random,
                index = idx
            )
        }
    }

    private fun buildQuestion(
        type: QuizType,
        surah: Surah,
        targetAyah: Ayah,
        distractorPool: List<Ayah>,
        difficulty: DifficultyLevel,
        random: Random,
        index: Int
    ): QuizQuestion {
        val qId = "q_${surah.number}_${targetAyah.numberInSurah}_${index}_${random.nextInt(10000)}"
        val optionCount = if (difficulty == DifficultyLevel.AGE_3_5) 3 else 4

        return when (type) {
            QuizType.CHOOSE_CORRECT_AYAH -> {
                val distractors = distractorPool
                    .filter { it.textUthmani != targetAyah.textUthmani }
                    .shuffled(random)
                    .take(optionCount - 1)
                    .map { it.textUthmani }
                val options = (distractors + targetAyah.textUthmani).shuffled(random)
                val correctIdx = options.indexOf(targetAyah.textUthmani)
                QuizQuestion.MultipleChoiceAyah(
                    id = qId,
                    quizType = QuizType.CHOOSE_CORRECT_AYAH,
                    surahNumber = surah.number,
                    targetAyahNumber = targetAyah.numberInSurah,
                    promptFa = "آیه شماره ${targetAyah.numberInSurah} از سوره ${surah.persianName} کدام است؟",
                    cueArabic = null,
                    optionsArabic = options,
                    correctIndex = correctIdx
                )
            }

            QuizType.LISTEN_AND_COMPLETE -> {
                val words = targetAyah.textUthmani.split(" ").filter { it.isNotBlank() }
                val splitAt = (words.size / 2).coerceAtLeast(1)
                val startPart = words.take(splitAt).joinToString(" ")
                val endPart = words.drop(splitAt).joinToString(" ").ifBlank { targetAyah.textUthmani }

                val distractors = distractorPool
                    .filter { it.textUthmani != targetAyah.textUthmani }
                    .shuffled(random)
                    .take(optionCount - 1)
                    .map { other ->
                        val ow = other.textUthmani.split(" ").filter { it.isNotBlank() }
                        ow.drop((ow.size / 2).coerceAtLeast(1)).joinToString(" ")
                            .ifBlank { other.textUthmani }
                    }
                    .distinct()
                    .filter { it != endPart }
                    .take(optionCount - 1)

                val options = (distractors + endPart).shuffled(random)
                QuizQuestion.MultipleChoiceAyah(
                    id = qId,
                    quizType = QuizType.LISTEN_AND_COMPLETE,
                    surahNumber = surah.number,
                    targetAyahNumber = targetAyah.numberInSurah,
                    promptFa = "ابتدای آیه ${targetAyah.numberInSurah} را ببین و ادامه درست را انتخاب کن:",
                    cueArabic = "$startPart ...",
                    optionsArabic = options,
                    correctIndex = options.indexOf(endPart)
                )
            }

            QuizType.ORDER_WORDS -> {
                val words = targetAyah.textUthmani.split(" ").filter { it.isNotBlank() }
                if (words.size < 2) {
                    return buildQuestion(QuizType.CHOOSE_CORRECT_AYAH, surah, targetAyah, distractorPool, difficulty, random, index)
                }
                var shuffled = words.shuffled(random)
                if (shuffled == words && words.size > 1) {
                    shuffled = words.reversed()
                }
                QuizQuestion.WordOrdering(
                    id = qId,
                    surahNumber = surah.number,
                    targetAyahNumber = targetAyah.numberInSurah,
                    promptFa = "کلمات آیه ${targetAyah.numberInSurah} از سوره ${surah.persianName} را به ترتیب صحیح بچین:",
                    shuffledWords = shuffled,
                    correctWords = words
                )
            }

            QuizType.MATCH_START_TO_END -> {
                val multiWordAyahs = surah.ayahs.filter {
                    it.textUthmani.split(" ").count { w -> w.isNotBlank() } >= 3
                }.shuffled(random).take(3)

                if (multiWordAyahs.size < 2) {
                    return buildQuestion(QuizType.CHOOSE_CORRECT_AYAH, surah, targetAyah, distractorPool, difficulty, random, index)
                }

                val starts = mutableListOf<String>()
                val ends = mutableListOf<String>()
                multiWordAyahs.forEach { a ->
                    val w = a.textUthmani.split(" ").filter { it.isNotBlank() }
                    val mid = (w.size / 2).coerceAtLeast(1)
                    starts.add(w.take(mid).joinToString(" "))
                    ends.add(w.drop(mid).joinToString(" "))
                }
                val indexedEnds = ends.mapIndexed { i, text -> i to text }.shuffled(random)
                val mapping = mutableMapOf<Int, Int>()
                starts.indices.forEach { startIdx ->
                    val shuffledPos = indexedEnds.indexOfFirst { it.first == startIdx }
                    mapping[startIdx] = shuffledPos
                }

                QuizQuestion.StartEndMatching(
                    id = qId,
                    surahNumber = surah.number,
                    targetAyahNumber = targetAyah.numberInSurah,
                    promptFa = "ابتدای هر آیه از سوره ${surah.persianName} را به پایان صحیح آن وصل کن:",
                    startsArabic = starts,
                    shuffledEndsArabic = indexedEnds.map { it.second },
                    correctEndIndexForStart = mapping
                )
            }

            QuizType.ORDER_SURAH_AYAHS -> {
                val sliceCount = minOf(4, surah.ayahs.size)
                if (sliceCount < 2) {
                    return buildQuestion(QuizType.CHOOSE_CORRECT_AYAH, surah, targetAyah, distractorPool, difficulty, random, index)
                }
                val startIdx = random.nextInt(0, (surah.ayahs.size - sliceCount + 1).coerceAtLeast(1))
                val slice = surah.ayahs.subList(startIdx, startIdx + sliceCount)
                var shuffled = slice.shuffled(random)
                if (shuffled == slice) {
                    shuffled = slice.reversed()
                }
                QuizQuestion.AyahOrdering(
                    id = qId,
                    surahNumber = surah.number,
                    targetAyahNumber = slice.first().numberInSurah,
                    promptFa = "این آیات سوره ${surah.persianName} را از اول به آخر مرتب کن:",
                    shuffledAyahs = shuffled,
                    correctAyahNumbers = slice.map { it.numberInSurah }
                )
            }

            QuizType.RECITE_FROM_MEMORY -> {
                val firstWord = targetAyah.textUthmani.split(" ").firstOrNull().orEmpty()
                QuizQuestion.ReciteFromMemory(
                    id = qId,
                    surahNumber = surah.number,
                    targetAyahNumber = targetAyah.numberInSurah,
                    promptFa = "آیه ${targetAyah.numberInSurah} از سوره ${surah.persianName} را از حفظ بخوان (با تشخیص گفتار در صورت پشتیبانی یا تأیید والدین):",
                    expectedTextUthmani = targetAyah.textUthmani,
                    hintFirstWord = firstWord
                )
            }
        }
    }

    fun pickRandomFastPassQuizType(difficulty: DifficultyLevel, seed: Long): QuizType {
        val options = when (difficulty) {
            DifficultyLevel.AGE_3_5 -> listOf(QuizType.CHOOSE_CORRECT_AYAH, QuizType.LISTEN_AND_COMPLETE)
            DifficultyLevel.AGE_6_9 -> listOf(QuizType.CHOOSE_CORRECT_AYAH, QuizType.ORDER_WORDS, QuizType.MATCH_START_TO_END)
            DifficultyLevel.AGE_10_14 -> listOf(QuizType.ORDER_WORDS, QuizType.MATCH_START_TO_END, QuizType.ORDER_SURAH_AYAHS)
        }
        return options[Random(seed).nextInt(options.size)]
    }
}
