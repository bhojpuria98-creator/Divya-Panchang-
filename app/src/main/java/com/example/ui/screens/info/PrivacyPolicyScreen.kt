package com.example.ui.screens.info

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.BbhagtiChannelInfo
import com.example.ui.theme.*

@Composable
fun PrivacyPolicyScreen(
    lang: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val c = MaterialTheme.divyaColors
    val hi = lang == AppLanguage.HI

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("privacy_policy_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("privacy_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (hi) "वापस जाएं" else "Navigate Back",
                        tint = c.saffron
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hi) "गोपनीयता नीति (Privacy Policy)" else "Privacy Policy",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            GoldGlassCard(selected = true, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DIVYA PANCHANG – PRIVACY POLICY",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.saffron,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Effective Date: December 22, 2026\n" +
                        "App Name: Divya Panchang • Theme: Saffron Divine\n" +
                        "Package ID: com.aistudio.divyapanchang.vkmpqt\n" +
                        "Produced By: BBHAGTI\n" +
                        "Creator / Developer: Ratnesh Kumar\n" +
                        "Contact Email: ratneshtiwari91514@gmail.com\n" +
                        "YouTube: ${BbhagtiChannelInfo.CHANNEL_URL}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.primaryText
                )
            }
        }

        item {
            PolicySectionCard(
                title = if (hi) "1. परिचय (Introduction & Scope)" else "1. Introduction & Scope",
                body = if (hi) {
                    "दिव्य पंचांग (Divya Panchang) आपकी गोपनीयता का सम्मान करता है। यह ऐप हिंदू पंचांग (दृक् गणित व लाहिड़ी अयनांश), 1000–3000 ई. हिंदू कैलेंडर (बिहार, मैथिल व तिरहुत परंपरा), कुण्डली, मुहूर्त, ऑफ़लाइन मंत्र-आरती, दैनिक सूचनाएं और आधिकारिक BBHAGTI भक्ति सामग्री प्रदान करता है।"
                } else {
                    "Divya Panchang respects your privacy. This policy applies specifically to the Divya Panchang Android app, providing Hindu Panchang (Drik Ganita & Lahiri Ayanamsha), 1000–3000 AD Hindu Calendar (Bihar, Maithil & Tirhut traditions), Kundli, Muhurat, offline Mantra & Aarti, local reminders, and official BBHAGTI devotional content."
                }
            )
        }

        item {
            PolicySectionCard(
                title = if (hi) "2. व्यक्तिगत जानकारी एवं खाता (Data Collection)" else "2. Data Collection & Account Policy",
                body = if (hi) {
                    "इस ऐप में कोई खाता बनाना या लॉगिन करना आवश्यक नहीं है। हम किसी निजी सर्वर पर आपका व्यक्तिगत डेटा एकत्र, संग्रहीत या बेचते नहीं हैं। कुण्डली के लिए दर्ज जन्म विवरण (नाम, तिथि, समय, स्थान), पसंदीदा मंत्र/गीत, जप संख्या और प्राथमिकताएं केवल आपके डिवाइस (Room एवं DataStore) पर स्थानीय रूप से सुरक्षित रहती हैं।"
                } else {
                    "No account or sign-in is required. We do not operate a developer backend server that collects, stores, or sells personal data. Birth details entered for Kundli (name, date, time, birthplace), favorites, Japa counts, and preferences remain stored locally on your device via Room and DataStore."
                }
            )
        }

        item {
            PolicySectionCard(
                title = if (hi) "3. स्थान एवं एंड्रॉयड अनुमतियां (Location & Permissions)" else "3. Location & Android Permissions",
                body = if (hi) {
                    "• स्थान (ACCESS_COARSE_LOCATION - वैकल्पिक): केवल सेटिंग्स में 'डिवाइस स्थान' चुनने पर शहर का पता लगाने हेतु उपयोग होता है। डिफ़ॉल्ट शहर मोतिहारी (बिहार) है।\n" +
                        "• इंटरनेट (INTERNET, ACCESS_NETWORK_STATE): केवल BBHAGTI चैनल सामग्री, थंबनेल और नए वीडियो की जांच हेतु।\n" +
                        "• सूचनाएं (POST_NOTIFICATIONS - वैकल्पिक): प्रातः 6:00 बजे दैनिक पंचांग, एकादशी/प्रदोष/पर्व स्मरण, कस्टम रिमाइंडर और @bbhagti नए वीडियो अलर्ट हेतु।\n" +
                        "• रिस्टार्ट / समय परिवर्तन (RECEIVE_BOOT_COMPLETED, TIME_SET, TIMEZONE_CHANGED) व कंपन (VIBRATE): रिमाइंडर समय को सटीक रखने और जप/सूचना फीडबैक के लिए।\n" +
                        "यह ऐप आपके संपर्क, SMS, कैमरा, माइक्रोफ़ोन या फ़ोटो गैलरी तक नहीं पहुंचता।"
                } else {
                    "• Location (ACCESS_COARSE_LOCATION, optional): Requested only when you tap 'Use Device Location' in Settings to resolve city coordinates on-device (default: Motihari, Bihar).\n" +
                        "• Network (INTERNET, ACCESS_NETWORK_STATE): Used only for BBHAGTI YouTube catalog sync, thumbnails, new-video checks, and YouTube links.\n" +
                        "• Notifications (POST_NOTIFICATIONS, optional on Android 13+): Used strictly for 6:00 AM Daily Panchang, Ekadashi/Pradosh/festivals, custom reminders, and @bbhagti new-video alerts.\n" +
                        "• Boot / Clock (RECEIVE_BOOT_COMPLETED, TIME_SET, TIMEZONE_CHANGED) & VIBRATE: Keeps local schedules accurate after reboot or timezone change and provides tactile feedback.\n" +
                        "Divya Panchang does not access contacts, SMS, call logs, camera, microphone, or photo libraries."
                }
            )
        }

        item {
            PolicySectionCard(
                title = if (hi) "4. दैनिक पंचांग व BBHAGTI नए वीडियो अलर्ट" else "4. Notifications & Background Checks",
                body = if (hi) {
                    "दैनिक 6:00 बजे का पंचांग अपडेट पूरी तरह आपके डिवाइस पर स्थानीय रूप से तैयार किया जाता है। BBHAGTI नए वीडियो अलर्ट WorkManager के माध्यम से इंटरनेट होने पर केवल आधिकारिक @bbhagti चैनल (Channel ID: ${BbhagtiChannelInfo.STRICT_CHANNEL_ID}) के YouTube Data API v3 या सार्वजनिक RSS फ़ीड की जांच करते हैं। डुप्लिकेट सूचना रोकने के लिए केवल अंतिम वीडियो ID स्थानीय रूप से सहेजी जाती है।"
                } else {
                    "The automatic 6:00 AM Daily Panchang update is calculated locally on-device. BBHAGTI new-video alerts check strictly the official @bbhagti channel (Channel ID: ${BbhagtiChannelInfo.STRICT_CHANNEL_ID}) periodically via WorkManager when connected to the internet, using YouTube Data API v3 or the public YouTube channel Atom/RSS feed. Only the last notified video ID is stored locally to prevent duplicate alerts."
                }
            )
        }

        item {
            PolicySectionCard(
                title = if (hi) "5. डेटा साझाकरण एवं तृतीय-पक्ष सेवाएं" else "5. Data Sharing & Third-Party Services",
                body = if (hi) {
                    "हम आपका डेटा कभी बेचते या साझा नहीं करते। ऐप में कोई विज्ञापन SDK (जैसे AdMob) या थर्ड-पार्टी एनालिटिक्स ट्रैकर नहीं है। ऑनलाइन BBHAGTI अनुभाग या YouTube लिंक उपयोग करने पर केवल Google LLC / YouTube सेवाएं (YouTube Data API v3, सार्वजनिक RSS फ़ीड व प्लेबैक) संपर्क में आती हैं, जो Google की गोपनीयता नीति (https://policies.google.com/privacy) और सेवा शर्तों के अधीन हैं। वैकल्पिक शहर पहचान के समय Google Play Services Location / Geocoder का उपयोग होता है।"
                } else {
                    "We never sell, rent, or trade user data, and this app contains zero advertising or behavioral analytics SDKs. The only third party contacted is Google LLC / YouTube when using online BBHAGTI features (YouTube Data API v3, public RSS feed, playback links) or optional city lookup (Google Play Services Location / Geocoder). Those services are governed by Google's Privacy Policy (https://policies.google.com/privacy) and YouTube Terms of Service."
                }
            )
            Spacer(Modifier.height(6.dp))
            GoldOutlineButton(
                text = if (hi) "Google गोपनीयता नीति देखें" else "View Google Privacy Policy",
                icon = Icons.Outlined.OpenInNew,
                onClick = { openExternalUrl(context, "https://policies.google.com/privacy") },
                modifier = Modifier.fillMaxWidth().testTag("privacy_google_link_btn")
            )
        }

        item {
            PolicySectionCard(
                title = if (hi) "6. डेटा हटाना, बैकअप, सुरक्षा व बच्चों की गोपनीयता" else "6. Retention, Deletion, Security & Children",
                body = if (hi) {
                    "आप सहेजी गई कुण्डली व रिमाइंडर ऐप के अंदर से कभी भी हटा सकते हैं। पूरा डेटा स्थायी रूप से हटाने के लिए Android Settings → Apps → Divya Panchang → Storage → Clear Storage करें या ऐप अनइंस्टॉल करें। JSON बैकअप (SAF) पूरी तरह आपके नियंत्रण में रहता है। सभी ऑनलाइन कनेक्शन HTTPS (TLS) से सुरक्षित हैं। यह ऐप जानबूझकर बच्चों से व्यक्तिगत जानकारी एकत्र नहीं करता।"
                } else {
                    "Delete saved Kundlis or reminders anytime inside the app. To permanently delete all data, clear app storage in Android Settings or uninstall the app—no cloud copy exists. Local JSON backup/restore via Storage Access Framework (SAF) stays strictly under your control. Network calls use encrypted HTTPS (TLS). Divya Panchang does not knowingly collect personal information from children under 13."
                }
            )
        }

        item {
            PolicySectionCard(
                title = if (hi) "7. नीति में परिवर्तन एवं संपर्क (Updates & Contact)" else "7. Policy Changes & Contact",
                body = if (hi) {
                    "ऐप की सुविधाओं या कानूनी आवश्यकताओं में बदलाव होने पर यह नीति अद्यतन की जा सकती है। किसी भी प्रश्न या सहायता के लिए संपर्क करें:\n" +
                        "प्रस्तुतकर्ता: BBHAGTI • निर्माता: Ratnesh Kumar\n" +
                        "ईमेल: ratneshtiwari91514@gmail.com\n" +
                        "YouTube: ${BbhagtiChannelInfo.CHANNEL_URL}"
                } else {
                    "This policy may be updated as features or legal requirements change. For privacy questions, deletion requests, or feedback:\n" +
                        "Produced By: BBHAGTI • Creator: Ratnesh Kumar\n" +
                        "Email: ratneshtiwari91514@gmail.com\n" +
                        "YouTube: ${BbhagtiChannelInfo.CHANNEL_URL}"
                }
            )
            Spacer(Modifier.height(8.dp))
            GoldAccentButton(
                text = if (hi) "गोपनीयता सहायता ईमेल भेजें" else "Email Privacy Support",
                icon = Icons.Outlined.Email,
                onClick = { openEmailSupport(context) },
                modifier = Modifier.fillMaxWidth().testTag("privacy_contact_btn")
            )
        }

        item {
            DisclaimerBanner(
                text = if (hi) {
                    "अस्वीकरण: यह ऐप YouTube द्वारा प्रमाणित नहीं है और न ही Google द्वारा समर्थित है। ऑनलाइन YouTube सेवाएं अपने संबंधित नियमों के अंतर्गत कार्य करती हैं।"
                } else {
                    "Disclaimer: Divya Panchang is not certified by YouTube or endorsed by Google. Integrated YouTube services remain subject to Google's privacy policy and terms."
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PolicySectionCard(title: String, body: String) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = c.primaryText,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = c.mutedText
        )
    }
}
