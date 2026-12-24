package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.DivyaPanchangDatabase
import com.example.data.repository.PanchangRepository
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.calendar.HinduCalendarEngine
import com.example.domain.model.*
import com.example.domain.muhurat.MuhuratEngine
import com.example.ui.screens.calendar.CalendarScreen
import com.example.ui.theme.DivyaPanchangTheme
import com.example.viewmodel.CalendarUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalendarRoomAndUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: DivyaPanchangDatabase
    private lateinit var repository: PanchangRepository
    private val engine = DrikGanitaEngine()
    private val calEngine = HinduCalendarEngine(engine)
    private val muhuratEngine = MuhuratEngine(engine)

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DivyaPanchangDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PanchangRepository(
            engine = engine,
            calendarEngine = calEngine,
            muhuratEngine = muhuratEngine,
            calendarCacheDao = db.calendarCacheDao()
        )
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `room database lazy loads indexed historical and future months offline`() = runBlocking {
        val dao = db.calendarCacheDao()
        val loc = PresetLocations.MOTIHARI
        val trad = RegionalTradition.TIRHUT

        // Cold miss -> computes & caches Oct 1582 and Dec 3000 with Moonrise/Moonset
        val (days1582, fests1582) = repository.getMonthCalendar(1582, 10, loc, trad)
        assertEquals(31, days1582.size)
        assertTrue(fests1582.all { it.isCalculatedProjection })

        val cached1582 = dao.getMonthDays(loc.id, trad.name, 1582, 10)
        assertEquals(31, cached1582.size)
        assertTrue(cached1582.all { it.hasMoonRiseSetComputed && it.validationPassed })

        val (days3000, _) = repository.getMonthCalendar(3000, 12, loc, trad)
        assertEquals(31, days3000.size)

        // Second call hits Room cache cleanly
        val (days3000Cached, _) = repository.getMonthCalendar(3000, 12, loc, trad)
        assertEquals(days3000.map { it.isoDate }, days3000Cached.map { it.isoDate })
        assertEquals(days3000.map { it.tithiNumber }, days3000Cached.map { it.tithiNumber })

        // Verify DailyPanchang cache stores and restores offline
        val panchang1000 = repository.getDailyPanchang(1000, 1, 1, loc, trad)
        val cachedPanchang = dao.getDailyPanchang(loc.id, trad.name, "1000-01-01")
        assertNotNull(cachedPanchang)
        assertEquals(panchang1000.tithi.number, cachedPanchang!!.toDomain().tithi.number)
    }

    @Test
    fun `automated pipeline populates Room manifests and emits stats flow`() = runBlocking {
        val loc = PresetLocations.MOTIHARI
        val trad = RegionalTradition.BIHAR

        val reports = repository.runAutomatedCalendarPipeline(
            location = loc,
            tradition = trad,
            verifiedCoreOnly = true
        )
        assertEquals(201, reports.size)
        assertTrue(reports.all { it.passed })

        val status = repository.observePipelineStatus(loc, trad).first()
        assertEquals(201, status.verifiedCoreYearsCached)
        assertEquals(201, status.totalYearsCached)
        assertEquals(73_414, status.totalDaysCached)
        assertTrue(status.lastValidationPassed)
    }

    @Test
    fun `calendar screen displays 1000-3000 AD controls, confidence badge, and pipeline card in Saffron Divine`() {
        val (days, fests) = calEngine.generateMonthCalendar(1450, 10, PresetLocations.MOTIHARI, RegionalTradition.MAITHIL)
        composeTestRule.setContent {
            DivyaPanchangTheme {
                CalendarScreen(
                    state = CalendarUiState(
                        isLoading = false,
                        year = 1450,
                        month = 10,
                        eraRuleMode = EraRuleMode.HISTORICAL_ASTRONOMICAL,
                        confidence = CalculationConfidence.LOW_DELTA_T_UNCERTAIN,
                        days = days,
                        monthFestivals = fests,
                        preferences = UserPreferences(language = AppLanguage.EN)
                    ),
                    onPrevMonth = {},
                    onNextMonth = {},
                    onSelectYearMonth = { _, _ -> },
                    onSelectCategory = {},
                    onOpenFestival = {},
                    onScheduleReminder = {},
                    onClearFeedback = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calendar_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cal_year_picker_trigger").assertIsDisplayed()
        composeTestRule.onNodeWithTag("calendar_era_confidence_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("October 1450 AD", substring = true).assertIsDisplayed()
    }
}
