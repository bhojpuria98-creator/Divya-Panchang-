package com.example.ui.screens.kundli

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.model.*
import com.example.ui.theme.*
import com.example.viewmodel.ChartStyle
import com.example.viewmodel.KundliUiState
import java.util.Locale

private enum class KundliTab { CHART, GUNA_MILAN, SAVED }

@Composable
fun KundliScreen(
    state: KundliUiState,
    onGenerateKundli: (BirthDetails) -> Unit,
    onSaveActiveChart: () -> Unit,
    onLoadSaved: (SavedKundliRecord) -> Unit,
    onDeleteSaved: (Long) -> Unit,
    onToggleChartStyle: (ChartStyle) -> Unit,
    onComputeGunaMilan: (BirthDetails, BirthDetails) -> Unit,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val lang = state.preferences.language
    val hi = lang == AppLanguage.HI
    var activeTab by remember { mutableStateOf(KundliTab.CHART) }

    if (state.statusMessage != null) {
        LaunchedEffect(state.statusMessage) {
            kotlinx.coroutines.delay(2500)
            onClearMessage()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("kundli_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TabRow(
                selectedTabIndex = activeTab.ordinal,
                containerColor = c.cardSurface,
                contentColor = c.saffron,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                        color = c.saffron
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(16.dp))
            ) {
                Tab(
                    selected = activeTab == KundliTab.CHART,
                    onClick = { activeTab = KundliTab.CHART },
                    text = { Text(if (hi) "कुण्डली" else "Kundli", fontWeight = FontWeight.SemiBold) },
                    selectedContentColor = c.saffron,
                    unselectedContentColor = c.mutedText,
                    modifier = Modifier.testTag("kundli_tab_chart")
                )
                Tab(
                    selected = activeTab == KundliTab.GUNA_MILAN,
                    onClick = { activeTab = KundliTab.GUNA_MILAN },
                    text = { Text(if (hi) "३६ गुण मिलान" else "36 Guna Match", fontWeight = FontWeight.SemiBold) },
                    selectedContentColor = c.saffron,
                    unselectedContentColor = c.mutedText,
                    modifier = Modifier.testTag("kundli_tab_match")
                )
                Tab(
                    selected = activeTab == KundliTab.SAVED,
                    onClick = { activeTab = KundliTab.SAVED },
                    text = { Text(if (hi) "सहेजे गए (${state.savedKundlis.size})" else "Saved (${state.savedKundlis.size})", fontWeight = FontWeight.SemiBold) },
                    selectedContentColor = c.saffron,
                    unselectedContentColor = c.mutedText,
                    modifier = Modifier.testTag("kundli_tab_saved")
                )
            }
        }

        if (state.statusMessage != null) {
            item {
                StatusPill(
                    text = state.statusMessage,
                    backgroundColor = c.auspiciousBg,
                    contentColor = c.auspicious,
                    borderColor = c.auspicious.copy(alpha = 0.35f)
                )
            }
        }

        when (activeTab) {
            KundliTab.CHART -> {
                item {
                    BirthInputCard(
                        defaultLocation = state.preferences.location,
                        hi = hi,
                        lang = lang,
                        onGenerate = onGenerateKundli
                    )
                }

                val chart = state.activeChart
                if (chart != null) {
                    item {
                        KundliSummaryCard(
                            chart = chart,
                            chartStyle = state.chartStyle,
                            lang = lang,
                            hi = hi,
                            onToggleStyle = onToggleChartStyle,
                            onSave = onSaveActiveChart
                        )
                    }

                    item {
                        GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (hi) "मांगलिक विचार" else "Manglik Analysis",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            StatusPill(
                                text = chart.manglikAnalysis.severityLabel.get(lang),
                                backgroundColor = if (chart.manglikAnalysis.isManglikFromLagna) c.warningBg else c.auspiciousBg,
                                contentColor = if (chart.manglikAnalysis.isManglikFromLagna) c.warning else c.auspicious
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(chart.manglikAnalysis.explanation.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.primaryText)
                        }
                    }

                    item {
                        SectionHeader(
                            title = if (hi) "नवग्रह एवं १२ भाव विवरण" else "Navagraha & 27 Nakshatra Details"
                        )
                    }

                    items(chart.grahas, key = { it.id }) { g ->
                        val houseNum = ((g.rashiIndex - chart.lagnaRashiIndex).mod(12)) + 1
                        GoldGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${g.name.get(lang)} • ${if (hi) "भाव $houseNum" else "House $houseNum"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.primaryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${g.rashiName.get(lang)} • ${g.nakshatraName.get(lang)} (${g.pada})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.mutedText
                                    )
                                }
                                Text(
                                    text = DrikGanitaEngine().formatDegreesDms(g.degreeInRashi),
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
                                text = if (hi) "विंशोत्तरी महादशा" else "Vimshottari Mahadasha",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.primaryText,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(chart.dashaMethodologyNote.get(lang), style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                            Spacer(Modifier.height(10.dp))
                            chart.mahadashas.forEach { d ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = d.planetName.get(lang),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (d.isCurrent) c.saffron else c.primaryText,
                                            fontWeight = if (d.isCurrent) FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (d.isCurrent) {
                                            Spacer(Modifier.width(8.dp))
                                            StatusPill(text = if (hi) "वर्तमान" else "Active")
                                        }
                                    }
                                    Text(
                                        text = "${d.startDateIso} → ${d.endDateIso}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.mutedText
                                    )
                                }
                                HorizontalDivider(color = c.softBorder)
                            }
                        }
                    }
                }
            }

            KundliTab.GUNA_MILAN -> {
                item {
                    GunaMilanSection(
                        savedKundlis = state.savedKundlis,
                        defaultLocation = state.preferences.location,
                        result = state.gunaMilanResult,
                        hi = hi,
                        lang = lang,
                        onMatch = onComputeGunaMilan
                    )
                }
            }

            KundliTab.SAVED -> {
                if (state.savedKundlis.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.BookmarkBorder,
                            title = if (hi) "कोई सहेजी गई कुण्डली नहीं" else "No Saved Kundlis Yet",
                            description = if (hi) "जन्म कुण्डली बनाएं और 'सहेजें' दबाएं — सभी डेटा आपके डिवाइस पर ही सुरक्षित रहता है।" else "Generate a chart and tap Save — all birth data remains strictly on your device."
                        )
                    }
                } else {
                    items(state.savedKundlis, key = { it.id }) { rec ->
                        GoldGlassCard(
                            onClick = {
                                onLoadSaved(rec)
                                activeTab = KundliTab.CHART
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.name, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${rec.day}/${rec.month}/${rec.year} ${String.format(Locale.US, "%02d:%02d", rec.hour24, rec.minute)} • ${rec.cityName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.saffron
                                    )
                                    Text(
                                        text = "${rec.lagnaNameHi} • ${rec.rashiNameHi} • ${rec.nakshatraNameHi}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.mutedText
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSaved(rec.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = c.crimson)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            DisclaimerBanner(
                text = if (hi) {
                    "ज्योतिषीय अस्वीकरण: कुण्डली, महादशा, मांगलिक एवं गुण-मिलान विश्लेषण पारंपरिक वैदिक ज्योतिष पद्धति पर आधारित सांस्कृतिक मार्गदर्शन है, वैज्ञानिक भविष्यवाणी नहीं। सभी जन्म विवरण केवल आपके डिवाइस पर सुरक्षित रहते हैं।"
                } else {
                    "Traditional Guidance Disclosure: Kundli, Dasha, Manglik, and Guna Milan interpretations represent traditional Jyotish guidance, not scientific predictions. Birth data stays strictly offline on your device."
                }
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun BirthInputCard(
    defaultLocation: LocationCity,
    hi: Boolean,
    lang: AppLanguage,
    onGenerate: (BirthDetails) -> Unit
) {
    val c = MaterialTheme.divyaColors
    var name by remember { mutableStateOf(if (hi) "प्रथम कुण्डली" else "Native Chart") }
    var dayText by remember { mutableStateOf("15") }
    var monthText by remember { mutableStateOf("08") }
    var yearText by remember { mutableStateOf("1998") }
    var hourText by remember { mutableStateOf("08") }
    var minText by remember { mutableStateOf("30") }
    var selectedCity by remember { mutableStateOf(defaultLocation) }
    var cityDropdown by remember { mutableStateOf(false) }

    val fieldShape = RoundedCornerShape(14.dp)

    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (hi) "जन्म विवरण दर्ज करें" else "Enter Birth Details",
            style = MaterialTheme.typography.titleLarge,
            color = c.primaryText,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(if (hi) "नाम" else "Name") },
            singleLine = true,
            shape = fieldShape,
            modifier = Modifier.fillMaxWidth().testTag("kundli_name_input")
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = dayText,
                onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (hi) "दिन" else "Day") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = monthText,
                onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (hi) "माह" else "Month") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = yearText,
                onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                label = { Text(if (hi) "वर्ष" else "Year") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.weight(1.3f)
            )
        }
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = hourText,
                onValueChange = { hourText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (hi) "घंटा (0-23)" else "Hour (0-23)") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = minText,
                onValueChange = { minText = it.filter(Char::isDigit).take(2) },
                label = { Text(if (hi) "मिनट (0-59)" else "Min (0-59)") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))

        Box {
            GoldOutlineButton(
                text = "${if (hi) "जन्म स्थान:" else "Birthplace:"} ${selectedCity.shortName(lang)}",
                icon = Icons.Outlined.LocationOn,
                onClick = { cityDropdown = true },
                modifier = Modifier.fillMaxWidth()
            )
            DropdownMenu(expanded = cityDropdown, onDismissRequest = { cityDropdown = false }) {
                PresetLocations.ALL.forEach { city ->
                    DropdownMenuItem(
                        text = { Text(city.displayName(lang)) },
                        onClick = {
                            selectedCity = city
                            cityDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GoldAccentButton(
            text = if (hi) "कुण्डली बनाएं" else "Generate Kundli",
            icon = Icons.Outlined.AutoAwesome,
            onClick = {
                val d = (dayText.toIntOrNull() ?: 1).coerceIn(1, 28)
                val m = (monthText.toIntOrNull() ?: 1).coerceIn(1, 12)
                val y = (yearText.toIntOrNull() ?: 1998).coerceIn(1900, 2050)
                val hr = (hourText.toIntOrNull() ?: 6).coerceIn(0, 23)
                val mn = (minText.toIntOrNull() ?: 0).coerceIn(0, 59)
                onGenerate(
                    BirthDetails(
                        name = name.ifBlank { "कुण्डली" },
                        year = y,
                        month = m,
                        day = d,
                        hour24 = hr,
                        minute = mn,
                        cityName = selectedCity.shortName(lang),
                        latitude = selectedCity.latitude,
                        longitude = selectedCity.longitude,
                        timeZoneId = selectedCity.timeZoneId
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("generate_kundli_btn")
        )
    }
}

@Composable
private fun KundliSummaryCard(
    chart: KundliChart,
    chartStyle: ChartStyle,
    lang: AppLanguage,
    hi: Boolean,
    onToggleStyle: (ChartStyle) -> Unit,
    onSave: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(chart.birthDetails.name, style = MaterialTheme.typography.titleLarge, color = c.primaryText, fontWeight = FontWeight.Bold)
                Text(
                    text = "${if (hi) "लग्न:" else "Lagna:"} ${chart.lagnaRashiName.get(lang)} • ${if (hi) "राशि:" else "Rashi:"} ${chart.moonRashiName.get(lang)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.primaryText
                )
                Text(
                    text = "${if (hi) "जन्म नक्षत्र:" else "Nakshatra:"} ${chart.janmaNakshatra.get(lang)} (${chart.janmaNakshatraPada})",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.goldHighlightText
                )
            }
            GoldOutlineButton(
                text = if (hi) "सहेजें" else "Save",
                icon = Icons.Outlined.BookmarkAdd,
                onClick = onSave,
                modifier = Modifier.testTag("save_kundli_btn")
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = chartStyle == ChartStyle.NORTH_INDIAN,
                onClick = { onToggleStyle(ChartStyle.NORTH_INDIAN) },
                label = { Text(if (hi) "उत्तर भारतीय (North)" else "North Indian") },
                colors = divyaChipColors()
            )
            FilterChip(
                selected = chartStyle == ChartStyle.SOUTH_INDIAN,
                onClick = { onToggleStyle(ChartStyle.SOUTH_INDIAN) },
                label = { Text(if (hi) "दक्षिण भारतीय (South)" else "South Indian") },
                colors = divyaChipColors()
            )
        }
        Spacer(Modifier.height(10.dp))
        KundliChartDiagram(chart = chart, style = chartStyle, lang = lang)
        SacredDivider()
        Text(
            text = if (hi) "नवग्रह कक्षा दर्शन" else "Navagraha Orbital View",
            style = MaterialTheme.typography.labelLarge,
            color = c.goldHighlightText
        )
        Spacer(Modifier.height(6.dp))
        AnimatedKundliPlanetaryOrbit(
            planets = chart.grahas,
            modifier = Modifier.testTag("kundli_planetary_orbit")
        )
    }
}

@Composable
private fun GunaMilanSection(
    savedKundlis: List<SavedKundliRecord>,
    defaultLocation: LocationCity,
    result: GunaMilanResult?,
    hi: Boolean,
    lang: AppLanguage,
    onMatch: (BirthDetails, BirthDetails) -> Unit
) {
    val c = MaterialTheme.divyaColors
    val fieldShape = RoundedCornerShape(14.dp)
    var groomDay by remember { mutableStateOf("12") }
    var groomMonth by remember { mutableStateOf("04") }
    var groomYear by remember { mutableStateOf("1997") }
    var brideDay by remember { mutableStateOf("24") }
    var brideMonth by remember { mutableStateOf("09") }
    var brideYear by remember { mutableStateOf("1999") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (hi) "अष्टकूट ३६ गुण विवाह मिलान" else "Ashtakoota 36-Guna Match",
                style = MaterialTheme.typography.titleLarge,
                color = c.primaryText,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(if (hi) "वर जन्म तिथि (DD-MM-YYYY)" else "Groom Birth Date (DD-MM-YYYY)", style = MaterialTheme.typography.labelLarge, color = c.saffron)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = groomDay, onValueChange = { groomDay = it.filter(Char::isDigit).take(2) }, label = { Text("DD") }, shape = fieldShape, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = groomMonth, onValueChange = { groomMonth = it.filter(Char::isDigit).take(2) }, label = { Text("MM") }, shape = fieldShape, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = groomYear, onValueChange = { groomYear = it.filter(Char::isDigit).take(4) }, label = { Text("YYYY") }, shape = fieldShape, modifier = Modifier.weight(1.3f), singleLine = true)
            }
            Spacer(Modifier.height(10.dp))
            Text(if (hi) "वधू जन्म तिथि (DD-MM-YYYY)" else "Bride Birth Date (DD-MM-YYYY)", style = MaterialTheme.typography.labelLarge, color = c.saffron)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = brideDay, onValueChange = { brideDay = it.filter(Char::isDigit).take(2) }, label = { Text("DD") }, shape = fieldShape, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = brideMonth, onValueChange = { brideMonth = it.filter(Char::isDigit).take(2) }, label = { Text("MM") }, shape = fieldShape, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = brideYear, onValueChange = { brideYear = it.filter(Char::isDigit).take(4) }, label = { Text("YYYY") }, shape = fieldShape, modifier = Modifier.weight(1.3f), singleLine = true)
            }
            Spacer(Modifier.height(12.dp))
            GoldAccentButton(
                text = if (hi) "गुण मिलान करें" else "Calculate 36-Guna Compatibility",
                icon = Icons.Outlined.FavoriteBorder,
                onClick = {
                    val g = BirthDetails(
                        name = if (hi) "वर" else "Groom",
                        year = (groomYear.toIntOrNull() ?: 1997).coerceIn(1900, 2050),
                        month = (groomMonth.toIntOrNull() ?: 4).coerceIn(1, 12),
                        day = (groomDay.toIntOrNull() ?: 12).coerceIn(1, 28),
                        hour24 = 9, minute = 0,
                        cityName = defaultLocation.shortName(lang),
                        latitude = defaultLocation.latitude,
                        longitude = defaultLocation.longitude,
                        timeZoneId = defaultLocation.timeZoneId
                    )
                    val b = BirthDetails(
                        name = if (hi) "वधू" else "Bride",
                        year = (brideYear.toIntOrNull() ?: 1999).coerceIn(1900, 2050),
                        month = (brideMonth.toIntOrNull() ?: 9).coerceIn(1, 12),
                        day = (brideDay.toIntOrNull() ?: 24).coerceIn(1, 28),
                        hour24 = 9, minute = 0,
                        cityName = defaultLocation.shortName(lang),
                        latitude = defaultLocation.latitude,
                        longitude = defaultLocation.longitude,
                        timeZoneId = defaultLocation.timeZoneId
                    )
                    onMatch(g, b)
                },
                modifier = Modifier.fillMaxWidth().testTag("compute_guna_milan_btn")
            )

            if (savedKundlis.size >= 2) {
                Spacer(Modifier.height(8.dp))
                GoldOutlineButton(
                    text = if (hi) "सहेजी गई २ कुण्डलियों का मिलान (${savedKundlis[0].name} + ${savedKundlis[1].name})" else "Match Top 2 Saved (${savedKundlis[0].name} + ${savedKundlis[1].name})",
                    onClick = {
                        val s0 = savedKundlis[0]
                        val s1 = savedKundlis[1]
                        onMatch(
                            BirthDetails(s0.name, s0.year, s0.month, s0.day, s0.hour24, s0.minute, s0.cityName, s0.latitude, s0.longitude, s0.timeZoneId),
                            BirthDetails(s1.name, s1.year, s1.month, s1.day, s1.hour24, s1.minute, s1.cityName, s1.latitude, s1.longitude, s1.timeZoneId)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (result != null) {
            GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
                Text(result.compatibilityVerdict.get(lang), style = MaterialTheme.typography.headlineMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(result.manglikComparisonNote.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.primaryText)
                if (result.nadiDoshaPresent || result.bhakootDoshaPresent) {
                    Spacer(Modifier.height(6.dp))
                    StatusPill(
                        text = buildString {
                            if (result.nadiDoshaPresent) append(if (hi) "नाड़ी दोष " else "Nadi Dosha ")
                            if (result.bhakootDoshaPresent) append(if (hi) "भकूट दोष" else "Bhakoot Dosha")
                        }.trim(),
                        backgroundColor = c.crimsonBg,
                        contentColor = c.crimson
                    )
                }
                Spacer(Modifier.height(10.dp))
                result.kootas.forEach { k ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(k.name.get(lang), style = MaterialTheme.typography.bodyLarge, color = c.primaryText)
                            Text(k.description.get(lang), style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                        }
                        Text(
                            text = "${k.obtainedScore} / ${k.maxScore.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.saffron,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = c.softBorder)
                }
            }
        }
    }
}
