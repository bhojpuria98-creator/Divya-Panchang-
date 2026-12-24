package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.db.BbhagtiDao
import com.example.data.local.db.BbhagtiPlaylistEntity
import com.example.data.local.db.BbhagtiVideoEntity
import com.example.data.local.db.BbhagtiVideoUserStateEntity
import com.example.data.remote.YouTubeApiService
import com.example.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Strictly isolated BBHAGTI (@bbhagti) repository.
 * Enforces ownerChannelId == "UC-jFPd1RZlmyVSQacAHqfiA" on every playlist and video,
 * failing closed whenever ownership cannot be verified.
 */
class BbhagtiRepository(
    private val api: YouTubeApiService,
    private val dao: BbhagtiDao
) {
    companion object {
        const val STRICT_CHANNEL_ID = BbhagtiChannelInfo.STRICT_CHANNEL_ID
    }

    sealed interface SyncResult {
        data class Success(val channelInfo: BbhagtiChannelInfo) : SyncResult
        data object ApiKeyMissing : SyncResult
        data class Error(val message: String) : SyncResult
    }

    val playlistsFlow: Flow<List<BbhagtiPlaylist>> =
        dao.getChannelPlaylists(STRICT_CHANNEL_ID).map { entities ->
            entities.filter { it.ownerChannelId == STRICT_CHANNEL_ID }.map {
                BbhagtiPlaylist(
                    playlistId = it.playlistId,
                    title = it.title,
                    description = it.description,
                    thumbnailUrl = it.thumbnailUrl,
                    itemCount = it.itemCount,
                    ownerChannelId = it.ownerChannelId
                )
            }
        }

    val videosFlow: Flow<List<BbhagtiVideo>> = combine(
        dao.getChannelVideos(STRICT_CHANNEL_ID),
        dao.getVideoUserStates()
    ) { videos, states ->
        val stateMap = states.associateBy { it.videoId }
        videos
            .filter { it.ownerChannelId == STRICT_CHANNEL_ID }
            .map { v ->
                val st = stateMap[v.videoId]
                BbhagtiVideo(
                    videoId = v.videoId,
                    title = v.title,
                    description = v.description,
                    thumbnailUrl = v.thumbnailUrl,
                    publishedAtIso = v.publishedAtIso,
                    durationFormatted = v.durationFormatted,
                    durationSeconds = v.durationSeconds,
                    isShort = v.isShort,
                    inferredCategory = BbhagtiCategory.entries.firstOrNull { it.name == v.categoryName } ?: BbhagtiCategory.ALL,
                    ownerChannelId = v.ownerChannelId,
                    playlistId = v.playlistId,
                    isFavorite = st?.isFavorite ?: false,
                    lastPlayedMillis = st?.lastPlayedMillis ?: 0L
                )
            }
    }

    fun hasValidApiKey(): Boolean {
        val key = BuildConfig.YOUTUBE_API_KEY
        return key.isNotBlank() && key != "YOUR_YOUTUBE_DATA_API_V3_KEY"
    }

    suspend fun syncChannelCatalogue(): SyncResult {
        if (!hasValidApiKey()) return SyncResult.ApiKeyMissing
        val apiKey = BuildConfig.YOUTUBE_API_KEY

        return try {
            // Purge any non-BBHAGTI records fail-closed
            dao.purgeForeignPlaylists(STRICT_CHANNEL_ID)
            dao.purgeForeignVideos(STRICT_CHANNEL_ID)

            // 1. Fetch & verify channel itself
            val channelResp = api.getChannelDetails(channelId = STRICT_CHANNEL_ID, apiKey = apiKey)
            val ch = channelResp.items.firstOrNull { it.id == STRICT_CHANNEL_ID }
                ?: return SyncResult.Error("BBHAGTI channel verification failed (ID mismatch).")

            val uploadsPlaylistId = ch.contentDetails?.relatedPlaylists?.uploads
                ?: return SyncResult.Error("Uploads playlist unavailable for BBHAGTI.")

            val channelInfo = BbhagtiChannelInfo(
                channelId = ch.id,
                handle = "@bbhagti",
                title = ch.snippet?.title ?: "BBHAGTI",
                description = ch.snippet?.description ?: "",
                thumbnailUrl = ch.snippet?.thumbnails?.bestUrl() ?: "",
                uploadsPlaylistId = uploadsPlaylistId,
                subscriberCount = ch.statistics?.subscriberCount ?: "",
                videoCount = ch.statistics?.videoCount ?: ""
            )

            // 2. Fetch channel-owned public playlists only
            val verifiedPlaylists = mutableListOf<BbhagtiPlaylistEntity>()
            var plPageToken: String? = null
            do {
                val plResp = api.getChannelPlaylists(
                    channelId = STRICT_CHANNEL_ID,
                    pageToken = plPageToken,
                    apiKey = apiKey
                )
                plResp.items.forEach { pl ->
                    if (pl.snippet?.channelId == STRICT_CHANNEL_ID) {
                        verifiedPlaylists.add(
                            BbhagtiPlaylistEntity(
                                playlistId = pl.id,
                                title = pl.snippet.title,
                                description = pl.snippet.description,
                                thumbnailUrl = pl.snippet.thumbnails?.bestUrl() ?: "",
                                itemCount = pl.contentDetails?.itemCount ?: 0,
                                ownerChannelId = STRICT_CHANNEL_ID
                            )
                        )
                    }
                }
                plPageToken = plResp.nextPageToken
            } while (plPageToken != null && verifiedPlaylists.size < 100)

            dao.upsertPlaylists(verifiedPlaylists)

            // 3. Fetch playlist-to-video mappings for each verified playlist (so playlists work offline/cached too)
            val videoPlaylistMap = mutableMapOf<String, String>()
            verifiedPlaylists.take(25).forEach { pl ->
                runCatching {
                    val items = api.getPlaylistItems(playlistId = pl.playlistId, apiKey = apiKey)
                    items.items.forEach { entry ->
                        val vid = entry.contentDetails?.videoId ?: entry.snippet?.resourceId?.videoId
                        val owner = entry.snippet?.videoOwnerChannelId ?: entry.snippet?.channelId
                        if (vid != null && owner == STRICT_CHANNEL_ID && !videoPlaylistMap.containsKey(vid)) {
                            videoPlaylistMap[vid] = pl.playlistId
                        }
                    }
                }
            }

            // 4. Fetch All Songs from channel's verified uploads playlist
            val uploadVideoIds = mutableListOf<String>()
            var upToken: String? = null
            do {
                val upResp = api.getPlaylistItems(
                    playlistId = uploadsPlaylistId,
                    pageToken = upToken,
                    apiKey = apiKey
                )
                upResp.items.forEach { entry ->
                    val owner = entry.snippet?.videoOwnerChannelId ?: entry.snippet?.channelId
                    val vid = entry.contentDetails?.videoId ?: entry.snippet?.resourceId?.videoId
                    if (vid != null && owner == STRICT_CHANNEL_ID) {
                        uploadVideoIds.add(vid)
                    }
                }
                upToken = upResp.nextPageToken
            } while (upToken != null && uploadVideoIds.size < 150)

            // 5. Fetch video details in batches of 50 & verify video.snippet.channelId == STRICT_CHANNEL_ID
            val verifiedVideos = mutableListOf<BbhagtiVideoEntity>()
            uploadVideoIds.distinct().chunked(50).forEach { batch ->
                val detailsResp = api.getVideosByIds(
                    videoIds = batch.joinToString(","),
                    apiKey = apiKey
                )
                detailsResp.items.forEach { v ->
                    // FAIL CLOSED: strictly discard any video whose owner channelId does not match BBHAGTI
                    if (v.snippet?.channelId == STRICT_CHANNEL_ID) {
                        val title = v.snippet.title
                        val desc = v.snippet.description
                        val durSec = parseIso8601DurationSeconds(v.contentDetails?.duration ?: "PT0S")
                        val isShort = (durSec in 1..61) ||
                            title.contains("#short", ignoreCase = true) ||
                            desc.contains("#short", ignoreCase = true)

                        val category = inferReliableCategory(title, desc, isShort)
                        verifiedVideos.add(
                            BbhagtiVideoEntity(
                                videoId = v.id,
                                title = title,
                                description = desc,
                                thumbnailUrl = v.snippet.thumbnails?.bestUrl() ?: "",
                                publishedAtIso = v.snippet.publishedAt,
                                durationFormatted = formatDuration(durSec),
                                durationSeconds = durSec,
                                isShort = isShort,
                                categoryName = category.name,
                                ownerChannelId = STRICT_CHANNEL_ID,
                                playlistId = videoPlaylistMap[v.id]
                            )
                        )
                    }
                }
            }

            dao.upsertVideos(verifiedVideos)
            SyncResult.Success(channelInfo)
        } catch (e: Exception) {
            SyncResult.Error(e.localizedMessage ?: "Failed to load BBHAGTI catalogue")
        }
    }

    suspend fun toggleFavorite(video: BbhagtiVideo) {
        dao.upsertUserState(
            BbhagtiVideoUserStateEntity(
                videoId = video.videoId,
                isFavorite = !video.isFavorite,
                lastPlayedMillis = video.lastPlayedMillis
            )
        )
    }

    suspend fun markPlayed(video: BbhagtiVideo) {
        dao.upsertUserState(
            BbhagtiVideoUserStateEntity(
                videoId = video.videoId,
                isFavorite = video.isFavorite,
                lastPlayedMillis = System.currentTimeMillis()
            )
        )
    }

    internal fun inferReliableCategory(title: String, desc: String, isShort: Boolean): BbhagtiCategory {
        val text = "$title $desc".lowercase()
        return when {
            isShort -> BbhagtiCategory.SHORTS
            text.contains("chalisa") || text.contains("चालीसा") -> BbhagtiCategory.CHALISA
            text.contains("aarti") || text.contains("आरती") -> BbhagtiCategory.AARTI
            text.contains("stotram") || text.contains("stotra") || text.contains("स्तोत्र") -> BbhagtiCategory.STOTRAM
            text.contains("mantra") || text.contains("मंत्र") -> BbhagtiCategory.MANTRA
            text.contains("bhajan") || text.contains("भजन") || text.contains("geet") || text.contains("गीत") -> BbhagtiCategory.BHAJAN
            else -> BbhagtiCategory.ALL
        }
    }

    internal fun parseIso8601DurationSeconds(iso: String): Int {
        val regex = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?")
        val match = regex.matchEntire(iso) ?: return 0
        val h = match.groupValues[1].toIntOrNull() ?: 0
        val m = match.groupValues[2].toIntOrNull() ?: 0
        val s = match.groupValues[3].toIntOrNull() ?: 0
        return h * 3600 + m * 60 + s
    }

    private fun formatDuration(totalSec: Int): String {
        if (totalSec <= 0) return "—"
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%d:%02d", m, s)
    }
}
