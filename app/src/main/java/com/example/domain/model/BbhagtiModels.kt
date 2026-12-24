package com.example.domain.model

enum class BbhagtiCategory(val titleHi: String, val titleEn: String) {
    ALL("सभी गीत (All Songs)", "All Songs"),
    BHAJAN("भजन", "Bhajan"),
    AARTI("आरती", "Aarti"),
    CHALISA("चालीसा", "Chalisa"),
    MANTRA("मंत्र", "Mantra"),
    STOTRAM("स्तोत्रम्", "Stotram"),
    SHORTS("शॉर्ट्स (Shorts)", "Shorts");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) titleHi else titleEn
}

data class BbhagtiChannelInfo(
    val channelId: String = STRICT_CHANNEL_ID,
    val handle: String = "@bbhagti",
    val title: String = "BBHAGTI",
    val description: String = "",
    val thumbnailUrl: String = "",
    val uploadsPlaylistId: String = "",
    val subscriberCount: String = "",
    val videoCount: String = ""
) {
    companion object {
        const val STRICT_CHANNEL_ID = "UC-jFPd1RZlmyVSQacAHqfiA"
        const val CHANNEL_URL = "https://www.youtube.com/@bbhagti"
    }
}

data class BbhagtiPlaylist(
    val playlistId: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val itemCount: Int,
    val ownerChannelId: String
)

data class BbhagtiVideo(
    val videoId: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val publishedAtIso: String,
    val durationFormatted: String,
    val durationSeconds: Int,
    val isShort: Boolean,
    val inferredCategory: BbhagtiCategory,
    val ownerChannelId: String,
    val playlistId: String? = null,
    val isFavorite: Boolean = false,
    val lastPlayedMillis: Long = 0L
)
