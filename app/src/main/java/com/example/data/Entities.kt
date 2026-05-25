package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarColorHex: String,
    val publicKey: String,     // Diffie-Hellman Public Key e.g., "DH-PUB-A81F"
    val sharedSecret: String,  // E2EE Shared key string
    val isSelf: Boolean = false,
    val status: String = "Online"
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contactId: Int,
    val senderName: String,
    val isIncoming: Boolean,
    val cipherText: String,    // Encrypted columns
    val iv: String,            // Initialization Vector
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val attachmentType: String = "TEXT", // TEXT, SKETCH, VOICE
    val attachmentData: String = ""       // Drawing vector string or voice soundwave metadata
)

@Entity(tableName = "settings")
data class AppSetting(
    @PrimaryKey val configKey: String,
    val configValue: String
)
