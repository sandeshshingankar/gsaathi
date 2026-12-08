package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.ai.BackendAiRepository
import com.example.data.ai.BackendServiceException
import com.example.data.ai.QueryLanguageDetector
import com.example.data.model.AppLanguage
import com.example.data.model.ApplicationStatus
import com.example.data.model.InterfaceLanguage
import com.example.data.model.UserProfile
import com.example.ui.components.parseBoldAnnotatedText
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkError
import com.example.ui.theme.DarkOnError
import com.example.ui.theme.DarkOnPrimary
import com.example.ui.theme.DarkOnSecondary
import com.example.ui.theme.DarkOnSuccess
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnUserChatBubble
import com.example.ui.theme.DarkOnWarning
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkSecondary
import com.example.ui.theme.DarkSecondaryText
import com.example.ui.theme.DarkSuccess
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkUserChatBubble
import com.example.ui.theme.DarkWarning
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightError
import com.example.ui.theme.LightOnError
import com.example.ui.theme.LightOnErrorContainer
import com.example.ui.theme.LightErrorContainer
import com.example.ui.theme.LightOnPrimary
import com.example.ui.theme.LightOnPrimaryContainer
import com.example.ui.theme.LightOnSecondary
import com.example.ui.theme.LightOnSecondaryContainer
import com.example.ui.theme.LightOnSuccess
import com.example.ui.theme.LightOnSuccessContainer
import com.example.ui.theme.LightOnSurface
import com.example.ui.theme.LightOnUserChatBubble
import com.example.ui.theme.LightOnWarning
import com.example.ui.theme.LightOnWarningContainer
import com.example.ui.theme.LightOutline
import com.example.ui.theme.LightPrimary
import com.example.ui.theme.LightPrimaryContainer
import com.example.ui.theme.LightSecondary
import com.example.ui.theme.LightSecondaryContainer
import com.example.ui.theme.LightSecondaryText
import com.example.ui.theme.LightSuccess
import com.example.ui.theme.LightSuccessContainer
import com.example.ui.theme.LightSurface
import com.example.ui.theme.LightUserChatBubble
import com.example.ui.theme.LightWarning
import com.example.ui.theme.LightWarningContainer
import com.example.ui.theme.DarkApplyCardAccent
import com.example.ui.theme.DarkApplyOnAccent
import com.example.ui.theme.DarkEligibilityCardAccent
import com.example.ui.theme.DarkEligibilityOnAccent
import com.example.ui.theme.DarkFarmerCardAccent
import com.example.ui.theme.DarkFarmerOnAccent
import com.example.ui.theme.DarkScholarshipCardAccent
import com.example.ui.theme.DarkScholarshipOnAccent
import com.example.ui.theme.LightApplyCardAccent
import com.example.ui.theme.LightApplyOnAccent
import com.example.ui.theme.LightEligibilityCardAccent
import com.example.ui.theme.LightEligibilityOnAccent
import com.example.ui.theme.LightFarmerCardAccent
import com.example.ui.theme.LightFarmerOnAccent
import com.example.ui.theme.LightScholarshipCardAccent
import com.example.ui.theme.LightScholarshipOnAccent
import com.example.ui.theme.localizedStringsFor
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class GSaathiAuditUnitTest {

    private fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val c = channel.toDouble()
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun lightPalette_meetsWcagAaContrast() {
        assertTrue("Primary onPrimary", contrastRatio(LightOnPrimary, LightPrimary) >= 4.5)
        assertTrue("Secondary onSecondary", contrastRatio(LightOnSecondary, LightSecondary) >= 4.5)
        assertTrue("Success onSuccess", contrastRatio(LightOnSuccess, LightSuccess) >= 4.5)
        assertTrue("Warning onWarning (fixed white-on-orange)", contrastRatio(LightOnWarning, LightWarning) >= 4.5)
        assertTrue("Error onError", contrastRatio(LightOnError, LightError) >= 4.5)

        assertTrue("Primary text on LightSurface", contrastRatio(LightOnSurface, LightSurface) >= 4.5)
        assertTrue("Primary text on LightBackground", contrastRatio(LightOnSurface, LightBackground) >= 4.5)
        assertTrue("Secondary text on LightSurface", contrastRatio(LightSecondaryText, LightSurface) >= 4.5)
        assertTrue("Secondary text on LightBackground", contrastRatio(LightSecondaryText, LightBackground) >= 4.5)

        assertTrue("User bubble text", contrastRatio(LightOnUserChatBubble, LightUserChatBubble) >= 4.5)
        assertTrue("Primary container text", contrastRatio(LightOnPrimaryContainer, LightPrimaryContainer) >= 4.5)
        assertTrue("Secondary container text", contrastRatio(LightOnSecondaryContainer, LightSecondaryContainer) >= 4.5)
        assertTrue("Success container text", contrastRatio(LightOnSuccessContainer, LightSuccessContainer) >= 4.5)
        assertTrue("Warning container text", contrastRatio(LightOnWarningContainer, LightWarningContainer) >= 4.5)
        assertTrue("Error container text", contrastRatio(LightOnErrorContainer, LightErrorContainer) >= 4.5)

        assertTrue("Outline non-text contrast >= 3.0", contrastRatio(LightOutline, LightSurface) >= 3.0)
    }

    @Test
    fun darkPalette_meetsWcagAaContrast() {
        assertTrue("Dark primary onPrimary", contrastRatio(DarkOnPrimary, DarkPrimary) >= 4.5)
        assertTrue("Dark secondary onSecondary", contrastRatio(DarkOnSecondary, DarkSecondary) >= 4.5)
        assertTrue("Dark success onSuccess", contrastRatio(DarkOnSuccess, DarkSuccess) >= 4.5)
        assertTrue("Dark warning onWarning", contrastRatio(DarkOnWarning, DarkWarning) >= 4.5)
        assertTrue("Dark error onError", contrastRatio(DarkOnError, DarkError) >= 4.5)

        assertTrue("Dark primary text on surface", contrastRatio(DarkOnSurface, DarkSurface) >= 4.5)
        assertTrue("Dark primary text on bg", contrastRatio(DarkOnSurface, DarkBackground) >= 4.5)
        assertTrue("Dark secondary text on surface", contrastRatio(DarkSecondaryText, DarkSurface) >= 4.5)
        assertTrue("Dark user bubble text", contrastRatio(DarkOnUserChatBubble, DarkUserChatBubble) >= 4.5)
        assertTrue("Dark outline >= 3.0", contrastRatio(DarkOutline, DarkSurface) >= 3.0)

        assertTrue("Light Scholarship card accent", contrastRatio(LightScholarshipOnAccent, LightScholarshipCardAccent) >= 4.5)
        assertTrue("Light Farmer card accent", contrastRatio(LightFarmerOnAccent, LightFarmerCardAccent) >= 4.5)
        assertTrue("Light Eligibility card accent", contrastRatio(LightEligibilityOnAccent, LightEligibilityCardAccent) >= 4.5)
        assertTrue("Light Apply card accent", contrastRatio(LightApplyOnAccent, LightApplyCardAccent) >= 4.5)

        assertTrue("Dark Scholarship card accent", contrastRatio(DarkScholarshipOnAccent, DarkScholarshipCardAccent) >= 4.5)
        assertTrue("Dark Farmer card accent", contrastRatio(DarkFarmerOnAccent, DarkFarmerCardAccent) >= 4.5)
        assertTrue("Dark Eligibility card accent", contrastRatio(DarkEligibilityOnAccent, DarkEligibilityCardAccent) >= 4.5)
        assertTrue("Dark Apply card accent", contrastRatio(DarkApplyOnAccent, DarkApplyCardAccent) >= 4.5)
    }

    @Test
    fun localizedStrings_completeAndScriptAppropriateAcrossLanguages() {
        val en = localizedStringsFor(InterfaceLanguage.ENGLISH)
        val mr = localizedStringsFor(InterfaceLanguage.MARATHI)
        val hi = localizedStringsFor(InterfaceLanguage.HINDI)

        // Verify distinct translations for key user actions
        assertEquals("New Chat", en.newChat)
        assertEquals("नवीन चॅट", mr.newChat)
        assertEquals("नई चैट", hi.newChat)

        assertEquals("Add File", en.uploadDocument)
        assertTrue(mr.uploadDocument.any { it in '\u0900'..'\u097F' })
        assertTrue(hi.uploadDocument.any { it in '\u0900'..'\u097F' })

        // Verify all statuses and categories localize cleanly without returning blank
        ApplicationStatus.entries.forEach { status ->
            assertTrue(en.localizeStatus(status).isNotBlank())
            assertTrue(mr.localizeStatus(status).isNotBlank())
            assertTrue(hi.localizeStatus(status).isNotBlank())
        }
        listOf("All", "Scholarships", "Farmers", "Health", "Women", "Senior Citizen", "Housing").forEach { cat ->
            assertTrue(en.localizeCategory(cat).isNotBlank())
            assertTrue(mr.localizeCategory(cat).isNotBlank())
            assertTrue(hi.localizeCategory(cat).isNotBlank())
        }
    }

    @Test
    fun queryLanguageDetector_handlesEnglishMarathiHindiAndRomanizedQueries() {
        assertEquals(
            AppLanguage.ENGLISH,
            QueryLanguageDetector.detectResponseLanguage("Find scholarships for me", AppLanguage.AUTO),
        )
        assertEquals(
            AppLanguage.MARATHI,
            QueryLanguageDetector.detectResponseLanguage("माझ्यासाठी शेतकरी योजना सांगा", AppLanguage.AUTO),
        )
        assertEquals(
            AppLanguage.HINDI,
            QueryLanguageDetector.detectResponseLanguage("किसानों के लिए सरकारी योजनाएँ बताएं", AppLanguage.AUTO),
        )
        // Romanized Marathi & Hindi token groundwork
        assertEquals(
            AppLanguage.MARATHI,
            QueryLanguageDetector.detectResponseLanguage("mala shetkari yojana pahije", AppLanguage.AUTO),
        )
        assertEquals(
            AppLanguage.HINDI,
            QueryLanguageDetector.detectResponseLanguage("mujhe chhatravritti yojana bataiye", AppLanguage.AUTO),
        )
        assertEquals("english", QueryLanguageDetector.detectBackendLanguageCode("Find scholarships", AppLanguage.AUTO))
        assertEquals("marathi", QueryLanguageDetector.detectBackendLanguageCode("माझ्यासाठी शेतकरी योजना सांगा", AppLanguage.AUTO))
        assertEquals("hindi", QueryLanguageDetector.detectBackendLanguageCode("किसानों के लिए योजना बताएं", AppLanguage.AUTO))
        assertEquals("roman_marathi", QueryLanguageDetector.detectBackendLanguageCode("mala shetkari yojana pahije", AppLanguage.AUTO))
        assertEquals("roman_hindi", QueryLanguageDetector.detectBackendLanguageCode("mujhe chhatravritti yojana bataiye", AppLanguage.AUTO))
    }

    @Test
    fun userProfile_initialsAndDefaultsAreValid() {
        val defaultProfile = UserProfile()
        assertEquals("Sandesh", defaultProfile.fullName)
        assertEquals("S", defaultProfile.initials)

        val twoWord = UserProfile(fullName = "Sandesh Patil")
        assertEquals("SP", twoWord.initials)

        val blank = UserProfile(fullName = "   ")
        assertEquals("GS", blank.initials)
    }

    @Test
    fun backendRepository_isLiveEnabledAndRejectsInvalidUrlWithoutFakeReply() = runBlocking {
        val repo = BackendAiRepository()
        assertTrue(repo.isLiveAiEnabled)
        var thrown: BackendServiceException? = null
        try {
            repo.generateReplyStream(
                prompt = "Government schemes for farmers",
                attachmentName = null,
                language = AppLanguage.AUTO,
                userProfile = UserProfile(backendBaseUrl = "ftp://invalid-host"),
                history = emptyList(),
                conversationKey = "conv-test",
            ).toList()
        } catch (e: BackendServiceException) {
            thrown = e
        }
        assertTrue("Expected BackendServiceException for invalid URL", thrown != null)
    }

    @Test
    fun parseBoldAnnotatedText_stripsMarkdownAndMarksBoldSpans() {
        val parsed = parseBoldAnnotatedText("1. **PM-KISAN** provides ₹6,000/yr via **DBT**.")
        assertEquals("1. PM-KISAN provides ₹6,000/yr via DBT.", parsed.text)
        assertEquals(2, parsed.spanStyles.size)
        assertEquals("PM-KISAN", parsed.text.substring(parsed.spanStyles[0].start, parsed.spanStyles[0].end))
        assertEquals("DBT", parsed.text.substring(parsed.spanStyles[1].start, parsed.spanStyles[1].end))
    }
}
