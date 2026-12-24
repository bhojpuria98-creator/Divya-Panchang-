package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyPanchang
import com.example.domain.model.HinduFestival
import com.example.ui.theme.*
import com.example.viewmodel.PanchangUiState
import java.util.Calendar
import java.util.TimeZone

@Composable
fun HomeScreen(
    state: PanchangUiState,
    onToggleLanguage: () -> Unit,
    onNavigatePanchang: () -> Unit,
    onNavigateCalendar: () -> Unit,
    onNavigateKundli: () -> Unit,
    onNavigateMuhurat: () -> Unit,
    onNavigateMantra: () -> Unit,
    onNavigateBbhagti: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors

    when (state) {
        is PanchangUiState.Loading -> {
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.saffron)
            }
        }
        is PanchangUiState.Error -> {
            Box(modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Outlined.ErrorOutline,
                    title = "पंचांग त्रुटि / Error",
                    description = state.message
                )
            }
        }
        is PanchangUiState.Success -> {
            val p = state.panchang
            val prefs = state.preferences
            val lang = prefs.language
            val hi = lang == AppLanguage.HI

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("home_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SaffronHeaderCard(
                        panchang = p,
                        locationName = prefs.location.shortName(lang),
                        traditionLabel = prefs.tradition.display(lang),
                        lang = lang,
                        onToggleLanguage = onToggleLanguage
                    )
                }

                item {
                    LargeTithiCard(
                        panchang = p,
                        lang = lang,
                        hi = hi,
                        onOpenPanchang = onNavigatePanchang
                    )
                }

                item {
                    SectionHeader(
                        title = if (hi) "दैनिक पंचांग अंग" else "Panchang Highlights",
                        subtitle = if (hi) "${p.meta.method.labelHi} • ${p.meta.ayanamshaMode.labelHi}" else "${p.meta.method.labelEn} • ${p.meta.ayanamshaMode.labelEn}",
                        actionLabel = if (hi) "पूर्ण पंचांग" else "Full View",
                        onActionClick = onNavigatePanchang
                    )
                }

                item {
                    PanchangQuickGrid(p = p, lang = lang)
                }

                item {
                    SunriseSunsetTimelineCard(p = p, hi = hi)
                }

                item {
                    MuhuratKaalCard(p = p, lang = lang, hi = hi)
                }

                item {
                    RoyalAnimatedVisibility(visible = true) {
                        UpcomingHighlightsSection(
                            nextFestival = state.nextFestival,
                            nextEkadashi = state.nextEkadashi,
                            lang = lang,
                            hi = hi,
                            onOpenCalendar = onNavigateCalendar
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = if (hi) "त्वरित सेवाएं" else "Quick Access",
                        subtitle = if (hi) "कैलेंडर, कुण्डली, मुहूर्त, मंत्र व BBHAGTI" else "Calendar, Kundli, Muhurat, Mantra & BBHAGTI"
                    )
                }

                item {
                    QuickAccessGrid(
                        hi = hi,
                        onCalendar = onNavigateCalendar,
                        onKundli = onNavigateKundli,
                        onMuhurat = onNavigateMuhurat,
                        onMantra = onNavigateMantra,
                        onBbhagti = onNavigateBbhagti
                    )
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun SaffronHeaderCard(
    panchang: DailyPanchang,
    locationName: String,
    traditionLabel: String,
    lang: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    val hi = lang == AppLanguage.HI
    val c = MaterialTheme.divyaColors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = c.saffron
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            FloatingGoldParticles(
                modifier = Modifier.matchParentSize(),
                tint = Color.White.copy(alpha = 0.25f)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$locationName • $traditionLabel",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_language_toggle"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color.White,
                            contentColor = c.saffron
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Outlined.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (hi) "EN" else "हिन्दी",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hi) panchang.hinduDateSummaryHi else panchang.hinduDateSummaryEn,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (hi) panchang.gregorianDateFormattedHi else panchang.gregorianDateFormattedEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                    AnimatedDiyaFlame(modifier = Modifier.size(48.dp))
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderMetaChip(
                        label = if (hi) "विक्रम संवत्" else "Samvat",
                        value = "${panchang.vikramSamvat} (${panchang.samvatsaraName.get(lang)})"
                    )
                    HeaderMetaChip(
                        label = if (hi) "मास / पक्ष" else "Month / Paksha",
                        value = "${panchang.masa.get(lang)} • ${panchang.tithi.paksha.get(lang)}"
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderMetaChip(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LargeTithiCard(
    panchang: DailyPanchang,
    lang: AppLanguage,
    hi: Boolean,
    onOpenPanchang: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(
        selected = true,
        onClick = onOpenPanchang,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = if (hi) "आज की मुख्य तिथि • ${panchang.tithi.paksha.get(lang)}" else "TODAY'S TITHI • ${panchang.tithi.paksha.get(lang)}"
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = panchang.tithi.name.get(lang),
                    style = MaterialTheme.typography.displayLarge,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${panchang.tithi.startTimeFormatted} – ${panchang.tithi.endTimeFormatted} ${if (hi) "तक" else ""}".trim(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.goldHighlightText,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${panchang.vara.get(lang)} • ${panchang.masa.get(lang)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.mutedText
                )
            }

            Spacer(Modifier.width(12.dp))

            IconButton(
                onClick = onOpenPanchang,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(c.saffron)
                    .testTag("hero_open_panchang_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = if (hi) "पूर्ण पंचांग देखें" else "Open Full Panchang",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun PanchangQuickGrid(p: DailyPanchang, lang: AppLanguage) {
    val hi = lang == AppLanguage.HI
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricMiniCard(
                label = if (hi) "नक्षत्र (चरण ${p.nakshatra.pada})" else "Nakshatra (Pada ${p.nakshatra.pada})",
                value = p.nakshatra.name.get(lang),
                sub = "${p.nakshatra.endTimeFormatted} ${if (hi) "तक" else "till"}",
                icon = Icons.Outlined.AutoAwesome,
                modifier = Modifier.weight(1f)
            )
            MetricMiniCard(
                label = if (hi) "योग" else "Yoga",
                value = p.yoga.name.get(lang),
                sub = "${p.yoga.endTimeFormatted} ${if (hi) "तक" else "till"}",
                icon = Icons.Outlined.SelfImprovement,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricMiniCard(
                label = if (hi) "करण" else "Karana",
                value = p.karana.name.get(lang),
                sub = "${p.karana.endTimeFormatted} ${if (hi) "तक" else "till"}",
                icon = Icons.Outlined.Schedule,
                modifier = Modifier.weight(1f)
            )
            MetricMiniCard(
                label = if (hi) "चन्द्र राशि / वार" else "Moon Sign / Day",
                value = p.moonRashi.get(lang),
                sub = p.vara.get(lang),
                icon = Icons.Outlined.Brightness2,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MetricMiniCard(
    label: String,
    value: String,
    sub: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = c.saffron, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = c.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = c.primaryText,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelMedium,
            color = c.goldHighlightText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SunriseSunsetTimelineCard(p: DailyPanchang, hi: Boolean) {
    val c = MaterialTheme.divyaColors
    val progress = remember(p.sunriseFormatted, p.sunsetFormatted, p.meta.timeZoneId) {
        computeSolarProgress(p.sunriseFormatted, p.sunsetFormatted, p.meta.timeZoneId)
    }

    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (hi) "सूर्योदय एवं सूर्यास्त कालरेखा" else "Sunrise & Sunset Timeline",
                style = MaterialTheme.typography.titleMedium,
                color = c.primaryText,
                fontWeight = FontWeight.Bold
            )
            Icon(Icons.Outlined.WbSunny, contentDescription = null, tint = c.saffron, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(6.dp))
        AnimatedSunriseSunsetTimeline(
            sunriseLabel = if (hi) "सूर्योदय" else "Sunrise",
            sunriseTime = p.sunriseFormatted,
            sunsetLabel = if (hi) "सूर्यास्त" else "Sunset",
            sunsetTime = p.sunsetFormatted,
            progressFraction = progress
        )
        SacredDivider()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AstroTimeChip(
                icon = Icons.Outlined.NightsStay,
                label = if (hi) "चन्द्रोदय" else "Moonrise",
                time = p.moonriseFormatted,
                tint = c.goldHighlightText,
                modifier = Modifier.weight(1f)
            )
            AstroTimeChip(
                icon = Icons.Outlined.Bedtime,
                label = if (hi) "चन्द्रास्त" else "Moonset",
                time = p.moonsetFormatted,
                tint = c.mutedText,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AstroTimeChip(
    icon: ImageVector,
    label: String,
    time: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    Row(modifier = modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = c.mutedText)
            Text(time, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MuhuratKaalCard(p: DailyPanchang, lang: AppLanguage, hi: Boolean) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (hi) "शुभ एवं राहु-यमगण्ड-गुलिक काल" else "Abhijit, Rahu, Yamaganda & Gulika",
            style = MaterialTheme.typography.titleMedium,
            color = c.primaryText,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        KaalRow(p.abhijitMuhurat.label.get(lang), "${p.abhijitMuhurat.startFormatted} – ${p.abhijitMuhurat.endFormatted}", true)
        HorizontalDivider(color = c.softBorder, modifier = Modifier.padding(vertical = 8.dp))
        KaalRow(p.rahuKaal.label.get(lang), "${p.rahuKaal.startFormatted} – ${p.rahuKaal.endFormatted}", false)
        HorizontalDivider(color = c.softBorder, modifier = Modifier.padding(vertical = 8.dp))
        KaalRow(p.yamaganda.label.get(lang), "${p.yamaganda.startFormatted} – ${p.yamaganda.endFormatted}", false)
        HorizontalDivider(color = c.softBorder, modifier = Modifier.padding(vertical = 8.dp))
        KaalRow(p.gulikaKaal.label.get(lang), "${p.gulikaKaal.startFormatted} – ${p.gulikaKaal.endFormatted}", false)
    }
}

@Composable
private fun KaalRow(label: String, window: String, auspicious: Boolean) {
    val c = MaterialTheme.divyaColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (auspicious) c.auspicious else c.crimson,
                        CircleShape
                    )
            )
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = c.primaryText)
        }
        StatusPill(
            text = window,
            backgroundColor = if (auspicious) c.auspiciousBg else c.crimsonBg,
            contentColor = if (auspicious) c.auspicious else c.crimson,
            borderColor = (if (auspicious) c.auspicious else c.crimson).copy(alpha = 0.35f)
        )
    }
}

@Composable
private fun UpcomingHighlightsSection(
    nextFestival: HinduFestival?,
    nextEkadashi: HinduFestival?,
    lang: AppLanguage,
    hi: Boolean,
    onOpenCalendar: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = if (hi) "आगामी पर्व एवं व्रत" else "Next Festival & Vrat",
            actionLabel = if (hi) "कैलेंडर" else "Calendar",
            onActionClick = onOpenCalendar
        )

        if (nextFestival != null) {
            GoldGlassCard(selected = true, onClick = onOpenCalendar, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = nextFestival.category.display(lang))
                        Spacer(Modifier.height(6.dp))
                        Text(nextFestival.title.get(lang), style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                        Text(nextFestival.tithiSummary.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.mutedText)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = nextFestival.isoDate,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.saffron,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (nextEkadashi != null) {
            GoldGlassCard(onClick = onOpenCalendar, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = if (hi) "आगामी एकादशी" else "Next Ekadashi",
                            backgroundColor = c.auspiciousBg,
                            contentColor = c.auspicious,
                            borderColor = c.auspicious.copy(alpha = 0.35f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(nextEkadashi.title.get(lang), style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.SemiBold)
                        Text(nextEkadashi.tithiSummary.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.mutedText)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = nextEkadashi.isoDate,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.goldHighlightText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAccessGrid(
    hi: Boolean,
    onCalendar: () -> Unit,
    onKundli: () -> Unit,
    onMuhurat: () -> Unit,
    onMantra: () -> Unit,
    onBbhagti: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile(
                title = if (hi) "पंचांग कैलेंडर" else "2027 Calendar",
                subtitle = if (hi) "छठ, एकादशी, मैथिल" else "Festivals & Vrat Katha",
                icon = Icons.Outlined.CalendarMonth,
                tag = "quick_calendar_card",
                onClick = onCalendar,
                modifier = Modifier.weight(1f)
            )
            QuickTile(
                title = if (hi) "कुण्डली व मिलान" else "Kundli & Match",
                subtitle = if (hi) "लग्न, दशा, 36 गुण" else "Chart, Dasha, 36 Guna",
                icon = Icons.Outlined.GridView,
                tag = "quick_kundli_card",
                onClick = onKundli,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile(
                title = if (hi) "शुभ मुहूर्त" else "Muhurat",
                subtitle = if (hi) "विवाह, गृह प्रवेश" else "Vivah, Griha Pravesh",
                icon = Icons.Outlined.EventAvailable,
                tag = "quick_muhurat_card",
                onClick = onMuhurat,
                modifier = Modifier.weight(1f)
            )
            QuickTile(
                title = if (hi) "मंत्र एवं चालीसा" else "Mantra & Aarti",
                subtitle = if (hi) "108 जप माला" else "Devanagari + Japa",
                icon = Icons.Outlined.MenuBook,
                tag = "quick_mantra_card",
                onClick = onMantra,
                modifier = Modifier.weight(1f)
            )
        }
        QuickTile(
            title = if (hi) "BBHAGTI भक्ति ज़ोन" else "BBHAGTI Bhakti Zone",
            subtitle = if (hi) "आधिकारिक @bbhagti चैनल भजन, आरती व प्लेलिस्ट्स" else "Official @bbhagti Channel Bhajans & Playlists",
            icon = Icons.Outlined.PlayCircleOutline,
            tag = "quick_bbhagti_card",
            highlighted = true,
            onClick = onBbhagti,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(
        onClick = onClick,
        selected = highlighted,
        modifier = modifier
            .heightIn(min = 92.dp)
            .testTag(tag),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (highlighted) c.saffron else c.saffronSoftBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (highlighted) Color.White else c.saffron,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

internal fun computeSolarProgress(sunriseStr: String, sunsetStr: String, timeZoneId: String): Float {
    val sunriseMins = parseTimeMinutes(sunriseStr) ?: (6 * 60)
    val sunsetMins = parseTimeMinutes(sunsetStr) ?: (18 * 60)
    val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
    val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val span = (sunsetMins - sunriseMins).coerceAtLeast(1)
    return ((nowMins - sunriseMins).toFloat() / span.toFloat()).coerceIn(0f, 1f)
}

private fun parseTimeMinutes(raw: String): Int? {
    val clean = raw.trim().uppercase()
    val isPm = clean.contains("PM")
    val isAm = clean.contains("AM")
    val digits = clean.replace("AM", "").replace("PM", "").trim()
    val parts = digits.split(":")
    if (parts.size < 2) return null
    var hour = parts[0].filter(Char::isDigit).toIntOrNull() ?: return null
    val minute = parts[1].filter(Char::isDigit).toIntOrNull() ?: return null
    if (isPm && hour < 12) hour += 12
    if (isAm && hour == 12) hour = 0
    return hour * 60 + minute
}
