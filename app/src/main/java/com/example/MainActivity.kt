package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AiCopilotBottomSheet
import com.example.ui.components.CallOverlayScreen
import com.example.ui.components.PrivacyLockScreen
import com.example.ui.screens.*
import com.example.ui.theme.FlamingoTheme
import com.example.ui.viewmodel.FlamingoViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FlamingoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FlamingoTheme {
                var currentScreen by remember { mutableStateOf("SPLASH") } // SPLASH, AUTH, HOME, CHAT_DETAIL, SEARCH

                val chats by viewModel.chats.collectAsStateWithLifecycle()
                val contacts by viewModel.contacts.collectAsStateWithLifecycle()
                val statuses by viewModel.statuses.collectAsStateWithLifecycle()
                val calls by viewModel.calls.collectAsStateWithLifecycle()
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val activeChatId by viewModel.activeChatId.collectAsStateWithLifecycle()
                val chatMessages by viewModel.currentChatMessages.collectAsStateWithLifecycle()
                val messageInput by viewModel.currentMessageInput.collectAsStateWithLifecycle()

                val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
                val enteredPin by viewModel.enteredPin.collectAsStateWithLifecycle()

                val aiCopilotState by viewModel.aiCopilotState.collectAsStateWithLifecycle()
                val voiceAssistantState by viewModel.voiceAssistantState.collectAsStateWithLifecycle()
                val isRecordingVoice by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
                val recordingDuration by viewModel.recordingDuration.collectAsStateWithLifecycle()
                val callState by viewModel.callState.collectAsStateWithLifecycle()

                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()

                val activeChat = remember(activeChatId, chats) {
                    chats.find { it.id == activeChatId }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        "SPLASH" -> {
                            SplashScreen(
                                onSplashFinished = {
                                    currentScreen = "HOME"
                                }
                            )
                        }

                        "AUTH" -> {
                            AuthScreen(
                                onAuthComplete = { name, phone ->
                                    currentScreen = "HOME"
                                }
                            )
                        }

                        "HOME" -> {
                            HomeScreen(
                                chats = chats,
                                contacts = contacts,
                                statuses = statuses,
                                calls = calls,
                                settings = settings,
                                voiceState = voiceAssistantState,
                                onChatSelected = { id ->
                                    viewModel.openChat(id)
                                    currentScreen = "CHAT_DETAIL"
                                },
                                onSearchClick = {
                                    currentScreen = "SEARCH"
                                },
                                onAiCopilotClick = {
                                    viewModel.openAiCopilot()
                                },
                                onLockClick = {
                                    viewModel.lockApp()
                                },
                                onSettingsClick = { },
                                onPostStatus = { text ->
                                    viewModel.postTextStatus(text)
                                },
                                onStartCall = { name, avatar, isVideo ->
                                    viewModel.startCall(name, avatar, isVideo)
                                },
                                onSpeechInput = { text ->
                                    viewModel.startVoiceAssistantSpeech(text)
                                },
                                onLanguageChange = { lang ->
                                    viewModel.setAssistantLanguage(lang)
                                },
                                onSettingsChanged = { newSettings ->
                                    viewModel.updateSettings(newSettings)
                                },
                                onContactSelect = { contact ->
                                    viewModel.startDirectChat(contact)
                                    currentScreen = "CHAT_DETAIL"
                                },
                                onCreateGroup = { name, members ->
                                    viewModel.createGroup(name, members)
                                    currentScreen = "CHAT_DETAIL"
                                }
                            )
                        }

                        "CHAT_DETAIL" -> {
                            ChatDetailScreen(
                                chat = activeChat,
                                messages = chatMessages,
                                inputMessage = messageInput,
                                isRecordingVoice = isRecordingVoice,
                                recordingDuration = recordingDuration,
                                onInputChange = { viewModel.updateMessageInput(it) },
                                onSendMessage = { viewModel.sendMessage() },
                                onStartVoiceRecord = { viewModel.startRecordingVoice() },
                                onStopVoiceRecord = { viewModel.stopRecordingAndSendVoice() },
                                onCancelVoiceRecord = { viewModel.cancelVoiceRecording() },
                                onAiCopilotClick = { viewModel.openAiCopilot() },
                                onStartVoiceCall = { name, avatar -> viewModel.startCall(name, avatar, false) },
                                onStartVideoCall = { name, avatar -> viewModel.startCall(name, avatar, true) },
                                onBackClick = {
                                    viewModel.closeChat()
                                    currentScreen = "HOME"
                                }
                            )
                        }

                        "SEARCH" -> {
                            GlobalSearchScreen(
                                query = searchQuery,
                                filter = searchFilter,
                                messages = chatMessages,
                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                onFilterChange = { viewModel.updateSearchFilter(it) },
                                onBackClick = { currentScreen = "HOME" }
                            )
                        }
                    }

                    // Global Overlay 1: AI Copilot Bottom Sheet
                    AiCopilotBottomSheet(
                        isVisible = aiCopilotState.isVisible,
                        isLoading = aiCopilotState.isLoading,
                        originalText = aiCopilotState.originalText,
                        suggestedText = aiCopilotState.suggestedText,
                        onActionSelected = { actionId, param ->
                            viewModel.runAiAction(actionId, param)
                        },
                        onInsertClick = {
                            viewModel.insertAiSuggestion()
                        },
                        onDismiss = {
                            viewModel.closeAiCopilot()
                        }
                    )

                    // Global Overlay 2: WebRTC Voice / Video Call Interface
                    CallOverlayScreen(
                        isCallActive = callState.isCallActive,
                        contactName = callState.contactName,
                        contactAvatar = callState.contactAvatar,
                        isVideo = callState.isVideo,
                        durationSeconds = callState.durationSeconds,
                        isMuted = callState.isMuted,
                        isSpeakerOn = callState.isSpeakerOn,
                        isCameraOn = callState.isCameraOn,
                        onToggleMute = { viewModel.toggleMute() },
                        onToggleSpeaker = { viewModel.toggleSpeaker() },
                        onToggleCamera = { viewModel.toggleCamera() },
                        onEndCall = { viewModel.endCall() }
                    )

                    // Global Overlay 3: Security Lock Screen
                    PrivacyLockScreen(
                        isLocked = isLocked,
                        enteredPin = enteredPin,
                        onDigitClick = { viewModel.onPinDigitEntered(it) },
                        onBackspaceClick = { viewModel.onPinBackspace() },
                        onBiometricClick = { viewModel.onPinDigitEntered("1234") }
                    )
                }
            }
        }
    }
}
