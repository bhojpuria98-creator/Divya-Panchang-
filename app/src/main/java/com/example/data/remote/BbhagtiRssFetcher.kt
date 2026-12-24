package com.example.data.remote

import com.example.domain.model.BbhagtiChannelInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

data class BbhagtiRssVideo(
    val videoId: String,
    val title: String,
    val description: String,
    val publishedAtIso: String,
    val channelId: String
)

/**
 * Zero-API-key fetcher for the official BBHAGTI YouTube channel Atom/RSS feed.
 * Strictly enforces channelId == UC-jFPd1RZlmyVSQacAHqfiA (fail closed).
 */
class BbhagtiRssFetcher(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        const val STRICT_CHANNEL_ID = BbhagtiChannelInfo.STRICT_CHANNEL_ID
        const val FEED_URL = "https://www.youtube.com/feeds/videos.xml?channel_id=$STRICT_CHANNEL_ID"
    }

    suspend fun fetchLatestVideos(): List<BbhagtiRssVideo> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(FEED_URL)
            .header("Accept", "application/atom+xml, application/xml, text/xml")
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("BBHAGTI RSS feed HTTP ${response.code}")
            }
            val xml = response.body?.string().orEmpty()
            if (xml.isBlank()) return@withContext emptyList()
            parseFeedXml(xml)
        }
    }

    internal fun parseFeedXml(xml: String): List<BbhagtiRssVideo> {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        val results = mutableListOf<BbhagtiRssVideo>()
        var insideEntry = false
        var currentTag: String? = null

        var videoId = ""
        var title = ""
        var description = ""
        var published = ""
        var channelId = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name
                    if (name == "entry") {
                        insideEntry = true
                        videoId = ""
                        title = ""
                        description = ""
                        published = ""
                        channelId = ""
                    } else if (insideEntry) {
                        currentTag = name
                    }
                }

                XmlPullParser.TEXT -> {
                    if (insideEntry && currentTag != null) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "yt:videoId" -> videoId += text
                            "yt:channelId" -> channelId += text
                            "title" -> title += text
                            "published" -> published += text
                            "media:description" -> description += text
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val name = parser.name
                    if (name == "entry" && insideEntry) {
                        val cleanVid = videoId.trim()
                        val cleanCh = channelId.trim()
                        val cleanTitle = title.trim()
                        // Fail closed: strictly accept only videos owned by BBHAGTI
                        if (cleanVid.isNotEmpty() && cleanTitle.isNotEmpty() && cleanCh == STRICT_CHANNEL_ID) {
                            results.add(
                                BbhagtiRssVideo(
                                    videoId = cleanVid,
                                    title = cleanTitle,
                                    description = description.trim(),
                                    publishedAtIso = published.trim(),
                                    channelId = cleanCh
                                )
                            )
                        }
                        insideEntry = false
                        currentTag = null
                    } else if (insideEntry && currentTag == name) {
                        currentTag = null
                    }
                }
            }
            eventType = parser.next()
        }

        return results.sortedByDescending { it.publishedAtIso }
    }
}
