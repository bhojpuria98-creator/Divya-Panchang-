package com.example

import com.example.data.local.db.BbhagtiDao
import com.example.data.local.db.BbhagtiPlaylistEntity
import com.example.data.local.db.BbhagtiVideoEntity
import com.example.data.local.db.BbhagtiVideoUserStateEntity
import com.example.data.remote.*
import com.example.data.repository.BbhagtiRepository
import com.example.domain.model.BbhagtiCategory
import com.example.domain.model.BbhagtiChannelInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class BbhagtiRepositoryTest {

    private class FakeBbhagtiDao : BbhagtiDao {
        val playlists = MutableStateFlow<List<BbhagtiPlaylistEntity>>(emptyList())
        val videos = MutableStateFlow<List<BbhagtiVideoEntity>>(emptyList())
        val states = MutableStateFlow<List<BbhagtiVideoUserStateEntity>>(emptyList())

        override fun getChannelPlaylists(strictChannelId: String): Flow<List<BbhagtiPlaylistEntity>> = playlists
        override fun getChannelVideos(strictChannelId: String): Flow<List<BbhagtiVideoEntity>> = videos
        override fun getVideoUserStates(): Flow<List<BbhagtiVideoUserStateEntity>> = states
        override suspend fun getVideoUserStatesOnce(): List<BbhagtiVideoUserStateEntity> = states.value
        override suspend fun upsertPlaylists(items: List<BbhagtiPlaylistEntity>) { playlists.value = items }
        override suspend fun upsertVideos(items: List<BbhagtiVideoEntity>) { videos.value = items }
        override suspend fun upsertUserState(state: BbhagtiVideoUserStateEntity) {
            states.value = states.value.filterNot { it.videoId == state.videoId } + state
        }
        override suspend fun purgeForeignPlaylists(strictChannelId: String) {
            playlists.value = playlists.value.filter { it.ownerChannelId == strictChannelId }
        }
        override suspend fun purgeForeignVideos(strictChannelId: String) {
            videos.value = videos.value.filter { it.ownerChannelId == strictChannelId }
        }
    }

    private class DummyYouTubeApi : YouTubeApiService {
        override suspend fun getChannelDetails(part: String, channelId: String, apiKey: String) = YtChannelListResponse()
        override suspend fun getChannelPlaylists(part: String, channelId: String, maxResults: Int, pageToken: String?, apiKey: String) = YtPlaylistListResponse()
        override suspend fun getPlaylistItems(part: String, playlistId: String, maxResults: Int, pageToken: String?, apiKey: String) = YtPlaylistItemListResponse()
        override suspend fun getVideosByIds(part: String, videoIds: String, apiKey: String) = YtVideoListResponse()
    }

    @Test
    fun `strict channel filter discards any non-bbhagti ownerChannelId`() = runTest {
        val dao = FakeBbhagtiDao()
        dao.upsertVideos(
            listOf(
                BbhagtiVideoEntity("v1", "Chhath Geet", "", "", "2026-11-01", "4:10", 250, false, "BHAJAN", BbhagtiChannelInfo.STRICT_CHANNEL_ID, null),
                BbhagtiVideoEntity("v2", "Foreign Video", "", "", "2026-11-02", "3:00", 180, false, "BHAJAN", "UC_OTHER_CHANNEL", null)
            )
        )
        val repo = BbhagtiRepository(DummyYouTubeApi(), dao)
        val emitted = repo.videosFlow.first()
        assertEquals(1, emitted.size)
        assertEquals("v1", emitted.first().videoId)
        assertEquals(BbhagtiChannelInfo.STRICT_CHANNEL_ID, emitted.first().ownerChannelId)
    }

    @Test
    fun `iso8601 duration parser and category inference work accurately`() {
        val repo = BbhagtiRepository(DummyYouTubeApi(), FakeBbhagtiDao())
        assertEquals(45, repo.parseIso8601DurationSeconds("PT45S"))
        assertEquals(272, repo.parseIso8601DurationSeconds("PT4M32S"))
        assertEquals(3661, repo.parseIso8601DurationSeconds("PT1H1M1S"))

        assertEquals(BbhagtiCategory.AARTI, repo.inferReliableCategory("Shri Ganesh Aarti", "", false))
        assertEquals(BbhagtiCategory.CHALISA, repo.inferReliableCategory("हनुमान चालीसा", "", false))
        assertEquals(BbhagtiCategory.SHORTS, repo.inferReliableCategory("Chhath Puja #shorts", "", true))
        assertEquals(BbhagtiCategory.MANTRA, repo.inferReliableCategory("Gayatri Mantra 108", "", false))
    }
}
