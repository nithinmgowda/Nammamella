package com.example.nammamela.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shows")
data class Show(
    @PrimaryKey val showId: String = "",
    val title: String = "",
    val genre: String = "",
    val duration: String = "",
    val startTime: String = "",
    val posterUri: String = "",
    val description: String = "",
    val isActive: Boolean = false,
    val createdAt: Long = 0L
)
