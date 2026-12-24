package com.example.ui.screens.info

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.BbhagtiChannelInfo
import com.example.ui.theme.*

@Composable
fun AboutScreen(
    lang: AppLanguage,
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val c = MaterialTheme.divyaColors
    val hi = lang == AppLanguage.HI

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("about_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("about_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (hi) "वापस जाएं" else "Navigate Back",
                        tint = c.saffron
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hi) "ऐप के बारे में" else "About App",
                    style = MaterialTheme.typography.headlineMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            GoldGlassCard(
                selected = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedGoldenMandala(
                        modifier = Modifier.size(168.dp),
                        tint = c.templeGold.copy(alpha = 0.28f)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_divya_panchang_logo),
                        contentDescription = "Divya Panchang Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .border(2.dp, c.templeGold, CircleShape)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StatusPill(
                        text = "SAFFRON DIVINE EDITION",
                        backgroundColor = c.saffronSoftBg,
                        contentColor = c.saffron,
                        borderColor = c.saffron.copy(alpha = 0.35f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Divya Panchang",
                        style = MaterialTheme.typography.headlineLarge,
                        color = c.primaryText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Traditional Wisdom, Modern Experience",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (hi) "प्रकाशन एवं विकास विवरण" else "Publication & Developer Credits",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                InfoDetailRow(
                    label = if (hi) "ऐप का नाम" else "App Name",
                    value = "Divya Panchang"
                )
                InfoDetailRow(
                    label = if (hi) "थीम (Theme)" else "Theme",
                    value = "Saffron Divine"
                )
                InfoDetailRow(
                    label = if (hi) "प्रस्तुतकर्ता (Produced By)" else "Produced By",
                    value = "BBHAGTI"
                )
                InfoDetailRow(
                    label = if (hi) "निर्माता / डेवलपर" else "Creator / Developer",
                    value = "Ratnesh Kumar"
                )
                InfoDetailRow(
                    label = if (hi) "YouTube चैनल" else "Official YouTube",
                    value = BbhagtiChannelInfo.CHANNEL_URL
                )
                InfoDetailRow(
                    label = if (hi) "चैनल ID" else "Channel ID",
                    value = BbhagtiChannelInfo.STRICT_CHANNEL_ID
                )
                InfoDetailRow(
                    label = if (hi) "संपर्क ईमेल" else "Contact Email",
                    value = "ratneshtiwari91514@gmail.com"
                )
            }
        }

        item {
            GoldGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (hi) "आधिकारिक चैनल एवं सहायता" else "Official Links & Support",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.primaryText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                GoldAccentButton(
                    text = if (hi) "BBHAGTI YouTube चैनल खोलें" else "Open BBHAGTI on YouTube",
                    icon = Icons.Outlined.PlayCircle,
                    onClick = { openExternalUrl(context, BbhagtiChannelInfo.CHANNEL_URL) },
                    modifier = Modifier.fillMaxWidth().testTag("about_youtube_btn")
                )
                Spacer(Modifier.height(8.dp))
                GoldOutlineButton(
                    text = if (hi) "डेवलपर से संपर्क करें (Email)" else "Contact Support (Email)",
                    icon = Icons.Outlined.Email,
                    onClick = { openEmailSupport(context) },
                    modifier = Modifier.fillMaxWidth().testTag("about_contact_btn")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldOutlineButton(
                        text = if (hi) "गोपनीयता नीति" else "Privacy Policy",
                        icon = Icons.Outlined.PrivacyTip,
                        onClick = onOpenPrivacy,
                        modifier = Modifier.weight(1f).testTag("about_privacy_btn")
                    )
                    GoldOutlineButton(
                        text = if (hi) "उपयोग की शर्तें" else "Terms of Use",
                        icon = Icons.Outlined.Gavel,
                        onClick = onOpenTerms,
                        modifier = Modifier.weight(1f).testTag("about_terms_btn")
                    )
                }
            }
        }

        item {
            DisclaimerBanner(
                text = if (hi) {
                    "महत्वपूर्ण घोषणा: दिव्य पंचांग (Divya Panchang) एक स्वतंत्र आध्यात्मिक एवं पंचांग ऐप है। यह ऐप YouTube द्वारा प्रमाणित (certified) नहीं है और न ही Google द्वारा समर्थित (endorsed) है। BBHAGTI भक्ति अनुभाग केवल सार्वजनिक @bbhagti चैनल की सामग्री आधिकारिक YouTube सेवाओं के माध्यम से प्रदर्शित करता है।"
                } else {
                    "Independence Notice: Divya Panchang is an independent devotional and Panchang application. It is NOT certified by YouTube or endorsed by Google. The BBHAGTI Bhakti Zone displays public content exclusively from the @bbhagti channel via official YouTube services."
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoDetailRow(label: String, value: String) {
    val c = MaterialTheme.divyaColors
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.mutedText)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = c.primaryText, fontWeight = FontWeight.Medium)
    }
}

internal fun openExternalUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

internal fun openEmailSupport(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:ratneshtiwari91514@gmail.com")
        putExtra(Intent.EXTRA_SUBJECT, "Divya Panchang (Saffron Divine) - Support / Feedback")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
