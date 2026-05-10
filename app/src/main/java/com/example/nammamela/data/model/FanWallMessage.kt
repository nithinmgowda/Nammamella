package com.example.nammamela.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fanwall_messages")
data class FanWallMessage(
    @PrimaryKey val messageId: String = "",
    val showId: String = "",
    val message: String = "",
    val performerTag: String = "",
    val timestamp: Long = 0L
)
