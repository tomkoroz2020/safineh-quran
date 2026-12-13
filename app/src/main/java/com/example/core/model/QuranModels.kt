package com.example.core.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuranDataset(
    val version: Int,
    val surahCount: Int,
    val surahs: List<Surah>
)

@JsonClass(generateAdapter = true)
data class Surah(
    val number: Int,
    val orderIndex: Int,
    val persianName: String,
    val arabicName: String,
    val englishName: String,
    val ayahCount: Int,
    val bismillah: String?,
    val textSource: String,
    val textVerified: Boolean,
    val planetTitle: String,
    val biomeName: String,
    val biomeId: String,
    val primaryColorHex: String,
    val accentColorHex: String,
    val ayahs: List<Ayah>
)

@JsonClass(generateAdapter = true)
data class Ayah(
    val numberInSurah: Int,
    val textUthmani: String
)

enum class AudioAssetStatus {
    AVAILABLE_LOCAL,
    AVAILABLE_BUNDLED,
    MISSING_ASSET
}

enum class TimingVerificationStatus {
    VERIFIED,
    UNVERIFIED
}

@JsonClass(generateAdapter = true)
data class AudioManifestDataset(
    val version: Int,
    val reciter: String,
    val entries: List<AudioManifestEntry>
)

@JsonClass(generateAdapter = true)
data class AudioManifestEntry(
    val surahNumber: Int,
    val reciter: String,
    val audioResourceName: String,
    val audioFileName: String,
    val audioStatus: String,
    val durationMs: Long = 0L,
    val timingStatus: String,
    val ayahTimings: List<AyahTiming>
)

@JsonClass(generateAdapter = true)
data class AyahTiming(
    val ayahNumber: Int,
    val startMs: Long?,
    val endMs: Long?,
    val verified: Boolean
)

enum class PlanetStatus(val labelFa: String) {
    NOT_STARTED("شروع‌نشده"),
    LEARNING("در حال یادگیری"),
    GAMES_IN_PROGRESS("بازی‌های در حال تکمیل"),
    ACTIVE_GAMES_COMPLETED("بازی‌های فعال تکمیل‌شده"),
    QUIZ_PASSED("آزمون موفق"),
    MEMORIZATION_VERIFIED("حفظ تأییدشده")
}

data class SurahProgressSummary(
    val surahNumber: Int,
    val currentAyahNumber: Int = 1,
    val completedActiveGameIds: Set<String> = emptySet(),
    val completedAllGameIds: Set<String> = emptySet(),
    val activeGamesCompleted: Boolean = false,
    val quizPassed: Boolean = false,
    val memorizationVerified: Boolean = false,
    val fastPassUsed: Boolean = false,
    val timeSpentSeconds: Long = 0L,
    val planetStatus: PlanetStatus = PlanetStatus.NOT_STARTED
)
