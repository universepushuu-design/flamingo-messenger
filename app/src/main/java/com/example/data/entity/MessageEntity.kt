package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageStatus {
    SENT, DELIVERED, READ
}

enum class MediaType {
    NONE, IMAGE, VIDEO, DOCUMENT, AUDIO
}

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatar: String = "",
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.SENT,
    val replyToId: String? = null,
    val replyToText: String? = null,
    val isStarred: Boolean = false,
    val mediaType: MediaType = MediaType.NONE,
    val mediaUrl: String? = null,
    val audioDurationSeconds: Int = 0,
    val transcript: String? = null,
    val reactions: String = "", // Comma-separated reactions e.g. "❤️,👍"
    val isEdited: Boolean = false,
    val expiresAt: Long? = null // Long timestamp for disappearing messages
)
