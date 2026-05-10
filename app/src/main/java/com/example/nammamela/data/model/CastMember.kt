package com.example.nammamela.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cast_members")
data class CastMember(
    @PrimaryKey val castId: String = "",
    val showId: String = "",
    val role: String = "",
    val name: String = "",
    val photoUri: String = "",
    val bio: String = ""
)
