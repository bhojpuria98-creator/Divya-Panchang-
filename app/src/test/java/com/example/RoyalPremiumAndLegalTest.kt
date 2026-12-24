package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.domain.astronomy.DrikGanitaEngine
import com.example.domain.kundli.KundliEngine
import com.example.domain.model.*
import com.example.ui.screens.info.AboutScreen
import com.example.ui.screens.info.PrivacyPolicyScreen
import com.example.ui.screens.info.TermsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.theme.*
import com.example.viewmodel.SettingsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoyalPremiumAndLegalTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `settings screen switches ThemeMode and AnimationMode cleanly`() {
        var selectedTheme = AppThemeMode.LIGHT
        var selectedMode = AnimationMode.FULL
        composeTestRule.setContent {
            DivyaPanchangTheme(themeMode = selectedTheme, animationMode = selectedMode) {
                SettingsScreen(
                    state = SettingsUiState(
                        preferences = UserPreferences(
                            language = AppLanguage.EN,
                            themeMode = selectedTheme,
                            animationMode = selectedMode
                        )
                    ),
                    onSetLanguage = {},
                    onSetThemeMode = { selectedTheme = it },
                    onSetAnimationMode = { selectedMode = it },
                    onSetLocation = {},
                    onDetectGpsLocation = {},
                    onSetTradition = {},
                    onUpdateNotifications = { _, _, _, _, _, _ -> },
                    onSendTestNotification = {},
                    onAddCustomReminder = { _, _, _ -> },
                    onToggleReminder = {},
                    onDeleteReminder = {},
                    onExportBackup = {},
                    onImportBackup = {},
                    onOpenAbout = {},
                    onOpenPrivacyPolicy = {},
                    onOpenTerms = {},
                    onClearStatus = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("theme_mode_DARK"))
        composeTestRule.onNodeWithTag("theme_mode_DARK").performClick()
        assertEquals(AppThemeMode.DARK, selectedTheme)

        composeTestRule.onNodeWithTag("theme_mode_SYSTEM").performClick()
        assertEquals(AppThemeMode.SYSTEM, selectedTheme)

        composeTestRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("anim_mode_REDUCED"))
        composeTestRule.onNodeWithTag("anim_mode_REDUCED").performClick()
        assertEquals(AnimationMode.REDUCED, selectedMode)

        composeTestRule.onNodeWithTag("anim_mode_DISABLED").performClick()
        assertEquals(AnimationMode.DISABLED, selectedMode)

        composeTestRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("settings_about_btn"))
        composeTestRule.onNodeWithTag("settings_about_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_privacy_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("settings_contact_btn"))
        composeTestRule.onNodeWithTag("settings_terms_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_contact_btn").assertIsDisplayed()
    }

    @Test
    fun `about screen shows Saffron Divine credits and non-endorsement notice`() {
        composeTestRule.setContent {
            DivyaPanchangTheme {
                AboutScreen(
                    lang = AppLanguage.EN,
                    onBack = {},
                    onOpenPrivacy = {},
                    onOpenTerms = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_screen").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Divya Panchang", substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("SAFFRON DIVINE EDITION", substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_screen").performScrollToNode(hasText("Saffron Divine", substring = false))
        composeTestRule.onNodeWithText("Saffron Divine").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_screen").performScrollToNode(hasText("Ratnesh Kumar", substring = true))
        composeTestRule.onAllNodesWithText("BBHAGTI", substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Ratnesh Kumar", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_screen").performScrollToNode(hasText("ratneshtiwari91514@gmail.com", substring = true))
        composeTestRule.onNodeWithText("ratneshtiwari91514@gmail.com", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_screen").performScrollToNode(hasText("NOT certified by YouTube or endorsed by Google", substring = true))
        composeTestRule.onNodeWithText("NOT certified by YouTube or endorsed by Google", substring = true).assertIsDisplayed()
    }

    @Test
    fun `privacy policy and terms screens render complete disclosures`() {
        composeTestRule.setContent {
            DivyaPanchangTheme {
                PrivacyPolicyScreen(
                    lang = AppLanguage.EN,
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("privacy_policy_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_policy_screen").performScrollToNode(hasTestTag("privacy_google_link_btn"))
        composeTestRule.onNodeWithTag("privacy_google_link_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("privacy_policy_screen").performScrollToNode(hasTestTag("privacy_contact_btn"))
        composeTestRule.onNodeWithTag("privacy_contact_btn").assertIsDisplayed()
    }

    @Test
    fun `terms screen renders disclaimers and support button`() {
        composeTestRule.setContent {
            DivyaPanchangTheme {
                TermsScreen(
                    lang = AppLanguage.EN,
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("terms_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("terms_screen").performScrollToNode(hasTestTag("terms_contact_btn"))
        composeTestRule.onNodeWithTag("terms_contact_btn").assertIsDisplayed()
    }

    @Test
    fun `saffron divine animations and splash render safely under dark and disabled modes`() {
        val kundliEngine = KundliEngine(DrikGanitaEngine())
        val chart = kundliEngine.generateKundli(
            BirthDetails(
                name = "Test",
                year = 1998,
                month = 5,
                day = 14,
                hour24 = 7,
                minute = 30,
                cityName = "Motihari",
                latitude = 26.6486,
                longitude = 84.9189
            )
        )

        composeTestRule.setContent {
            DivyaPanchangTheme(themeMode = AppThemeMode.DARK, animationMode = AnimationMode.DISABLED) {
                Column {
                    SplashScreen(onFinished = {})
                    AnimatedSaffronSun()
                    AnimatedDiyaFlame()
                    AnimatedKundliPlanetaryOrbit(planets = chart.grahas)
                    BbhagtiMusicVisualizer(isActive = true)
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Traditional Wisdom, Modern Experience").assertIsDisplayed()
    }
}
