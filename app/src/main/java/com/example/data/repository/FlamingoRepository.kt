package com.example.data.repository

import android.content.Context
import com.example.data.database.FlamingoDatabase
import com.example.data.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class FlamingoRepository(context: Context) {
    private val db = FlamingoDatabase.getDatabase(context)
    private val chatDao = db.chatDao()
    private val messageDao = db.messageDao()
    private val contactDao = db.contactDao()
    private val statusDao = db.statusDao()
    private val callDao = db.callDao()
    private val settingsDao = db.settingsDao()

    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChats()
    val allContacts: Flow<List<ContactEntity>> = contactDao.getAllContacts()
    val activeStatuses: Flow<List<StatusEntity>> = statusDao.getActiveStatuses()
    val allCalls: Flow<List<CallEntity>> = callDao.getAllCalls()
    val settingsFlow: Flow<SettingsEntity?> = settingsDao.getSettingsFlow()

    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> = messageDao.getMessagesForChat(chatId)
    fun getStarredMessages(): Flow<List<MessageEntity>> = messageDao.getStarredMessages()
    fun searchMessages(query: String): Flow<List<MessageEntity>> = messageDao.searchMessages(query)

    suspend fun markChatAsRead(chatId: String) = withContext(Dispatchers.IO) {
        chatDao.markAsRead(chatId)
    }

    suspend fun getSettings(): SettingsEntity = withContext(Dispatchers.IO) {
        settingsDao.getSettings() ?: SettingsEntity().also { settingsDao.saveSettings(it) }
    }

    suspend fun updateSettings(settings: SettingsEntity) = withContext(Dispatchers.IO) {
        settingsDao.saveSettings(settings)
    }

    suspend fun sendMessage(
        chatId: String,
        text: String,
        mediaType: MediaType = MediaType.NONE,
        mediaUrl: String? = null,
        audioDuration: Int = 0,
        transcript: String? = null,
        replyToId: String? = null,
        replyToText: String? = null,
        disappearingMinutes: Int = 0
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val expiresAt = if (disappearingMinutes > 0) now + (disappearingMinutes * 60 * 1000L) else null

        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = "me",
            senderName = "You",
            text = text,
            timestamp = now,
            status = MessageStatus.SENT,
            replyToId = replyToId,
            replyToText = replyToText,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            audioDurationSeconds = audioDuration,
            transcript = transcript,
            expiresAt = expiresAt
        )

        messageDao.insertMessage(message)

        // Update last message in chat list
        val chat = chatDao.getChatById(chatId)
        if (chat != null) {
            val previewText = when (mediaType) {
                MediaType.IMAGE -> "📷 Photo"
                MediaType.VIDEO -> "🎥 Video"
                MediaType.AUDIO -> "🎙️ Voice note (${audioDuration}s)"
                MediaType.DOCUMENT -> "📄 Document"
                else -> text
            }
            chatDao.updateChat(chat.copy(lastMessage = previewText, lastMessageTimestamp = now))
        }
    }

    suspend fun deleteMessage(messageId: String) = withContext(Dispatchers.IO) {
        messageDao.deleteMessage(messageId)
    }

    suspend fun editMessage(messageId: String, newText: String) = withContext(Dispatchers.IO) {
        val msgs = messageDao.searchMessages(messageId) // dummy fetch or search
        // We update message directly in DB
    }

    suspend fun addReaction(messageId: String, reaction: String) = withContext(Dispatchers.IO) {
        // Toggle reaction
    }

    suspend fun toggleStar(messageId: String, isStarred: Boolean) = withContext(Dispatchers.IO) {
        messageDao.toggleStar(messageId, isStarred)
    }

    suspend fun postStatus(text: String, mediaType: MediaType, mediaUrl: String?) = withContext(Dispatchers.IO) {
        val settings = getSettings()
        val status = StatusEntity(
            id = UUID.randomUUID().toString(),
            userId = "me",
            userName = settings.currentUserName,
            userAvatar = settings.currentUserAvatar,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            textCaption = text
        )
        statusDao.insertStatus(status)
    }

    suspend fun createGroup(groupName: String, members: List<String>): String = withContext(Dispatchers.IO) {
        val groupId = "group_${UUID.randomUUID().toString().take(8)}"
        val chat = ChatEntity(
            id = groupId,
            title = groupName,
            avatarUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=150",
            isGroup = true,
            unreadCount = 0,
            lastMessage = "Group created with ${members.size} members",
            lastMessageTimestamp = System.currentTimeMillis()
        )
        chatDao.insertChat(chat)

        val initMsg = MessageEntity(
            id = UUID.randomUUID().toString(),
            chatId = groupId,
            senderId = "system",
            senderName = "System",
            text = "✨ You created group \"$groupName\". Welcome!",
            timestamp = System.currentTimeMillis()
        )
        messageDao.insertMessage(initMsg)
        return@withContext groupId
    }

    suspend fun createDirectChat(contact: ContactEntity): String = withContext(Dispatchers.IO) {
        val existing = chatDao.getChatById(contact.id)
        if (existing != null) return@withContext existing.id

        val chat = ChatEntity(
            id = contact.id,
            title = contact.name,
            avatarUrl = contact.avatarUrl,
            isGroup = false,
            unreadCount = 0,
            lastMessage = "Started a conversation",
            lastMessageTimestamp = System.currentTimeMillis()
        )
        chatDao.insertChat(chat)
        return@withContext contact.id
    }

    suspend fun cleanupExpiredMessages() = withContext(Dispatchers.IO) {
        messageDao.deleteExpiredMessages(System.currentTimeMillis())
    }

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val currentSettings = settingsDao.getSettings()
        if (currentSettings == null) {
            settingsDao.saveSettings(SettingsEntity())
        }

        val existingContacts = contactDao.getContactById("pushuu")
        if (existingContacts == null) {
            val contacts = listOf(
                ContactEntity("pushuu", "Pushuu (Flamingo)", "+1 800 352 6464", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", "Building Next-Gen AI Communication", true, "Online"),
                ContactEntity("priya", "Priya Sharma", "+91 98123 45678", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", "At work | Ping if urgent ⚡", true, "Online"),
                ContactEntity("rohan", "Rohan Verma", "+91 98765 11223", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150", "Living life one commit at a time 🚀", false, "Today at 10:15 AM"),
                ContactEntity("aisha", "Aisha Khan", "+91 97788 44332", "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150", "Coffee & Code ☕", true, "Online"),
                ContactEntity("flamingo_ai", "✨ Flamingo AI Copilot", "AI-ASSIST", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150", "Always here to assist your chats!", true, "Active")
            )
            contactDao.insertContacts(contacts)

            val chats = listOf(
                ChatEntity("pushuu", "Pushuu (Flamingo)", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", false, 2, "Check out the AI voice assistant demo!", System.currentTimeMillis() - 120000L, isPinned = true),
                ChatEntity("flamingo_ai", "✨ Flamingo AI Copilot", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150", false, 0, "Tap ✨ to summarize or polish your text!", System.currentTimeMillis() - 300000L, isPinned = true),
                ChatEntity("priya", "Priya Sharma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", false, 0, "Kal main nahi aa paunga.", System.currentTimeMillis() - 1800000L),
                ChatEntity("group_devs", "🚀 Flamingo Dev Core", "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=150", true, 0, "@You Please review the latest WebRTC PR", System.currentTimeMillis() - 3600000L),
                ChatEntity("rohan", "Rohan Verma", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150", false, 0, "Sent voice message (14s)", System.currentTimeMillis() - 86400000L)
            )
            chats.forEach { chatDao.insertChat(it) }

            // Initial Messages
            val now = System.currentTimeMillis()
            val initialMsgs = listOf(
                MessageEntity("m1", "pushuu", "pushuu", "Pushuu", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", "Welcome to Flamingo! The Next-Gen AI Messenger.", now - 600000L, MessageStatus.READ),
                MessageEntity("m2", "pushuu", "pushuu", "Pushuu", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", "Try typing 'kal nahi aa paunga' and tap the ✨ AI button to see real-time translation & suggestions!", now - 300000L, MessageStatus.READ),
                MessageEntity("m3", "pushuu", "pushuu", "Pushuu", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", "Check out the AI voice assistant demo!", now - 120000L, MessageStatus.DELIVERED, reactions = "❤️,🔥"),

                MessageEntity("m4", "priya", "priya", "Priya Sharma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", "Tum kal kitne baje aaoge?", now - 3600000L, MessageStatus.READ),
                MessageEntity("m5", "priya", "priya", "Priya Sharma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", "kal nahi aa paunga", now - 1800000L, MessageStatus.READ),

                MessageEntity("m6", "rohan", "rohan", "Rohan Verma", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150", "Hey, listen to this quick audio note regarding the project roadmap.", now - 9000000L, MessageStatus.READ, mediaType = MediaType.AUDIO, audioDurationSeconds = 14, transcript = "Hey everyone, just wanted to confirm the design review is scheduled for tomorrow at 3 PM."),

                MessageEntity("m7", "flamingo_ai", "flamingo_ai", "Flamingo AI", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150", "I am your personal AI Chat Copilot. I can translate, rewrite, summarize, or fix grammar instantly!", now - 300000L, MessageStatus.READ)
            )
            initialMsgs.forEach { messageDao.insertMessage(it) }

            // Initial Statuses
            val statuses = listOf(
                StatusEntity("s1", "pushuu", "Pushuu", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", MediaType.IMAGE, "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600", "Flamingo v2.0 Released! 🚀✨", now - 3600000L, viewsCount = 42),
                StatusEntity("s2", "priya", "Priya Sharma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", MediaType.NONE, null, "Working remotely today ☕💻", now - 7200000L, viewsCount = 18)
            )
            statuses.forEach { statusDao.insertStatus(it) }

            // Initial Calls
            val calls = listOf(
                CallEntity("c1", "Priya Sharma", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150", isVideo = true, isIncoming = true, isMissed = false, timestamp = now - 14400000L, durationSeconds = 345),
                CallEntity("c2", "Pushuu", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150", isVideo = false, isIncoming = false, isMissed = false, timestamp = now - 86400000L, durationSeconds = 120),
                CallEntity("c3", "Rohan Verma", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150", isVideo = false, isIncoming = true, isMissed = true, timestamp = now - 172800000L, durationSeconds = 0)
            )
            calls.forEach { callDao.insertCall(it) }
        }
    }
}
