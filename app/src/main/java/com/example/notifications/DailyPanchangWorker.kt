package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.DivyaPanchangApp
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.model.AppLanguage
import com.example.domain.model.FestivalCategory
import kotlinx.coroutines.flow.first

class DailyPanchangWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? DivyaPanchangApp ?: return Result.success()
        val container = app.container
        val prefs = container.preferencesRepository.preferencesFlow.first()
        val isTest = inputData.getBoolean(KEY_IS_TEST, false)

        if (!NotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }

        val (y, m, d) = DateTimeUtil.todayParts(prefs.location.timeZoneId)
        val panchang = container.panchangRepository.getDailyPanchang(
            y, m, d, prefs.location, prefs.tradition
        )

        val lastSentIso = container.preferencesRepository.lastDailyPanchangNotifDateFlow.first()
        val alreadySentToday = !isTest && lastSentIso == panchang.isoDate

        if (prefs.dailyPanchangNotifEnabled && !alreadySentToday) {
            val title = if (prefs.language == AppLanguage.HI) {
                "आज का दिव्य पंचांग • ${panchang.tithi.name.hi}"
            } else {
                "Today's Divya Panchang • ${panchang.tithi.name.en}"
            }
            val body = if (prefs.language == AppLanguage.HI) {
                "${panchang.hinduDateSummaryHi}\nसूर्योदय: ${panchang.sunriseFormatted} • नक्षत्र: ${panchang.nakshatra.name.hi} • राहुकाल: ${panchang.rahuKaal.startFormatted}-${panchang.rahuKaal.endFormatted}"
            } else {
                "${panchang.hinduDateSummaryEn}\nSunrise: ${panchang.sunriseFormatted} • Nakshatra: ${panchang.nakshatra.name.en} • Rahu Kaal: ${panchang.rahuKaal.startFormatted}-${panchang.rahuKaal.endFormatted}"
            }
            NotificationHelper.postNotification(
                context = applicationContext,
                channelId = NotificationHelper.CHANNEL_DAILY_PANCHANG,
                notificationId = NotificationHelper.NOTIF_ID_DAILY_PANCHANG,
                title = title,
                body = body,
                openRoute = NotificationHelper.ROUTE_VALUE_PANCHANG
            )
            if (!isTest) {
                container.preferencesRepository.setLastDailyPanchangNotifDate(panchang.isoDate)
            }
        }

        // Check today & tomorrow for Ekadashi, Pradosh, and Major Festivals (once per day unless test)
        if (!alreadySentToday) {
            val tomorrowIso = DateTimeUtil.addDays(panchang.isoDate, 1, prefs.location.timeZoneId)
            val (ty, tm, td) = DateTimeUtil.parseIsoDate(tomorrowIso)
            val upcoming = container.panchangRepository.getUpcomingFestivals(
                y, m, d, prefs.location, prefs.tradition
            ).filter { it.isoDate == panchang.isoDate || it.isoDate == DateTimeUtil.toIsoDate(ty, tm, td) }

            upcoming.forEachIndexed { index, fest ->
                val shouldSend = when (fest.category) {
                    FestivalCategory.EKADASHI -> prefs.ekadashiNotifEnabled
                    FestivalCategory.PRADOSH -> prefs.pradoshNotifEnabled
                    else -> prefs.festivalNotifEnabled
                }
                if (shouldSend) {
                    val isToday = fest.isoDate == panchang.isoDate
                    val prefix = if (prefs.language == AppLanguage.HI) {
                        if (isToday) "आज का व्रत/पर्व" else "कल का व्रत/पर्व"
                    } else {
                        if (isToday) "Today's Vrat/Festival" else "Tomorrow's Vrat/Festival"
                    }
                    NotificationHelper.postNotification(
                        context = applicationContext,
                        channelId = NotificationHelper.CHANNEL_VRAT_FESTIVAL,
                        notificationId = 2000 + index,
                        title = "$prefix: ${fest.title.get(prefs.language)}",
                        body = fest.tithiSummary.get(prefs.language) + " — " + fest.description.get(prefs.language),
                        openRoute = NotificationHelper.ROUTE_VALUE_CALENDAR
                    )
                }
            }
        }

        // Also run a lightweight morning BBHAGTI new-video check if enabled
        if (!isTest && prefs.bbhagtiVideoNotifEnabled) {
            runCatching {
                container.bbhagtiNewVideoChecker.checkAndNotify(applicationContext, forceNotifyLatest = false)
            }
        }

        return Result.success()
    }

    companion object {
        const val KEY_IS_TEST = "is_test_notification"
    }
}
