package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phoneNumber: String,
    val avatarUrl: String,
    val statusText: String = "Hey there! I'm using Flamingo ✨",
    val isOnline: Boolean = false,
    val lastSeenText: String = "Recently",
    val isBlocked: Boolean = false
)
