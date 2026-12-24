@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.ui.screens.calendar

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.astronomy.DateTimeUtil
import com.example.domain.astronomy.PanchangNames
import com.example.domain.model.*
import com.example.notifications.NotificationHelper
import com.example.ui.theme.*
import com.example.viewmodel.CalendarUiState
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectYearMonth: (Int, Int) -> Unit,
    onShiftYear: (Int) -> Unit = { delta -> onSelectYearMonth(state.year + delta, state.month) },
    onJumpToday: () -> Unit = {},
    onSelectCategory: (FestivalCategory?) -> Unit,
    onOpenDayDetail: (CalendarDaySummary?) -> Unit = {},
    onOpenFestival: (HinduFestival?) -> Unit,
    onOpenFullPanchangForDate: (String) -> Unit = {},
    onRunPipeline: (verifiedCoreOnly: Boolean) -> Unit = {},
    onScheduleReminder: (HinduFestival) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val c = MaterialTheme.divyaColors
    val animMode = LocalAnimationMode.current
    val lang = state.preferences.language
    val hi = lang == AppLanguage.HI

    var showYearJumpDialog by remember { mutableStateOf(false) }
    var pendingFestivalReminder by remember { mutableStateOf<HinduFestival?>(null) }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingFestivalReminder?.let(onScheduleReminder)
        }
        pendingFestivalReminder = null
    }

    if (state.reminderFeedback != null) {
        LaunchedEffect(state.reminderFeedback) {
            kotlinx.coroutines.delay(2500)
            onClearFeedback()
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("calendar_screen")) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Month, Year & Era Navigation Card (1000–3000 AD)
            item {
                GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.size(48.dp).testTag("cal_prev_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month", tint = c.saffron)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showYearJumpDialog = true }
                                .padding(vertical = 4.dp)
                                .testTag("cal_year_picker_trigger")
                        ) {
                            val monthName = if (hi) PanchangNames.monthNamesHi[state.month - 1] else PanchangNames.monthNamesEn[state.month - 1]
                            Text(
                                text = "$monthName ${state.year} AD",
                                style = MaterialTheme.typography.titleLarge,
                                color = c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.preferences.tradition.display(lang) + " • " + state.preferences.location.shortName(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = c.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (hi) "1000–3000 ई. • वर्ष चुनने हेतु टैप करें" else "1000–3000 AD • Tap to jump year",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.saffron
                            )
                        }
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.size(48.dp).testTag("cal_next_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month", tint = c.saffron)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { showYearJumpDialog = true },
                                label = { Text(if (hi) "वर्ष बदलें" else "Jump Year") },
                                leadingIcon = { Icon(Icons.Outlined.TravelExplore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                colors = divyaChipColors(),
                                modifier = Modifier.testTag("cal_jump_year_chip")
                            )
                        }
                        items(listOf(-100 to "-100y", -10 to "-10y", -1 to "-1y", 1 to "+1y", 10 to "+10y", 100 to "+100y")) { (delta, lbl) ->
                            FilterChip(
                                selected = false,
                                onClick = { onShiftYear(delta) },
                                label = { Text(lbl) },
                                colors = divyaChipColors(),
                                modifier = Modifier.testTag("cal_shift_${if (delta > 0) "plus_$delta" else "minus_${-delta}"}")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = onJumpToday,
                                label = { Text(if (hi) "आज" else "Today") },
                                colors = divyaChipColors(),
                                modifier = Modifier.testTag("cal_today_chip")
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(1000, 1582, 1900, 2026, 2027, 2028, 2100, 3000)) { yr ->
                            FilterChip(
                                selected = state.year == yr,
                                onClick = { onSelectYearMonth(yr, state.month) },
                                label = { Text(yr.toString()) },
                                colors = divyaChipColors(),
                                modifier = Modifier.testTag("cal_preset_year_$yr")
                            )
                        }
                    }
                }
            }

            // 2. Era Rule & Calculation Confidence Banner
            item {
                EraConfidenceCard(
                    year = state.year,
                    eraRuleMode = state.eraRuleMode,
                    confidence = state.confidence,
                    hi = hi,
                    lang = lang
                )
            }

            // 3. Monthly Calendar Grid (Lazy Loaded from Room)
            if (state.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = c.saffron)
                    }
                }
            } else {
                item {
                    AnimatedContent(
                        targetState = Pair(state.year, state.month) to state.days,
                        transitionSpec = {
                            if (animMode == AnimationMode.DISABLED) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                            }
                        },
                        label = "calendar_month_transition"
                    ) { (ym, days) ->
                        MonthGridCard(
                            year = ym.first,
                            month = ym.second,
                            days = days,
                            hi = hi,
                            onDayClick = { day ->
                                onOpenDayDetail(day)
                            }
                        )
                    }
                }
            }

            // 4. Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text(if (hi) "सभी पर्व" else "All") },
                            colors = divyaChipColors()
                        )
                    }
                    items(FestivalCategory.entries) { cat ->
                        FilterChip(
                            selected = state.selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.display(lang)) },
                            colors = divyaChipColors()
                        )
                    }
                }
            }

            if (state.reminderFeedback != null) {
                item {
                    Surface(
                        color = c.auspiciousBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, c.auspicious.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.reminderFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.auspicious,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // 5. Monthly Vrats & Festivals List
            item {
                SectionHeader(
                    title = if (hi) "मास के पर्व एवं खगोलीय तिथियां" else "Monthly Vrats & Astronomical Dates",
                    subtitle = if (hi) "विवरण, कथा व पूजा विधि हेतु स्पर्श करें" else "Tap any day above or item below for full details"
                )
            }

            if (state.monthFestivals.isEmpty() && !state.isLoading) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.EventNote,
                        title = if (hi) "इस श्रेणी में कोई पर्व नहीं" else "No events in this filter",
                        description = if (hi) "अन्य माह या 'सभी पर्व' फ़िल्टर चुनें।" else "Try another month or clear the category filter."
                    )
                }
            } else {
                items(state.monthFestivals, key = { it.id }) { fest ->
                    FestivalListCard(
                        festival = fest,
                        lang = lang,
                        onClick = { onOpenFestival(fest) }
                    )
                }
            }

            // 6. Offline Room Cache & 2001-Year Automated Pipeline Card
            item {
                OfflinePipelineCard(
                    status = state.pipelineStatus,
                    hi = hi,
                    onRunCore = { onRunPipeline(true) },
                    onRunFull = { onRunPipeline(false) }
                )
            }

            item {
                DisclaimerBanner(
                    text = if (hi) {
                        "1900–2100 ई. में बिहार, मैथिल व तिरहुत क्षेत्रीय परंपरा अनुसार कुछ तिथियों में १ दिन का अंतर संभव है। 1900 से पूर्व एवं 2100 के बाद की सभी तिथियां केवल दृक् गणित खगोलीय प्रक्षेपण हैं।"
                    } else {
                        "Dates in 1900–2100 AD support Bihar/Maithil/Tirhut traditions (1-day regional/Smarta variation possible). Dates before 1900 AD and after 2100 AD are strictly calculated astronomical projections."
                    }
                )
                Spacer(Modifier.height(14.dp))
            }
        }

        // Day Panchang Detail Sheet (works for ANY day in 1000–3000 AD)
        val activeDay = state.selectedDay
        if (activeDay != null) {
            ModalBottomSheet(
                onDismissRequest = { onOpenDayDetail(null) },
                containerColor = c.cardSurface,
                contentColor = c.primaryText
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeDay.isoDate,
                                style = MaterialTheme.typography.headlineMedium,
                                color = c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hi) "${activeDay.varaHi} • ${activeDay.masaHi} ${activeDay.pakshaHi} ${activeDay.tithiShortHi}"
                                else "${activeDay.varaEn} • ${activeDay.masaEn} ${activeDay.pakshaEn} ${activeDay.tithiShortEn}",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.saffron
                            )
                        }
                        StatusPill(
                            text = if (activeDay.validationPassed) (if (hi) "सत्यापित" else "Validated") else "Review",
                            backgroundColor = c.auspiciousBg,
                            contentColor = c.auspicious
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            text = activeDay.confidence.display(lang),
                            backgroundColor = if (activeDay.confidence == CalculationConfidence.HIGH_VERIFIED) c.auspiciousBg else c.warningBg,
                            contentColor = if (activeDay.confidence == CalculationConfidence.HIGH_VERIFIED) c.auspicious else c.warning
                        )
                        if (activeDay.isAdhikaMasa) {
                            StatusPill(
                                text = if (hi) "अधिक मास" else "Adhika Masa",
                                backgroundColor = c.saffronSoftBg,
                                contentColor = c.saffron
                            )
                        }
                    }

                    GoldGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Text(
                            text = if (hi) {
                                "नक्षत्र: ${activeDay.nakshatraHi}  •  योग: ${activeDay.yogaHi}\nकरण: ${activeDay.karanaHi}  •  वि.सं. ${activeDay.vikramSamvat} / शक ${activeDay.shakaSamvat}"
                            } else {
                                "Nakshatra: ${activeDay.nakshatraEn}  •  Yoga: ${activeDay.yogaEn}\nKarana: ${activeDay.karanaEn}  •  VS ${activeDay.vikramSamvat} / Shaka ${activeDay.shakaSamvat}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.primaryText
                        )
                        SacredDivider()
                        Text(
                            text = if (hi) {
                                "सूर्योदय: ${activeDay.sunriseFormatted}  |  सूर्यास्त: ${activeDay.sunsetFormatted}\nचन्द्रोदय: ${activeDay.moonriseFormatted}  |  चन्द्रास्त: ${activeDay.moonsetFormatted}\nΔT सुधार: ${activeDay.deltaTSeconds.roundToInt()}s"
                            } else {
                                "Sunrise: ${activeDay.sunriseFormatted}  |  Sunset: ${activeDay.sunsetFormatted}\nMoonrise: ${activeDay.moonriseFormatted}  |  Moonset: ${activeDay.moonsetFormatted}\nΔT Correction: ${activeDay.deltaTSeconds.roundToInt()}s"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.mutedText
                        )
                    }

                    if (activeDay.festivals.isNotEmpty()) {
                        Text(
                            text = if (hi) "इस दिन के पर्व / व्रत" else "Vrats & Astronomical Events",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.saffron,
                            fontWeight = FontWeight.Bold
                        )
                        activeDay.festivals.forEach { fest ->
                            GoldGlassCard(
                                onClick = {
                                    onOpenDayDetail(null)
                                    onOpenFestival(fest)
                                },
                                selected = true,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Text(fest.title.get(lang), style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.SemiBold)
                                Text(fest.tithiSummary.get(lang), style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                            }
                        }
                    }

                    GoldAccentButton(
                        text = if (hi) "इस तिथि का पूर्ण पंचांग खोलें" else "Open Full Panchang for Date",
                        icon = Icons.Outlined.WbSunny,
                        onClick = {
                            onOpenDayDetail(null)
                            onOpenFullPanchangForDate(activeDay.isoDate)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("day_detail_open_panchang_btn")
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
        }

        // Festival / Vrat Detail BottomSheet
        val activeFest = state.selectedFestival
        if (activeFest != null) {
            ModalBottomSheet(
                onDismissRequest = { onOpenFestival(null) },
                containerColor = c.cardSurface,
                contentColor = c.primaryText
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(text = activeFest.category.display(lang))
                        if (activeFest.isCalculatedProjection) {
                            StatusPill(
                                text = if (hi) "खगोलीय गणना (प्रक्षेपित)" else "Calculated Astronomical",
                                backgroundColor = c.warningBg,
                                contentColor = c.warning
                            )
                        } else if (activeFest.isRegionDependent) {
                            StatusPill(
                                text = if (hi) "क्षेत्र-निर्भर" else "Region-Dependent",
                                backgroundColor = c.warningBg,
                                contentColor = c.warning
                            )
                        }
                    }
                    Text(activeFest.title.get(lang), style = MaterialTheme.typography.headlineMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                    Text("${activeFest.isoDate} • ${activeFest.tithiSummary.get(lang)}", style = MaterialTheme.typography.titleMedium, color = c.saffron)
                    Text(activeFest.description.get(lang), style = MaterialTheme.typography.bodyLarge, color = c.mutedText)

                    GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
                        Text(if (hi) "व्रत कथा / महत्व" else "Vrat Katha & Significance", style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(activeFest.vratKatha.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.primaryText)
                    }

                    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(if (hi) "पूजा विधि" else "Puja Vidhi", style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(activeFest.pujaVidhi.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.primaryText)
                    }

                    activeFest.regionalVariationNote?.let { note ->
                        DisclaimerBanner(text = note.get(lang))
                    }

                    GoldAccentButton(
                        text = if (hi) "सुबह 6:00 बजे स्मरण लगाएं" else "Set 6:00 AM Reminder",
                        icon = Icons.Outlined.NotificationsActive,
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NotificationHelper.hasNotificationPermission(context)
                            ) {
                                pendingFestivalReminder = activeFest
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onScheduleReminder(activeFest)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("schedule_festival_reminder_btn")
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        if (showYearJumpDialog) {
            YearMonthJumpDialog(
                initialYear = state.year,
                initialMonth = state.month,
                hi = hi,
                onDismiss = { showYearJumpDialog = false },
                onConfirm = { yr, mo ->
                    onSelectYearMonth(yr, mo)
                    showYearJumpDialog = false
                }
            )
        }
    }
}

@Composable
private fun EraConfidenceCard(
    year: Int,
    eraRuleMode: EraRuleMode,
    confidence: CalculationConfidence,
    hi: Boolean,
    lang: AppLanguage
) {
    val c = MaterialTheme.divyaColors
    val isCore = eraRuleMode == EraRuleMode.VERIFIED_CORE_1900_2100
    GoldGlassCard(
        selected = isCore,
        modifier = Modifier.fillMaxWidth().testTag("calendar_era_confidence_card"),
        contentPadding = PaddingValues(14.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusPill(
                text = eraRuleMode.display(lang),
                backgroundColor = if (isCore) c.auspiciousBg else c.saffronSoftBg,
                contentColor = if (isCore) c.auspicious else c.saffron
            )
            StatusPill(
                text = confidence.display(lang),
                backgroundColor = if (confidence == CalculationConfidence.HIGH_VERIFIED) c.auspiciousBg else c.warningBg,
                contentColor = if (confidence == CalculationConfidence.HIGH_VERIFIED) c.auspicious else c.warning
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = when (eraRuleMode) {
                EraRuleMode.VERIFIED_CORE_1900_2100 -> if (hi) {
                    "1900–2100 ई. सत्यापित कोर डेटासेट: बिहार, मैथिल एवं तिरहुत क्षेत्रीय पर्व नियम सक्रिय हैं।"
                } else {
                    "Verified 1900–2100 AD Core: Bihar, Maithil & Tirhut regional festival observance rules are active."
                }
                EraRuleMode.HISTORICAL_ASTRONOMICAL -> if (hi) {
                    "ऐतिहासिक नियम (${year} ई.): क्षेत्रीय पर्व गढ़े नहीं गए हैं; केवल खगोलीय एकादशी, प्रदोष, पूर्णिमा, अमावस्या व संक्रांति परिकलित हैं।"
                } else {
                    "Historical Rule ($year AD): Modern regional festival decrees are not retroactively fabricated; only astronomical Tithi & Sankranti results are shown."
                }
                EraRuleMode.FUTURE_EXTRAPOLATED -> if (hi) {
                    "भविष्य प्रक्षेपण (${year} ई.): दीर्घकालिक ΔT व पंचांग सभा अनिश्चित होने से सभी पर्व केवल परिकलित खगोलीय परिणाम के रूप में अंकित हैं।"
                } else {
                    "Future Projection ($year AD): Long-term ΔT drift & future regional observance rules are uncertain; dates are shown strictly as calculated astronomical projections."
                }
            },
            style = MaterialTheme.typography.bodySmall,
            color = c.mutedText
        )
    }
}

@Composable
private fun OfflinePipelineCard(
    status: CalendarPipelineStatus,
    hi: Boolean,
    onRunCore: () -> Unit,
    onRunFull: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(modifier = Modifier.fillMaxWidth().testTag("calendar_pipeline_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (hi) "ऑफ़लाइन Room डेटाबेस पाइपलाइन (1000–3000 ई.)" else "Offline Room Calendar Engine (1000–3000 AD)",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hi) {
                        "सत्यापित कोर (1900–2100): ${status.verifiedCoreYearsCached}/201 वर्ष • कुल कैश: ${status.totalYearsCached}/2001 वर्ष (${status.totalDaysCached} दिन)"
                    } else {
                        "Verified Core (1900–2100): ${status.verifiedCoreYearsCached}/201 yrs • Total Cached: ${status.totalYearsCached}/2001 yrs (${status.totalDaysCached} days)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = c.mutedText
                )
            }
            Icon(Icons.Outlined.Storage, contentDescription = null, tint = c.saffron)
        }

        if (status.isRunningPipeline) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { status.progressFraction },
                color = c.saffron,
                trackColor = c.secondarySurface,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${status.activePhaseLabel} (${(status.progressFraction * 100).roundToInt()}%)",
                style = MaterialTheme.typography.labelSmall,
                color = c.saffron
            )
        } else {
            if (status.lastValidatedSummary.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                StatusPill(
                    text = status.lastValidatedSummary,
                    backgroundColor = if (status.lastValidationPassed) c.auspiciousBg else c.warningBg,
                    contentColor = if (status.lastValidationPassed) c.auspicious else c.warning
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GoldOutlineButton(
                    text = if (hi) "1900–2100 सत्यापित करें" else "Build 1900–2100 Core",
                    onClick = onRunCore,
                    modifier = Modifier.weight(1f).testTag("pipeline_run_core_btn")
                )
                GoldAccentButton(
                    text = if (hi) "पूर्ण 2,001 वर्ष जनरेट करें" else "Build All 2,001 Yrs",
                    onClick = onRunFull,
                    modifier = Modifier.weight(1f).testTag("pipeline_run_full_btn")
                )
            }
        }
    }
}

@Composable
private fun YearMonthJumpDialog(
    initialYear: Int,
    initialMonth: Int,
    hi: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val c = MaterialTheme.divyaColors
    var yearInput by remember { mutableStateOf(initialYear.toString()) }
    var selectedMonth by remember { mutableIntStateOf(initialMonth) }
    val parsedYear = yearInput.toIntOrNull()
    val validYear = parsedYear != null && DateTimeUtil.isWithinSupportedRange(parsedYear)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardSurface,
        title = {
            Text(
                text = if (hi) "वर्ष एवं माह चुनें (1000–3000 ई.)" else "Jump to Year & Month (1000–3000 AD)",
                style = MaterialTheme.typography.titleLarge,
                color = c.primaryText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = yearInput,
                    onValueChange = { yearInput = it.filter(Char::isDigit).take(4) },
                    label = { Text(if (hi) "वर्ष (1000 – 3000)" else "Year (1000 – 3000)") },
                    isError = !validYear,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        if (!validYear) {
                            Text(if (hi) "1000 से 3000 के बीच वर्ष दर्ज करें" else "Enter a year between 1000 and 3000")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("year_jump_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items((1..12).toList()) { m ->
                        val lbl = if (hi) PanchangNames.monthNamesHi[m - 1].take(4) else PanchangNames.monthNamesEn[m - 1].take(3)
                        FilterChip(
                            selected = selectedMonth == m,
                            onClick = { selectedMonth = m },
                            label = { Text(lbl) },
                            colors = divyaChipColors()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = validYear,
                onClick = { parsedYear?.let { onConfirm(it, selectedMonth) } },
                colors = ButtonDefaults.buttonColors(containerColor = c.saffron),
                modifier = Modifier.testTag("year_jump_confirm_btn")
            ) {
                Text(if (hi) "खोलें" else "Go")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (hi) "रद्द करें" else "Cancel", color = c.mutedText)
            }
        }
    )
}

@Composable
private fun MonthGridCard(
    year: Int,
    month: Int,
    days: List<CalendarDaySummary>,
    hi: Boolean,
    onDayClick: (CalendarDaySummary) -> Unit
) {
    val c = MaterialTheme.divyaColors
    val firstOffset = DateTimeUtil.firstWeekdayOfMonthSundayZero(year, month)
    val weekdayLabels = if (hi) {
        listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")
    } else {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    }

    GoldGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdayLabels.forEachIndexed { idx, w ->
                Text(
                    text = w,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (idx == 0) c.crimson else c.goldHighlightText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        val totalCells = firstOffset + days.size
        val rows = (totalCells + 6) / 7
        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (col in 0 until 7) {
                    val cellIdx = r * 7 + col
                    val dayIdx = cellIdx - firstOffset
                    if (dayIdx in days.indices) {
                        val day = days[dayIdx]
                        val hasFest = day.festivals.isNotEmpty()
                        val borderCol = when {
                            day.isEkadashi -> c.auspicious.copy(alpha = 0.65f)
                            day.isPurnima || day.isAmavasya -> c.templeGold.copy(alpha = 0.75f)
                            hasFest -> c.saffron.copy(alpha = 0.55f)
                            else -> c.softBorder
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (hasFest) c.saffronSoftBg else c.secondarySurface.copy(alpha = 0.55f)
                                )
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable { onDayClick(day) }
                                .padding(4.dp)
                                .testTag("cal_day_${day.dayOfMonth}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (col == 0) c.crimson else c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hi) day.tithiShortHi.take(4) else day.tithiShortEn.take(4),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Clip
                            )
                            if (hasFest) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            when {
                                                day.isEkadashi -> c.auspicious
                                                day.isPurnima || day.isAmavasya -> c.templeGold
                                                else -> c.saffron
                                            },
                                            CircleShape
                                        )
                                )
                            } else {
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f).height(54.dp))
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun FestivalListCard(
    festival: HinduFestival,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    val hi = lang == AppLanguage.HI
    GoldGlassCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        text = festival.category.display(lang),
                        backgroundColor = c.saffronSoftBg,
                        contentColor = c.saffron,
                        borderColor = c.saffron.copy(alpha = 0.35f)
                    )
                    if (festival.isCalculatedProjection) {
                        StatusPill(
                            text = if (hi) "खगोलीय गणना" else "Calculated Result",
                            backgroundColor = c.warningBg,
                            contentColor = c.warning
                        )
                    } else if (festival.isRegionDependent) {
                        StatusPill(
                            text = if (hi) "क्षेत्र-निर्भर" else "Regional",
                            backgroundColor = c.warningBg,
                            contentColor = c.warning
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = festival.title.get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = festival.tithiSummary.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.goldHighlightText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = festival.description.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = festival.isoDate,
                style = MaterialTheme.typography.labelLarge,
                color = c.saffron,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
