package com.example.data.ai

import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed interface AiStreamEvent {
    data class Chunk(val accumulatedText: String) : AiStreamEvent
    data class Completed(
        val fullText: String,
        val schemeName: String?,
        val portalUrl: String?,
        val categoryTag: String,
        val suggestedFollowUps: List<String>,
        val isPlaceholderNotice: Boolean,
    ) : AiStreamEvent
}

/**
 * Abstraction for GSaathi's generative AI engine.
 * Can be backed by Firebase AI Logic (`Firebase.ai`) once Firebase Terms of Service
 * are accepted and `ProvisionFirebase` completes successfully.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean
    fun generateReplyStream(
        prompt: String,
        attachmentName: String?,
        language: AppLanguage,
        userProfile: UserProfile,
        history: List<ChatMessage>,
    ): Flow<AiStreamEvent>
}

/**
 * Structured multilingual preview implementation used until Firebase AI Logic
 * provisioning is completed. Surfaces clear notice metadata in UI.
 */
class SampleSchemeAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override fun generateReplyStream(
        prompt: String,
        attachmentName: String?,
        language: AppLanguage,
        userProfile: UserProfile,
        history: List<ChatMessage>,
    ): Flow<AiStreamEvent> = flow {
        val detectedLang = detectResponseLanguage(prompt, language)
        val payload = buildSamplePayload(prompt, attachmentName, detectedLang, userProfile)

        val words = payload.text.split(" ")
        val buffer = StringBuilder()
        for ((index, word) in words.withIndex()) {
            if (index > 0) buffer.append(' ')
            buffer.append(word)
            if (index % 4 == 0 || index == words.lastIndex) {
                emit(AiStreamEvent.Chunk(buffer.toString()))
                delay(24L)
            }
        }

        emit(
            AiStreamEvent.Completed(
                fullText = payload.text,
                schemeName = payload.schemeName,
                portalUrl = payload.portalUrl,
                categoryTag = payload.categoryTag,
                suggestedFollowUps = payload.followUps,
                isPlaceholderNotice = true,
            )
        )
    }

    private fun detectResponseLanguage(prompt: String, preferred: AppLanguage): AppLanguage {
        if (preferred != AppLanguage.AUTO) return preferred
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        if (!hasDevanagari) return AppLanguage.ENGLISH
        val marathiHints = listOf("माझ्या", "शेतकरी", "शिष्यवृत्ती", "पात्रता", "अर्ज", "योजना", "आहे", "मला", "कसा")
        return if (marathiHints.any { it in prompt }) AppLanguage.MARATHI else AppLanguage.HINDI
    }

    private data class SamplePayload(
        val text: String,
        val schemeName: String?,
        val portalUrl: String?,
        val categoryTag: String,
        val followUps: List<String>,
    )

    private fun buildSamplePayload(
        prompt: String,
        attachmentName: String?,
        lang: AppLanguage,
        profile: UserProfile,
    ): SamplePayload {
        val lower = prompt.lowercase()
        val attachmentNote = if (!attachmentName.isNullOrBlank()) {
            when (lang) {
                AppLanguage.MARATHI -> "\n\n📎 संलग्न दस्तऐवज: **$attachmentName** (नमुना तपासणीसाठी नोंदवले)."
                AppLanguage.HINDI -> "\n\n📎 संलग्न दस्तावेज़: **$attachmentName** (नमूना समीक्षा के लिए दर्ज किया गया)।"
                else -> "\n\n📎 Attached document: **$attachmentName** (noted for sample eligibility preview)."
            }
        } else ""

        return when {
            "scholar" in lower || "student" in lower || "शिष्यवृत्ती" in prompt || "छात्रवृत्ति" in prompt -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        [नमुना प्रतिसाद] ${profile.location} मधील विद्यार्थ्यांसाठी प्रमुख शिष्यवृत्ती:

                        1. **राजर्षी छत्रपती शाहू महाराज शिक्षण शुल्क शिष्यवृत्ती (EBC / EWS)**
                        • लाभ: मान्यताप्राप्त व्यावसायिक व पदवी अभ्यासक्रमांच्या शैक्षणिक शुल्कात ५०% ते १००% सवलत.
                        • पात्रता: कुटुंबाचे वार्षिक उत्पन्न ₹८ लाखांपेक्षा कमी (${profile.annualIncome} प्रोफाइलनुसार पात्र).

                        2. **पोस्ट-मॅट्रिक शिष्यवृत्ती (MahaDBT / NSP)**
                        • आवश्यक कागदपत्रे: आधार कार्ड, उत्पन्नाचा दाखला, मागील वर्षाची गुणपत्रिका आणि बँक पासबुक.

                        अधिकृत पोर्टल: mahadbt.maharashtra.gov.in$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        [नमूना उत्तर] ${profile.location} के छात्रों के लिए प्रमुख छात्रवृत्तियाँ:

                        1. **पोस्ट-मैट्रिक छात्रवृत्ति (NSP / राज्य DBT)**
                        • लाभ: ट्यूशन फीस प्रतिपूर्ति एवं वार्षिक भत्ता।
                        • पात्रता: आपकी प्रोफ़ाइल (${profile.annualIncome} वार्षिक आय, ${profile.category}) के अनुसार प्राथमिक पात्रता पूरी होती है।

                        2. **PM-USP केंद्रीय क्षेत्र योजना**
                        • आवश्यक दस्तावेज़: आधार कार्ड, आय प्रमाण पत्र, अंकतालिका, बैंक खाता (आधार से लिंक)।

                        आधिकारिक पोर्टल: scholarships.gov.in$attachmentNote
                    """.trimIndent()
                    else -> """
                        [Sample Preview] Top scholarship options matching your profile (${profile.location}, ${profile.annualIncome}):

                        1. **Post-Matric & EWS Tuition Scholarship (MahaDBT / NSP)**
                        • Benefit: 50%–100% tuition fee waiver plus maintenance allowance for eligible undergraduate & diploma courses.
                        • Eligibility: Family income under ₹8,00,000/year and valid domicile certificate of ${profile.location}.

                        2. **Central Sector Scheme of Scholarship (PM-USP)**
                        • Documents needed: Aadhaar card, Income certificate, Domicile, previous mark sheet, and Aadhaar-seeded bank passbook.

                        Official portal: scholarships.gov.in$attachmentNote
                    """.trimIndent()
                }
                SamplePayload(
                    text = body,
                    schemeName = "Post-Matric & EWS Scholarship",
                    portalUrl = "https://scholarships.gov.in",
                    categoryTag = "Scholarships",
                    followUps = when (lang) {
                        AppLanguage.MARATHI -> listOf("आवश्यक कागदपत्रांची यादी द्या", "MahaDBT अर्ज पायऱ्या सांगा")
                        AppLanguage.HINDI -> listOf("जरूरी दस्तावेजों की सूची दें", "ऑनलाइन आवेदन के चरण बताएं")
                        else -> listOf("List required documents", "Show step-by-step application")
                    },
                )
            }

            "farmer" in lower || "agri" in lower || "kisan" in lower || "शेतकरी" in prompt || "किसान" in prompt -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        [नमुना प्रतिसाद] शेतकरी बांधवांसाठी महत्त्वाच्या सरकारी योजना:

                        1. **पीएम-किसान सन्मान निधी (PM-KISAN) आणि नमो शेतकरी महासन्मान निधी**
                        • लाभ: केंद्राकडून ₹६,००० + ${profile.location} राज्याकडून ₹६,००० (एकूण ₹१२,००० प्रति वर्ष).
                        • पात्रता: ७/१२ उतारा व ई-केवायसी (e-KYC) पूर्ण असणे आवश्यक.

                        2. **प्रधानमंत्री फसल विमा योजना (PMFBY)**
                        • लाभ: नैसर्गिक आपत्तीमुळे पिकांचे नुकसान झाल्यास विमा संरक्षण.

                        पोर्टल: pmkisan.gov.in$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        [नमूना उत्तर] किसानों के लिए प्रमुख सरकारी योजनाएँ:

                        1. **पीएम-किसान सम्मान निधि (PM-KISAN)**
                        • लाभ: प्रति वर्ष ₹6,000 (तीन किस्तों में सीधे बैंक खाते में)।
                        • पात्रता: भूमि अभिलेख (7/12 या खतौनी) और आधार e-KYC अनिवार्य।

                        2. **प्रधानमंत्री फसल बीमा योजना (PMFBY)**
                        • लाभ: सूखा, ओलावृष्टि या बाढ़ से फसल क्षति पर बीमा सहायता।

                        पोर्टल: pmkisan.gov.in$attachmentNote
                    """.trimIndent()
                    else -> """
                        [Sample Preview] Key government schemes for farmers in ${profile.location}:

                        1. **PM-KISAN & Namo Shetkari Mahasanman Nidhi**
                        • Benefit: ₹6,000/year from Central Government + ₹6,000/year state top-up in Maharashtra (₹12,000 total via DBT).
                        • Eligibility: Landholding record (7/12 extract), Aadhaar e-KYC, and NPCI-mapped bank account.

                        2. **Pradhan Mantri Fasal Bima Yojana (PMFBY)**
                        • Benefit: Low-premium crop insurance against drought, unseasonal rain, and post-harvest losses.

                        Official portal: pmkisan.gov.in$attachmentNote
                    """.trimIndent()
                }
                SamplePayload(
                    text = body,
                    schemeName = "PM-KISAN Samman Nidhi",
                    portalUrl = "https://pmkisan.gov.in",
                    categoryTag = "Agriculture",
                    followUps = when (lang) {
                        AppLanguage.MARATHI -> listOf("e-KYC कसे पूर्ण करावे?", "पीक विमा अंतिम तारीख सांगा")
                        AppLanguage.HINDI -> listOf("e-KYC कैसे पूरा करें?", "फसल बीमा आवेदन प्रक्रिया")
                        else -> listOf("How to complete e-KYC?", "Check crop insurance documents")
                    },
                )
            }

            "eligib" in lower || "पात्र" in prompt || "योग्य" in prompt -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        [नमुना प्रतिसाद] तुमच्या जतन केलेल्या प्रोफाइलनुसार प्राथमिक पात्रता तपासणी:
                        • राज्य: ${profile.location}
                        • व्यवसाय: ${profile.occupation}
                        • वार्षिक उत्पन्न: ${profile.annualIncome}
                        • प्रवर्ग: ${profile.category}

                        या माहितीनुसार तुम्ही **EWS शैक्षणिक शिष्यवृत्ती**, **आयुष्मान भारत (PM-JAY)** आणि **पीएम-किसान / कृषी अनुदान** योजनांसाठी पात्र ठरू शकता. अचूक तपासणीसाठी तुमचे उत्पन्न किंवा जात प्रमाणपत्र जोडा.$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        [नमूना उत्तर] आपकी प्रोफ़ाइल के आधार पर प्रारंभिक पात्रता जाँच:
                        • राज्य: ${profile.location}
                        • पेशा: ${profile.occupation}
                        • वार्षिक आय: ${profile.annualIncome}
                        • वर्ग: ${profile.category}

                        इसके अनुसार आप **पोस्ट-मैट्रिक छात्रवृत्ति**, **आयुष्मान भारत (PM-JAY)** और **कृषि सहायता योजनाओं** के लिए पात्र हो सकते हैं।$attachmentNote
                    """.trimIndent()
                    else -> """
                        [Sample Preview] Eligibility check based on your saved profile:
                        • State: ${profile.location}
                        • Occupation: ${profile.occupation}
                        • Annual Income: ${profile.annualIncome}
                        • Category: ${profile.category}

                        You likely qualify for:
                        1. **State & Central Post-Matric Scholarships** (Income threshold met)
                        2. **Ayushman Bharat / Mahatma Jyotirao Phule Jan Arogya Yojana** (₹5 lakh health cover)
                        3. **PM-KISAN / State Farmer Welfare Support** (if landholding applies)

                        Tip: You can edit these details anytime in Profile & Settings or attach an income certificate.$attachmentNote
                    """.trimIndent()
                }
                SamplePayload(
                    text = body,
                    schemeName = "Ayushman Bharat (PM-JAY)",
                    portalUrl = "https://beneficiary.nha.gov.in",
                    categoryTag = "Eligibility",
                    followUps = listOf("Check health cover documents", "Find student schemes"),
                )
            }

            else -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        [नमुना प्रतिसाद] सरकारी योजनेसाठी अर्ज करण्याची सामान्य प्रक्रिया:

                        १. **कागदपत्रे तयार ठेवा**: आधार कार्ड, उत्पन्नाचा दाखला, रहिवासी प्रमाणपत्र, आणि बँक पासबुक.
                        २. **अधिकृत पोर्टलवर नोंदणी**: myscheme.gov.in किंवा mahadbt.maharashtra.gov.in वर आधार ओटीपीद्वारे लॉगिन करा.
                        ३. **अर्ज व कागदपत्रे अपलोड**: सर्व माहिती तपासून अर्ज सबमिट करा आणि अर्जाचा क्रमांक जतन करा.$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        [नमूना उत्तर] किसी भी सरकारी योजना में आवेदन करने के आसान चरण:

                        1. **दस्तावेज़ तैयार करें**: आधार कार्ड, आय प्रमाण पत्र, निवास प्रमाण पत्र और बैंक पासबुक।
                        2. **आधिकारिक पोर्टल पर पंजीकरण**: myscheme.gov.in या राज्य के DBT पोर्टल पर लॉगिन करें।
                        3. **फ़ॉर्म जमा करें**: विवरण जाँचकर दस्तावेज़ अपलोड करें और रसीद नंबर सुरक्षित रखें।$attachmentNote
                    """.trimIndent()
                    else -> """
                        [Sample Preview] Here is the standard step-by-step guide to apply for Indian government schemes:

                        1. **Verify Eligibility**: Match your state (${profile.location}), income (${profile.annualIncome}), and category (${profile.category}) on **myScheme.gov.in**.
                        2. **Keep Core Documents Ready**: Aadhaar card (mobile linked), Income & Domicile certificates, and Aadhaar-seeded bank account.
                        3. **Submit on Official Portal**: Register via Aadhaar OTP on the state DBT or national portal, upload clear scans, and save the application ID to track DBT status.$attachmentNote
                    """.trimIndent()
                }
                SamplePayload(
                    text = body,
                    schemeName = "myScheme Portal Guide",
                    portalUrl = "https://www.myscheme.gov.in",
                    categoryTag = "Application Guide",
                    followUps = when (lang) {
                        AppLanguage.MARATHI -> listOf("शिष्यवृत्ती अर्ज मदत", "शेतकरी योजना पहा")
                        AppLanguage.HINDI -> listOf("छात्रवृत्ति आवेदन मदद", "किसान योजनाएँ देखें")
                        else -> listOf("Find scholarships for me", "Government schemes for farmers")
                    },
                )
            }
        }
    }
}
