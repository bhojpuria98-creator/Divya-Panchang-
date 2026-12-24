package com.example.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.model.*
import com.example.notifications.NotificationHelper
import com.example.ui.screens.info.openEmailSupport
import com.example.ui.screens.info.openExternalUrl
import com.example.ui.theme.*
import com.example.viewmodel.SettingsUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetAnimationMode: (AnimationMode) -> Unit,
    onSetLocation: (LocationCity) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSetTradition: (RegionalTradition) -> Unit,
    onUpdateNotifications: (Boolean, Boolean, Boolean, Boolean, Int, Int) -> Unit,
    onToggleBbhagtiNotifications: (Boolean) -> Unit = {},
    onSendTestNotification: () -> Unit,
    onCheckBbhagtiVideoNow: () -> Unit = {},
    onAddCustomReminder: (String, String, Long) -> Unit,
    onToggleReminder: (ReminderItem) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onExportBackup: (android.net.Uri) -> Unit,
    onImportBackup: (android.net.Uri) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onClearStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val c = MaterialTheme.divyaColors
    val prefs = state.preferences
    val lang = prefs.language
    val hi = lang == AppLanguage.HI

    var cityMenuExpanded by remember { mutableStateOf(false) }
    var customTitle by remember { mutableStateOf("") }
    var customMinutesAhead by remember { mutableStateOf("60") }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectGpsLocation()
    }

    var pendingNotifAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotifAction?.invoke()
        }
        pendingNotifAction = null
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let(onExportBackup)
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onImportBackup)
    }

    if (state.statusMessage != null) {
        LaunchedEffect(state.statusMessage) {
            kotlinx.coroutines.delay(3000)
            onClearStatus()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = if (hi) "सेटिंग्स एवं प्राथमिकताएं" else "Settings & Preferences",
                subtitle = if (hi) "भाषा, थीम, एनीमेशन, स्थान एवं बैकअप" else "Language, Theme, Motion, Location & SAF Backup"
            )
        }

        if (state.statusMessage != null) {
            item {
                StatusPill(
                    text = state.statusMessage,
                    backgroundColor = c.auspiciousBg,
                    contentColor = c.auspicious
                )
            }
        }

        // 1. Language
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(if (hi) "भाषा (Language)" else "Language", style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = lang == AppLanguage.HI,
                        onClick = { onSetLanguage(AppLanguage.HI) },
                        label = { Text("हिन्दी (प्राथमिक)") },
                        colors = divyaChipColors(),
                        modifier = Modifier.testTag("lang_hi_chip")
                    )
                    FilterChip(
                        selected = lang == AppLanguage.EN,
                        onClick = { onSetLanguage(AppLanguage.EN) },
                        label = { Text("English") },
                        colors = divyaChipColors(),
                        modifier = Modifier.testTag("lang_en_chip")
                    )
                }
            }
        }

        // 1a. Theme Mode (Saffron Divine Light / Dark / System)
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth().testTag("theme_prefs_card")) {
                Text(
                    text = if (hi) "थीम मोड (Saffron Divine)" else "Theme Mode (Saffron Divine)",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hi) {
                        "केसरिया उजाला (Warm Ivory) या रात्रि दिव्य डार्क थीम चुनें।"
                    } else {
                        "Switch between Warm Ivory Saffron Light, Divine Dark (#121212), or System."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.mutedText
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.display(lang)) },
                            colors = divyaChipColors(),
                            modifier = Modifier.testTag("theme_mode_${mode.name}")
                        )
                    }
                }
            }
        }

        // 1b. Animation Preferences
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth().testTag("animation_prefs_card")) {
                Text(
                    text = if (hi) "एनीमेशन नियंत्रण (Motion)" else "Animation Controls (Motion)",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hi) {
                        "बैटरी बचत एवं सहज प्रदर्शन के लिए एनीमेशन स्तर चुनें (Samsung Galaxy A54 अनुकूलित)।"
                    } else {
                        "Choose animation intensity to save battery and match your motion preference."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.mutedText
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimationMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.animationMode == mode,
                            onClick = { onSetAnimationMode(mode) },
                            label = { Text(mode.display(lang)) },
                            colors = divyaChipColors(),
                            modifier = Modifier.testTag("anim_mode_${mode.name}")
                        )
                    }
                }
            }
        }

        // 2. Location & Calculation Tradition
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(if (hi) "स्थान एवं क्षेत्रीय परंपरा" else "Location & Regional Tradition", style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${if (hi) "वर्तमान स्थान:" else "Current:"} ${prefs.location.displayName(lang)} (${prefs.location.timeZoneId})",
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.primaryText
                )
                Spacer(Modifier.height(8.dp))
                Box {
                    GoldOutlineButton(
                        text = if (hi) "शहर चुनें" else "Select City",
                        icon = Icons.Outlined.LocationCity,
                        onClick = { cityMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth().testTag("select_city_btn")
                    )
                    DropdownMenu(expanded = cityMenuExpanded, onDismissRequest = { cityMenuExpanded = false }) {
                        PresetLocations.ALL.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city.displayName(lang)) },
                                onClick = {
                                    onSetLocation(city)
                                    cityMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                GoldOutlineButton(
                    text = if (hi) "डिवाइस जीपीएस स्थान उपयोग करें" else "Use Device Location (Coarse GPS)",
                    icon = Icons.Outlined.MyLocation,
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) onDetectGpsLocation()
                        else locationPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                SacredDivider()
                Text(if (hi) "क्षेत्रीय पंचांग परंपरा" else "Regional Calendar Tradition", style = MaterialTheme.typography.labelLarge, color = c.saffron, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RegionalTradition.entries.forEach { trad ->
                        FilterChip(
                            selected = prefs.tradition == trad,
                            onClick = { onSetTradition(trad) },
                            label = { Text(trad.display(lang)) },
                            colors = divyaChipColors()
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${prefs.panchangMethod.labelHi} • ${prefs.ayanamshaMode.labelHi}",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.mutedText
                )
            }
        }

        // 3. Notifications & Custom Reminders
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(if (hi) "सूचनाएं एवं व्रत अनुस्मारक" else "Notifications & Vrat Reminders", style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    label = if (hi) "दैनिक पंचांग अपडेट (प्रातः 6:00 स्वचालित)" else "Daily Panchang Update (6:00 AM Auto)",
                    checked = prefs.dailyPanchangNotifEnabled,
                    onCheckedChange = {
                        onUpdateNotifications(it, prefs.ekadashiNotifEnabled, prefs.pradoshNotifEnabled, prefs.festivalNotifEnabled, prefs.dailyNotifHour, prefs.dailyNotifMinute)
                    },
                    testTag = "toggle_daily_panchang_notif"
                )
                ToggleRow(
                    label = if (hi) "BBHAGTI नए वीडियो की सूचना (@bbhagti)" else "BBHAGTI New Video Alerts (@bbhagti)",
                    checked = prefs.bbhagtiVideoNotifEnabled,
                    onCheckedChange = { onToggleBbhagtiNotifications(it) },
                    testTag = "toggle_bbhagti_video_notif"
                )
                ToggleRow(
                    label = if (hi) "एकादशी व्रत स्मरण" else "Ekadashi Vrat Reminder",
                    checked = prefs.ekadashiNotifEnabled,
                    onCheckedChange = {
                        onUpdateNotifications(prefs.dailyPanchangNotifEnabled, it, prefs.pradoshNotifEnabled, prefs.festivalNotifEnabled, prefs.dailyNotifHour, prefs.dailyNotifMinute)
                    }
                )
                ToggleRow(
                    label = if (hi) "प्रदोष व्रत स्मरण" else "Pradosh Vrat Reminder",
                    checked = prefs.pradoshNotifEnabled,
                    onCheckedChange = {
                        onUpdateNotifications(prefs.dailyPanchangNotifEnabled, prefs.ekadashiNotifEnabled, it, prefs.festivalNotifEnabled, prefs.dailyNotifHour, prefs.dailyNotifMinute)
                    }
                )
                ToggleRow(
                    label = if (hi) "प्रमुख पर्व व छठ पूजा स्मरण" else "Festivals & Chhath Reminders",
                    checked = prefs.festivalNotifEnabled,
                    onCheckedChange = {
                        onUpdateNotifications(prefs.dailyPanchangNotifEnabled, prefs.ekadashiNotifEnabled, prefs.pradoshNotifEnabled, it, prefs.dailyNotifHour, prefs.dailyNotifMinute)
                    }
                )

                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hi) {
                        "सभी उपयोगकर्ताओं के लिए प्रातः 6:00 बजे दैनिक पंचांग और @bbhagti चैनल के नए वीडियो अलर्ट स्वचालित रूप से चालू रहते हैं।"
                    } else {
                        "Automatic 6:00 AM daily Panchang updates and @bbhagti new video alerts are enabled by default for all users."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.mutedText
                )

                Spacer(Modifier.height(10.dp))
                GoldOutlineButton(
                    text = if (hi) "दैनिक पंचांग परीक्षण सूचना भेजें" else "Send Test Panchang Notification",
                    icon = Icons.Outlined.NotificationsActive,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            pendingNotifAction = onSendTestNotification
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("send_test_panchang_notif_btn")
                )
                Spacer(Modifier.height(8.dp))
                GoldOutlineButton(
                    text = if (hi) "BBHAGTI नया वीडियो अभी जांचें" else "Check New BBHAGTI Video Now",
                    icon = Icons.Outlined.PlayCircle,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            pendingNotifAction = onCheckBbhagtiVideoNow
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onCheckBbhagtiVideoNow()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("check_bbhagti_notif_btn")
                )

                SacredDivider()
                Text(if (hi) "नया कस्टम अनुस्मारक जोड़ें" else "Add Custom Reminder", style = MaterialTheme.typography.labelLarge, color = c.saffron, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text(if (hi) "शीर्षक (जैसे: सत्यनारायण पूजा)" else "Title (e.g., Satyanarayana Puja)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customMinutesAhead,
                        onValueChange = { customMinutesAhead = it.filter(Char::isDigit).take(5) },
                        label = { Text(if (hi) "कितने मिनट बाद" else "Minutes from now") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    GoldAccentButton(
                        text = if (hi) "जोड़ें" else "Add",
                        onClick = {
                            val mins = (customMinutesAhead.toLongOrNull() ?: 60L).coerceAtLeast(1L)
                            val title = customTitle.ifBlank { if (hi) "दिव्य पंचांग स्मरण" else "Divya Panchang Reminder" }
                            onAddCustomReminder(title, if (hi) "आपका व्यक्तिगत अनुस्मारक" else "Your custom devotional reminder", System.currentTimeMillis() + mins * 60_000L)
                            customTitle = ""
                        }
                    )
                }
            }
        }

        if (state.reminders.isNotEmpty()) {
            items(state.reminders, key = { it.id }) { rem ->
                val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                GoldGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rem.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.SemiBold)
                            Text("${fmt.format(Date(rem.triggerAtMillis))} • ${rem.type.display(lang)}", style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                        }
                        Switch(
                            checked = rem.isEnabled,
                            onCheckedChange = { onToggleReminder(rem) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = c.saffron)
                        )
                        IconButton(onClick = { onDeleteReminder(rem.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = c.crimson)
                        }
                    }
                }
            }
        }

        // 4. Local Backup & Restore (SAF)
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(if (hi) "स्थानीय बैकअप एवं पुनर्स्थापना (SAF)" else "Local Backup & Restore (SAF)", style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hi) {
                        "सहेजी गई कुण्डलियां, पसंदीदा मंत्र/भजन, प्राथमिकताएं और अनुस्मारक JSON फ़ाइल में सहेजें। किसी सर्वर पर कोई डेटा अपलोड नहीं होता।"
                    } else {
                        "Export or restore saved Kundlis, favorites, preferences, and reminders to a local JSON file via Storage Access Framework. Zero cloud upload."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.mutedText
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    GoldAccentButton(
                        text = if (hi) "निर्यात (Export)" else "Export JSON",
                        icon = Icons.Outlined.UploadFile,
                        onClick = { createBackupLauncher.launch("divya_panchang_backup.json") },
                        modifier = Modifier.weight(1f).testTag("backup_export_btn")
                    )
                    GoldOutlineButton(
                        text = if (hi) "आयात (Import)" else "Restore JSON",
                        icon = Icons.Outlined.FileOpen,
                        onClick = { openBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("backup_import_btn")
                    )
                }
            }
        }

        // 5. About, Privacy Policy, Terms & Support
        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (hi) "ऐप जानकारी, गोपनीयता एवं सहायता" else "About, Privacy Policy, Terms & Support",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (hi) {
                        "Divya Panchang (Saffron Divine) • प्रस्तुतकर्ता: BBHAGTI • निर्माता: Ratnesh Kumar। कोई अनिवार्य लॉगिन नहीं; डेटा स्थानीय रूप से सुरक्षित। यह ऐप YouTube द्वारा प्रमाणित या Google द्वारा समर्थित नहीं है।"
                    } else {
                        "Divya Panchang (Saffron Divine) • Produced By: BBHAGTI • Creator: Ratnesh Kumar. No account required; data stays on your device. Not certified by YouTube or endorsed by Google."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.mutedText
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldOutlineButton(
                        text = if (hi) "ऐप के बारे में" else "About App",
                        icon = Icons.Outlined.Info,
                        onClick = onOpenAbout,
                        modifier = Modifier.weight(1f).testTag("settings_about_btn")
                    )
                    GoldOutlineButton(
                        text = if (hi) "गोपनीयता नीति" else "Privacy Policy",
                        icon = Icons.Outlined.PrivacyTip,
                        onClick = onOpenPrivacyPolicy,
                        modifier = Modifier.weight(1f).testTag("settings_privacy_btn")
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldOutlineButton(
                        text = if (hi) "उपयोग की शर्तें" else "Terms",
                        icon = Icons.Outlined.Gavel,
                        onClick = onOpenTerms,
                        modifier = Modifier.weight(1f).testTag("settings_terms_btn")
                    )
                    GoldOutlineButton(
                        text = if (hi) "संपर्क / सहायता" else "Contact Support",
                        icon = Icons.Outlined.Email,
                        onClick = { openEmailSupport(context) },
                        modifier = Modifier.weight(1f).testTag("settings_contact_btn")
                    )
                }
                Spacer(Modifier.height(8.dp))
                GoldAccentButton(
                    text = if (hi) "आधिकारिक @bbhagti YouTube" else "Official @bbhagti YouTube",
                    icon = Icons.Outlined.PlayCircle,
                    onClick = { openExternalUrl(context, BbhagtiChannelInfo.CHANNEL_URL) },
                    modifier = Modifier.fillMaxWidth().testTag("settings_youtube_btn")
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    val c = MaterialTheme.divyaColors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = c.primaryText, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = c.saffron,
                uncheckedThumbColor = c.mutedText,
                uncheckedTrackColor = c.secondarySurface
            )
        )
    }
}
