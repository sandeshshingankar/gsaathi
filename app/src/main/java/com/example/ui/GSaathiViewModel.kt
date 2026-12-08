package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.AiStreamEvent
import com.example.data.ai.BackendAiRepository
import com.example.data.network.GSaathiBackendClient
import com.example.data.local.GSaathiDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AppLanguage
import com.example.data.model.AttachmentItem
import com.example.data.model.ChatConversation
import com.example.data.model.ChatMessage
import com.example.data.model.DiscoverScheme
import com.example.data.model.InterfaceLanguage
import com.example.data.model.SavedScheme
import com.example.data.model.SchemeApplication
import com.example.data.model.ThemePreference
import com.example.data.model.UserDocument
import com.example.data.model.UserProfile
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

sealed interface BackendConnectionState {
    data object Idle : BackendConnectionState
    data object Testing : BackendConnectionState
    data class Connected(val message: String) : BackendConnectionState
    data class Degraded(val message: String) : BackendConnectionState
    data class Failed(val message: String) : BackendConnectionState
}

@OptIn(ExperimentalCoroutinesApi::class)
class GSaathiViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GSaathiDatabase.getInstance(application)
    private val chatRepository = ChatRepository(database.chatDao())
    private val prefsRepository = UserPreferencesRepository(application)
    private val aiRepository: AiRepository = BackendAiRepository()

    val isLiveAiEnabled: Boolean get() = aiRepository.isLiveAiEnabled
    val discoverSchemes: List<DiscoverScheme> = chatRepository.getDiscoverSchemesCatalog()

    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        viewModelScope.launch {
            if (!prefsRepository.hasSeededInitialData()) {
                chatRepository.seedStarterRecords()
                prefsRepository.markInitialDataSeeded()
            }
        }
        registerNetworkCallback()
    }

    private fun checkCurrentConnectivity(): Boolean {
        val cm = connectivityManager ?: return true
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun registerNetworkCallback() {
        val cm = connectivityManager ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isOnline.value = checkCurrentConnectivity()
            }

            override fun onLost(network: Network) {
                _isOnline.value = checkCurrentConnectivity()
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                _isOnline.value = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            }
        }
        runCatching {
            cm.registerDefaultNetworkCallback(callback)
            networkCallback = callback
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkCallback?.let { cb ->
            runCatching { connectivityManager?.unregisterNetworkCallback(cb) }
        }
    }

    val userProfile: StateFlow<UserProfile> = prefsRepository.userProfile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UserProfile(),
    )

    private val _drawerSearchQuery = MutableStateFlow("")
    val drawerSearchQuery: StateFlow<String> = _drawerSearchQuery.asStateFlow()

    val conversations: StateFlow<List<ChatConversation>> = combine(
        chatRepository.conversations,
        _drawerSearchQuery,
    ) { all, query ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) all
        else all.filter { it.title.contains(trimmed, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    val savedSchemes: StateFlow<List<SavedScheme>> = chatRepository.savedSchemes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    val documents: StateFlow<List<UserDocument>> = chatRepository.documents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    val applications: StateFlow<List<SchemeApplication>> = chatRepository.applications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    val activeConversation: StateFlow<ChatConversation?> = _activeConversationId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else chatRepository.observeConversation(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null,
        )

    val activeMessages: StateFlow<List<ChatMessage>> = _activeConversationId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else chatRepository.observeMessages(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList(),
        )

    private val _composerText = MutableStateFlow("")
    val composerText: StateFlow<String> = _composerText.asStateFlow()

    private val _pendingAttachment = MutableStateFlow<AttachmentItem?>(null)
    val pendingAttachment: StateFlow<AttachmentItem?> = _pendingAttachment.asStateFlow()

    private val _streamState = MutableStateFlow<AiChatUiState>(AiChatUiState.Idle)
    val streamState: StateFlow<AiChatUiState> = _streamState.asStateFlow()

    private val _backendConnectionState = MutableStateFlow<BackendConnectionState>(BackendConnectionState.Idle)
    val backendConnectionState: StateFlow<BackendConnectionState> = _backendConnectionState.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var lastFailedPrompt: String? = null
    private var lastFailedAttachment: AttachmentItem? = null

    fun onDrawerSearchChanged(query: String) {
        _drawerSearchQuery.value = query
    }

    fun onComposerTextChanged(value: String) {
        _composerText.value = value
    }

    fun attachDocument(item: AttachmentItem) {
        _pendingAttachment.value = item
    }

    fun clearAttachment() {
        _pendingAttachment.value = null
    }

    fun startNewChat() {
        activeGenerationJob?.cancel()
        _activeConversationId.value = null
        _composerText.value = ""
        _pendingAttachment.value = null
        _streamState.value = AiChatUiState.Idle
        lastFailedPrompt = null
        lastFailedAttachment = null
    }

    fun openConversation(conversationId: Long) {
        activeGenerationJob?.cancel()
        _activeConversationId.value = conversationId
        _streamState.value = AiChatUiState.Idle
        lastFailedPrompt = null
        lastFailedAttachment = null
    }

    fun renameConversation(conversationId: Long, newTitle: String) {
        viewModelScope.launch {
            chatRepository.renameConversation(conversationId, newTitle)
        }
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            chatRepository.deleteConversation(conversationId)
            if (_activeConversationId.value == conversationId) {
                _activeConversationId.value = null
                _streamState.value = AiChatUiState.Idle
            }
        }
    }

    fun clearAllConversations() {
        viewModelScope.launch {
            chatRepository.deleteAllConversations()
            _activeConversationId.value = null
            _streamState.value = AiChatUiState.Idle
        }
    }

    fun sendPrompt(explicitPrompt: String? = null, onConversationReady: (Long) -> Unit = {}) {
        val rawText = (explicitPrompt ?: _composerText.value).trim()
        val attachment = _pendingAttachment.value
        if (rawText.isEmpty() && attachment == null) return

        val effectivePrompt = rawText.ifEmpty {
            "Please check scheme eligibility for my attached document: ${attachment?.displayName.orEmpty()}"
        }

        if (explicitPrompt == null) {
            _composerText.value = ""
        }
        _pendingAttachment.value = null
        lastFailedPrompt = effectivePrompt
        lastFailedAttachment = attachment

        launchGeneration(
            effectivePrompt = effectivePrompt,
            attachment = attachment,
            appendUserMessage = true,
            onConversationReady = onConversationReady,
        )
    }

    fun retryLastPrompt() {
        val promptToRetry = lastFailedPrompt ?: activeMessages.value.lastOrNull { it.isFromUser }?.text ?: return
        launchGeneration(
            effectivePrompt = promptToRetry,
            attachment = lastFailedAttachment,
            appendUserMessage = false,
            onConversationReady = {},
        )
    }

    private fun launchGeneration(
        effectivePrompt: String,
        attachment: AttachmentItem?,
        appendUserMessage: Boolean,
        onConversationReady: (Long) -> Unit,
    ) {
        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            _streamState.value = AiChatUiState.Loading
            try {
                val existingId = _activeConversationId.value
                val conversationId = existingId ?: chatRepository.createConversation(
                    title = effectivePrompt,
                    categoryTag = inferCategory(effectivePrompt),
                ).also { newId ->
                    _activeConversationId.value = newId
                }
                onConversationReady(conversationId)

                val history = chatRepository.getMessagesOnce(conversationId)

                if (appendUserMessage) {
                    chatRepository.addMessage(
                        ChatMessage(
                            conversationId = conversationId,
                            isFromUser = true,
                            text = effectivePrompt,
                            attachmentName = attachment?.displayName,
                            attachmentUri = attachment?.uriString,
                            attachmentIsImage = attachment?.isImage ?: false,
                        )
                    )
                }

                val profile = userProfile.value
                var completedEvent: AiStreamEvent.Completed? = null

                aiRepository.generateReplyStream(
                    prompt = effectivePrompt,
                    attachmentName = attachment?.displayName,
                    language = AppLanguage.AUTO,
                    userProfile = profile,
                    history = history,
                    conversationKey = "conv-$conversationId",
                ).collect { event ->
                    when (event) {
                        is AiStreamEvent.Chunk -> {
                            _streamState.value = AiChatUiState.Streaming(event.accumulatedText)
                        }
                        is AiStreamEvent.Completed -> {
                            completedEvent = event
                        }
                    }
                }

                val finalPayload = completedEvent
                if (finalPayload != null) {
                    chatRepository.addMessage(
                        ChatMessage(
                            conversationId = conversationId,
                            isFromUser = false,
                            text = finalPayload.fullText,
                            schemeName = finalPayload.schemeName,
                            suggestedFollowUps = finalPayload.suggestedFollowUps,
                            isPlaceholderResponse = finalPayload.isPlaceholderNotice,
                        )
                    )
                    if (existingId != null) {
                        val title = activeConversation.value?.title ?: effectivePrompt
                        chatRepository.touchConversation(conversationId, title)
                    }
                    lastFailedPrompt = null
                    lastFailedAttachment = null
                    _streamState.value = AiChatUiState.Idle
                } else {
                    _streamState.value = AiChatUiState.Error("No response was generated.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate GSaathi response", e)
                _streamState.value = AiChatUiState.Error(
                    e.localizedMessage ?: "Unable to generate a response right now."
                )
            }
        }
    }

    fun dismissError() {
        if (_streamState.value is AiChatUiState.Error) {
            _streamState.value = AiChatUiState.Idle
        }
    }

    fun toggleSaveScheme(name: String, summary: String, category: String = "Scheme", portalUrl: String = "https://www.myscheme.gov.in") {
        viewModelScope.launch {
            val isSaved = savedSchemes.value.any { it.name == name }
            chatRepository.toggleSaveScheme(
                name = name,
                summary = summary,
                category = category,
                portalUrl = portalUrl,
                currentlySaved = isSaved,
            )
        }
    }

    fun removeSavedScheme(id: Long) {
        viewModelScope.launch {
            chatRepository.removeSavedScheme(id)
        }
    }

    fun addDocument(name: String, docType: String, uriString: String? = null) {
        viewModelScope.launch {
            chatRepository.addDocument(name, docType, uriString)
        }
    }

    fun deleteDocument(docId: Long) {
        viewModelScope.launch {
            chatRepository.deleteDocument(docId)
        }
    }

    fun startApplication(scheme: DiscoverScheme) {
        viewModelScope.launch {
            chatRepository.addApplication(
                schemeName = scheme.name,
                portalName = scheme.portalUrl.removePrefix("https://"),
                nextStep = "Verify eligibility & upload documents",
                deadlineLabel = scheme.deadlineLabel,
            )
        }
    }

    fun advanceApplicationStatus(application: SchemeApplication) {
        viewModelScope.launch {
            chatRepository.advanceApplicationStatus(application)
        }
    }

    fun deleteApplication(appId: Long) {
        viewModelScope.launch {
            chatRepository.deleteApplication(appId)
        }
    }

    fun updateProfile(
        fullName: String,
        phoneNumber: String,
        location: String,
        occupation: String,
        annualIncome: String,
        category: String,
    ) {
        viewModelScope.launch {
            prefsRepository.updateProfile(fullName, phoneNumber, location, occupation, annualIncome, category)
        }
    }

    fun setInterfaceLanguage(language: InterfaceLanguage) {
        viewModelScope.launch {
            prefsRepository.setInterfaceLanguage(language)
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch {
            prefsRepository.setTheme(theme)
        }
    }

    fun setNotifyApplicationUpdates(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setNotifyApplicationUpdates(enabled)
        }
    }

    fun setNotifyDeadlineAlerts(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setNotifyDeadlineAlerts(enabled)
        }
    }

    fun resetDisplayPreferences() {
        viewModelScope.launch {
            prefsRepository.resetUserSession()
        }
    }

    fun saveAndTestBackendUrl(rawUrl: String) {
        val trimmed = rawUrl.trim()
        val service = GSaathiBackendClient.createService(trimmed).getOrElse { err ->
            _backendConnectionState.value = BackendConnectionState.Failed(
                err.message ?: "Invalid backend URL."
            )
            return
        }
        viewModelScope.launch {
            _backendConnectionState.value = BackendConnectionState.Testing
            prefsRepository.updateBackendBaseUrl(trimmed)
            runCatching {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    service.checkReadiness()
                }
            }.onSuccess { response ->
                if (response.isSuccessful) {
                    val body = response.body()
                    val model = body?.geminiModel?.takeIf { it.isNotBlank() } ?: "gemini"
                    _backendConnectionState.value = BackendConnectionState.Connected(
                        "Connected • PostgreSQL & Gemini ($model) ready"
                    )
                } else {
                    val parsed = GSaathiBackendClient.parseReadinessError(response.errorBody()?.string())
                    val issues = buildList {
                        if (parsed?.databaseReady == false) add("PostgreSQL unavailable")
                        if (parsed?.geminiConfigured == false) add("GEMINI_API_KEY missing")
                    }.ifEmpty { listOf("HTTP ${response.code()}") }
                    _backendConnectionState.value = BackendConnectionState.Degraded(
                        "Backend reachable, not ready: ${issues.joinToString(", ")}"
                    )
                }
            }.onFailure { err ->
                _backendConnectionState.value = BackendConnectionState.Failed(
                    err.localizedMessage ?: "Cannot reach backend at $trimmed"
                )
            }
        }
    }

    private fun inferCategory(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            "scholar" in lower || "shishyavritti" in lower || "शिष्यवृत्ती" in prompt || "छात्रवृत्ति" in prompt -> "Scholarships"
            "farmer" in lower || "kisan" in lower || "shetkari" in lower || "शेतकरी" in prompt || "किसान" in prompt -> "Farmers"
            "eligib" in lower || "patrata" in lower || "पात्र" in prompt -> "Eligibility"
            else -> "Schemes"
        }
    }

    companion object {
        private const val TAG = "GSaathiViewModel"
    }
}
