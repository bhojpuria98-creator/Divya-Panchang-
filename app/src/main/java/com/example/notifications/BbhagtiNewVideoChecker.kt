package com.example.notifications

import android.content.Context
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.BbhagtiRssFetcher
import com.example.data.remote.BbhagtiRssVideo
import com.example.data.repository.BbhagtiRepository
import com.example.domain.model.AppLanguage
import kotlinx.coroutines.flow.first

enum class NewVideoCheckAction {
    BASELINE_SET,
    NO_CHANGE,
    NOTIFY_NEW_VIDEO
}

sealed interface NewVideoCheckResult {
    data class Notified(val video: BbhagtiRssVideo) : NewVideoCheckResult
    data class BaselineInitialized(val video: BbhagtiRssVideo) : NewVideoCheckResult
    data class AlreadyUpToDate(val video: BbhagtiRssVideo?) : NewVideoCheckResult
    data class Disabled(val reason: String) : NewVideoCheckResult
    data class Failed(val message: String) : NewVideoCheckResult
}

/**
 * Checks the official BBHAGTI (@bbhagti) YouTube channel for new video uploads
 * via YouTube Data API v3 (if key is configured) or the public channel Atom/RSS feed.
 */
class BbhagtiNewVideoChecker(
    private val bbhagtiRepository: BbhagtiRepository,
    private val rssFetcher: BbhagtiRssFetcher,
    private val prefsRepository: UserPreferencesRepository
) {
    companion object {
        fun evaluateAction(
            latestVideoId: String,
            lastNotifiedVideoId: String,
            forceNotifyIfUnchanged: Boolean = false
        ): NewVideoCheckAction {
            if (latestVideoId.isBlank()) return NewVideoCheckAction.NO_CHANGE
            if (lastNotifiedVideoId.isBlank()) {
                return if (forceNotifyIfUnchanged) {
                    NewVideoCheckAction.NOTIFY_NEW_VIDEO
                } else {
                    NewVideoCheckAction.BASELINE_SET
                }
            }
            return when {
                latestVideoId != lastNotifiedVideoId -> NewVideoCheckAction.NOTIFY_NEW_VIDEO
                forceNotifyIfUnchanged -> NewVideoCheckAction.NOTIFY_NEW_VIDEO
                else -> NewVideoCheckAction.NO_CHANGE
            }
        }
    }

    suspend fun checkAndNotify(
        context: Context,
        forceNotifyLatest: Boolean = false
    ): NewVideoCheckResult {
        val prefs = prefsRepository.preferencesFlow.first()
        if (!forceNotifyLatest && !prefs.bbhagtiVideoNotifEnabled) {
            return NewVideoCheckResult.Disabled("BBHAGTI new video alerts are turned off.")
        }

        val latestVideo = fetchLatestVideo()
            ?: return NewVideoCheckResult.Failed("Unable to fetch latest videos from @bbhagti.")

        val lastId = prefsRepository.lastNotifiedBbhagtiVideoIdFlow.first()
        val action = evaluateAction(
            latestVideoId = latestVideo.videoId,
            lastNotifiedVideoId = lastId,
            forceNotifyIfUnchanged = forceNotifyLatest
        )

        return when (action) {
            NewVideoCheckAction.BASELINE_SET -> {
                prefsRepository.setLastNotifiedBbhagtiVideoId(latestVideo.videoId)
                NewVideoCheckResult.BaselineInitialized(latestVideo)
            }

            NewVideoCheckAction.NO_CHANGE -> {
                NewVideoCheckResult.AlreadyUpToDate(latestVideo)
            }

            NewVideoCheckAction.NOTIFY_NEW_VIDEO -> {
                prefsRepository.setLastNotifiedBbhagtiVideoId(latestVideo.videoId)
                val isHindi = prefs.language == AppLanguage.HI
                val title = if (isHindi) {
                    "BBHAGTI पर नया वीडियो आया है 🙏"
                } else {
                    "New video on BBHAGTI 🙏"
                }
                val body = latestVideo.title + if (latestVideo.description.isNotBlank()) {
                    "\n${latestVideo.description.take(120)}"
                } else {
                    if (isHindi) "\nसुनने व देखने के लिए टैप करें • @bbhagti" else "\nTap to watch now on @bbhagti"
                }
                val watchLabel = if (isHindi) "देखें" else "Watch"

                NotificationHelper.postNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_BBHAGTI_UPDATES,
                    notificationId = NotificationHelper.NOTIF_ID_BBHAGTI_NEW_VIDEO,
                    title = title,
                    body = body,
                    openRoute = NotificationHelper.ROUTE_VALUE_BBHAGTI,
                    videoId = latestVideo.videoId,
                    watchActionLabel = watchLabel
                )
                NewVideoCheckResult.Notified(latestVideo)
            }
        }
    }

    private suspend fun fetchLatestVideo(): BbhagtiRssVideo? {
        // 1. Prefer verified YouTube Data API v3 catalogue when API key is configured
        if (bbhagtiRepository.hasValidApiKey()) {
            val syncRes = runCatching { bbhagtiRepository.syncChannelCatalogue() }.getOrNull()
            if (syncRes is BbhagtiRepository.SyncResult.Success) {
                val newest = runCatching { bbhagtiRepository.videosFlow.first() }
                    .getOrNull()
                    ?.maxByOrNull { it.publishedAtIso }
                if (newest != null && newest.ownerChannelId == BbhagtiRssFetcher.STRICT_CHANNEL_ID) {
                    return BbhagtiRssVideo(
                        videoId = newest.videoId,
                        title = newest.title,
                        description = newest.description,
                        publishedAtIso = newest.publishedAtIso,
                        channelId = newest.ownerChannelId
                    )
                }
            }
        }

        // 2. Fall back to the official public YouTube RSS feed (zero API key required, strictly channel-scoped)
        return runCatching { rssFetcher.fetchLatestVideos().firstOrNull() }.getOrNull()
    }
}
