package com.example.ui.screens.info

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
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
fun TermsScreen(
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
            .testTag("terms_screen"),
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
                    modifier = Modifier.size(48.dp).testTag("terms_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (hi) "वापस जाएं" else "Navigate Back",
                        tint = c.saffron
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hi) "उपयोग की शर्तें (Terms of Use)" else "Terms of Use",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            TermsCard(
                title = if (hi) "1. पारंपरिक पंचांग एवं ज्योतिषीय मार्गदर्शन" else "1. Traditional Panchang & Astrology Guidance",
                body = if (hi) {
                    "दिव्य पंचांग में गणनाएं दृक् गणित एवं लाहिड़ी अयनांश पर आधारित हैं। कुण्डली, गुण मिलान, मांगलिक विचार और मुहूर्त विवरण पारंपरिक भारतीय ज्योतिषीय परंपरा के अंतर्गत सूचनात्मक व सांस्कृतिक मार्गदर्शन हेतु हैं—इन्हें वैज्ञानिक भविष्यवाणी या चिकित्सा/वित्तीय/कानूनी सलाह न माना जाए। क्षेत्रीय परंपराओं (बिहार, मैथिल, तिरहुत एवं अन्य) के अनुसार व्रत व पर्व तिथियों में अंतर संभव है।"
                } else {
                    "Panchang calculations use Drik Ganita and Lahiri Ayanamsha. Kundli charts, 36-Guna Ashtakoota matching, Manglik analysis, and Muhurat windows are traditional cultural and spiritual guidance—not scientific predictions or medical, legal, or financial advice. Regional traditions (Bihar, Maithil, Tirhut, and others) may observe festivals on varying dates."
                }
            )
        }

        item {
            TermsCard(
                title = if (hi) "2. BBHAGTI यूट्यूब सेवा शर्तें" else "2. BBHAGTI YouTube Playback Terms",
                body = if (hi) {
                    "BBHAGTI भक्ति अनुभाग केवल आधिकारिक चैनल (${BbhagtiChannelInfo.CHANNEL_URL}, Channel ID: ${BbhagtiChannelInfo.STRICT_CHANNEL_ID}) के सार्वजनिक वीडियो और प्लेलिस्ट दिखाता है। ऐप किसी भी वीडियो को डाउनलोड, कैश या पुनर्वितरित नहीं करता। वीडियो प्लेबैक आधिकारिक YouTube ऐप/सेवाओं के माध्यम से होता है और YouTube की सेवा शर्तों के अधीन है।"
                } else {
                    "The BBHAGTI Bhakti Zone surfaces public content strictly from the official @bbhagti channel (${BbhagtiChannelInfo.CHANNEL_URL}, Channel ID: ${BbhagtiChannelInfo.STRICT_CHANNEL_ID}). This app never downloads, rips, or redistributes video files. Playback is routed through official YouTube services and remains subject to YouTube's Terms of Service."
                }
            )
        }

        item {
            TermsCard(
                title = if (hi) "3. स्थानीय डेटा और उपयोगकर्ता जिम्मेदारी" else "3. Local Storage & User Responsibility",
                body = if (hi) {
                    "आपके द्वारा सहेजी गई कुण्डलियां, अनुस्मारक और SAF JSON बैकअप फ़ाइलें पूरी तरह आपके डिवाइस नियंत्रण में रहती हैं। अपने डिवाइस व बैकअप फ़ाइलों की सुरक्षा आपकी अपनी जिम्मेदारी है।"
                } else {
                    "Saved Kundlis, custom reminders, and exported SAF JSON backup files stay under your local device control. You are responsible for safeguarding your device and any exported backup files."
                }
            )
        }

        item {
            TermsCard(
                title = if (hi) "4. स्वामित्व एवं संपर्क" else "4. Credits & Contact",
                body = if (hi) {
                    "प्रस्तुतकर्ता: BBHAGTI • निर्माता / डेवलपर: Ratnesh Kumar\n" +
                        "संस्करण: Divya Panchang – Saffron Divine\n" +
                        "ईमेल: ratneshtiwari91514@gmail.com"
                } else {
                    "Produced By: BBHAGTI • Creator / Developer: Ratnesh Kumar\n" +
                        "Edition: Divya Panchang – Saffron Divine\n" +
                        "Contact: ratneshtiwari91514@gmail.com"
                }
            )
            Spacer(Modifier.height(8.dp))
            GoldOutlineButton(
                text = if (hi) "सहायता ईमेल भेजें" else "Contact Support",
                icon = Icons.Outlined.Email,
                onClick = { openEmailSupport(context) },
                modifier = Modifier.fillMaxWidth().testTag("terms_contact_btn")
            )
        }

        item {
            DisclaimerBanner(
                text = if (hi) {
                    "स्वतंत्रता सूचना: दिव्य पंचांग YouTube द्वारा प्रमाणित नहीं है और Google द्वारा समर्थित नहीं है।"
                } else {
                    "Independence Notice: Divya Panchang is not certified by YouTube or endorsed by Google."
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TermsCard(title: String, body: String) {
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
