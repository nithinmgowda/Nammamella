package com.example.nammamela.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "seats")
data class Seat(
    @PrimaryKey val seatId: String = "",
    val showId: String = "",
    val rowLabel: String = "",
    val seatNumber: Int = 0,
    val isReserved: Boolean = false
)
