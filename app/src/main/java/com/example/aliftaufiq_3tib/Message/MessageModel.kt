package com.example.aliftaufiq_3tib.Message

data class MessageModel(
    val senderName: String,
    val messageText: String,
    val avatarUrl: String,
    val time: String = "Baru saja",
    val unreadCount: Int = 0,
    val category: String = "umum"
)
