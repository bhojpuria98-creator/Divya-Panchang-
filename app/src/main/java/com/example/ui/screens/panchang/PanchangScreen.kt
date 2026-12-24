package com.example.ui.screens.panchang

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyPanchang
import com.example.ui.screens.home.computeSolarProgress
import com.example.ui.theme.*
import com.example.viewmodel.PanchangUiState
import java.util.Locale

@Composable
fun PanchangScreen(
    state: PanchangUiState,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onPickDate: (Int, Int, Int) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val c = MaterialTheme.divyaColors

    when (state) {
        is PanchangUiState.Loading -> {
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.saffron)
            }
        }
        is PanchangUiState.Error -> {
            Box(modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Outlined.Public,
                    title = "Calculation Error",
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
                    .testTag("panchang_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    DateControlBar(
                        p = p,
                        hi = hi,
                        locationLabel = prefs.location.displayName(lang),
                        onPrevDay = onPrevDay,
                        onNextDay = onNextDay,
                        onToday = onToday,
                        onPickDateClick = {
                            val (y, m, d) = DateTimeUtil.parseIsoDate(p.isoDate)
                            DatePickerDialog(
                                context,
                                { _, selY, selM, selD -> onPickDate(selY, selM + 1, selD) },
                                y, m - 1, d
                            ).apply {
                                datePicker.minDate = DateTimeUtil.createCalendar(1000, 1, 1, 0, 0, "UTC").timeInMillis
                                datePicker.maxDate = DateTimeUtil.createCalendar(3000, 12, 31, 23, 59, "UTC").timeInMillis
                            }.show()
                        },
                        onChangeLocation = onOpenSettings
                    )
                }

                item {
                    GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (hi) "पंचांग के पाँच अंग" else "Five Limbs of Panchang",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.primaryText
                        )
                        Spacer(Modifier.height(10.dp))
                        DetailRow(
                            label = if (hi) "तिथि (पक्ष)" else "Tithi (Paksha)",
                            value = "${p.tithi.name.get(lang)} (${p.tithi.paksha.get(lang)})",
                            sub = "${p.tithi.startTimeFormatted} – ${p.tithi.endTimeFormatted}",
                            highlightSub = true
                        )
                        if (p.nextTithi != null) {
                            DetailRow(
                                label = if (hi) "आगामी तिथि" else "Next Tithi",
                                value = p.nextTithi.name.get(lang),
                                sub = "${if (hi) "प्रारंभ:" else "Starts:"} ${p.nextTithi.startTimeFormatted}"
                            )
                        }
                        DetailRow(
                            label = if (hi) "वार" else "Vara (Weekday)",
                            value = p.vara.get(lang)
                        )
                        DetailRow(
                            label = if (hi) "नक्षत्र (स्वामी)" else "Nakshatra (Lord)",
                            value = "${p.nakshatra.name.get(lang)} • चरण ${p.nakshatra.pada} (${p.nakshatra.lord.get(lang)})",
                            sub = "${p.nakshatra.startTimeFormatted} – ${p.nakshatra.endTimeFormatted}",
                            highlightSub = true
                        )
                        DetailRow(
                            label = if (hi) "योग" else "Yoga",
                            value = p.yoga.name.get(lang),
                            sub = "${p.yoga.startTimeFormatted} – ${p.yoga.endTimeFormatted}"
                        )
                        DetailRow(
                            label = if (hi) "करण" else "Karana",
                            value = p.karana.name.get(lang),
                            sub = "${p.karana.startTimeFormatted} – ${p.karana.endTimeFormatted}",
                            showDivider = false
                        )
                    }
                }

                item {
                    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (hi) "मास, संवत्सर एवं ऋतु" else "Masa, Samvatsara & Ritu",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.primaryText
                        )
                        Spacer(Modifier.height(10.dp))
                        DetailRow(
                            label = if (hi) "हिन्दी मास" else "Lunar Month",
                            value = p.masa.get(lang),
                            sub = p.masaSystemNote.get(lang)
                        )
                        DetailRow(
                            label = if (hi) "संवत्सर / संवत्" else "Samvatsara / Era",
                            value = "${p.samvatsaraName.get(lang)} • ${if (hi) "विक्रम" else "Vikram"} ${p.vikramSamvat}",
                            sub = "${if (hi) "शक संवत्" else "Shaka"} ${p.shakaSamvat}"
                        )
                        DetailRow(
                            label = if (hi) "ऋतु एवं अयन" else "Ritu & Ayana",
                            value = "${p.ritu.get(lang)} • ${p.ayana.get(lang)}"
                        )
                        DetailRow(
                            label = if (hi) "सूर्य / चन्द्र राशि" else "Sun / Moon Rashi",
                            value = "${p.sunRashi.get(lang)} / ${p.moonRashi.get(lang)}",
                            showDivider = false
                        )
                    }
                }

                item {
                    val progress = remember(p.sunriseFormatted, p.sunsetFormatted, p.meta.timeZoneId) {
                        computeSolarProgress(p.sunriseFormatted, p.sunsetFormatted, p.meta.timeZoneId)
                    }
                    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (hi) "सूर्य-चन्द्र व मुहूर्त काल" else "Solar-Lunar & Muhurat Windows",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.primaryText
                        )
                        Spacer(Modifier.height(8.dp))
                        AnimatedSunriseSunsetTimeline(
                            sunriseLabel = if (hi) "सूर्योदय" else "Sunrise",
                            sunriseTime = p.sunriseFormatted,
                            sunsetLabel = if (hi) "सूर्यास्त" else "Sunset",
                            sunsetTime = p.sunsetFormatted,
                            progressFraction = progress
                        )
                        SacredDivider()
                        DetailRow(if (hi) "चन्द्रोदय / चन्द्रास्त" else "Moonrise / Moonset", "${p.moonriseFormatted}  |  ${p.moonsetFormatted}")
                        DetailRow(
                            label = p.abhijitMuhurat.label.get(lang),
                            value = "${p.abhijitMuhurat.startFormatted} – ${p.abhijitMuhurat.endFormatted}",
                            highlightValue = true
                        )
                        DetailRow(p.rahuKaal.label.get(lang), "${p.rahuKaal.startFormatted} – ${p.rahuKaal.endFormatted}")
                        DetailRow(p.yamaganda.label.get(lang), "${p.yamaganda.startFormatted} – ${p.yamaganda.endFormatted}")
                        DetailRow(p.gulikaKaal.label.get(lang), "${p.gulikaKaal.startFormatted} – ${p.gulikaKaal.endFormatted}", showDivider = false)
                    }
                }

                item {
                    SectionHeader(
                        title = if (hi) "नवग्रह स्थिति (सूर्योदय कालीन)" else "Navagraha Positions (at Sunrise)",
                        subtitle = if (hi) "निरयण लाहिड़ी अयनांश: ${String.format(Locale.US, "%.4f°", p.meta.ayanamshaDegrees)}" else "Sidereal Lahiri Ayanamsha: ${String.format(Locale.US, "%.4f°", p.meta.ayanamshaDegrees)}"
                    )
                }

                items(p.planetaryPositions, key = { it.id }) { planet ->
                    GoldGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = planet.name.get(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.primaryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (planet.isRetrograde && planet.id !in setOf("rahu", "ketu")) {
                                        Spacer(Modifier.width(8.dp))
                                        StatusPill(
                                            text = if (hi) "वक्री (R)" else "Retro (R)",
                                            backgroundColor = c.warningBg,
                                            contentColor = c.warning
                                        )
                                    }
                                }
                                Text(
                                    text = "${planet.rashiName.get(lang)} • ${planet.nakshatraName.get(lang)} (${planet.pada})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.mutedText
                                )
                            }
                            Text(
                                text = DrikGanitaEngine().formatDegreesDms(planet.degreeInRashi),
                                style = MaterialTheme.typography.labelLarge,
                                color = c.saffron,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (hi) "गणना विधि, विश्वास स्तर एवं समय क्षेत्र" else "Calculation Engine, Confidence & Timezone",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.primaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                text = p.meta.confidence.display(lang),
                                backgroundColor = if (p.meta.confidence == com.example.domain.model.CalculationConfidence.HIGH_VERIFIED) c.auspiciousBg else c.warningBg,
                                contentColor = if (p.meta.confidence == com.example.domain.model.CalculationConfidence.HIGH_VERIFIED) c.auspicious else c.warning
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${p.meta.engineName}\n${p.meta.eraRuleMode.display(lang)}\nTimezone: ${p.meta.timeZoneId} • ΔT ≈ ${kotlin.math.round(p.meta.deltaTSeconds).toInt()}s • Lat ${String.format(Locale.US, "%.4f", p.meta.latitude)}, Lon ${String.format(Locale.US, "%.4f", p.meta.longitude)} • JD ${String.format(Locale.US, "%.2f", p.meta.julianDayAtSunrise)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.mutedText
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = p.meta.confidenceNotice.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.goldHighlightText
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    DisclaimerBanner(text = p.meta.accuracyNotice.get(lang))
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DateControlBar(
    p: DailyPanchang,
    hi: Boolean,
    locationLabel: String,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onPickDateClick: () -> Unit,
    onChangeLocation: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevDay,
                modifier = Modifier.size(48.dp).testTag("panchang_prev_day")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Day", tint = c.saffron)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = if (hi) p.gregorianDateFormattedHi else p.gregorianDateFormattedEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hi) p.hinduDateSummaryHi else p.hinduDateSummaryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.goldHighlightText,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.size(48.dp).testTag("panchang_next_day")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Day", tint = c.saffron)
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GoldAccentButton(
                text = if (hi) "तिथि चुनें" else "Pick Date",
                icon = Icons.Outlined.CalendarToday,
                onClick = onPickDateClick,
                modifier = Modifier.weight(1f).testTag("panchang_pick_date")
            )
            GoldOutlineButton(
                text = if (hi) "आज" else "Today",
                onClick = onToday,
                modifier = Modifier.testTag("panchang_today_btn")
            )
        }

        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onChangeLocation,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = c.saffron, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$locationLabel (${p.meta.timeZoneId})",
                style = MaterialTheme.typography.labelLarge,
                color = c.saffron
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    sub: String? = null,
    highlightSub: Boolean = false,
    highlightValue: Boolean = false,
    showDivider: Boolean = true
) {
    val c = MaterialTheme.divyaColors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = c.mutedText,
                modifier = Modifier.weight(0.42f)
            )
            Column(
                modifier = Modifier.weight(0.58f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (highlightValue) c.goldHighlightText else c.primaryText,
                    fontWeight = FontWeight.SemiBold
                )
                if (!sub.isNullOrBlank()) {
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (highlightSub) c.saffron else c.goldHighlightText
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(color = c.softBorder, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}
