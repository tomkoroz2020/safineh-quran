package com.example.data.local

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val version: Int = 1,
    val exportedAtMs: Long,
    val settings: BackupSettings?,
    val profiles: List<BackupProfile>,
    val surahProgress: List<BackupSurahProgress>,
    val gameProgress: List<BackupGameProgress>,
    val quizAttempts: List<BackupQuizAttempt>,
    val upgrades: List<BackupUpgrade>,
    val audioTimings: List<BackupAudioTiming>
)

@JsonClass(generateAdapter = true)
data class BackupSettings(
    val parentPin: String,
    val activeChildId: Long,
    val gamesLockedByParent: Boolean,
    val activeMemorizationGameIdsCsv: String,
    val quranVolumePercent: Int,
    val musicVolumePercent: Int,
    val sfxVolumePercent: Int,
    val dailyLimitMinutes: Int
)

@JsonClass(generateAdapter = true)
data class BackupProfile(
    val id: Long,
    val name: String,
    val gender: String,
    val themeId: String,
    val difficultyLevel: String,
    val points: Int,
    val spaceshipConfigJson: String,
    val totalUsageSeconds: Long,
    val createdAtMs: Long
)

@JsonClass(generateAdapter = true)
data class BackupSurahProgress(
    val childId: Long,
    val surahNumber: Int,
    val currentAyahNumber: Int,
    val completedActiveGameIdsCsv: String,
    val completedAllGameIdsCsv: String,
    val activeGamesCompleted: Boolean,
    val quizPassed: Boolean,
    val memorizationVerified: Boolean,
    val fastPassUsed: Boolean,
    val timeSpentSeconds: Long,
    val lastPlayedGameId: String?,
    val updatedAtMs: Long
)

@JsonClass(generateAdapter = true)
data class BackupGameProgress(
    val childId: Long,
    val surahNumber: Int,
    val gameId: String,
    val currentStageAyah: Int,
    val completedStagesCount: Int,
    val isCompleted: Boolean,
    val savedAudioPositionMs: Long,
    val updatedAtMs: Long
)

@JsonClass(generateAdapter = true)
data class BackupQuizAttempt(
    val childId: Long,
    val surahNumber: Int,
    val quizType: String,
    val correctCount: Int,
    val totalCount: Int,
    val passed: Boolean,
    val isFamilyContest: Boolean,
    val verifiedByEvaluator: Boolean,
    val timestampMs: Long
)

@JsonClass(generateAdapter = true)
data class BackupUpgrade(
    val childId: Long,
    val upgradeId: String,
    val purchasedAtMs: Long
)

@JsonClass(generateAdapter = true)
data class BackupAudioTiming(
    val surahNumber: Int,
    val ayahNumber: Int,
    val startMs: Long,
    val endMs: Long,
    val verified: Boolean
)
