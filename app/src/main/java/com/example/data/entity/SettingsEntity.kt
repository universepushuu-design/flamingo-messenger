package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val isAppLocked: Boolean = false,
    val pinCode: String = "1234",
    val useBiometrics: Boolean = false,
    val darkTheme: Boolean = true,
    val readReceipts: Boolean = true,
    val typingIndicators: Boolean = true,
    val lastSeenVisibility: String = "Everyone", // Everyone, Contacts, Nobody
    val profilePhotoVisibility: String = "Everyone",
    val defaultDisappearingMinutes: Int = 0,
    val currentUserName: String = "Universe",
    val currentUserPhone: String = "+91 98765 43210",
    val currentUserAvatar: String = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"
)
