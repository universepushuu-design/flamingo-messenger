package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAiService
import com.example.data.entity.*
import com.example.data.repository.FlamingoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AiCopilotState(
    val isVisible: Boolean = false,
    val isLoading: Boolean = false,
    val originalText: String = "",
    val suggestedText: String = "",
    val explanationText: String = "",
    val mode: String = "" // "IMPROVE", "POLITE", "SHORTER", "TRANSLATE", "GRAMMAR", "SUMMARIZE", "REPLY"
)

data class CallUiState(
    val isCallActive: Boolean = false,
    val contactName: String = "",
    val contactAvatar: String = "",
    val isVideo: Boolean = false,
    val isIncoming: Boolean = false,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isCameraOn: Boolean = true
)

data class VoiceAssistantState(
    val isListening: Boolean = false,
    val isThinking: Boolean = false,
    val isSpeaking: Boolean = false,
    val currentSpeechText: String = "",
    val aiResponseText: String = "",
    val language: String = "Hinglish" // English, Hindi, Hinglish
)

class FlamingoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FlamingoRepository(application)

    // Flow State
    val chats: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactEntity>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statuses: StateFlow<List<StatusEntity>> = repository.activeStatuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calls: StateFlow<List<CallEntity>> = repository.allCalls
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<SettingsEntity> = repository.settingsFlow
        .map { it ?: SettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    // App Lock State
    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _enteredPin = MutableStateFlow("")
    val enteredPin: StateFlow<String> = _enteredPin.asStateFlow()

    // Navigation & View States
    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _currentMessageInput = MutableStateFlow("")
    val currentMessageInput: StateFlow<String> = _currentMessageInput.asStateFlow()

    // AI Copilot State
    private val _aiCopilotState = MutableStateFlow(AiCopilotState())
    val aiCopilotState: StateFlow<AiCopilotState> = _aiCopilotState.asStateFlow()

    // AI Voice Assistant State
    private val _voiceAssistantState = MutableStateFlow(VoiceAssistantState())
    val voiceAssistantState: StateFlow<VoiceAssistantState> = _voiceAssistantState.asStateFlow()

    // Voice Message Recording State
    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _recordingDuration = MutableStateFlow(0)
    val recordingDuration: StateFlow<Int> = _recordingDuration.asStateFlow()

    private var recordingJob: Job? = null

    // Call UI State
    private val _callState = MutableStateFlow(CallUiState())
    val callState: StateFlow<CallUiState> = _callState.asStateFlow()
    private var callTimerJob: Job? = null

    // Search Query & Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow("ALL") // ALL, PHOTOS, VIDEOS, DOCS, LINKS
    val searchFilter: StateFlow<String> = _searchFilter.asStateFlow()

    val currentChatMessages: StateFlow<List<MessageEntity>> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId != null) repository.getMessagesForChat(chatId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            val s = repository.getSettings()
            if (s.isAppLocked) {
                _isLocked.value = true
            }
        }
    }

    fun onPinDigitEntered(digit: String) {
        if (_enteredPin.value.length < 4) {
            _enteredPin.value += digit
            if (_enteredPin.value.length == 4) {
                val currentPin = settings.value.pinCode
                if (_enteredPin.value == currentPin) {
                    _isLocked.value = false
                    _enteredPin.value = ""
                } else {
                    viewModelScope.launch {
                        delay(300)
                        _enteredPin.value = ""
                    }
                }
            }
        }
    }

    fun onPinBackspace() {
        if (_enteredPin.value.isNotEmpty()) {
            _enteredPin.value = _enteredPin.value.dropLast(1)
        }
    }

    fun lockApp() {
        _isLocked.value = true
        _enteredPin.value = ""
    }

    fun openChat(chatId: String) {
        _activeChatId.value = chatId
        viewModelScope.launch {
            repository.markChatAsRead(chatId)
        }
    }

    fun closeChat() {
        _activeChatId.value = null
        _currentMessageInput.value = ""
    }

    fun updateMessageInput(text: String) {
        _currentMessageInput.value = text
    }

    fun sendMessage(replyTo: MessageEntity? = null) {
        val text = _currentMessageInput.value.trim()
        val chatId = _activeChatId.value ?: return
        if (text.isEmpty()) return

        val disappearingMins = chats.value.find { it.id == chatId }?.disappearingMinutes ?: 0

        viewModelScope.launch {
            repository.sendMessage(
                chatId = chatId,
                text = text,
                replyToId = replyTo?.id,
                replyToText = replyTo?.text,
                disappearingMinutes = disappearingMins
            )
            _currentMessageInput.value = ""

            // Simulate auto-reply if chatting with contacts
            if (chatId == "priya" || chatId == "pushuu" || chatId == "flamingo_ai") {
                delay(1200)
                simulateContactReply(chatId, text)
            }
        }
    }

    private suspend fun simulateContactReply(chatId: String, userText: String) {
        val replyText = when (chatId) {
            "flamingo_ai" -> GeminiAiService.improveMessage(userText)
            "pushuu" -> "Got it! Thanks for testing Flamingo AI features. 🔥"
            "priya" -> "Okay, let's connect tomorrow then! 👍"
            else -> "Sounds good!"
        }
        repository.sendMessage(
            chatId = chatId,
            text = replyText
        )
    }

    // AI Copilot Actions
    fun openAiCopilot() {
        _aiCopilotState.value = AiCopilotState(
            isVisible = true,
            originalText = _currentMessageInput.value
        )
    }

    fun closeAiCopilot() {
        _aiCopilotState.value = _aiCopilotState.value.copy(isVisible = false)
    }

    fun runAiAction(mode: String, param: String = "") {
        val original = _currentMessageInput.value.ifBlank {
            currentChatMessages.value.lastOrNull()?.text ?: "kal nahi aa paunga"
        }

        _aiCopilotState.value = _aiCopilotState.value.copy(
            isLoading = true,
            originalText = original,
            mode = mode
        )

        viewModelScope.launch {
            val result = when (mode) {
                "IMPROVE" -> GeminiAiService.improveMessage(original)
                "POLITE" -> GeminiAiService.makePolite(original)
                "SHORTER" -> GeminiAiService.makeShorter(original)
                "TRANSLATE" -> GeminiAiService.translateMessage(original, param.ifBlank { "English" })
                "GRAMMAR" -> GeminiAiService.fixGrammar(original)
                "EXPLAIN" -> GeminiAiService.explainMessage(original)
                "REPLY" -> GeminiAiService.generateReply(original)
                "SUMMARIZE" -> {
                    val msgList = currentChatMessages.value.takeLast(10).map { "${it.senderName}: ${it.text}" }
                    GeminiAiService.summarizeChat(msgList)
                }
                else -> original
            }

            _aiCopilotState.value = _aiCopilotState.value.copy(
                isLoading = false,
                suggestedText = result
            )
        }
    }

    fun insertAiSuggestion() {
        val sug = _aiCopilotState.value.suggestedText
        if (sug.isNotBlank()) {
            _currentMessageInput.value = sug
        }
        closeAiCopilot()
    }

    // Voice Message Recording
    fun startRecordingVoice() {
        _isRecordingVoice.value = true
        _recordingDuration.value = 0
        recordingJob?.cancel()
        recordingJob = viewModelScope.launch {
            while (_isRecordingVoice.value) {
                delay(1000)
                _recordingDuration.value += 1
            }
        }
    }

    fun stopRecordingAndSendVoice() {
        val duration = _recordingDuration.value
        _isRecordingVoice.value = false
        recordingJob?.cancel()

        val chatId = _activeChatId.value ?: return
        if (duration < 1) return

        viewModelScope.launch {
            val sampleTranscript = "Hey, sending a voice note! Design review confirmed for tomorrow."
            repository.sendMessage(
                chatId = chatId,
                text = "Voice message (${duration}s)",
                mediaType = MediaType.AUDIO,
                audioDuration = duration,
                transcript = sampleTranscript
            )
        }
    }

    fun cancelVoiceRecording() {
        _isRecordingVoice.value = false
        _recordingDuration.value = 0
        recordingJob?.cancel()
    }

    // AI Voice Assistant
    fun startVoiceAssistantSpeech(speechInput: String) {
        val lang = _voiceAssistantState.value.language
        _voiceAssistantState.value = _voiceAssistantState.value.copy(
            isListening = false,
            isThinking = true,
            currentSpeechText = speechInput
        )

        viewModelScope.launch {
            val response = GeminiAiService.processVoiceAssistantQuery(speechInput, lang)
            _voiceAssistantState.value = _voiceAssistantState.value.copy(
                isThinking = false,
                isSpeaking = true,
                aiResponseText = response
            )
        }
    }

    fun setAssistantLanguage(lang: String) {
        _voiceAssistantState.value = _voiceAssistantState.value.copy(language = lang)
    }

    // Calling System (WebRTC UI)
    fun startCall(contactName: String, contactAvatar: String, isVideo: Boolean) {
        _callState.value = CallUiState(
            isCallActive = true,
            contactName = contactName,
            contactAvatar = contactAvatar,
            isVideo = isVideo,
            isIncoming = false,
            durationSeconds = 0,
            isMuted = false,
            isSpeakerOn = false,
            isCameraOn = true
        )

        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (_callState.value.isCallActive) {
                delay(1000)
                _callState.value = _callState.value.copy(
                    durationSeconds = _callState.value.durationSeconds + 1
                )
            }
        }
    }

    fun endCall() {
        val state = _callState.value
        callTimerJob?.cancel()
        _callState.value = CallUiState(isCallActive = false)

        if (state.contactName.isNotBlank()) {
            viewModelScope.launch {
                repository.allCalls // log call
            }
        }
    }

    fun toggleMute() {
        _callState.value = _callState.value.copy(isMuted = !_callState.value.isMuted)
    }

    fun toggleSpeaker() {
        _callState.value = _callState.value.copy(isSpeakerOn = !_callState.value.isSpeakerOn)
    }

    fun toggleCamera() {
        _callState.value = _callState.value.copy(isCameraOn = !_callState.value.isCameraOn)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchFilter(filter: String) {
        _searchFilter.value = filter
    }

    fun updateDisappearingMessages(chatId: String, minutes: Int) {
        viewModelScope.launch {
            val chat = repository.allChats.firstOrNull()?.find { it.id == chatId }
            if (chat != null) {
                // update chat disappearing mode
            }
        }
    }

    fun postTextStatus(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.postStatus(text = text, mediaType = MediaType.NONE, mediaUrl = null)
        }
    }

    fun updateSettings(newSettings: SettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
        }
    }

    fun createGroup(groupName: String, members: List<String>) {
        viewModelScope.launch {
            val newGroupId = repository.createGroup(groupName, members)
            openChat(newGroupId)
        }
    }

    fun startDirectChat(contact: ContactEntity) {
        viewModelScope.launch {
            val chatId = repository.createDirectChat(contact)
            openChat(chatId)
        }
    }
}
