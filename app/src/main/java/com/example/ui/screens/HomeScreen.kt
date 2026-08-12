package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.entity.*
import com.example.ui.components.FlamingoBottomBar
import com.example.ui.components.FlamingoTab
import com.example.ui.components.FlamingoTopBar
import com.example.ui.viewmodel.VoiceAssistantState

@Composable
fun HomeScreen(
    chats: List<ChatEntity>,
    contacts: List<ContactEntity>,
    statuses: List<StatusEntity>,
    calls: List<CallEntity>,
    settings: SettingsEntity,
    voiceState: VoiceAssistantState,
    onChatSelected: (String) -> Unit,
    onSearchClick: () -> Unit,
    onAiCopilotClick: () -> Unit,
    onLockClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPostStatus: (String) -> Unit,
    onStartCall: (String, String, Boolean) -> Unit,
    onSpeechInput: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onSettingsChanged: (SettingsEntity) -> Unit,
    onContactSelect: (ContactEntity) -> Unit,
    onCreateGroup: (String, List<String>) -> Unit
) {
    var currentTab by remember { mutableStateOf(FlamingoTab.CHATS) }
    var showNewChatDialog by remember { mutableStateOf(false) }

    val unreadCount = remember(chats) {
        chats.sumOf { it.unreadCount }
    }

    Scaffold(
        topBar = {
            FlamingoTopBar(
                title = currentTab.title,
                onSearchClick = onSearchClick,
                onAiCopilotClick = onAiCopilotClick,
                onLockClick = onLockClick,
                onSettingsClick = {
                    currentTab = FlamingoTab.SETTINGS
                }
            )
        },
        bottomBar = {
            FlamingoBottomBar(
                currentTab = currentTab,
                unreadChatCount = unreadCount,
                onTabSelected = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                FlamingoTab.CHATS -> {
                    ChatsTab(
                        chats = chats,
                        onChatSelected = onChatSelected,
                        onNewChatClick = { showNewChatDialog = true }
                    )
                }

                FlamingoTab.UPDATES -> {
                    UpdatesTab(
                        statuses = statuses,
                        onPostStatus = onPostStatus
                    )
                }

                FlamingoTab.CALLS -> {
                    CallsTab(
                        calls = calls,
                        onStartCall = onStartCall
                    )
                }

                FlamingoTab.AI_VOICE -> {
                    AiAssistantTab(
                        state = voiceState,
                        onSpeechInput = onSpeechInput,
                        onLanguageChange = onLanguageChange
                    )
                }

                FlamingoTab.SETTINGS -> {
                    SettingsScreen(
                        settings = settings,
                        onSettingsChanged = onSettingsChanged,
                        onBackClick = { currentTab = FlamingoTab.CHATS }
                    )
                }
            }
        }
    }

    if (showNewChatDialog) {
        NewChatDialog(
            contacts = contacts,
            onContactSelect = { contact ->
                showNewChatDialog = false
                onContactSelect(contact)
            },
            onCreateGroup = { groupName, members ->
                showNewChatDialog = false
                onCreateGroup(groupName, members)
            },
            onDismiss = { showNewChatDialog = false }
        )
    }
}
