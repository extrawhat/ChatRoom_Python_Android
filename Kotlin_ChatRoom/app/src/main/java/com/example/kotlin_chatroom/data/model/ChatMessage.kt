package com.example.kotlin_chatroom.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Parcelize
data class ChatMessage(
    val id: Int,
    val sender: String,
    val content: String,
    val timestamp: String,
    val userId: Int = 0,
    val isOwnMessage: Boolean = false
) : Parcelable {

    fun getFormattedTime(): String {
        return try {
            val formatter = DateTimeFormatter.ISO_DATE_TIME
            val dateTime = LocalDateTime.parse(timestamp, formatter)
            DateTimeFormatter.ofPattern("HH:mm").format(dateTime)
        } catch (e: Exception) {
            timestamp
        }
    }
}