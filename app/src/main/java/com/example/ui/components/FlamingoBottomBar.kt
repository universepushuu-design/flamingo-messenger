package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FlamingoPrimary

enum class FlamingoTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val emoji: String? = null
) {
    CHATS("Chats", Icons.Filled.Chat, Icons.Outlined.Chat),
    UPDATES("Updates", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    CALLS("Calls", Icons.Filled.Call, Icons.Outlined.Call),
    AI_VOICE("AI Voice", Icons.Filled.Mic, Icons.Outlined.Mic, emoji = "✨"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun FlamingoBottomBar(
    currentTab: FlamingoTab,
    unreadChatCount: Int = 0,
    onTabSelected: (FlamingoTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        FlamingoTab.values().forEach { tab ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (tab == FlamingoTab.CHATS && unreadChatCount > 0) {
                                Badge(containerColor = FlamingoPrimary) {
                                    Text(text = if (unreadChatCount > 9) "9+" else unreadChatCount.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.title,
                            tint = if (isSelected) FlamingoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.title,
                        color = if (isSelected) FlamingoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = FlamingoPrimary.copy(alpha = 0.15f)
                )
            )
        }
    }
}
