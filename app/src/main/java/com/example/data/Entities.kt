package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val statusMessage: String,
    val statusType: String, // available, busy, dnd, away, invisible, offline
    val avatarIndex: Int // selected template avatar index
)

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val statusMessage: String,
    val statusType: String, // available, busy, dnd, away, invisible, offline
    val groupName: String, // Favoritos, Amigos, Trabajo, Sin grupo
    val avatarIndex: Int,
    val isTyping: Boolean = false,
    val lastMessageTime: Long = 0L,
    val unreadCount: Int = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Int,
    val senderName: String, // "Tú" or contact name
    val isMe: Boolean,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isNudge: Boolean = false,
    val fontColor: String = "#1A1A1A",
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false
)
