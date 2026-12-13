package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlayerState
import com.example.audio.CentralAudioService
import com.example.core.model.AppThemeStyle
import com.example.core.model.AyahTiming
import com.example.core.model.ChildProfile
import com.example.core.model.DifficultyLevel
import com.example.core.model.FamilyContestConfig
import com.example.core.model.Gender
import com.example.core.model.PlanetStatus
import com.example.core.model.QuizSessionResult
import com.example.core.model.Surah
import com.example.core.model.SurahProgressSummary
import com.example.data.local.GameStageProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SafinehDatabase
import com.example.data.repo.AppSettingsState
import com.example.data.repo.ProgressRepository
import com.example.data.repo.QuranRepository
import com.example.data.repo.ResolvedSurahAudio
import com.example.domain.CompanionMessages
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class SafinehUiState(
    val isLoading: Boolean = true,
    val profiles: List<ChildProfile> = emptyList(),
    val activeProfile: ChildProfile? = null,
    val settings: AppSettingsState = AppSettingsState(),
    val surahs: List<Surah> = emptyList(),
    val surahProgress: Map<Int, SurahProgressSummary> = emptyMap(),
    val gameProgressList: List<GameStageProgressEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val unlockedUpgrades: Set<String> = emptySet(),
    val nooriMessage: String = "به سفینه نور خوش اومدی!",
    val dailyLimitReached: Boolean = false
)

class SafinehViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SafinehDatabase.getInstance(application)
    val quranRepo = QuranRepository(application, db.customAudioTimingDao())
    val progressRepo = ProgressRepository(db)
    val audioService = CentralAudioService(application, quranRepo)

    val audioState: StateFlow<AudioPlayerState> = audioService.state

    private val _nooriMessage = MutableStateFlow("سلام قهرمان! سفینه نور آماده پرواز است!")
    private val _activeSurahTimerNumber = MutableStateFlow<Int?>(null)
    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    val uiState: StateFlow<SafinehUiState> = combine(
        progressRepo.allProfilesFlow,
        progressRepo.activeProfileFlow,
        progressRepo.settingsFlow,
        progressRepo.observeSurahProgressForActiveChild(),
        progressRepo.observeGameProgressForActiveChild(),
        progressRepo.observeQuizAttemptsForActiveChild(),
        progressRepo.observeUnlockedUpgradesForActiveChild(),
        _nooriMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profiles = values[0] as List<ChildProfile>
        val activeProfile = values[1] as ChildProfile?
        val settings = values[2] as AppSettingsState
        @Suppress("UNCHECKED_CAST")
        val surahProgress = values[3] as Map<Int, SurahProgressSummary>
        @Suppress("UNCHECKED_CAST")
        val gameProgress = values[4] as List<GameStageProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val quizAttempts = values[5] as List<QuizAttemptEntity>
        @Suppress("UNCHECKED_CAST")
        val upgrades = values[6] as Set<String>
        val msg = values[7] as String

        val limitExceeded = activeProfile != null &&
            settings.dailyLimitMinutes > 0 &&
            (activeProfile.totalUsageSeconds / 60L) >= settings.dailyLimitMinutes * 30L // generous cumulative threshold indicator

        SafinehUiState(
            isLoading = false,
            profiles = profiles,
            activeProfile = activeProfile,
            settings = settings,
            surahs = quranRepo.getAllSurahs(),
            surahProgress = surahProgress,
            gameProgressList = gameProgress,
            quizAttempts = quizAttempts,
            unlockedUpgrades = upgrades,
            nooriMessage = msg,
            dailyLimitReached = limitExceeded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SafinehUiState()
    )

    init {
        viewModelScope.launch {
            progressRepo.ensureDefaultSettingsInitialized()
        }
        viewModelScope.launch {
            progressRepo.settingsFlow.collectLatest { s ->
                audioService.applyParentVolumePreferences(
                    s.quranVolumePercent,
                    s.musicVolumePercent,
                    s.sfxVolumePercent
                )
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                val profile = uiState.value.activeProfile
                if (profile != null) {
                    progressRepo.addUsageSeconds(profile.id, _activeSurahTimerNumber.value, 15L)
                }
            }
        }
    }

    fun clearNotice() {
        _uiNotice.value = null
    }

    fun setActiveSurahForTimer(surahNumber: Int?) {
        _activeSurahTimerNumber.value = surahNumber
    }

    fun createProfile(name: String, gender: Gender, themeStyle: AppThemeStyle, difficulty: DifficultyLevel) {
        viewModelScope.launch {
            progressRepo.createProfile(name, gender, themeStyle, difficulty)
            _nooriMessage.value = CompanionMessages.homeGreeting(name.ifBlank { "قهرمان" })
        }
    }

    fun switchProfile(childId: Long) {
        viewModelScope.launch {
            progressRepo.switchActiveProfile(childId)
            val found = uiState.value.profiles.find { it.id == childId }
            if (found != null) {
                _nooriMessage.value = CompanionMessages.homeGreeting(found.name)
            }
        }
    }

    fun updateProfile(childId: Long, name: String, gender: Gender, themeStyle: AppThemeStyle, difficulty: DifficultyLevel) {
        viewModelScope.launch {
            progressRepo.updateProfileDetails(childId, name, gender, themeStyle, difficulty)
            _uiNotice.value = "مشخصات پروفایل ذخیره شد."
        }
    }

    fun startOrResumeGameStage(surahNumber: Int, gameId: String, savedAyah: Int, forceRestart: Boolean = true) {
        viewModelScope.launch {
            audioService.prepareAndPlayAyah(
                surahNumber = surahNumber,
                ayahNumber = savedAyah,
                preserveIfSameSurahAndAyah = !forceRestart
            )
            val profile = uiState.value.activeProfile ?: return@launch
            progressRepo.saveGameAudioPosition(
                childId = profile.id,
                surahNumber = surahNumber,
                gameId = gameId,
                ayahNumber = savedAyah,
                positionMs = audioState.value.positionMs
            )
        }
    }

    fun replayCurrentStageAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            audioService.prepareAndPlayAyah(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                preserveIfSameSurahAndAyah = false
            )
        }
    }

    fun pauseAudioOnExit() {
        audioService.pauseForExit()
    }

    fun completeCurrentGameStage(
        surah: Surah,
        gameId: String,
        ayahNumber: Int,
        rewardPoints: Int,
        completionBonus: Int,
        onResult: (gameCompleted: Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val profile = uiState.value.activeProfile ?: return@launch
            val gameCompleted = progressRepo.completeGameStage(
                childId = profile.id,
                surahNumber = surah.number,
                gameId = gameId,
                completedAyahNumber = ayahNumber,
                totalSurahAyahs = surah.ayahCount,
                rewardPoints = rewardPoints,
                completionBonus = completionBonus
            )
            audioService.playSoftSfx(isSuccess = true)
            _nooriMessage.value = if (gameCompleted) {
                CompanionMessages.surahCompleted(profile.name, surah.persianName)
            } else {
                CompanionMessages.stageSuccess(profile.name)
            }
            onResult(gameCompleted)
        }
    }

    fun recordQuizResult(result: QuizSessionResult) {
        viewModelScope.launch {
            val profile = uiState.value.activeProfile ?: return@launch
            progressRepo.recordQuizResult(profile.id, result)
            val surahName = quranRepo.getSurah(result.surahNumber)?.persianName ?: ""
            _nooriMessage.value = if (result.passed) {
                CompanionMessages.surahCompleted(profile.name, surahName)
            } else {
                CompanionMessages.gentleRetry(profile.name)
            }
        }
    }

    fun purchaseOrEquipUpgrade(itemId: String) {
        viewModelScope.launch {
            val profile = uiState.value.activeProfile ?: return@launch
            val res = progressRepo.purchaseOrEquipUpgrade(profile.id, itemId)
            res.onFailure {
                _uiNotice.value = it.message ?: "امکان خرید وجود ندارد"
            }.onSuccess {
                audioService.playSoftSfx(isSuccess = true)
                _uiNotice.value = "سفینه نور با موفقیت شخصی‌سازی شد!"
            }
        }
    }

    fun updateActiveMemorizationGames(gameIds: Set<String>) {
        viewModelScope.launch {
            val res = progressRepo.updateActiveMemorizationGames(gameIds)
            res.onFailure {
                _uiNotice.value = it.message
            }.onSuccess {
                _uiNotice.value = "فهرست بازی‌های حفظ قرآن در تمام سیاره‌ها به‌روزرسانی شد."
            }
        }
    }

    fun updateParentSettings(
        gamesLocked: Boolean? = null,
        quranVol: Int? = null,
        musicVol: Int? = null,
        sfxVol: Int? = null,
        dailyLimitMinutes: Int? = null,
        newPin: String? = null
    ) {
        viewModelScope.launch {
            progressRepo.updateParentSettings(gamesLocked, quranVol, musicVol, sfxVol, dailyLimitMinutes, newPin)
            _uiNotice.value = "تنظیمات والدین ذخیره شد."
        }
    }

    fun setParentMemorizationVerified(childId: Long, surahNumber: Int, verified: Boolean) {
        viewModelScope.launch {
            progressRepo.setParentMemorizationVerified(childId, surahNumber, verified)
            _uiNotice.value = if (verified) "تأیید حفظ واقعی سوره ثبت شد." else "تأیید حفظ لغو شد."
        }
    }

    suspend fun getResolvedAudio(surahNumber: Int): ResolvedSurahAudio =
        quranRepo.resolveAudioForSurah(surahNumber)

    fun importSurahAudioMp3(surahNumber: Int, uri: Uri) {
        viewModelScope.launch {
            val ok = quranRepo.importLocalAudioFromUri(surahNumber, uri)
            _uiNotice.value = if (ok) {
                "فایل صوتی تلاوت سوره $surahNumber با موفقیت ذخیره شد."
            } else {
                "خطا در بارگذاری فایل صوتی انتخاب‌شده."
            }
        }
    }

    fun saveAyahTimings(surahNumber: Int, timings: List<AyahTiming>) {
        viewModelScope.launch {
            quranRepo.saveVerifiedAyahTimings(surahNumber, timings)
            _uiNotice.value = "زمان‌بندی دقیق آیات سوره $surahNumber ذخیره و تأیید شد."
        }
    }

    suspend fun exportBackupJson(): String = progressRepo.exportBackupJson()

    fun restoreBackupJson(json: String) {
        viewModelScope.launch {
            val res = progressRepo.restoreBackupJson(json)
            res.onSuccess {
                _uiNotice.value = "پشتیبان با موفقیت بازیابی شد!"
            }.onFailure {
                _uiNotice.value = "خطا در بازیابی فایل پشتیبان: ${it.message}"
            }
        }
    }

    fun refreshNooriGreeting() {
        val name = uiState.value.activeProfile?.name ?: "قهرمان"
        _nooriMessage.value = CompanionMessages.homeGreeting(name)
    }

    override fun onCleared() {
        super.onCleared()
        audioService.release()
    }
}
