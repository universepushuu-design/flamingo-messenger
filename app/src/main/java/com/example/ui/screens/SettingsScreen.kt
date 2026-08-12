package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.entity.SettingsEntity
import com.example.ui.components.FirebaseConfigInfoDialog
import com.example.ui.theme.FlamingoPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: SettingsEntity,
    onSettingsChanged: (SettingsEntity) -> Unit,
    onBackClick: () -> Unit
) {
    var showFirebaseConfigDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Privacy", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = settings.currentUserAvatar,
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = settings.currentUserName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = settings.currentUserPhone,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Status: Hey there! I'm using Flamingo ✨",
                            style = MaterialTheme.typography.labelSmall,
                            color = FlamingoPrimary
                        )
                    }
                }
            }

            // Privacy & App Lock Section
            Text(
                text = "Security & Privacy",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = FlamingoPrimary
                )
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = "App Lock", tint = FlamingoPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("App Lock with PIN", fontWeight = FontWeight.Bold)
                                Text("Require PIN code to open Flamingo", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp)
                            }
                        }
                        Switch(
                            checked = settings.isAppLocked,
                            onCheckedChange = { onSettingsChanged(settings.copy(isAppLocked = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = FlamingoPrimary)
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Fingerprint, contentDescription = "Biometrics", tint = FlamingoPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Biometric Unlock", fontWeight = FontWeight.Bold)
                                Text("Use fingerprint / face unlock", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp)
                            }
                        }
                        Switch(
                            checked = settings.useBiometrics,
                            onCheckedChange = { onSettingsChanged(settings.copy(useBiometrics = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = FlamingoPrimary)
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DoneAll, contentDescription = "Read Receipts", tint = FlamingoPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Read Receipts (Blue Ticks)", fontWeight = FontWeight.Bold)
                        }
                        Switch(
                            checked = settings.readReceipts,
                            onCheckedChange = { onSettingsChanged(settings.copy(readReceipts = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = FlamingoPrimary)
                        )
                    }
                }
            }

            // Production Configuration Setup Button
            Surface(
                color = FlamingoPrimary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showFirebaseConfigDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Terminal, contentDescription = "Config", tint = FlamingoPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⚡ Production Credentials Guide",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = FlamingoPrimary
                            )
                        )
                        Text(
                            text = "View Firebase, FCM, WebRTC and Gemini API environment variables setup",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    if (showFirebaseConfigDialog) {
        FirebaseConfigInfoDialog(
            onDismiss = { showFirebaseConfigDialog = false }
        )
    }
}
