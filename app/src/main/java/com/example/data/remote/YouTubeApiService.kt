package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Channel-scoped YouTube Data API v3 interface.
 * Global search endpoints are intentionally omitted to guarantee strict BBHAGTI channel-only isolation.
 */
interface YouTubeApiService {

    @GET("youtube/v3/channels")
    suspend fun getChannelDetails(
        @Query("part") part: String = "snippet,contentDetails,statistics",
        @Query("id") channelId: String,
        @Query("key") apiKey: String
    ): YtChannelListResponse

    @GET("youtube/v3/playlists")
    suspend fun getChannelPlaylists(
        @Query("part") part: String = "snippet,contentDetails",
        @Query("channelId") channelId: String,
        @Query("maxResults") maxResults: Int = 50,
        @Query("pageToken") pageToken: String? = null,
        @Query("key") apiKey: String
    ): YtPlaylistListResponse

    @GET("youtube/v3/playlistItems")
    suspend fun getPlaylistItems(
        @Query("part") part: String = "snippet,contentDetails",
        @Query("playlistId") playlistId: String,
        @Query("maxResults") maxResults: Int = 50,
        @Query("pageToken") pageToken: String? = null,
        @Query("key") apiKey: String
    ): YtPlaylistItemListResponse

    @GET("youtube/v3/videos")
    suspend fun getVideosByIds(
        @Query("part") part: String = "snippet,contentDetails",
        @Query("id") videoIds: String,
        @Query("key") apiKey: String
    ): YtVideoListResponse
}

@JsonClass(generateAdapter = true)
data class YtThumbnails(
    val medium: YtThumbnail? = null,
    val high: YtThumbnail? = null,
    val default: YtThumbnail? = null
) {
    fun bestUrl(): String = high?.url ?: medium?.url ?: default?.url ?: ""
}

@JsonClass(generateAdapter = true)
data class YtThumbnail(val url: String = "")

@JsonClass(generateAdapter = true)
data class YtChannelListResponse(val items: List<YtChannelItem> = emptyList())

@JsonClass(generateAdapter = true)
data class YtChannelItem(
    val id: String = "",
    val snippet: YtChannelSnippet? = null,
    val contentDetails: YtChannelContentDetails? = null,
    val statistics: YtChannelStatistics? = null
)

@JsonClass(generateAdapter = true)
data class YtChannelSnippet(
    val title: String = "",
    val description: String = "",
    val thumbnails: YtThumbnails? = null
)

@JsonClass(generateAdapter = true)
data class YtChannelContentDetails(
    val relatedPlaylists: YtRelatedPlaylists? = null
)

@JsonClass(generateAdapter = true)
data class YtRelatedPlaylists(val uploads: String? = null)

@JsonClass(generateAdapter = true)
data class YtChannelStatistics(
    val subscriberCount: String? = null,
    val videoCount: String? = null
)

@JsonClass(generateAdapter = true)
data class YtPlaylistListResponse(
    val nextPageToken: String? = null,
    val items: List<YtPlaylistItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YtPlaylistItem(
    val id: String = "",
    val snippet: YtPlaylistSnippet? = null,
    val contentDetails: YtPlaylistContentDetails? = null
)

@JsonClass(generateAdapter = true)
data class YtPlaylistSnippet(
    val channelId: String? = null,
    val title: String = "",
    val description: String = "",
    val thumbnails: YtThumbnails? = null
)

@JsonClass(generateAdapter = true)
data class YtPlaylistContentDetails(val itemCount: Int = 0)

@JsonClass(generateAdapter = true)
data class YtPlaylistItemListResponse(
    val nextPageToken: String? = null,
    val items: List<YtPlaylistEntry> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YtPlaylistEntry(
    val snippet: YtPlaylistEntrySnippet? = null,
    val contentDetails: YtPlaylistEntryContentDetails? = null
)

@JsonClass(generateAdapter = true)
data class YtPlaylistEntrySnippet(
    val channelId: String? = null,
    val title: String = "",
    val description: String = "",
    val publishedAt: String = "",
    val thumbnails: YtThumbnails? = null,
    val videoOwnerChannelId: String? = null,
    val resourceId: YtResourceId? = null
)

@JsonClass(generateAdapter = true)
data class YtResourceId(val videoId: String? = null)

@JsonClass(generateAdapter = true)
data class YtPlaylistEntryContentDetails(
    val videoId: String? = null,
    val videoPublishedAt: String? = null
)

@JsonClass(generateAdapter = true)
data class YtVideoListResponse(val items: List<YtVideoItem> = emptyList())

@JsonClass(generateAdapter = true)
data class YtVideoItem(
    val id: String = "",
    val snippet: YtVideoSnippet? = null,
    val contentDetails: YtVideoContentDetails? = null
)

@JsonClass(generateAdapter = true)
data class YtVideoSnippet(
    val channelId: String? = null,
    val title: String = "",
    val description: String = "",
    val publishedAt: String = "",
    val thumbnails: YtThumbnails? = null
)

@JsonClass(generateAdapter = true)
data class YtVideoContentDetails(val duration: String = "PT0S")
