package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.data.entity.MediaType
import com.example.data.entity.MessageEntity
import com.example.data.entity.MessageStatus
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: MessageEntity,
    isSelf: Boolean,
    onLongClick: (MessageEntity) -> Unit,
    onReactionClick: (MessageEntity, String) -> Unit,
    onTranslateClick: (MessageEntity) -> Unit
) {
    var showTranscript by remember { mutableStateOf(false) }
    var isPlayingAudio by remember { mutableStateOf(false) }
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val bubbleColor = if (isSelf) {
        if (MaterialTheme.colorScheme.background == DarkBackground) BubbleSelfDark else BubbleSelfLight
    } else {
        if (MaterialTheme.colorScheme.background == DarkBackground) BubbleOtherDark else BubbleOtherLight
    }

    val bubbleShape = if (isSelf) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 12.dp),
        horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = bubbleColor,
            shape = bubbleShape,
            tonalElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .combinedClickable(
                    onClick = { },
                    onLongClick = { onLongClick(message) }
                )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Reply reference header
                if (!message.replyToText.isNullByBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(24.dp)
                                    .background(FlamingoPrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message.replyToText ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Media Content Rendering
                when (message.mediaType) {
                    MediaType.IMAGE -> {
                        if (!message.mediaUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = message.mediaUrl,
                                contentDescription = "Shared image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                    MediaType.AUDIO -> {
                        // Voice note player waveform
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            IconButton(
                                onClick = { isPlayingAudio = !isPlayingAudio },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(FlamingoPrimary)
                            ) {
                                Icon(
                                    imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play voice note",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPlayingAudio) "Playing... 0:0${message.audioDurationSeconds}" else "Voice Note (${message.audioDurationSeconds}s)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                // Waveform bars simulation
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(12, 24, 8, 30, 18, 28, 14, 22, 10, 26, 16, 20).forEach { h ->
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(h.dp)
                                                .background(
                                                    if (isPlayingAudio) FlamingoPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                    CircleShape
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // AI Transcript Toggle Button
                        if (!message.transcript.isNullOrEmpty()) {
                            TextButton(
                                onClick = { showTranscript = !showTranscript },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = if (showTranscript) "Hide transcript" else "✨ View transcript",
                                    fontSize = 12.sp,
                                    color = FlamingoPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            AnimatedVisibility(visible = showTranscript) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = message.transcript ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(8.dp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    else -> {}
                }

                // Text Content
                if (message.text.isNotBlank() && message.mediaType != MediaType.AUDIO) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp
                        )
                    )
                }

                // Message Footer: Timestamp, Starred indicator, Delivery Ticks
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 4.dp)
                ) {
                    if (message.isStarred) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Starred",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier
                                .size(12.dp)
                                .padding(end = 4.dp)
                        )
                    }

                    Text(
                        text = timeFormat.format(Date(message.timestamp)),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )

                    if (isSelf) {
                        Spacer(modifier = Modifier.width(4.dp))
                        val tickColor = when (message.status) {
                            MessageStatus.READ -> FlamingoPrimary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Text(
                            text = when (message.status) {
                                MessageStatus.SENT -> "✓"
                                MessageStatus.DELIVERED -> "✓✓"
                                MessageStatus.READ -> "✓✓"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tickColor
                        )
                    }
                }
            }
        }

        // Reactions overlay row
        if (message.reactions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                message.reactions.split(",").forEach { emoji ->
                    Text(text = emoji, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 2.dp))
                }
            }
        }
    }
}

private fun String?.isNullByBlank(): Boolean = this.isNullOrBlank()
