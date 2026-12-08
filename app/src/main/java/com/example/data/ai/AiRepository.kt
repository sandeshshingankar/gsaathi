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

object QueryLanguageDetector {
    private val marathiDevanagariHints = listOf(
        "माझ्या", "मला", "आहे", "आहेत", "सांगा", "कसा", "कशी", "कसे",
        "तुमच्या", "तुम्ही", "कागदपत्रे", "शेतकरी", "शेतकऱ्यां", "शिष्यवृत्ती",
        "अर्ज", "नोंद", "मिळेल", "हवी", "कोणत्या", "माहिती", "पाहिजे",
    )
    private val hindiDevanagariHints = listOf(
        "मुझे", "मेरी", "मेरा", "किसान", "किसानों", "छात्रवृत्ति", "बताएं", "बताइए",
        "कैसे", "के लिए", "हूँ", "है", "हैं", "करें", "करना", "दस्तावेज़",
        "दस्तावेज", "आवेदन", "जांचें", "मिलेगी", "योजनाएँ", "योजनाओं",
    )
    private val romanMarathiHints = listOf(
        "mala", "majhi", "majhya", "shetkari", "shishyavritti", "kagazpatre", "kashi", "kasa", "pahije", "ahe",
    )
    private val romanHindiHints = listOf(
        "mujhe", "meri", "mera", "kisan", "chhatravritti", "kaise", "aavedan", "dastavez", "bataiye", "batao", "hai",
    )

    fun detectResponseLanguage(prompt: String, preferred: AppLanguage): AppLanguage {
        if (preferred != AppLanguage.AUTO) return preferred
        val hasDevanagari = prompt.any { it in '\u0900'..'\u097F' }
        if (hasDevanagari) {
            val marathiScore = marathiDevanagariHints.count { it in prompt }
            val hindiScore = hindiDevanagariHints.count { it in prompt }
            return if (marathiScore > hindiScore) AppLanguage.MARATHI else AppLanguage.HINDI
        }
        val words = prompt.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotEmpty() }
            .toSet()
        val romanMrScore = romanMarathiHints.count { it in words }
        val romanHiScore = romanHindiHints.count { it in words }
        return when {
            romanMrScore > romanHiScore -> AppLanguage.MARATHI
            romanHiScore > romanMrScore -> AppLanguage.HINDI
            else -> AppLanguage.ENGLISH
        }
    }
}

class SampleSchemeAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override fun generateReplyStream(
        prompt: String,
        attachmentName: String?,
        language: AppLanguage,
        userProfile: UserProfile,
        history: List<ChatMessage>,
    ): Flow<AiStreamEvent> = flow {
        val detectedLang = QueryLanguageDetector.detectResponseLanguage(prompt, language)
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
                AppLanguage.MARATHI -> "\n\nसंलग्न दस्तऐवज: **$attachmentName** (नमुना तपासणीसाठी नोंदवले)."
                AppLanguage.HINDI -> "\n\nसंलग्न दस्तावेज़: **$attachmentName** (नमूना समीक्षा के लिए दर्ज किया गया)।"
                else -> "\n\nAttached document: **$attachmentName** (recorded for sample preview; OCR is not active offline)."
            }
        } else ""

        return when {
            "scholar" in lower || "student" in lower || "shishyavritti" in lower || "chhatravritti" in lower ||
                "शिष्यवृत्ती" in prompt || "छात्रवृत्ति" in prompt -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        ${profile.location} मधील विद्यार्थ्यांसाठी संदर्भ शिष्यवृत्ती योजना (नमुना माहिती):

                        1. **राजर्षी छत्रपती शाहू महाराज शिक्षण शुल्क शिष्यवृत्ती (EBC / EWS)**
                        • लाभ: मान्यताप्राप्त व्यावसायिक व पदवी अभ्यासक्रमांच्या शैक्षणिक शुल्कात ५०% ते १००% सवलत.
                        • सामान्य अट: कुटुंबाचे वार्षिक उत्पन्न ₹८ लाखांपेक्षा कमी असणे आवश्यक (अधिकृत पोर्टलवर अटी तपासा).

                        2. **पोस्ट-मॅट्रिक शिष्यवृत्ती (MahaDBT / NSP)**
                        • सामान्य कागदपत्रे: आधार कार्ड, उत्पन्नाचा दाखला, मागील वर्षाची गुणपत्रिका आणि बँक पासबुक.

                        अधिकृत पोर्टल: mahadbt.maharashtra.gov.in$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        ${profile.location} के छात्रों के लिए संदर्भ छात्रवृत्ति योजनाएँ (नमूना जानकारी):

                        1. **पोस्ट-मैट्रिक छात्रवृत्ति (NSP / राज्य DBT)**
                        • लाभ: पात्र पाठ्यक्रमों के लिए ट्यूशन फीस प्रतिपूर्ति एवं वार्षिक भत्ता।
                        • सामान्य शर्त: प्रोफ़ाइल (${profile.annualIncome} आय, ${profile.category}) के अनुसार आधिकारिक पोर्टल पर पात्रता जांचें।

                        2. **PM-USP केंद्रीय क्षेत्र योजना**
                        • आवश्यक दस्तावेज़: आधार कार्ड, आय प्रमाण पत्र, अंकतालिका, और आधार से जुड़ा बैंक खाता।

                        आधिकारिक पोर्टल: scholarships.gov.in$attachmentNote
                    """.trimIndent()
                    else -> """
                        Sample scholarship options to review for ${profile.location}:

                        1. **Post-Matric & EWS Tuition Scholarship (MahaDBT / NSP)**
                        • Benefit: 50%–100% tuition fee waiver plus maintenance allowance for eligible UG & diploma courses.
                        • Typical criteria: Family income threshold (commonly up to ₹8,00,000/yr) and state domicile — verify exact rules on the portal.

                        2. **Central Sector Scheme of Scholarship (PM-USP)**
                        • Common documents: Aadhaar card, Income certificate, Domicile certificate, previous mark sheet, and Aadhaar-seeded bank passbook.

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

            "farmer" in lower || "agri" in lower || "kisan" in lower || "shetkari" in lower ||
                "शेतकरी" in prompt || "किसान" in prompt -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        शेतकरी बांधवांसाठी प्रमुख सरकारी योजना (नमुना संदर्भ):

                        1. **पीएम-किसान सन्मान निधी (PM-KISAN) आणि नमो शेतकरी महासन्मान निधी**
                        • लाभ: केंद्राकडून ₹६,००० व पात्र राज्यांत अतिरिक्त सहाय्य थेट बँक खात्यात (DBT).
                        • सामान्य अट: स्वतःच्या नावावर ७/१२ जमीन उतारा व आधार e-KYC पूर्ण असणे आवश्यक.

                        2. **प्रधानमंत्री फसल विमा योजना (PMFBY)**
                        • लाभ: नैसर्गिक आपत्तीमुळे पिकांचे नुकसान झाल्यास विमा संरक्षण.

                        पोर्टल: pmkisan.gov.in$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        किसानों के लिए प्रमुख सरकारी योजनाएँ (नमूना संदर्भ):

                        1. **पीएम-किसान सम्मान निधि (PM-KISAN)**
                        • लाभ: पात्र किसान परिवारों को प्रति वर्ष ₹6,000 (तीन किस्तों में सीधे बैंक खाते में)।
                        • सामान्य शर्त: भूमि अभिलेख (7/12 या खतौनी) और आधार e-KYC अनिवार्य।

                        2. **प्रधानमंत्री फसल बीमा योजना (PMFBY)**
                        • लाभ: सूखा, ओलावृष्टि या बाढ़ से फसल क्षति पर बीमा सहायता।

                        पोर्टल: pmkisan.gov.in$attachmentNote
                    """.trimIndent()
                    else -> """
                        Sample agriculture & farmer welfare schemes for ${profile.location}:

                        1. **PM-KISAN & Namo Shetkari Mahasanman Nidhi**
                        • Benefit: ₹6,000/year from Central Government plus applicable state top-up via DBT.
                        • Typical criteria: Cultivable landholding record (7/12 extract), Aadhaar e-KYC, and NPCI-mapped bank account.

                        2. **Pradhan Mantri Fasal Bima Yojana (PMFBY)**
                        • Benefit: Crop insurance coverage against drought, unseasonal rain, and post-harvest losses.

                        Official portal: pmkisan.gov.in$attachmentNote
                    """.trimIndent()
                }
                SamplePayload(
                    text = body,
                    schemeName = "PM-KISAN Samman Nidhi",
                    portalUrl = "https://pmkisan.gov.in",
                    categoryTag = "Farmers",
                    followUps = when (lang) {
                        AppLanguage.MARATHI -> listOf("e-KYC कसे पूर्ण करावे?", "पीक विमा अंतिम तारीख सांगा")
                        AppLanguage.HINDI -> listOf("e-KYC कैसे पूरा करें?", "फसल बीमा आवेदन प्रक्रिया")
                        else -> listOf("How to complete e-KYC?", "Check crop insurance documents")
                    },
                )
            }

            "eligib" in lower || "patrata" in lower || "patr" in lower || "पात्र" in prompt || "योग्य" in prompt -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        तुमच्या स्थानिक प्रोफाइल माहितीवर आधारित नमुना पात्रता मार्गदर्शन:
                        • ठिकाण: ${profile.location}
                        • व्यवसाय: ${profile.occupation}
                        • वार्षिक उत्पन्न: ${profile.annualIncome}
                        • प्रवर्ग: ${profile.category}

                        अंदाजे लागू होऊ शकणाऱ्या योजना:
                        1. **राज्य व केंद्रीय शैक्षणिक शिष्यवृत्ती** (विद्यार्थी व उत्पन्न निकषांनुसार)
                        2. **आयुष्मान भारत (PM-JAY)** (पात्र कुटुंबांसाठी आरोग्य संरक्षण)
                        3. **पीएम-किसान / कृषी सहाय्य योजना** (जमीन नोंद असल्यास)

                        टीप: ही अंतिम पात्रता हमी नाही. अचूक तपासणीसाठी अधिकृत पोर्टलवर माहिती तपासा.$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        आपकी स्थानीय प्रोफ़ाइल जानकारी के आधार पर नमूना पात्रता मार्गदर्शन:
                        • स्थान: ${profile.location}
                        • व्यवसाय: ${profile.occupation}
                        • वार्षिक आय: ${profile.annualIncome}
                        • वर्ग: ${profile.category}

                        संभावित योजना श्रेणियाँ:
                        1. **पोस्ट-मैट्रिक छात्रवृत्ति** (आय व श्रेणी नियमों के अनुसार)
                        2. **आयुष्मान भारत (PM-JAY)** (पात्र परिवारों के लिए स्वास्थ्य बीमा)
                        3. **कृषि एवं किसान सहायता योजनाएँ** (भूमि अभिलेख होने पर)

                        नोट: यह अंतिम पात्रता पुष्टि नहीं है; कृपया आधिकारिक पोर्टल पर सत्यापन करें।$attachmentNote
                    """.trimIndent()
                    else -> """
                        Sample eligibility preview using your saved local profile:
                        • Location: ${profile.location}
                        • Occupation: ${profile.occupation}
                        • Annual Income: ${profile.annualIncome}
                        • Category: ${profile.category}

                        Scheme categories worth checking:
                        1. **State & Central Post-Matric Scholarships** (subject to income and enrollment rules)
                        2. **Ayushman Bharat (PM-JAY)** (up to ₹5 lakh health cover for eligible families)
                        3. **PM-KISAN / Farmer Welfare Support** (if landholding records apply)

                        Note: This is offline sample guidance, not an official eligibility guarantee. Always confirm on myscheme.gov.in.$attachmentNote
                    """.trimIndent()
                }
                SamplePayload(
                    text = body,
                    schemeName = "Ayushman Bharat (PM-JAY)",
                    portalUrl = "https://beneficiary.nha.gov.in",
                    categoryTag = "Eligibility",
                    followUps = when (lang) {
                        AppLanguage.MARATHI -> listOf("आरोग्य कार्ड कागदपत्रे पहा", "विद्यार्थी योजना शोधा")
                        AppLanguage.HINDI -> listOf("स्वास्थ्य योजना दस्तावेज़ देखें", "छात्र योजनाएँ खोजें")
                        else -> listOf("Check health cover documents", "Find student schemes")
                    },
                )
            }

            else -> {
                val body = when (lang) {
                    AppLanguage.MARATHI -> """
                        सरकारी योजनेसाठी अर्ज करण्याची सामान्य प्रक्रिया (नमुना मार्गदर्शक):

                        1. **कागदपत्रे तयार ठेवा**: आधार कार्ड, उत्पन्नाचा दाखला, रहिवासी प्रमाणपत्र, आणि बँक पासबुक.
                        2. **अधिकृत पोर्टलवर नोंदणी**: myscheme.gov.in किंवा mahadbt.maharashtra.gov.in वर नोंदणी करा.
                        3. **अर्ज व कागदपत्रे अपलोड**: सर्व माहिती तपासून अर्ज सादर करा आणि संदर्भ क्रमांक जतन करा.$attachmentNote
                    """.trimIndent()
                    AppLanguage.HINDI -> """
                        सरकारी योजना में आवेदन करने के सामान्य चरण (नमूना गाइड):

                        1. **दस्तावेज़ तैयार करें**: आधार कार्ड, आय प्रमाण पत्र, निवास प्रमाण पत्र और बैंक पासबुक।
                        2. **आधिकारिक पोर्टल पर पंजीकरण**: myscheme.gov.in या राज्य के DBT पोर्टल पर लॉगिन करें।
                        3. **आवेदन जमा करें**: विवरण जाँचकर दस्तावेज़ अपलोड करें और रसीद क्रमांक सुरक्षित रखें।$attachmentNote
                    """.trimIndent()
                    else -> """
                        General step-by-step guide to apply for government schemes (Sample Preview):

                        1. **Check Official Criteria**: Match your state (${profile.location}), income (${profile.annualIncome}), and category (${profile.category}) on myscheme.gov.in.
                        2. **Prepare Core Documents**: Keep Aadhaar card (mobile linked), Income & Domicile certificates, and bank account details ready.
                        3. **Apply Only on Official Portals**: Submit on the state DBT or central portal and save the acknowledgment ID for tracking.$attachmentNote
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
