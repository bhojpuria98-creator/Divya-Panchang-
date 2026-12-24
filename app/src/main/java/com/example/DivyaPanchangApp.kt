package com.example

import android.app.Application
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.db.DivyaPanchangDatabase
import com.example.data.remote.BbhagtiRssFetcher
import com.example.data.remote.YouTubeApiService
import com.example.data.repository.*
import com.example.domain.astronomy.AstronomicalEngine
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.calendar.HinduCalendarEngine
import com.example.domain.kundli.KundliEngine
import com.example.domain.muhurat.MuhuratEngine
import com.example.notifications.BbhagtiNewVideoChecker
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(application: Application) {

    val database: DivyaPanchangDatabase by lazy {
        DivyaPanchangDatabase.getInstance(application)
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(application)
    }

    val astronomicalEngine: AstronomicalEngine by lazy {
        DrikGanitaEngine()
    }

    val hinduCalendarEngine: HinduCalendarEngine by lazy {
        HinduCalendarEngine(astronomicalEngine)
    }

    val kundliEngine: KundliEngine by lazy {
        KundliEngine(astronomicalEngine)
    }

    val muhuratEngine: MuhuratEngine by lazy {
        MuhuratEngine(astronomicalEngine)
    }

    val panchangRepository: PanchangRepository by lazy {
        PanchangRepository(
            engine = astronomicalEngine,
            calendarEngine = hinduCalendarEngine,
            muhuratEngine = muhuratEngine,
            calendarCacheDao = database.calendarCacheDao()
        )
    }

    val kundliRepository: KundliRepository by lazy {
        KundliRepository(database.kundliDao(), kundliEngine)
    }

    val mantraRepository: MantraRepository by lazy {
        MantraRepository(database.mantraStateDao())
    }

    val reminderRepository: ReminderRepository by lazy {
        ReminderRepository(database.reminderDao())
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    val youTubeApiService: YouTubeApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(YouTubeApiService::class.java)
    }

    val bbhagtiRepository: BbhagtiRepository by lazy {
        BbhagtiRepository(youTubeApiService, database.bbhagtiDao())
    }

    val bbhagtiRssFetcher: BbhagtiRssFetcher by lazy {
        BbhagtiRssFetcher(okHttpClient)
    }

    val bbhagtiNewVideoChecker: BbhagtiNewVideoChecker by lazy {
        BbhagtiNewVideoChecker(
            bbhagtiRepository = bbhagtiRepository,
            rssFetcher = bbhagtiRssFetcher,
            prefsRepository = preferencesRepository
        )
    }

    val backupRepository: BackupRepository by lazy {
        BackupRepository(
            context = application,
            prefsRepo = preferencesRepository,
            kundliDao = database.kundliDao(),
            mantraStateDao = database.mantraStateDao(),
            reminderDao = database.reminderDao(),
            bbhagtiDao = database.bbhagtiDao()
        )
    }

    val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler(application, reminderRepository)
    }
}

class DivyaPanchangApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
        // Schedule defaults immediately (6:00 AM daily Panchang + BBHAGTI new video alerts for all users)
        // and sync with persisted user preferences off the main thread.
        container.reminderScheduler.scheduleDailyPanchangWorker(
            hour24 = 6,
            minute = 0,
            policy = androidx.work.ExistingPeriodicWorkPolicy.KEEP
        )
        container.reminderScheduler.scheduleBbhagtiNewVideoWorker(
            policy = androidx.work.ExistingPeriodicWorkPolicy.KEEP
        )
        appScope.launch {
            runCatching {
                val prefs = container.preferencesRepository.preferencesFlow.first()
                if (prefs.dailyPanchangNotifEnabled) {
                    container.reminderScheduler.scheduleDailyPanchangAlarm(
                        hour24 = prefs.dailyNotifHour,
                        minute = prefs.dailyNotifMinute
                    )
                } else {
                    container.reminderScheduler.cancelDailyPanchangAlerts()
                }
                if (prefs.bbhagtiVideoNotifEnabled) {
                    container.reminderScheduler.scheduleBbhagtiNewVideoWorker(
                        policy = androidx.work.ExistingPeriodicWorkPolicy.KEEP
                    )
                } else {
                    container.reminderScheduler.cancelBbhagtiNewVideoWorker()
                }
            }
        }
    }
}
