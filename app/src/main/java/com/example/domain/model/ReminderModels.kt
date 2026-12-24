package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ReminderType(val labelHi: String, val labelEn: String) {
    EKADASHI("एकादशी", "Ekadashi"),
    PRADOSH("प्रदोष", "Pradosh"),
    FESTIVAL("पर्व / व्रत", "Festival / Vrat"),
    DAILY_PANCHANG("दैनिक पंचांग", "Daily Panchang"),
    CUSTOM("स्वयं का अनुस्मारक", "Custom Reminder");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}

@Serializable
data class ReminderItem(
    val id: Long = 0,
    val title: String,
    val message: String,
    val triggerAtMillis: Long,
    val type: ReminderType,
    val isEnabled: Boolean = true,
    val relatedFestivalId: String? = null
)
