package com.example.data.model

enum class AppLanguage(val label: String, val nativeLabel: String, val localeTag: String) {
    AUTO("Auto", "Auto", "en-IN"),
    ENGLISH("English", "English", "en-IN"),
    MARATHI("Marathi", "मराठी", "mr-IN"),
    HINDI("Hindi", "हिंदी", "hi-IN"),
}

enum class InterfaceLanguage(val displayLabel: String) {
    ENGLISH("English"),
    MARATHI("मराठी"),
    HINDI("हिंदी"),
}

enum class ThemePreference(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System"),
}

const val DEFAULT_BACKEND_BASE_URL = "http://10.0.2.2:8000"

data class UserProfile(
    val fullName: String = "Sandesh",
    val phoneNumber: String = "+91 98234 56410",
    val location: String = "Pune, Maharashtra",
    val occupation: String = "Student / Citizen",
    val annualIncome: String = "₹2,50,000",
    val category: String = "General / EWS",
    val interfaceLanguage: InterfaceLanguage = InterfaceLanguage.ENGLISH,
    val preferredReplyLanguage: AppLanguage = AppLanguage.AUTO,
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val notifyApplicationUpdates: Boolean = true,
    val notifyDeadlineAlerts: Boolean = false,
    val backendBaseUrl: String = DEFAULT_BACKEND_BASE_URL,
) {
    val initials: String
        get() = fullName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "GS" }
}

data class AttachmentItem(
    val uriString: String,
    val displayName: String,
    val isImage: Boolean,
)

data class ChatConversation(
    val id: Long = 0L,
    val title: String,
    val categoryTag: String,
    val updatedAtMillis: Long,
)

data class ChatMessage(
    val id: Long = 0L,
    val conversationId: Long,
    val isFromUser: Boolean,
    val text: String,
    val attachmentName: String? = null,
    val attachmentUri: String? = null,
    val attachmentIsImage: Boolean = false,
    val schemeName: String? = null,
    val suggestedFollowUps: List<String> = emptyList(),
    val isPlaceholderResponse: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis(),
)

data class SavedScheme(
    val id: Long = 0L,
    val name: String,
    val summary: String,
    val category: String,
    val portalUrl: String,
    val savedAtMillis: Long = System.currentTimeMillis(),
)

data class UserDocument(
    val id: Long = 0L,
    val name: String,
    val docType: String,
    val status: String,
    val uriString: String? = null,
    val updatedDateLabel: String,
)

enum class ApplicationStatus(val label: String) {
    IN_REVIEW("In Review"),
    ACTION_REQUIRED("Action Required"),
    APPROVED("Approved"),
    SUBMITTED("Submitted"),
}

data class SchemeApplication(
    val id: Long = 0L,
    val schemeName: String,
    val portalName: String,
    val referenceId: String,
    val status: ApplicationStatus,
    val nextStep: String,
    val deadlineLabel: String,
)

data class DiscoverScheme(
    val id: String,
    val name: String,
    val ministry: String,
    val category: String,
    val benefitSummary: String,
    val eligibilityHint: String,
    val deadlineLabel: String,
    val portalUrl: String,
)
