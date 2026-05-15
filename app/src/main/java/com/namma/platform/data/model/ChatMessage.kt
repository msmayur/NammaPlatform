package com.namma.platform.data.model

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String = ""
)
