package com.example.domain.model

enum class MantraCategory(val titleHi: String, val titleEn: String) {
    MANTRA("मंत्र", "Mantra"),
    AARTI("आरती", "Aarti"),
    CHALISA("चालीसा", "Chalisa"),
    STOTRAM("स्तोत्रम्", "Stotram");

    fun display(lang: AppLanguage): String = if (lang == AppLanguage.HI) titleHi else titleEn
}

enum class RepeatTarget(val count: Int) {
    ELEVEN(11),
    TWENTY_ONE(21),
    FIFTY_ONE(51),
    ONE_HUNDRED_EIGHT(108)
}

data class MantraItem(
    val id: String,
    val category: MantraCategory,
    val titleHi: String,
    val titleEn: String,
    val deityHi: String,
    val deityEn: String,
    val sourceAttribution: LocalizedText,
    val devanagariText: String,
    val hindiMeaning: String,
    val englishMeaning: String,
    val isFavorite: Boolean = false,
    val lastRepeatCount: Int = 0
)
