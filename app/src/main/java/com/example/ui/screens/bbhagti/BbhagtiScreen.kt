package com.example.ui.screens.bbhagti

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.*
import com.example.ui.theme.*
import com.example.viewmodel.BbhagtiUiState

@Composable
fun BbhagtiScreen(
    state: BbhagtiUiState,
    onRefresh: () -> Unit,
    onSelectCategory: (BbhagtiCategory) -> Unit,
    onSelectPlaylist: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (BbhagtiVideo) -> Unit,
    onRecordPlay: (BbhagtiVideo) -> Unit,
    onPlayAll: (Boolean) -> BbhagtiVideo?,
    onNextInQueue: () -> BbhagtiVideo?,
    onClearQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val c = MaterialTheme.divyaColors
    val lang = state.preferences.language
    val hi = lang == AppLanguage.HI

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("bbhagti_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            VerifiedChannelHeader(
                channelInfo = state.channelInfo,
                hi = hi,
                isLoading = state.isLoading,
                onRefresh = onRefresh,
                onOpenOfficialChannel = {
                    openYouTubeUrl(context, BbhagtiChannelInfo.CHANNEL_URL)
                }
            )
        }

        if (state.isOffline) {
            item {
                OfflineBanner(
                    text = if (hi) {
                        "इंटरनेट उपलब्ध नहीं है। BBHAGTI यूट्यूब वीडियो चलाने के लिए इंटरनेट आवश्यक है; पंचांग, कैलेंडर और मंत्र पूर्णतः ऑफ़लाइन कार्य करते हैं।"
                    } else {
                        "No internet connection. YouTube playback requires internet; Panchang, Calendar & Mantras work offline."
                    }
                )
            }
        }

        if (state.apiKeyMissing) {
            item {
                DisclaimerBanner(
                    text = if (hi) {
                        "BBHAGTI चैनल सूची लोड करने हेतु AI Studio Secrets पैनल में YOUTUBE_API_KEY सेट करें। केवल चैनल ID UC-jFPd1RZlmyVSQacAHqfiA के वीडियो प्रदर्शित होंगे।"
                    } else {
                        "Configure YOUTUBE_API_KEY in AI Studio Secrets to sync the BBHAGTI channel catalog. Strictly restricted to channel ID UC-jFPd1RZlmyVSQacAHqfiA."
                    }
                )
            }
        }

        if (!state.errorMessage.isNullOrBlank()) {
            item {
                OfflineBanner(text = state.errorMessage)
            }
        }

        if (state.activeQueue.isNotEmpty()) {
            val current = state.activeQueue.getOrNull(state.activeQueueIndex)
            if (current != null) {
                item {
                    GoldGlassCard(
                        selected = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (hi) "प्लेलिस्ट कतार (${state.activeQueueIndex + 1}/${state.activeQueue.size})" else "Active Queue (${state.activeQueueIndex + 1}/${state.activeQueue.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.saffron,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(current.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                        BbhagtiMusicVisualizer(
                            isActive = true,
                            modifier = Modifier.fillMaxWidth().height(24.dp).testTag("bbhagti_queue_visualizer")
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldAccentButton(
                                text = if (hi) "अगला चलाएं" else "Play Next",
                                icon = Icons.Outlined.SkipNext,
                                onClick = {
                                    onNextInQueue()?.let { nextVid ->
                                        openYouTubeVideo(context, nextVid)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            GoldOutlineButton(
                                text = if (hi) "बंद करें" else "Clear",
                                onClick = onClearQueue
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = c.saffron) },
                placeholder = { Text(if (hi) "केवल BBHAGTI चैनल में खोजें..." else "Search inside @bbhagti only...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("bbhagti_search_input")
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldAccentButton(
                    text = if (hi) "सभी चलाएं (Play All)" else "Play All",
                    icon = Icons.Outlined.PlayArrow,
                    enabled = state.filteredVideos.isNotEmpty(),
                    onClick = {
                        onPlayAll(false)?.let { openYouTubeVideo(context, it) }
                    },
                    modifier = Modifier.weight(1f).testTag("bbhagti_play_all")
                )
                GoldOutlineButton(
                    text = if (hi) "शफ़ल (Shuffle)" else "Shuffle",
                    icon = Icons.Outlined.Shuffle,
                    onClick = {
                        onPlayAll(true)?.let { openYouTubeVideo(context, it) }
                    },
                    modifier = Modifier.weight(1f).testTag("bbhagti_shuffle")
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BbhagtiCategory.entries) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.display(lang)) },
                        colors = divyaChipColors()
                    )
                }
            }
        }

        if (state.playlists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = if (hi) "चैनल प्लेलिस्ट्स" else "Channel Playlists",
                    actionLabel = if (state.selectedPlaylistId != null) (if (hi) "सभी दिखाएं" else "Show All") else null,
                    onActionClick = if (state.selectedPlaylistId != null) ({ onSelectPlaylist(null) }) else null
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.playlists, key = { it.playlistId }) { pl ->
                        val selected = state.selectedPlaylistId == pl.playlistId
                        GoldGlassCard(
                            selected = selected,
                            onClick = { onSelectPlaylist(if (selected) null else pl.playlistId) },
                            modifier = Modifier.width(210.dp),
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            AsyncImage(
                                model = pl.thumbnailUrl,
                                contentDescription = pl.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(105.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.secondarySurface)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(pl.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${pl.itemCount} ${if (hi) "गीत" else "videos"}", style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                                TextButton(
                                    onClick = {
                                        openYouTubeUrl(context, "https://www.youtube.com/playlist?list=${pl.playlistId}")
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.saffron)
                                    Text("YouTube", style = MaterialTheme.typography.labelSmall, color = c.saffron)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.favoriteVideos.isNotEmpty()) {
            item {
                SectionHeader(title = if (hi) "पसंदीदा भजन (${state.favoriteVideos.size})" else "Favorite Videos (${state.favoriteVideos.size})")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.favoriteVideos, key = { "fav_${it.videoId}" }) { v ->
                        CompactVideoChip(v, onClick = {
                            onRecordPlay(v)
                            openYouTubeVideo(context, v)
                        })
                    }
                }
            }
        }

        if (state.recentlyPlayed.isNotEmpty()) {
            item {
                SectionHeader(title = if (hi) "हाल ही में चलाए गए" else "Recently Played")
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.recentlyPlayed.take(10), key = { "rec_${it.videoId}" }) { v ->
                        CompactVideoChip(v, onClick = {
                            onRecordPlay(v)
                            openYouTubeVideo(context, v)
                        })
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (hi) "सभी गीत (${state.filteredVideos.size})" else "All Songs (${state.filteredVideos.size})",
                subtitle = "YouTube Channel ID: ${BbhagtiChannelInfo.STRICT_CHANNEL_ID}"
            )
        }

        if (state.isLoading && state.filteredVideos.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = c.saffron)
                }
            }
        } else if (state.filteredVideos.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.MusicNote,
                    title = if (hi) "चैनल कैटलॉग प्रतीक्षारत" else "BBHAGTI Catalogue Unavailable",
                    description = if (hi) {
                        "केवल @bbhagti चैनल से सत्यापित वीडियो ही दिखाए जाते हैं। इंटरनेट और YouTube API Key होने पर 'ताज़ा करें' दबाएं या आधिकारिक चैनल खोलें।"
                    } else {
                        "Only videos strictly verified from @bbhagti are allowed. Refresh once internet & YOUTUBE_API_KEY are configured, or open the official channel."
                    },
                    actionText = if (hi) "आधिकारिक @bbhagti खोलें" else "Open @bbhagti on YouTube",
                    onAction = { openYouTubeUrl(context, BbhagtiChannelInfo.CHANNEL_URL) }
                )
            }
        } else {
            items(state.filteredVideos, key = { it.videoId }) { video ->
                VideoRowCard(
                    video = video,
                    onPlay = {
                        onRecordPlay(video)
                        openYouTubeVideo(context, video)
                    },
                    onToggleFavorite = { onToggleFavorite(video) }
                )
            }
        }

        item {
            DisclaimerBanner(
                text = if (hi) {
                    "YouTube प्लेयर अस्वीकरण: आधिकारिक YouTube प्लेबैक खुलने पर YouTube के स्वयं के प्लेयर में संबंधित सुझाव (related suggestions) दिखाई दे सकते हैं, जिन पर दिव्य पंचांग ऐप का नियंत्रण नहीं है। कोई भी वीडियो डाउनलोड या पुनर्वितरित नहीं किया जाता।"
                } else {
                    "YouTube Player Notice: Playback uses official YouTube services. YouTube's own player may display related suggestions beyond Divya Panchang's control. Videos are never downloaded or redistributed."
                }
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun VerifiedChannelHeader(
    channelInfo: BbhagtiChannelInfo,
    hi: Boolean,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onOpenOfficialChannel: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = if (hi) "सत्यापित आधिकारिक चैनल केवल" else "STRICT CHANNEL-ONLY VERIFIED",
                    backgroundColor = c.auspiciousBg,
                    contentColor = c.auspicious,
                    borderColor = c.auspicious.copy(alpha = 0.35f)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${channelInfo.title} (${channelInfo.handle})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ID: ${BbhagtiChannelInfo.STRICT_CHANNEL_ID}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.mutedText
                )
            }
            IconButton(onClick = onRefresh, enabled = !isLoading, modifier = Modifier.size(48.dp)) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = c.saffron)
                } else {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = c.saffron)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        BbhagtiMusicVisualizer(
            isActive = !isLoading,
            modifier = Modifier.fillMaxWidth().height(24.dp).testTag("bbhagti_visualizer")
        )
        Spacer(Modifier.height(10.dp))
        GoldOutlineButton(
            text = if (hi) "YouTube पर @bbhagti खोलें" else "Open @bbhagti on YouTube",
            icon = Icons.Outlined.OpenInNew,
            onClick = onOpenOfficialChannel,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CompactVideoChip(video: BbhagtiVideo, onClick: () -> Unit) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(
        onClick = onClick,
        modifier = Modifier.width(170.dp),
        contentPadding = PaddingValues(10.dp)
    ) {
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp)).background(c.secondarySurface)
        )
        Spacer(Modifier.height(6.dp))
        Text(video.title, style = MaterialTheme.typography.labelLarge, color = c.primaryText, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun VideoRowCard(
    video: BbhagtiVideo,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(onClick = onPlay, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(116.dp).height(68.dp).clip(RoundedCornerShape(10.dp)).background(c.secondarySurface)) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                ) {
                    Text(
                        text = if (video.isShort) "SHORTS" else video.durationFormatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "@bbhagti • ${video.inferredCategory.name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.saffron
                )
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (video.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (video.isFavorite) c.saffron else c.mutedText
                )
            }
        }
    }
}

private fun openYouTubeVideo(context: Context, video: BbhagtiVideo) {
    if (video.ownerChannelId != BbhagtiChannelInfo.STRICT_CHANNEL_ID) return
    val url = if (video.playlistId != null) {
        "https://www.youtube.com/watch?v=${video.videoId}&list=${video.playlistId}"
    } else {
        "https://www.youtube.com/watch?v=${video.videoId}"
    }
    openYouTubeUrl(context, url)
}

private fun openYouTubeUrl(context: Context, url: String) {
    val ytIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        setPackage("com.google.android.youtube")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(ytIntent) }
        .onFailure { runCatching { context.startActivity(fallbackIntent) } }
}
