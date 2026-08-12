package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.entity.ContactEntity
import com.example.ui.theme.FlamingoPrimary

@Composable
fun NewChatDialog(
    contacts: List<ContactEntity>,
    onContactSelect: (ContactEntity) -> Unit,
    onCreateGroup: (String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var showGroupInput by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    val selectedMembers = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (showGroupInput) "Create New Group" else "Start Conversation") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showGroupInput) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Select Members:", style = MaterialTheme.typography.labelMedium)
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showGroupInput = true }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = FlamingoPrimary.copy(alpha = 0.15f),
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = Icons.Default.Group, contentDescription = "New Group", tint = FlamingoPrimary)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Create New Group", fontWeight = FontWeight.Bold, color = FlamingoPrimary)
                    }

                    HorizontalDivider()
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                    items(contacts) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (showGroupInput) {
                                        if (selectedMembers.contains(contact.id)) selectedMembers.remove(contact.id)
                                        else selectedMembers.add(contact.id)
                                    } else {
                                        onContactSelect(contact)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = contact.avatarUrl,
                                contentDescription = contact.name,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, fontWeight = FontWeight.Bold)
                                Text(contact.phoneNumber, style = MaterialTheme.typography.bodySmall)
                            }

                            if (showGroupInput) {
                                Checkbox(
                                    checked = selectedMembers.contains(contact.id),
                                    onCheckedChange = {
                                        if (it) selectedMembers.add(contact.id)
                                        else selectedMembers.remove(contact.id)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = FlamingoPrimary)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (showGroupInput) {
                Button(
                    onClick = {
                        if (groupName.isNotBlank() && selectedMembers.isNotEmpty()) {
                            onCreateGroup(groupName, selectedMembers)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FlamingoPrimary)
                ) {
                    Text("Create Group")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
