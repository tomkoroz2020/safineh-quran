package com.example.core.model

enum class QuizType(val labelFa: String, val minDifficulty: DifficultyLevel) {
    CHOOSE_CORRECT_AYAH("انتخاب آیه صحیح", DifficultyLevel.AGE_3_5),
    ORDER_WORDS("مرتب‌کردن کلمات آیه", DifficultyLevel.AGE_6_9),
    LISTEN_AND_COMPLETE("شنیدن ابتدا و انتخاب ادامه آیه", DifficultyLevel.AGE_3_5),
    MATCH_START_TO_END("اتصال ابتدای آیه به پایان صحیح", DifficultyLevel.AGE_6_9),
    ORDER_SURAH_AYAHS("مرتب‌کردن آیات سوره", DifficultyLevel.AGE_10_14),
    RECITE_FROM_MEMORY("تلاوت از حفظ بدون نمایش متن", DifficultyLevel.AGE_6_9)
}

sealed class QuizQuestion(
    open val id: String,
    open val quizType: QuizType,
    open val surahNumber: Int,
    open val targetAyahNumber: Int,
    open val promptFa: String
) {
    data class MultipleChoiceAyah(
        override val id: String,
        override val quizType: QuizType,
        override val surahNumber: Int,
        override val targetAyahNumber: Int,
        override val promptFa: String,
        val cueArabic: String?,
        val optionsArabic: List<String>,
        val correctIndex: Int
    ) : QuizQuestion(id, quizType, surahNumber, targetAyahNumber, promptFa)

    data class WordOrdering(
        override val id: String,
        override val surahNumber: Int,
        override val targetAyahNumber: Int,
        override val promptFa: String,
        val shuffledWords: List<String>,
        val correctWords: List<String>
    ) : QuizQuestion(id, QuizType.ORDER_WORDS, surahNumber, targetAyahNumber, promptFa)

    data class StartEndMatching(
        override val id: String,
        override val surahNumber: Int,
        override val targetAyahNumber: Int,
        override val promptFa: String,
        val startsArabic: List<String>,
        val shuffledEndsArabic: List<String>,
        val correctEndIndexForStart: Map<Int, Int>
    ) : QuizQuestion(id, QuizType.MATCH_START_TO_END, surahNumber, targetAyahNumber, promptFa)

    data class AyahOrdering(
        override val id: String,
        override val surahNumber: Int,
        override val targetAyahNumber: Int,
        override val promptFa: String,
        val shuffledAyahs: List<Ayah>,
        val correctAyahNumbers: List<Int>
    ) : QuizQuestion(id, QuizType.ORDER_SURAH_AYAHS, surahNumber, targetAyahNumber, promptFa)

    data class ReciteFromMemory(
        override val id: String,
        override val surahNumber: Int,
        override val targetAyahNumber: Int,
        override val promptFa: String,
        val expectedTextUthmani: String,
        val hintFirstWord: String
    ) : QuizQuestion(id, QuizType.RECITE_FROM_MEMORY, surahNumber, targetAyahNumber, promptFa)
}

data class QuizSessionResult(
    val surahNumber: Int,
    val quizType: QuizType,
    val correctCount: Int,
    val totalCount: Int,
    val passed: Boolean,
    val earnedPoints: Int,
    val isFastPassAttempt: Boolean,
    val isFamilyContest: Boolean,
    val verifiedByParentOrSpeech: Boolean
)

data class FamilyContestConfig(
    val surahNumber: Int,
    val selectedAyahNumbers: List<Int>,
    val quizType: QuizType,
    val difficultyLevel: DifficultyLevel,
    val parentName: String = "مامان و بابا",
    val bonusPoints: Int = 40
)
