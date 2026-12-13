package com.example.data.repo

import com.example.core.model.AppThemeStyle
import com.example.core.model.ChildProfile
import com.example.core.model.DifficultyLevel
import com.example.core.model.Gender
import com.example.core.model.PlanetStatus
import com.example.core.model.QuizSessionResult
import com.example.core.model.SpaceshipConfig
import com.example.core.model.SurahProgressSummary
import com.example.data.local.AppSettingsEntity
import com.example.data.local.BackupAudioTiming
import com.example.data.local.BackupGameProgress
import com.example.data.local.BackupPayload
import com.example.data.local.BackupProfile
import com.example.data.local.BackupQuizAttempt
import com.example.data.local.BackupSettings
import com.example.data.local.BackupSurahProgress
import com.example.data.local.BackupUpgrade
import com.example.data.local.ChildProfileEntity
import com.example.data.local.CustomAudioTimingEntity
import com.example.data.local.GameStageProgressEntity
import com.example.data.local.PurchasedUpgradeEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SafinehDatabase
import com.example.data.local.SurahProgressEntity
import com.example.domain.GameLibraryRegistry
import com.example.domain.SpaceshipCatalog
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

data class AppSettingsState(
    val parentPin: String = "1234",
    val activeChildId: Long = 0L,
    val gamesLockedByParent: Boolean = false,
    val activeMemorizationGameIds: Set<String> = GameLibraryRegistry.defaultActiveMemorizationIds,
    val quranVolumePercent: Int = 100,
    val musicVolumePercent: Int = 2,
    val sfxVolumePercent: Int = 15,
    val dailyLimitMinutes: Int = 45
)

class ProgressRepository(
    private val db: SafinehDatabase,
    private val moshi: Moshi = Moshi.Builder().build()
) {
    private val shipAdapter = moshi.adapter(SpaceshipConfig::class.java)
    private val backupAdapter = moshi.adapter(BackupPayload::class.java)

    val allProfilesFlow: Flow<List<ChildProfile>> = db.childProfileDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val settingsFlow: Flow<AppSettingsState> = db.appSettingsDao().observeSettings().map { entity ->
        entity?.toDomain() ?: AppSettingsState()
    }

    val activeProfileFlow: Flow<ChildProfile?> = combine(allProfilesFlow, settingsFlow) { profiles, settings ->
        profiles.find { it.id == settings.activeChildId } ?: profiles.firstOrNull()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeSurahProgressForActiveChild(): Flow<Map<Int, SurahProgressSummary>> {
        return combine(activeProfileFlow, settingsFlow) { profile, settings ->
            profile?.id to settings.activeMemorizationGameIds
        }.flatMapLatest { (childId, activeGameIds) ->
            if (childId == null) {
                flowOf(emptyMap())
            } else {
                db.surahProgressDao().observeForChild(childId).map { rows ->
                    rows.associate { row ->
                        val activeCompletedSet = parseCsv(row.completedActiveGameIdsCsv)
                        val allCompletedSet = parseCsv(row.completedAllGameIdsCsv)
                        val isAllActiveDone = activeGameIds.isNotEmpty() && activeGameIds.all { it in allCompletedSet }
                        val status = computePlanetStatus(
                            memorizationVerified = row.memorizationVerified,
                            quizPassed = row.quizPassed,
                            activeGamesCompleted = isAllActiveDone || row.activeGamesCompleted,
                            completedAnyGame = allCompletedSet.isNotEmpty(),
                            currentAyah = row.currentAyahNumber,
                            timeSpent = row.timeSpentSeconds
                        )
                        row.surahNumber to SurahProgressSummary(
                            surahNumber = row.surahNumber,
                            currentAyahNumber = row.currentAyahNumber,
                            completedActiveGameIds = activeCompletedSet,
                            completedAllGameIds = allCompletedSet,
                            activeGamesCompleted = isAllActiveDone || row.activeGamesCompleted,
                            quizPassed = row.quizPassed,
                            memorizationVerified = row.memorizationVerified,
                            fastPassUsed = row.fastPassUsed,
                            timeSpentSeconds = row.timeSpentSeconds,
                            planetStatus = status
                        )
                    }
                }
            }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeGameProgressForActiveChild(): Flow<List<GameStageProgressEntity>> {
        return activeProfileFlow.flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else db.gameStageProgressDao().observeForChild(profile.id)
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeQuizAttemptsForActiveChild(): Flow<List<QuizAttemptEntity>> {
        return activeProfileFlow.flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else db.quizAttemptDao().observeForChild(profile.id)
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeUnlockedUpgradesForActiveChild(): Flow<Set<String>> {
        val defaultIds = SpaceshipCatalog.allItems.filter { it.isDefaultUnlocked }.map { it.id }.toSet()
        return activeProfileFlow.flatMapLatest { profile ->
            if (profile == null) flowOf(defaultIds)
            else db.purchasedUpgradeDao().observeForChild(profile.id).map { list ->
                defaultIds + list.map { it.upgradeId }
            }
        }
    }

    suspend fun ensureDefaultSettingsInitialized() {
        if (db.appSettingsDao().getOnce() == null) {
            db.appSettingsDao().upsert(
                AppSettingsEntity(
                    activeMemorizationGameIdsCsv = GameLibraryRegistry.defaultActiveMemorizationIds.joinToString(",")
                )
            )
        }
    }

    suspend fun createProfile(
        name: String,
        gender: Gender,
        themeStyle: AppThemeStyle,
        difficultyLevel: DifficultyLevel = DifficultyLevel.AGE_6_9
    ): Long {
        ensureDefaultSettingsInitialized()
        val shipJson = shipAdapter.toJson(SpaceshipConfig())
        val newId = db.childProfileDao().insert(
            ChildProfileEntity(
                name = name.trim().ifBlank { "قهرمان نور" },
                gender = gender.name,
                themeId = themeStyle.id,
                difficultyLevel = difficultyLevel.name,
                points = 50, // Welcome explorer gift points
                spaceshipConfigJson = shipJson,
                totalUsageSeconds = 0L,
                createdAtMs = System.currentTimeMillis()
            )
        )
        val currentSettings = db.appSettingsDao().getOnce() ?: AppSettingsEntity(
            activeMemorizationGameIdsCsv = GameLibraryRegistry.defaultActiveMemorizationIds.joinToString(",")
        )
        db.appSettingsDao().upsert(currentSettings.copy(activeChildId = newId))
        return newId
    }

    suspend fun switchActiveProfile(childId: Long) {
        ensureDefaultSettingsInitialized()
        val settings = db.appSettingsDao().getOnce() ?: return
        db.appSettingsDao().upsert(settings.copy(activeChildId = childId))
    }

    suspend fun updateProfileDetails(
        childId: Long,
        name: String,
        gender: Gender,
        themeStyle: AppThemeStyle,
        difficultyLevel: DifficultyLevel
    ) {
        val existing = db.childProfileDao().getById(childId) ?: return
        db.childProfileDao().insert(
            existing.copy(
                name = name.trim().ifBlank { existing.name },
                gender = gender.name,
                themeId = themeStyle.id,
                difficultyLevel = difficultyLevel.name
            )
        )
    }

    suspend fun addPoints(childId: Long, delta: Int) {
        val existing = db.childProfileDao().getById(childId) ?: return
        db.childProfileDao().insert(
            existing.copy(points = (existing.points + delta).coerceAtLeast(0))
        )
    }

    suspend fun addUsageSeconds(childId: Long, surahNumber: Int?, seconds: Long) {
        val existing = db.childProfileDao().getById(childId) ?: return
        db.childProfileDao().insert(existing.copy(totalUsageSeconds = existing.totalUsageSeconds + seconds))
        if (surahNumber != null) {
            val sp = db.surahProgressDao().getOne(childId, surahNumber)
                ?: SurahProgressEntity(childId = childId, surahNumber = surahNumber)
            db.surahProgressDao().upsert(
                sp.copy(timeSpentSeconds = sp.timeSpentSeconds + seconds, updatedAtMs = System.currentTimeMillis())
            )
        }
    }

    suspend fun getOrCreateGameStageProgress(childId: Long, surahNumber: Int, gameId: String): GameStageProgressEntity {
        return db.gameStageProgressDao().getOne(childId, surahNumber, gameId)
            ?: GameStageProgressEntity(childId = childId, surahNumber = surahNumber, gameId = gameId)
    }

    suspend fun saveGameAudioPosition(childId: Long, surahNumber: Int, gameId: String, ayahNumber: Int, positionMs: Long) {
        val existing = getOrCreateGameStageProgress(childId, surahNumber, gameId)
        db.gameStageProgressDao().upsert(
            existing.copy(
                currentStageAyah = ayahNumber,
                savedAudioPositionMs = positionMs,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        val sp = db.surahProgressDao().getOne(childId, surahNumber)
            ?: SurahProgressEntity(childId = childId, surahNumber = surahNumber)
        db.surahProgressDao().upsert(
            sp.copy(
                currentAyahNumber = ayahNumber,
                lastPlayedGameId = gameId,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeGameStage(
        childId: Long,
        surahNumber: Int,
        gameId: String,
        completedAyahNumber: Int,
        totalSurahAyahs: Int,
        rewardPoints: Int,
        completionBonus: Int
    ): Boolean {
        val settings = db.appSettingsDao().getOnce()?.toDomain() ?: AppSettingsState()
        val existingGame = getOrCreateGameStageProgress(childId, surahNumber, gameId)
        val newCompletedStages = maxOf(existingGame.completedStagesCount, completedAyahNumber)
        val gameJustFinished = newCompletedStages >= totalSurahAyahs && !existingGame.isCompleted
        val nextAyah = if (completedAyahNumber < totalSurahAyahs) completedAyahNumber + 1 else totalSurahAyahs

        db.gameStageProgressDao().upsert(
            existingGame.copy(
                currentStageAyah = nextAyah,
                completedStagesCount = newCompletedStages,
                isCompleted = newCompletedStages >= totalSurahAyahs,
                savedAudioPositionMs = 0L,
                updatedAtMs = System.currentTimeMillis()
            )
        )

        val sp = db.surahProgressDao().getOne(childId, surahNumber)
            ?: SurahProgressEntity(childId = childId, surahNumber = surahNumber)

        val allCompleted = parseCsv(sp.completedAllGameIdsCsv).toMutableSet()
        val activeCompleted = parseCsv(sp.completedActiveGameIdsCsv).toMutableSet()

        if (newCompletedStages >= totalSurahAyahs) {
            allCompleted.add(gameId)
            if (gameId in settings.activeMemorizationGameIds) {
                activeCompleted.add(gameId)
            }
        }

        val allActiveDone = settings.activeMemorizationGameIds.isNotEmpty() &&
            settings.activeMemorizationGameIds.all { it in allCompleted }

        db.surahProgressDao().upsert(
            sp.copy(
                currentAyahNumber = nextAyah,
                completedActiveGameIdsCsv = activeCompleted.joinToString(","),
                completedAllGameIdsCsv = allCompleted.joinToString(","),
                activeGamesCompleted = allActiveDone,
                lastPlayedGameId = gameId,
                updatedAtMs = System.currentTimeMillis()
            )
        )

        val totalAward = rewardPoints + if (gameJustFinished) completionBonus else 0
        addPoints(childId, totalAward)
        return gameJustFinished
    }

    suspend fun recordQuizResult(childId: Long, result: QuizSessionResult) {
        db.quizAttemptDao().insert(
            QuizAttemptEntity(
                childId = childId,
                surahNumber = result.surahNumber,
                quizType = result.quizType.name,
                correctCount = result.correctCount,
                totalCount = result.totalCount,
                passed = result.passed,
                isFamilyContest = result.isFamilyContest,
                verifiedByEvaluator = result.verifiedByParentOrSpeech
            )
        )
        if (result.earnedPoints > 0) {
            addPoints(childId, result.earnedPoints)
        }
        val sp = db.surahProgressDao().getOne(childId, result.surahNumber)
            ?: SurahProgressEntity(childId = childId, surahNumber = result.surahNumber)

        val newQuizPassed = sp.quizPassed || result.passed
        val newFastPass = sp.fastPassUsed || (result.isFastPassAttempt && result.passed)
        val newMemVerified = sp.memorizationVerified ||
            (result.passed && result.verifiedByParentOrSpeech && result.quizType == com.example.core.model.QuizType.RECITE_FROM_MEMORY)

        db.surahProgressDao().upsert(
            sp.copy(
                quizPassed = newQuizPassed,
                fastPassUsed = newFastPass,
                memorizationVerified = newMemVerified,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun setParentMemorizationVerified(childId: Long, surahNumber: Int, verified: Boolean) {
        val sp = db.surahProgressDao().getOne(childId, surahNumber)
            ?: SurahProgressEntity(childId = childId, surahNumber = surahNumber)
        db.surahProgressDao().upsert(
            sp.copy(memorizationVerified = verified, updatedAtMs = System.currentTimeMillis())
        )
    }

    suspend fun purchaseOrEquipUpgrade(childId: Long, itemId: String): Result<Unit> {
        val item = SpaceshipCatalog.findById(itemId) ?: return Result.failure(IllegalArgumentException("آیتم یافت نشد"))
        val profileEntity = db.childProfileDao().getById(childId) ?: return Result.failure(IllegalStateException("پروفایل یافت نشد"))
        val owned = db.purchasedUpgradeDao().getAllOnce().any { it.childId == childId && it.upgradeId == itemId }

        if (!item.isDefaultUnlocked && !owned) {
            if (profileEntity.points < item.costPoints) {
                return Result.failure(IllegalStateException("امتیاز کافی نیست"))
            }
            db.childProfileDao().insert(profileEntity.copy(points = profileEntity.points - item.costPoints))
            db.purchasedUpgradeDao().insert(PurchasedUpgradeEntity(childId = childId, upgradeId = itemId))
        }

        val currentProfile = db.childProfileDao().getById(childId) ?: return Result.success(Unit)
        val cfg = currentProfile.toDomain().spaceshipConfig
        val updatedCfg = when (item.category) {
            com.example.core.model.UpgradeCategory.BODY_COLOR -> cfg.copy(bodyColorId = item.id)
            com.example.core.model.UpgradeCategory.WINGS -> cfg.copy(wingStyleId = item.id)
            com.example.core.model.UpgradeCategory.ENGINES -> cfg.copy(engineStyleId = item.id)
            com.example.core.model.UpgradeCategory.LIGHTS -> cfg.copy(lightStyleId = item.id)
            com.example.core.model.UpgradeCategory.INTERIOR -> cfg.copy(interiorDecorId = item.id)
            com.example.core.model.UpgradeCategory.ROBOT_SKIN -> cfg.copy(robotSkinId = item.id)
            com.example.core.model.UpgradeCategory.FLAG -> cfg.copy(flagStyleId = item.id)
            com.example.core.model.UpgradeCategory.BADGE -> cfg.copy(badgeStyleId = item.id)
        }
        db.childProfileDao().insert(
            currentProfile.copy(spaceshipConfigJson = shipAdapter.toJson(updatedCfg))
        )
        return Result.success(Unit)
    }

    suspend fun updateActiveMemorizationGames(gameIds: Set<String>): Result<Unit> {
        ensureDefaultSettingsInitialized()
        val validIds = gameIds.filter { GameLibraryRegistry.findById(it)?.category == com.example.core.model.GameCategory.MEMORIZATION }.toSet()
        if (validIds.size < 2) {
            return Result.failure(IllegalArgumentException("حداقل دو بازی حفظ قرآن باید فعال بماند."))
        }
        val current = db.appSettingsDao().getOnce() ?: return Result.success(Unit)
        db.appSettingsDao().upsert(current.copy(activeMemorizationGameIdsCsv = validIds.joinToString(",")))
        return Result.success(Unit)
    }

    suspend fun updateParentSettings(
        gamesLocked: Boolean? = null,
        quranVol: Int? = null,
        musicVol: Int? = null,
        sfxVol: Int? = null,
        dailyLimitMinutes: Int? = null,
        newPin: String? = null
    ) {
        ensureDefaultSettingsInitialized()
        val current = db.appSettingsDao().getOnce() ?: return
        db.appSettingsDao().upsert(
            current.copy(
                gamesLockedByParent = gamesLocked ?: current.gamesLockedByParent,
                quranVolumePercent = quranVol ?: current.quranVolumePercent,
                musicVolumePercent = musicVol ?: current.musicVolumePercent,
                sfxVolumePercent = sfxVol ?: current.sfxVolumePercent,
                dailyLimitMinutes = dailyLimitMinutes ?: current.dailyLimitMinutes,
                parentPin = newPin?.takeIf { it.length >= 4 } ?: current.parentPin
            )
        )
    }

    suspend fun exportBackupJson(): String {
        val settings = db.appSettingsDao().getOnce()
        val payload = BackupPayload(
            exportedAtMs = System.currentTimeMillis(),
            settings = settings?.let {
                BackupSettings(
                    parentPin = it.parentPin,
                    activeChildId = it.activeChildId,
                    gamesLockedByParent = it.gamesLockedByParent,
                    activeMemorizationGameIdsCsv = it.activeMemorizationGameIdsCsv,
                    quranVolumePercent = it.quranVolumePercent,
                    musicVolumePercent = it.musicVolumePercent,
                    sfxVolumePercent = it.sfxVolumePercent,
                    dailyLimitMinutes = it.dailyLimitMinutes
                )
            },
            profiles = db.childProfileDao().getAllOnce().map {
                BackupProfile(it.id, it.name, it.gender, it.themeId, it.difficultyLevel, it.points, it.spaceshipConfigJson, it.totalUsageSeconds, it.createdAtMs)
            },
            surahProgress = db.surahProgressDao().getAllOnce().map {
                BackupSurahProgress(it.childId, it.surahNumber, it.currentAyahNumber, it.completedActiveGameIdsCsv, it.completedAllGameIdsCsv, it.activeGamesCompleted, it.quizPassed, it.memorizationVerified, it.fastPassUsed, it.timeSpentSeconds, it.lastPlayedGameId, it.updatedAtMs)
            },
            gameProgress = db.gameStageProgressDao().getAllOnce().map {
                BackupGameProgress(it.childId, it.surahNumber, it.gameId, it.currentStageAyah, it.completedStagesCount, it.isCompleted, it.savedAudioPositionMs, it.updatedAtMs)
            },
            quizAttempts = db.quizAttemptDao().getAllOnce().map {
                BackupQuizAttempt(it.childId, it.surahNumber, it.quizType, it.correctCount, it.totalCount, it.passed, it.isFamilyContest, it.verifiedByEvaluator, it.timestampMs)
            },
            upgrades = db.purchasedUpgradeDao().getAllOnce().map {
                BackupUpgrade(it.childId, it.upgradeId, it.purchasedAtMs)
            },
            audioTimings = db.customAudioTimingDao().getAllOnce().map {
                BackupAudioTiming(it.surahNumber, it.ayahNumber, it.startMs, it.endMs, it.verified)
            }
        )
        return backupAdapter.toJson(payload)
    }

    suspend fun restoreBackupJson(json: String): Result<Unit> {
        return try {
            val payload = backupAdapter.fromJson(json) ?: return Result.failure(IllegalArgumentException("فایل پشتیبان نامعتبر است"))
            db.childProfileDao().deleteAll()
            db.surahProgressDao().deleteAll()
            db.gameStageProgressDao().deleteAll()
            db.quizAttemptDao().deleteAll()
            db.purchasedUpgradeDao().deleteAll()
            db.customAudioTimingDao().deleteAll()

            payload.profiles.forEach {
                db.childProfileDao().insert(
                    ChildProfileEntity(it.id, it.name, it.gender, it.themeId, it.difficultyLevel, it.points, it.spaceshipConfigJson, it.totalUsageSeconds, it.createdAtMs)
                )
            }
            payload.surahProgress.forEach {
                db.surahProgressDao().upsert(
                    SurahProgressEntity(it.childId, it.surahNumber, it.currentAyahNumber, it.completedActiveGameIdsCsv, it.completedAllGameIdsCsv, it.activeGamesCompleted, it.quizPassed, it.memorizationVerified, it.fastPassUsed, it.timeSpentSeconds, it.lastPlayedGameId, it.updatedAtMs)
                )
            }
            payload.gameProgress.forEach {
                db.gameStageProgressDao().upsert(
                    GameStageProgressEntity(it.childId, it.surahNumber, it.gameId, it.currentStageAyah, it.completedStagesCount, it.isCompleted, it.savedAudioPositionMs, it.updatedAtMs)
                )
            }
            payload.quizAttempts.forEach {
                db.quizAttemptDao().insert(
                    QuizAttemptEntity(childId = it.childId, surahNumber = it.surahNumber, quizType = it.quizType, correctCount = it.correctCount, totalCount = it.totalCount, passed = it.passed, isFamilyContest = it.isFamilyContest, verifiedByEvaluator = it.verifiedByEvaluator, timestampMs = it.timestampMs)
                )
            }
            payload.upgrades.forEach {
                db.purchasedUpgradeDao().insert(PurchasedUpgradeEntity(it.childId, it.upgradeId, it.purchasedAtMs))
            }
            if (payload.audioTimings.isNotEmpty()) {
                db.customAudioTimingDao().upsertAll(
                    payload.audioTimings.map { CustomAudioTimingEntity(it.surahNumber, it.ayahNumber, it.startMs, it.endMs, it.verified) }
                )
            }
            payload.settings?.let {
                db.appSettingsDao().upsert(
                    AppSettingsEntity(1, it.parentPin, it.activeChildId, it.gamesLockedByParent, it.activeMemorizationGameIdsCsv, it.quranVolumePercent, it.musicVolumePercent, it.sfxVolumePercent, it.dailyLimitMinutes)
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun ChildProfileEntity.toDomain(): ChildProfile {
        val g = runCatching { Gender.valueOf(gender) }.getOrDefault(Gender.GIRL)
        val t = AppThemeStyle.entries.find { it.id == themeId } ?: AppThemeStyle.COSMIC_TEAL
        val d = runCatching { DifficultyLevel.valueOf(difficultyLevel) }.getOrDefault(DifficultyLevel.AGE_6_9)
        val ship = runCatching { shipAdapter.fromJson(spaceshipConfigJson) }.getOrNull() ?: SpaceshipConfig()
        return ChildProfile(id, name, g, t, d, points, ship, totalUsageSeconds, createdAtMs)
    }

    private fun AppSettingsEntity.toDomain(): AppSettingsState {
        val parsed = parseCsv(activeMemorizationGameIdsCsv)
        val active = if (parsed.size >= 2) parsed else GameLibraryRegistry.defaultActiveMemorizationIds
        return AppSettingsState(
            parentPin = parentPin,
            activeChildId = activeChildId,
            gamesLockedByParent = gamesLockedByParent,
            activeMemorizationGameIds = active,
            quranVolumePercent = quranVolumePercent,
            musicVolumePercent = musicVolumePercent,
            sfxVolumePercent = sfxVolumePercent,
            dailyLimitMinutes = dailyLimitMinutes
        )
    }

    private fun parseCsv(csv: String): Set<String> =
        csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    companion object {
        fun computePlanetStatus(
            memorizationVerified: Boolean,
            quizPassed: Boolean,
            activeGamesCompleted: Boolean,
            completedAnyGame: Boolean,
            currentAyah: Int,
            timeSpent: Long
        ): PlanetStatus = when {
            memorizationVerified -> PlanetStatus.MEMORIZATION_VERIFIED
            quizPassed -> PlanetStatus.QUIZ_PASSED
            activeGamesCompleted -> PlanetStatus.ACTIVE_GAMES_COMPLETED
            completedAnyGame -> PlanetStatus.GAMES_IN_PROGRESS
            currentAyah > 1 || timeSpent > 0L -> PlanetStatus.LEARNING
            else -> PlanetStatus.NOT_STARTED
        }
    }
}
