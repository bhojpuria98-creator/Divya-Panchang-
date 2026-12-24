package com.example.ui.screens.mantra

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.model.MantraCategory
import com.example.domain.model.MantraItem
import com.example.domain.model.RepeatTarget
import com.example.ui.theme.*
import com.example.viewmodel.MantraUiState

@Composable
fun MantraScreen(
    state: MantraUiState,
    onSelectCategory: (MantraCategory?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenMantra: (MantraItem?) -> Unit,
    onToggleFavorite: (MantraItem) -> Unit,
    onSelectRepeatTarget: (RepeatTarget) -> Unit,
    onIncrementJapa: () -> Unit,
    onResetJapa: () -> Unit,
    onToggleRecitation: (MantraItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val lang = state.preferences.language
    val hi = lang == AppLanguage.HI

    val active = state.activeMantra
    if (active != null) {
        BackHandler { onOpenMantra(null) }
        MantraDetailReader(
            item = active,
            lang = lang,
            hi = hi,
            repeatTarget = state.repeatTarget,
            currentCount = state.currentJapaCount,
            isSpeaking = state.isSpeaking,
            ttsReady = state.ttsReady,
            onBack = { onOpenMantra(null) },
            onToggleFavorite = { onToggleFavorite(active) },
            onSelectTarget = onSelectRepeatTarget,
            onIncrement = onIncrementJapa,
            onReset = onResetJapa,
            onToggleRecitation = { onToggleRecitation(active) },
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("mantra_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = if (hi) "१००% ऑफलाइन भक्ति संग्रह" else "100% Offline Sacred Library",
                            backgroundColor = c.saffronSoftBg,
                            contentColor = c.saffron,
                            borderColor = c.saffron.copy(alpha = 0.35f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (hi) "मंत्र, आरती एवं चालीसा" else "Mantra, Aarti & Chalisa",
                            style = MaterialTheme.typography.headlineMedium,
                            color = c.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (hi) "प्रामाणिक देवनागरी पाठ, हिंदी भावार्थ व जप माला" else "Verified Devanagari texts, meanings & Japa Mala",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.mutedText
                        )
                    }
                    AnimatedDiyaFlame(modifier = Modifier.size(58.dp))
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = c.saffron) },
                placeholder = { Text(if (hi) "मंत्र, देवता या चालीसा खोजें..." else "Search mantra, deity, aarti...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("mantra_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null && !state.favoritesOnly,
                        onClick = {
                            onSelectCategory(null)
                            if (state.favoritesOnly) onToggleFavoritesOnly()
                        },
                        label = { Text(if (hi) "सभी" else "All") },
                        colors = divyaChipColors()
                    )
                }
                items(MantraCategory.entries) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.display(lang)) },
                        colors = divyaChipColors()
                    )
                }
                item {
                    FilterChip(
                        selected = state.favoritesOnly,
                        onClick = onToggleFavoritesOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.favoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (hi) "पसंदीदा" else "Favorites") },
                        colors = divyaChipColors()
                    )
                }
            }
        }

        if (state.items.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.MenuBook,
                    title = if (hi) "कोई पाठ नहीं मिला" else "No matching texts",
                    description = if (hi) "खोज शब्द या श्रेणी बदलकर देखें।" else "Try clearing your search or category filter."
                )
            }
        } else {
            items(state.items, key = { it.id }) { item ->
                GoldGlassCard(
                    onClick = { onOpenMantra(item) },
                    modifier = Modifier.fillMaxWidth().testTag("mantra_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(
                                    text = item.category.display(lang),
                                    backgroundColor = c.saffronSoftBg,
                                    contentColor = c.saffron,
                                    borderColor = c.saffron.copy(alpha = 0.35f)
                                )
                                if (item.lastRepeatCount > 0) {
                                    StatusPill(
                                        text = "${item.lastRepeatCount} ${if (hi) "जप" else "Japa"}",
                                        backgroundColor = c.auspiciousBg,
                                        contentColor = c.auspicious
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (hi) item.titleHi else item.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hi) item.deityHi else item.deityEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.goldHighlightText
                            )
                            Text(
                                text = item.sourceAttribution.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = c.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onToggleFavorite(item) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (item.isFavorite) c.saffron else c.mutedText
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun MantraDetailReader(
    item: MantraItem,
    lang: AppLanguage,
    hi: Boolean,
    repeatTarget: RepeatTarget,
    currentCount: Int,
    isSpeaking: Boolean,
    ttsReady: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSelectTarget: (RepeatTarget) -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onToggleRecitation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val haptic = LocalHapticFeedback.current
    val progress = (currentCount.toFloat() / repeatTarget.count.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("mantra_reader"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = c.saffron)
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(if (hi) item.titleHi else item.titleEn, style = MaterialTheme.typography.titleLarge, color = c.primaryText, fontWeight = FontWeight.Bold)
                    Text(item.sourceAttribution.get(lang), style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (item.isFavorite) c.saffron else c.mutedText
                    )
                }
            }
        }

        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = item.devanagariText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DevanagariSerifFont,
                        fontSize = 20.sp,
                        lineHeight = 33.sp
                    ),
                    color = c.primaryText
                )
                SacredDivider()
                Text(
                    text = if (hi) "भावार्थ" else "Meaning",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.saffron,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hi) item.hindiMeaning else item.englishMeaning,
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.mutedText
                )

                if (ttsReady) {
                    Spacer(Modifier.height(14.dp))
                    GoldOutlineButton(
                        text = if (isSpeaking) {
                            if (hi) "पाठ रोकें" else "Stop Recitation"
                        } else {
                            if (hi) "ऑफ़लाइन पाठ सुनें (TTS)" else "Listen Offline (Device Voice)"
                        },
                        icon = if (isSpeaking) Icons.Outlined.StopCircle else Icons.Outlined.VolumeUp,
                        onClick = onToggleRecitation,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hi) "जप माला गणना" else "Japa Mala Counter",
                        style = MaterialTheme.typography.titleLarge,
                        color = c.primaryText,
                        fontWeight = FontWeight.Bold
                    )
                    AnimatedDiyaFlame(modifier = Modifier.size(42.dp))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RepeatTarget.entries.forEach { target ->
                        FilterChip(
                            selected = repeatTarget == target,
                            onClick = { onSelectTarget(target) },
                            label = { Text("${target.count}") },
                            colors = divyaChipColors(),
                            modifier = Modifier.testTag("japa_target_${target.count}")
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = c.saffron,
                        trackColor = c.secondarySurface,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onIncrement()
                        },
                        shape = CircleShape,
                        color = c.saffronSoftBg,
                        border = BorderStroke(2.dp, c.saffron),
                        modifier = Modifier.size(128.dp).testTag("japa_tap_button")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$currentCount / ${repeatTarget.count}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = c.saffron,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hi) "जप स्पर्श" else "TAP JAPA",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.primaryText
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = onReset, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Text(if (hi) "गणना रीसेट करें" else "Reset Counter", color = c.mutedText)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
