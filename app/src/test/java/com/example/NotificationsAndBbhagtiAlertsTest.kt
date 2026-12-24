package com.example

import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.BbhagtiRssFetcher
import com.example.domain.model.AppLanguage
import com.example.domain.model.BbhagtiChannelInfo
import com.example.domain.model.UserPreferences
import com.example.notifications.BbhagtiNewVideoChecker
import com.example.notifications.NewVideoCheckAction
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.DivyaPanchangTheme
import com.example.viewmodel.SettingsUiState
import okhttp3.OkHttpClient
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationsAndBbhagtiAlertsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `default user preferences enable 6 AM daily panchang and bbhagti video alerts automatically`() {
        val prefs = UserPreferences()
        assertTrue(prefs.dailyPanchangNotifEnabled)
        assertEquals(6, prefs.dailyNotifHour)
        assertEquals(0, prefs.dailyNotifMinute)
        assertTrue(prefs.bbhagtiVideoNotifEnabled)
    }

    @Test
    fun `bbhagti rss parser accepts only official channel videos and sorts newest first`() {
        val sampleXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns:yt="http://www.youtube.com/xml/schemas/2015" xmlns:media="http://search.yahoo.com/mrss/">
              <entry>
                <yt:videoId>vid_older</yt:videoId>
                <yt:channelId>${BbhagtiChannelInfo.STRICT_CHANNEL_ID}</yt:channelId>
                <title>Purana Bhajan</title>
                <published>2026-12-10T06:00:00+00:00</published>
                <media:group>
                  <media:description>Classic bhajan from BBHAGTI</media:description>
                </media:group>
              </entry>
              <entry>
                <yt:videoId>vid_foreign</yt:videoId>
                <yt:channelId>UC_FOREIGN_CHANNEL_123456</yt:channelId>
                <title>Unauthorized Foreign Video</title>
                <published>2026-12-21T06:00:00+00:00</published>
                <media:group>
                  <media:description>Should be dropped</media:description>
                </media:group>
              </entry>
              <entry>
                <yt:videoId>vid_newest</yt:videoId>
                <yt:channelId>${BbhagtiChannelInfo.STRICT_CHANNEL_ID}</yt:channelId>
                <title>Naya Shiv Aarti</title>
                <published>2026-12-20T09:30:00+00:00</published>
                <media:group>
                  <media:description>New devotional release</media:description>
                </media:group>
              </entry>
            </feed>
        """.trimIndent()

        val fetcher = BbhagtiRssFetcher(OkHttpClient())
        val parsed = fetcher.parseFeedXml(sampleXml)
        assertEquals(2, parsed.size)
        assertEquals("vid_newest", parsed[0].videoId)
        assertEquals("Naya Shiv Aarti", parsed[0].title)
        assertEquals("vid_older", parsed[1].videoId)
        assertTrue(parsed.none { it.videoId == "vid_foreign" })
    }

    @Test
    fun `new video checker handles baseline, unchanged, new upload, and manual check`() {
        assertEquals(
            NewVideoCheckAction.BASELINE_SET,
            BbhagtiNewVideoChecker.evaluateAction("vid1", "", forceNotifyIfUnchanged = false)
        )
        assertEquals(
            NewVideoCheckAction.NOTIFY_NEW_VIDEO,
            BbhagtiNewVideoChecker.evaluateAction("vid1", "", forceNotifyIfUnchanged = true)
        )
        assertEquals(
            NewVideoCheckAction.NO_CHANGE,
            BbhagtiNewVideoChecker.evaluateAction("vid1", "vid1", forceNotifyIfUnchanged = false)
        )
        assertEquals(
            NewVideoCheckAction.NOTIFY_NEW_VIDEO,
            BbhagtiNewVideoChecker.evaluateAction("vid2", "vid1", forceNotifyIfUnchanged = false)
        )
        assertEquals(
            NewVideoCheckAction.NOTIFY_NEW_VIDEO,
            BbhagtiNewVideoChecker.evaluateAction("vid1", "vid1", forceNotifyIfUnchanged = true)
        )
        assertEquals(
            NewVideoCheckAction.NO_CHANGE,
            BbhagtiNewVideoChecker.evaluateAction("", "vid1", forceNotifyIfUnchanged = true)
        )
    }

    @Test
    fun `next 6 AM trigger schedules same day before 6 AM and next day at or after 6 AM`() {
        val early = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 5, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val targetEarly = Calendar.getInstance().apply {
            timeInMillis = ReminderScheduler.computeNextTriggerMillis(6, 0, early.timeInMillis)
        }
        assertEquals(21, targetEarly.get(Calendar.DAY_OF_MONTH))
        assertEquals(6, targetEarly.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, targetEarly.get(Calendar.MINUTE))

        val exact = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 21, 6, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val targetExact = Calendar.getInstance().apply {
            timeInMillis = ReminderScheduler.computeNextTriggerMillis(6, 0, exact.timeInMillis)
        }
        assertEquals(22, targetExact.get(Calendar.DAY_OF_MONTH))
        assertEquals(6, targetExact.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, targetExact.get(Calendar.MINUTE))
    }

    @Test
    fun `notification helper creates all channels and attaches youtube watch action`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NotificationHelper.ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        assertNotNull(manager.getNotificationChannel(NotificationHelper.CHANNEL_DAILY_PANCHANG))
        assertNotNull(manager.getNotificationChannel(NotificationHelper.CHANNEL_VRAT_FESTIVAL))
        assertNotNull(manager.getNotificationChannel(NotificationHelper.CHANNEL_BBHAGTI_UPDATES))

        val videoNotif = NotificationHelper.buildNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_BBHAGTI_UPDATES,
            notificationId = NotificationHelper.NOTIF_ID_BBHAGTI_NEW_VIDEO,
            title = "New video on BBHAGTI",
            body = "Chhath Geet 2026",
            openRoute = NotificationHelper.ROUTE_VALUE_BBHAGTI,
            videoId = "abc123XYZ",
            watchActionLabel = "Watch"
        )
        assertEquals(NotificationHelper.CHANNEL_BBHAGTI_UPDATES, videoNotif.channelId)
        assertEquals(1, videoNotif.actions?.size)
        assertEquals("Watch", videoNotif.actions?.get(0)?.title?.toString())
    }

    @Test
    fun `settings screen shows and toggles daily 6 AM panchang and bbhagti video alerts`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        var bbhagtiEnabled = true
        var checkTriggered = false

        composeTestRule.setContent {
            DivyaPanchangTheme {
                SettingsScreen(
                    state = SettingsUiState(
                        preferences = UserPreferences(
                            language = AppLanguage.EN,
                            dailyPanchangNotifEnabled = true,
                            bbhagtiVideoNotifEnabled = bbhagtiEnabled
                        )
                    ),
                    onSetLanguage = {},
                    onSetThemeMode = {},
                    onSetAnimationMode = {},
                    onSetLocation = {},
                    onDetectGpsLocation = {},
                    onSetTradition = {},
                    onUpdateNotifications = { _, _, _, _, _, _ -> },
                    onToggleBbhagtiNotifications = { bbhagtiEnabled = it },
                    onSendTestNotification = {},
                    onCheckBbhagtiVideoNow = { checkTriggered = true },
                    onAddCustomReminder = { _, _, _ -> },
                    onToggleReminder = {},
                    onDeleteReminder = {},
                    onExportBackup = {},
                    onImportBackup = {},
                    onOpenAbout = {},
                    onOpenPrivacyPolicy = {},
                    onOpenTerms = {},
                    onClearStatus = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("toggle_daily_panchang_notif"))
        composeTestRule.onNodeWithTag("toggle_daily_panchang_notif").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_bbhagti_video_notif").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_bbhagti_video_notif").performClick()
        assertFalse(bbhagtiEnabled)

        composeTestRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("check_bbhagti_notif_btn"))
        composeTestRule.onNodeWithTag("check_bbhagti_notif_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("check_bbhagti_notif_btn").performClick()
        assertTrue(checkTriggered)
    }
}
