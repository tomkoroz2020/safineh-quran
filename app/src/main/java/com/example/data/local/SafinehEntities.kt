package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gender: String,
    val themeId: String,
    val difficultyLevel: String,
    val points: Int,
    val spaceshipConfigJson: String,
    val totalUsageSeconds: Long,
    val createdAtMs: Long
)

@Entity(
    tableName = "surah_progress",
    primaryKeys = ["childId", "surahNumber"]
)
data class SurahProgressEntity(
    val childId: Long,
    val surahNumber: Int,
    val currentAyahNumber: Int = 1,
    val completedActiveGameIdsCsv: String = "",
    val completedAllGameIdsCsv: String = "",
    val activeGamesCompleted: Boolean = false,
    val quizPassed: Boolean = false,
    val memorizationVerified: Boolean = false,
    val fastPassUsed: Boolean = false,
    val timeSpentSeconds: Long = 0L,
    val lastPlayedGameId: String? = null,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "game_stage_progress",
    primaryKeys = ["childId", "surahNumber", "gameId"]
)
data class GameStageProgressEntity(
    val childId: Long,
    val surahNumber: Int,
    val gameId: String,
    val currentStageAyah: Int = 1,
    val completedStagesCount: Int = 0,
    val isCompleted: Boolean = false,
    val savedAudioPositionMs: Long = 0L,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val surahNumber: Int,
    val quizType: String,
    val correctCount: Int,
    val totalCount: Int,
    val passed: Boolean,
    val isFamilyContest: Boolean,
    val verifiedByEvaluator: Boolean,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "purchased_upgrades",
    primaryKeys = ["childId", "upgradeId"]
)
data class PurchasedUpgradeEntity(
    val childId: Long,
    val upgradeId: String,
    val purchasedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val parentPin: String = "1234",
    val activeChildId: Long = 0L,
    val gamesLockedByParent: Boolean = false,
    val activeMemorizationGameIdsCsv: String,
    val quranVolumePercent: Int = 100,
    val musicVolumePercent: Int = 2,
    val sfxVolumePercent: Int = 15,
    val dailyLimitMinutes: Int = 45
)

@Entity(
    tableName = "custom_audio_timings",
    primaryKeys = ["surahNumber", "ayahNumber"]
)
data class CustomAudioTimingEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val startMs: Long,
    val endMs: Long,
    val verified: Boolean = true
)
