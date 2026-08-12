package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.entity.ChatEntity
import com.example.data.entity.MessageEntity
import com.example.ui.components.MessageBubble
import com.example.ui.theme.FlamingoPrimary
import com.example.ui.theme.OnlineGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    chat: ChatEntity?,
    messages: List<MessageEntity>,
    inputMessage: String,
    isRecordingVoice: Boolean,
    recordingDuration: Int,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onStartVoiceRecord: () -> Unit,
    onStopVoiceRecord: () -> Unit,
    onCancelVoiceRecord: () -> Unit,
    onAiCopilotClick: () -> Unit,
    onStartVoiceCall: (String, String) -> Unit,
    onStartVideoCall: (String, String) -> Unit,
    onBackClick: () -> Unit
) {
    if (chat == null) return

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }

                    // Avatar & Info
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            AsyncImage(
                                model = chat.avatarUrl,
                                contentDescription = chat.title,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(OnlineGreen)
                                    .align(Alignment.BottomEnd)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = chat.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = if (chat.disappearingMinutes > 0) "⏱️ Disappearing (${chat.disappearingMinutes}m)" else "Online • Typing...",
                                style = MaterialTheme.typography.labelSmall,
                                color = FlamingoPrimary
                            )
                        }
                    }

                    // Top Action Buttons
                    IconButton(onClick = { onStartVoiceCall(chat.title, chat.avatarUrl) }) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = "Voice Call", tint = FlamingoPrimary)
                    }

                    IconButton(onClick = { onStartVideoCall(chat.title, chat.avatarUrl) }) {
                        Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Call", tint = FlamingoPrimary)
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding( horizontal = 12.dp, vertical = 8.dp)) {
                    // Voice Recorder Bar
                    if (isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    FlamingoPrimary.copy(alpha = 0.15f),
                                    RoundedCornerShape(24.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎙️ Recording...", fontWeight = FontWeight.Bold, color = FlamingoPrimary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("0:0$recordingDuration", fontWeight = FontWeight.Bold)
                            }

                            Row {
                                TextButton(onClick = onCancelVoiceRecord) {
                                    Text("Cancel", color = Color.Red)
                                }
                                IconButton(
                                    onClick = onStopVoiceRecord,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(FlamingoPrimary)
                                ) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send Voice", tint = Color.White)
                                }
                            }
                        }
                    } else {
                        // Standard Input Row with ✨ AI Floating Action Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // ✨ Floating AI Copilot Button inside Chat Bar
                            IconButton(
                                onClick = onAiCopilotClick,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(FlamingoPrimary.copy(alpha = 0.18f))
                            ) {
                                Text("✨", fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            OutlinedTextField(
                                value = inputMessage,
                                onValueChange = onInputChange,
                                placeholder = { Text("Message...") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = FlamingoPrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                trailingIcon = {
                                    Row {
                                        IconButton(onClick = { /* Media Attachment */ }) {
                                            Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Attach")
                                        }
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            if (inputMessage.isNotBlank()) {
                                IconButton(
                                    onClick = onSendMessage,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(FlamingoPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint = Color.White
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = onStartVoiceRecord,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(FlamingoPrimary.copy(alpha = 0.15f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Record Voice Note",
                                        tint = FlamingoPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(messages) { msg ->
                MessageBubble(
                    message = msg,
                    isSelf = msg.senderId == "me",
                    onLongClick = { /* Actions */ },
                    onReactionClick = { _, _ -> },
                    onTranslateClick = { }
                )
            }
        }
    }
}
