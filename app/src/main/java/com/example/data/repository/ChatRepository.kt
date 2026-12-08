package com.example.data.repository

import com.example.data.local.ApplicationEntity
import com.example.data.local.ChatDao
import com.example.data.local.ConversationEntity
import com.example.data.local.DocumentEntity
import com.example.data.local.MessageEntity
import com.example.data.local.SavedSchemeEntity
import com.example.data.model.ApplicationStatus
import com.example.data.model.ChatConversation
import com.example.data.model.ChatMessage
import com.example.data.model.DiscoverScheme
import com.example.data.model.SavedScheme
import com.example.data.model.SchemeApplication
import com.example.data.model.UserDocument
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChatRepository(private val dao: ChatDao) {

    val conversations: Flow<List<ChatConversation>> = dao.observeConversations().map { list ->
        list.map {
            ChatConversation(
                id = it.id,
                title = it.title,
                categoryTag = it.categoryTag,
                updatedAtMillis = it.updatedAtMillis,
            )
        }
    }

    val savedSchemes: Flow<List<SavedScheme>> = dao.observeSavedSchemes().map { list ->
        list.map {
            SavedScheme(
                id = it.id,
                name = it.name,
                summary = it.summary,
                category = it.category,
                portalUrl = it.portalUrl,
                savedAtMillis = it.savedAtMillis,
            )
        }
    }

    val documents: Flow<List<UserDocument>> = dao.observeDocuments().map { list ->
        list.map {
            UserDocument(
                id = it.id,
                name = it.name,
                docType = it.docType,
                status = it.status,
                uriString = it.uriString,
                updatedDateLabel = it.updatedDateLabel,
            )
        }
    }

    val applications: Flow<List<SchemeApplication>> = dao.observeApplications().map { list ->
        list.map {
            SchemeApplication(
                id = it.id,
                schemeName = it.schemeName,
                portalName = it.portalName,
                referenceId = it.referenceId,
                status = runCatching { ApplicationStatus.valueOf(it.statusName) }
                    .getOrDefault(ApplicationStatus.SUBMITTED),
                nextStep = it.nextStep,
                deadlineLabel = it.deadlineLabel,
            )
        }
    }

    fun observeConversation(conversationId: Long): Flow<ChatConversation?> =
        dao.observeConversation(conversationId).map { entity ->
            entity?.let {
                ChatConversation(
                    id = it.id,
                    title = it.title,
                    categoryTag = it.categoryTag,
                    updatedAtMillis = it.updatedAtMillis,
                )
            }
        }

    fun observeMessages(conversationId: Long): Flow<List<ChatMessage>> =
        dao.observeMessages(conversationId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun getMessagesOnce(conversationId: Long): List<ChatMessage> =
        dao.getMessagesOnce(conversationId).map { it.toDomain() }

    suspend fun createConversation(title: String, categoryTag: String): Long {
        val cleanTitle = title.trim().take(52).ifEmpty { "Government Scheme Chat" }
        return dao.insertConversation(
            ConversationEntity(
                title = cleanTitle,
                categoryTag = categoryTag,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun addMessage(message: ChatMessage): Long {
        return dao.insertMessage(
            MessageEntity(
                conversationId = message.conversationId,
                isFromUser = message.isFromUser,
                text = message.text,
                attachmentName = message.attachmentName,
                attachmentUri = message.attachmentUri,
                attachmentIsImage = message.attachmentIsImage,
                schemeName = message.schemeName,
                followUpsEncoded = message.suggestedFollowUps.joinToString(FOLLOW_UP_SEPARATOR),
                isPlaceholderResponse = message.isPlaceholderResponse,
                timestampMillis = message.timestampMillis,
            )
        )
    }

    suspend fun touchConversation(conversationId: Long, title: String) {
        dao.updateConversationMeta(
            conversationId = conversationId,
            title = title.trim().take(52).ifEmpty { "Government Scheme Chat" },
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun renameConversation(conversationId: Long, newTitle: String) {
        val clean = newTitle.trim().take(52)
        if (clean.isNotEmpty()) {
            dao.renameConversation(conversationId, clean)
        }
    }

    suspend fun deleteConversation(conversationId: Long) {
        dao.deleteConversation(conversationId)
    }

    suspend fun deleteAllConversations() {
        dao.deleteAllConversations()
    }

    suspend fun toggleSaveScheme(name: String, summary: String, category: String, portalUrl: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.deleteSavedSchemeByName(name)
        } else {
            dao.insertSavedScheme(
                SavedSchemeEntity(
                    name = name,
                    summary = summary.take(180),
                    category = category,
                    portalUrl = portalUrl,
                )
            )
        }
    }

    suspend fun removeSavedScheme(id: Long) {
        dao.deleteSavedSchemeById(id)
    }

    suspend fun addDocument(name: String, docType: String, uriString: String? = null) {
        dao.insertDocument(
            DocumentEntity(
                name = name,
                docType = docType,
                status = "Uploaded",
                uriString = uriString,
                updatedDateLabel = "Just now",
            )
        )
    }

    suspend fun deleteDocument(docId: Long) {
        dao.deleteDocument(docId)
    }

    suspend fun addApplication(schemeName: String, portalName: String, nextStep: String, deadlineLabel: String) {
        val randomRef = "GS-${(100000..999999).random()}"
        dao.insertApplication(
            ApplicationEntity(
                schemeName = schemeName,
                portalName = portalName,
                referenceId = randomRef,
                statusName = ApplicationStatus.SUBMITTED.name,
                nextStep = nextStep,
                deadlineLabel = deadlineLabel,
            )
        )
    }

    suspend fun advanceApplicationStatus(app: SchemeApplication) {
        val nextStatus = when (app.status) {
            ApplicationStatus.ACTION_REQUIRED -> ApplicationStatus.IN_REVIEW
            ApplicationStatus.SUBMITTED -> ApplicationStatus.IN_REVIEW
            ApplicationStatus.IN_REVIEW -> ApplicationStatus.APPROVED
            ApplicationStatus.APPROVED -> ApplicationStatus.APPROVED
        }
        val nextStep = when (nextStatus) {
            ApplicationStatus.IN_REVIEW -> "Pending district verification"
            ApplicationStatus.APPROVED -> "Disbursement queued via Aadhaar DBT"
            else -> app.nextStep
        }
        dao.updateApplicationStatus(app.id, nextStatus.name, nextStep)
    }

    suspend fun deleteApplication(appId: Long) {
        dao.deleteApplication(appId)
    }

    suspend fun seedStarterRecords() {
        val now = System.currentTimeMillis()
        if (dao.getConversationCount() == 0) {
            val c1 = dao.insertConversation(
                ConversationEntity(
                    title = "B.Sc. Scholarship options",
                    categoryTag = "Scholarships",
                    updatedAtMillis = now - 10_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c1,
                    isFromUser = true,
                    text = "What B.Sc. scholarship options are open for Maharashtra students?",
                    timestampMillis = now - 10_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c1,
                    isFromUser = false,
                    text = "Top B.Sc. scholarships in Maharashtra:\n1. Rajarshi Chhatrapati Shahu Maharaj Shikshan Shulkh Shishyavritti (EBC/EWS) — 50%–100% tuition fee waiver on MahaDBT.\n2. Post-Matric Scholarship via National Scholarship Portal (scholarships.gov.in).\n3. Dr. Panjabrao Deshmukh Vasatigruh Nirvah Bhatta Yojana for hostel support.",
                    schemeName = "MahaDBT Post-Matric Scholarship",
                    followUpsEncoded = "List required documents${FOLLOW_UP_SEPARATOR}Check income limit",
                    isPlaceholderResponse = true,
                    timestampMillis = now - 9_000L,
                )
            )

            val c2 = dao.insertConversation(
                ConversationEntity(
                    title = "शेतकरी सन्मान निधी पात्रता",
                    categoryTag = "Farmers",
                    updatedAtMillis = now - 60_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c2,
                    isFromUser = true,
                    text = "शेतकरी सन्मान निधी पात्रता तपासा",
                    timestampMillis = now - 60_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c2,
                    isFromUser = false,
                    text = "पीएम-किसान व नमो शेतकरी महासन्मान निधी योजनेसाठी स्वतःच्या नावावर ७/१२ जमीन उतारा, आधार कार्ड व बँक खात्याशी आधार संलग्न असणे आवश्यक आहे.",
                    schemeName = "PM-KISAN & Namo Shetkari",
                    followUpsEncoded = "e-KYC कसे पूर्ण करावे?${FOLLOW_UP_SEPARATOR}हप्ता स्थिती पहा",
                    isPlaceholderResponse = true,
                    timestampMillis = now - 59_000L,
                )
            )

            val c3 = dao.insertConversation(
                ConversationEntity(
                    title = "वरिष्ठ नागरिक पेन्शन योजना",
                    categoryTag = "Senior Citizen",
                    updatedAtMillis = now - 120_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c3,
                    isFromUser = true,
                    text = "वरिष्ठ नागरिक पेन्शन योजना के बारे में बताएं",
                    timestampMillis = now - 120_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c3,
                    isFromUser = false,
                    text = "इंदिरा गांधी राष्ट्रीय वृद्धावस्था पेंशन योजना (IGNOAPS) और श्रवणबाळ सेवा राज्य निवृत्तीवेतन योजना के तहत 60+ आयु के पात्र नागरिकों को मासिक पेंशन सहायता मिलती है।",
                    schemeName = "Senior Citizen Pension (IGNOAPS)",
                    followUpsEncoded = "आयु व आय प्रमाणपत्र नियम${FOLLOW_UP_SEPARATOR}आवेदन कैसे करें?",
                    isPlaceholderResponse = true,
                    timestampMillis = now - 119_000L,
                )
            )

            val c4 = dao.insertConversation(
                ConversationEntity(
                    title = "Income certificate renewal steps",
                    categoryTag = "Documents",
                    updatedAtMillis = now - 180_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c4,
                    isFromUser = true,
                    text = "What are the income certificate renewal steps in Pune?",
                    timestampMillis = now - 180_000L,
                )
            )
            dao.insertMessage(
                MessageEntity(
                    conversationId = c4,
                    isFromUser = false,
                    text = "To renew an Income Certificate in Maharashtra: log into aaplesarkar.mahaonline.gov.in, upload Aadhaar, Ration Card/Electricity Bill, and Form 16 or Talathi income report, and download the digitally signed certificate within 7–15 working days.",
                    schemeName = "Aaple Sarkar Income Certificate",
                    followUpsEncoded = "Required documents list${FOLLOW_UP_SEPARATOR}Check fee & validity",
                    isPlaceholderResponse = true,
                    timestampMillis = now - 179_000L,
                )
            )
        }

        if (dao.getDocumentCount() == 0) {
            dao.insertDocument(
                DocumentEntity(
                    name = "Sample: Identity Proof (Demo)",
                    docType = "Sample ID • PDF",
                    status = "Sample Verified",
                    updatedDateLabel = "Demo record only",
                )
            )
            dao.insertDocument(
                DocumentEntity(
                    name = "Sample: Income Certificate (FY 2025-26)",
                    docType = "Revenue Dept • PDF",
                    status = "Sample Verified",
                    updatedDateLabel = "₹2,50,000 • Demo record",
                )
            )
            dao.insertDocument(
                DocumentEntity(
                    name = "Sample: Domicile Certificate",
                    docType = "Residence Proof • PDF",
                    status = "Sample Verified",
                    updatedDateLabel = "Pune District • Demo",
                )
            )
            dao.insertDocument(
                DocumentEntity(
                    name = "Sample: B.Sc. Previous Marksheet",
                    docType = "Education • Image",
                    status = "Ready",
                    updatedDateLabel = "Sample for MahaDBT",
                )
            )
        }

        if (dao.getApplicationCount() == 0) {
            dao.insertApplication(
                ApplicationEntity(
                    schemeName = "MahaDBT Post-Matric Scholarship",
                    portalName = "mahadbt.maharashtra.gov.in",
                    referenceId = "MHDBT-2026-481209",
                    statusName = ApplicationStatus.IN_REVIEW.name,
                    nextStep = "College desk verification in progress",
                    deadlineLabel = "Window closes 31 Mar",
                )
            )
            dao.insertApplication(
                ApplicationEntity(
                    schemeName = "PM-KISAN & Namo Shetkari Nidhi",
                    portalName = "pmkisan.gov.in",
                    referenceId = "PMK-MH-904312",
                    statusName = ApplicationStatus.ACTION_REQUIRED.name,
                    nextStep = "Confirm Aadhaar NPCI bank seeding",
                    deadlineLabel = "Next installment cycle",
                )
            )
        }
    }

    fun getDiscoverSchemesCatalog(): List<DiscoverScheme> = listOf(
        DiscoverScheme(
            id = "mahadbt_ebc",
            name = "Rajarshi Shahu Maharaj Tuition Fee Scholarship",
            ministry = "Higher & Technical Education, Maharashtra",
            category = "Scholarships",
            benefitSummary = "50%–100% tuition & exam fee reimbursement for UG/PG courses.",
            eligibilityHint = "Maharashtra domicile, family income ≤ ₹8,00,000/yr",
            deadlineLabel = "Closes 31 Mar",
            portalUrl = "https://mahadbt.maharashtra.gov.in",
        ),
        DiscoverScheme(
            id = "pm_kisan",
            name = "PM-KISAN & Namo Shetkari Mahasanman Nidhi",
            ministry = "Ministry of Agriculture & Farmers Welfare",
            category = "Farmers",
            benefitSummary = "₹12,000/year combined Central + Maharashtra DBT income support.",
            eligibilityHint = "Cultivable landholding (7/12 extract) + Aadhaar e-KYC",
            deadlineLabel = "Open year-round",
            portalUrl = "https://pmkisan.gov.in",
        ),
        DiscoverScheme(
            id = "pmjay",
            name = "Ayushman Bharat (PM-JAY) & MJPJAY",
            ministry = "National Health Authority",
            category = "Health",
            benefitSummary = "₹5,00,000 cashless secondary & tertiary hospitalization cover.",
            eligibilityHint = "Eligible families with Ration Card & Aadhaar",
            deadlineLabel = "Open year-round",
            portalUrl = "https://beneficiary.nha.gov.in",
        ),
        DiscoverScheme(
            id = "ladki_bahin",
            name = "Mukhyamantri Majhi Ladki Bahin Yojana",
            ministry = "Women & Child Development, Maharashtra",
            category = "Women",
            benefitSummary = "₹1,500/month direct financial assistance to eligible women.",
            eligibilityHint = "Age 21–65 yrs, annual family income ≤ ₹2,50,000",
            deadlineLabel = "Monthly verification",
            portalUrl = "https://ladakibahin.maharashtra.gov.in",
        ),
        DiscoverScheme(
            id = "ignoaps",
            name = "Indira Gandhi National Old Age Pension (IGNOAPS)",
            ministry = "Ministry of Rural Development",
            category = "Senior Citizen",
            benefitSummary = "Monthly pension support for senior citizens aged 60+.",
            eligibilityHint = "Age ≥ 60 yrs, BPL / low-income household",
            deadlineLabel = "Open year-round",
            portalUrl = "https://nsap.nic.in",
        ),
        DiscoverScheme(
            id = "pm_surya",
            name = "PM Surya Ghar: Muft Bijli Yojana",
            ministry = "Ministry of New & Renewable Energy",
            category = "Housing",
            benefitSummary = "Up to ₹78,000 subsidy for residential rooftop solar installation.",
            eligibilityHint = "Valid electricity connection & residential roof",
            deadlineLabel = "Open year-round",
            portalUrl = "https://pmsuryaghar.gov.in",
        ),
    )

    private fun MessageEntity.toDomain(): ChatMessage = ChatMessage(
        id = id,
        conversationId = conversationId,
        isFromUser = isFromUser,
        text = text,
        attachmentName = attachmentName,
        attachmentUri = attachmentUri,
        attachmentIsImage = attachmentIsImage,
        schemeName = schemeName,
        suggestedFollowUps = followUpsEncoded.split(FOLLOW_UP_SEPARATOR).filter { it.isNotBlank() },
        isPlaceholderResponse = isPlaceholderResponse,
        timestampMillis = timestampMillis,
    )

    companion object {
        private const val FOLLOW_UP_SEPARATOR = "\u001F"
    }
}
