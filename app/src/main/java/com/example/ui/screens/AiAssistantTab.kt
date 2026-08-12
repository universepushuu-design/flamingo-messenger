package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FlamingoPrimary
import com.example.ui.theme.FlamingoSecondary
import com.example.ui.viewmodel.VoiceAssistantState

@Composable
fun AiAssistantTab(
    state: VoiceAssistantState,
    onSpeechInput: (String) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    var queryText by remember { mutableStateOf("Kal ki meeting kitne baje hai?") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "✨ Flamingo Voice Assistant",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = FlamingoPrimary
                )
            )

            Text(
                text = "Supports Hindi, English & Hinglish",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Language Selector Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Hinglish", "Hindi", "English")) { lang ->
                    FilterChip(
                        selected = state.language == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text(lang) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FlamingoPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Central Orb & Voice Indicator
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(FlamingoPrimary, FlamingoSecondary, Color.Transparent)
                        )
                    )
                    .clickable { onSpeechInput(queryText) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Speak",
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isThinking) {
                CircularProgressIndicator(color = FlamingoPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Flamingo AI is thinking...", fontWeight = FontWeight.Bold)
            } else if (state.aiResponseText.isNotBlank()) {
                Surface(
                    color = FlamingoPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✨ AI Voice Response:",
                                fontWeight = FontWeight.Bold,
                                color = FlamingoPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "TTS Playing",
                                tint = FlamingoPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.aiResponseText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Sample Prompts / Manual Voice Query Input
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = queryText,
                onValueChange = { queryText = it },
                label = { Text("Speech / Voice Query Input") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { onSpeechInput(queryText) }) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = "Ask", tint = FlamingoPrimary)
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Quick Prompts:", style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip(
                    onClick = {
                        queryText = "Kal nahi aa paunga"
                        onSpeechInput(queryText)
                    },
                    label = { Text("Kal nahi aa paunga") }
                )
                SuggestionChip(
                    onClick = {
                        queryText = "Summarize today's messages"
                        onSpeechInput(queryText)
                    },
                    label = { Text("Summarize chat") }
                )
            }
        }
    }
}
