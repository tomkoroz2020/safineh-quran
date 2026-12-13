package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.AppThemeStyle
import com.example.core.model.AudioAssetStatus
import com.example.core.model.DifficultyLevel
import com.example.core.model.Gender
import com.example.core.model.PlanetStatus
import com.example.core.model.QuizSessionResult
import com.example.core.model.QuizType
import com.example.core.model.TimingVerificationStatus
import com.example.data.local.SafinehDatabase
import com.example.data.repo.ProgressRepository
import com.example.data.repo.QuranRepository
import com.example.domain.GameLibraryRegistry
import com.example.domain.QuizGenerator
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.SafinehTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SafinehFunctionalTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: SafinehDatabase
    private lateinit var quranRepo: QuranRepository
    private lateinit var progressRepo: ProgressRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SafinehDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        quranRepo = QuranRepository(context, db.customAudioTimingDao())
        progressRepo = ProgressRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `quran dataset has 38 surahs and exact ayah counts`() {
        val surahs = quranRepo.getAllSurahs()
        assertEquals(38, surahs.size)
        assertEquals(7, surahs.first { it.number == 1 }.ayahCount)
        assertEquals(40, surahs.first { it.number == 78 }.ayahCount)
        assertEquals(3, surahs.first { it.number == 108 }.ayahCount)
        assertEquals(4, surahs.first { it.number == 112 }.ayahCount)
        assertEquals(6, surahs.first { it.number == 114 }.ayahCount)
        assertTrue(surahs.all { it.textVerified && it.ayahs.size == it.ayahCount })
    }

    @Test
    fun `audio manifest bundles all 38 hananeh khalafi mp3s offline with verified per-ayah timings`() = runTest {
        val surahs = quranRepo.getAllSurahs()
        assertEquals(38, surahs.size)
        for (s in surahs) {
            val resolved = quranRepo.resolveAudioForSurah(s.number)
            assertEquals("حنانه خلفی", resolved.reciter)
            assertEquals("Missing raw resource for surah ${s.number}", AudioAssetStatus.AVAILABLE_BUNDLED, resolved.status)
            assertTrue("Expected rawResId != 0 for surah ${s.number}", resolved.rawResId != 0)
            assertEquals("Expected VERIFIED timingStatus for surah ${s.number}", TimingVerificationStatus.VERIFIED, resolved.timingStatus)
            assertEquals("Timing count mismatch for surah ${s.number}", s.ayahCount, resolved.timings.size)
            for (t in resolved.timings) {
                assertTrue("Invalid start/end timing for surah ${s.number} ayah ${t.ayahNumber}", t.startMs != null && t.endMs != null && t.endMs!! > t.startMs!!)
            }
        }
    }

    @Test
    fun `game library has 30 distinct games and surah stages differ across surahs`() {
        assertEquals(30, GameLibraryRegistry.allGames.size)
        assertEquals(5, GameLibraryRegistry.defaultActiveMemorizationIds.size)

        val nas = quranRepo.getSurah(114)!!
        val ikhlas = quranRepo.getSurah(112)!!
        val fishing = GameLibraryRegistry.findById("smart_fishing")!!

        val nasSpec = GameLibraryRegistry.buildStageSpec(nas, 1, fishing)
        val ikhlasSpec = GameLibraryRegistry.buildStageSpec(ikhlas, 1, fishing)

        assertNotEquals(nasSpec.biomeLabelFa, ikhlasSpec.biomeLabelFa)
        assertNotEquals(nasSpec.collectibleLabelFa, ikhlasSpec.collectibleLabelFa)
    }

    @Test
    fun `cannot drop active memorization games below two`() = runTest {
        progressRepo.ensureDefaultSettingsInitialized()
        val failResult = progressRepo.updateActiveMemorizationGames(setOf("smart_fishing"))
        assertTrue(failResult.isFailure)

        val okResult = progressRepo.updateActiveMemorizationGames(setOf("smart_fishing", "space_maze"))
        assertTrue(okResult.isSuccess)
    }

    @Test
    fun `stage completion quiz pass and memorization verification remain strictly separate`() = runTest {
        val childId = progressRepo.createProfile("زهرا", Gender.GIRL, AppThemeStyle.COSMIC_TEAL, DifficultyLevel.AGE_6_9)
        val kawthar = quranRepo.getSurah(108)!! // 3 ayahs
        val activeGames = progressRepo.settingsFlow.first().activeMemorizationGameIds.toList()

        // Complete 2 active games -> Fast Pass eligible, NOT activeGamesCompleted, NOT quizPassed, NOT memorizationVerified
        activeGames.take(2).forEach { gameId ->
            for (ayah in 1..kawthar.ayahCount) {
                progressRepo.completeGameStage(childId, 108, gameId, ayah, kawthar.ayahCount, 12, 30)
            }
        }
        var summary = progressRepo.observeSurahProgressForActiveChild().first()[108]!!
        assertEquals(2, summary.completedAllGameIds.size)
        assertFalse(summary.activeGamesCompleted)
        assertFalse(summary.quizPassed)
        assertFalse(summary.memorizationVerified)
        assertEquals(PlanetStatus.GAMES_IN_PROGRESS, summary.planetStatus)

        // Pass Fast-Pass quiz -> quizPassed becomes true, memorizationVerified stays false
        progressRepo.recordQuizResult(
            childId,
            QuizSessionResult(108, QuizType.CHOOSE_CORRECT_AYAH, 3, 3, true, 50, true, false, false)
        )
        summary = progressRepo.observeSurahProgressForActiveChild().first()[108]!!
        assertTrue(summary.quizPassed)
        assertTrue(summary.fastPassUsed)
        assertFalse(summary.memorizationVerified)
        assertEquals(PlanetStatus.QUIZ_PASSED, summary.planetStatus)

        // Complete remaining active games after Fast-Pass still works!
        activeGames.drop(2).forEach { gameId ->
            for (ayah in 1..kawthar.ayahCount) {
                progressRepo.completeGameStage(childId, 108, gameId, ayah, kawthar.ayahCount, 12, 30)
            }
        }
        summary = progressRepo.observeSurahProgressForActiveChild().first()[108]!!
        assertTrue(summary.activeGamesCompleted)

        // Only parent/recitation verification marks memorizationVerified = true
        progressRepo.setParentMemorizationVerified(childId, 108, true)
        summary = progressRepo.observeSurahProgressForActiveChild().first()[108]!!
        assertTrue(summary.memorizationVerified)
        assertEquals(PlanetStatus.MEMORIZATION_VERIFIED, summary.planetStatus)
    }

    @Test
    fun `backup export and restore preserves profile and progress offline`() = runTest {
        val childId = progressRepo.createProfile("علی", Gender.BOY, AppThemeStyle.ROYAL_INDIGO, DifficultyLevel.AGE_10_14)
        progressRepo.completeGameStage(childId, 112, "smart_fishing", 1, 4, 20, 0)
        val json = progressRepo.exportBackupJson()

        // Wipe and restore
        db.childProfileDao().deleteAll()
        db.surahProgressDao().deleteAll()
        val restoreRes = progressRepo.restoreBackupJson(json)
        assertTrue(restoreRes.isSuccess)

        val restoredProfile = progressRepo.activeProfileFlow.first()
        assertEquals("علی", restoredProfile?.name)
        assertEquals(70, restoredProfile?.points) // 50 welcome + 20 stage
    }

    @Test
    fun `quiz generator produces valid randomized questions across age levels`() {
        val surahs = quranRepo.getAllSurahs()
        val ikhlas = surahs.first { it.number == 112 }
        val q1 = QuizGenerator.generateQuiz(ikhlas, surahs, DifficultyLevel.AGE_3_5, seed = 10L)
        val q2 = QuizGenerator.generateQuiz(ikhlas, surahs, DifficultyLevel.AGE_10_14, seed = 20L)
        assertTrue(q1.isNotEmpty())
        assertTrue(q2.isNotEmpty())
    }

    @Test
    fun `onboarding and about screens display required persian texts`() {
        composeTestRule.setContent {
            SafinehTheme {
                OnboardingScreen(onCreateProfile = { _, _, _, _ -> })
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("سلام قهرمان قرآنی! 🚀").assertIsDisplayed()
        composeTestRule.onNodeWithText("به سفینه نور خوش اومدی!").assertIsDisplayed()
        composeTestRule.onNodeWithText("اول بهم بگو اسمت چیه؟").assertIsDisplayed()
    }

    @Test
    fun `about screen displays bismillah and author credit`() {
        composeTestRule.setContent {
            SafinehTheme {
                AboutScreen(onBack = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("بسم الله الرحمن الرحیم").assertIsDisplayed()
        composeTestRule.onNodeWithText("طراح و برنامه نویس : علی حسنی").assertIsDisplayed()
    }
}
