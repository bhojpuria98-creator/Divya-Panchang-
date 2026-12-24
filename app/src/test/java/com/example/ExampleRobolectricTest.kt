package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SeedMantras
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.calendar.HinduCalendarEngine
import com.example.domain.model.*
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.mantra.MantraScreen
import com.example.ui.screens.panchang.PanchangScreen
import com.example.ui.theme.DivyaPanchangTheme
import com.example.viewmodel.MantraUiState
import com.example.viewmodel.PanchangUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context returns Divya Panchang`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Divya Panchang", appName)
    }

    @Test
    fun `home screen renders Motihari panchang and quick access tiles`() {
        val engine = DrikGanitaEngine()
        val calEngine = HinduCalendarEngine(engine)
        val prefs = UserPreferences()
        val panchang = engine.calculateDailyPanchang(2027, 1, 15, prefs.location, prefs.tradition)
        val fests = calEngine.generateMonthCalendar(2027, 1, prefs.location, prefs.tradition).second

        composeTestRule.setContent {
            DivyaPanchangTheme {
                HomeScreen(
                    state = PanchangUiState.Success(
                        panchang = panchang,
                        nextFestival = fests.firstOrNull(),
                        nextEkadashi = fests.firstOrNull { it.category == FestivalCategory.EKADASHI },
                        preferences = prefs
                    ),
                    onToggleLanguage = {},
                    onNavigatePanchang = {},
                    onNavigateCalendar = {},
                    onNavigateKundli = {},
                    onNavigateMuhurat = {},
                    onNavigateMantra = {},
                    onNavigateBbhagti = {},
                    onNavigateSettings = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_language_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hero_open_panchang_btn").assertIsDisplayed()
    }

    @Test
    fun `home screen renders Saffron Divine Dark mode cleanly`() {
        val engine = DrikGanitaEngine()
        val calEngine = HinduCalendarEngine(engine)
        val prefs = UserPreferences(language = AppLanguage.HI, themeMode = AppThemeMode.DARK)
        val panchang = engine.calculateDailyPanchang(2027, 1, 15, prefs.location, prefs.tradition)
        val fests = calEngine.generateMonthCalendar(2027, 1, prefs.location, prefs.tradition).second

        composeTestRule.setContent {
            DivyaPanchangTheme(themeMode = AppThemeMode.DARK, animationMode = AnimationMode.DISABLED) {
                HomeScreen(
                    state = PanchangUiState.Success(
                        panchang = panchang,
                        nextFestival = fests.firstOrNull(),
                        nextEkadashi = fests.firstOrNull { it.category == FestivalCategory.EKADASHI },
                        preferences = prefs
                    ),
                    onToggleLanguage = {},
                    onNavigatePanchang = {},
                    onNavigateCalendar = {},
                    onNavigateKundli = {},
                    onNavigateMuhurat = {},
                    onNavigateMantra = {},
                    onNavigateBbhagti = {},
                    onNavigateSettings = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("quick_kundli_card"))
        composeTestRule.onNodeWithTag("quick_kundli_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("quick_bbhagti_card"))
        composeTestRule.onNodeWithTag("quick_bbhagti_card").assertIsDisplayed()
    }

    @Test
    fun `panchang screen displays date controls and method metadata`() {
        val engine = DrikGanitaEngine()
        val prefs = UserPreferences(language = AppLanguage.EN)
        val panchang = engine.calculateDailyPanchang(2027, 4, 15, prefs.location, prefs.tradition)

        composeTestRule.setContent {
            DivyaPanchangTheme {
                PanchangScreen(
                    state = PanchangUiState.Success(panchang, null, null, prefs),
                    onPrevDay = {},
                    onNextDay = {},
                    onToday = {},
                    onPickDate = { _, _, _ -> },
                    onOpenSettings = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("panchang_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("panchang_pick_date").assertIsDisplayed()
    }

    @Test
    fun `mantra reader displays 108 japa counter and increments`() {
        var count = 0
        val sample = SeedMantras.all.first()
        composeTestRule.setContent {
            DivyaPanchangTheme {
                MantraScreen(
                    state = MantraUiState(
                        items = SeedMantras.all,
                        activeMantra = sample,
                        currentJapaCount = count
                    ),
                    onSelectCategory = {},
                    onToggleFavoritesOnly = {},
                    onSearchChange = {},
                    onOpenMantra = {},
                    onToggleFavorite = {},
                    onSelectRepeatTarget = {},
                    onIncrementJapa = { count++ },
                    onResetJapa = { count = 0 },
                    onToggleRecitation = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mantra_reader").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mantra_reader").performScrollToNode(hasTestTag("japa_tap_button"))
        composeTestRule.onNodeWithTag("japa_tap_button").performClick()
        assertEquals(1, count)
    }
}
