package com.example.ui.screens.muhurat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.astronomy.PanchangNames
import com.example.domain.model.AppLanguage
import com.example.domain.model.MuhuratType
import com.example.ui.theme.*
import com.example.viewmodel.MuhuratUiState

@Composable
fun MuhuratScreen(
    state: MuhuratUiState,
    onSelectType: (MuhuratType) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val lang = state.preferences.language
    val hi = lang == AppLanguage.HI

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("muhurat_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = if (hi) "शुभ मुहूर्त विचार" else "Shuddha Muhurat Finder",
                subtitle = "${state.preferences.location.shortName(lang)} • ${state.preferences.tradition.display(lang)}"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MuhuratType.entries) { type ->
                    FilterChip(
                        selected = state.selectedType == type,
                        onClick = { onSelectType(type) },
                        label = { Text(type.title(lang)) },
                        colors = divyaChipColors(),
                        modifier = Modifier.testTag("muhurat_chip_${type.id}")
                    )
                }
            }
        }

        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevMonth, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month", tint = c.saffron)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val mName = if (hi) PanchangNames.monthNamesHi[state.month - 1] else PanchangNames.monthNamesEn[state.month - 1]
                        Text("$mName ${state.year}", style = MaterialTheme.typography.titleLarge, color = c.primaryText, fontWeight = FontWeight.Bold)
                        Text(state.selectedType.subtitle(lang), style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                    }
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month", tint = c.saffron)
                    }
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = c.saffron)
                }
            }
        } else if (state.windows.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.EventAvailable,
                    title = if (hi) "इस माह में शुद्ध मुहूर्त उपलब्ध नहीं" else "No Shuddha Muhurat in this month",
                    description = if (hi) "चातुर्मास/खरमास या रिक्ता तिथि नियमों के कारण इस मास में यह मुहूर्त उपलब्ध नहीं है। अगला माह देखें।" else "Excluded due to Chaturmas/Kharmas or classical Nakshatra rules. Check another month."
                )
            }
        } else {
            items(state.windows, key = { "${it.type.id}_${it.isoDate}" }) { w ->
                GoldGlassCard(selected = w.qualityScore >= 85, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${w.isoDate} • ${w.weekday.get(lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = w.timeWindowFormatted,
                                style = MaterialTheme.typography.bodyLarge,
                                color = c.saffron,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        StatusPill(
                            text = "${w.qualityScore}%",
                            backgroundColor = c.auspiciousBg,
                            contentColor = c.auspicious,
                            borderColor = c.auspicious.copy(alpha = 0.35f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = w.panchangFactors.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.mutedText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = w.regionalVariationNote.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.goldHighlightText
                    )
                }
            }
        }

        item {
            DisclaimerBanner(
                text = if (hi) {
                    "ये मुहूर्त दृक् गणित पंचांग के शुद्ध नक्षत्र, तिथि एवं वार नियमों से निकाले गए हैं। व्यक्तिगत कुण्डली, ताराबल एवं मैथिल/तिरहुत स्थानीय शुद्धि हेतु पुरोहित से अवश्य पुष्टि करें।"
                } else {
                    "Derived from live Drik Ganita Nakshatra, Tithi, and Vara rules. Always confirm personal Tara Bala and regional Maithil/Tirhut Panchang suitability with a priest."
                }
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}
