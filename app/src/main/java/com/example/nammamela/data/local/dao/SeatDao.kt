package com.example.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nammamela.data.model.Seat

@Dao
interface SeatDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeat(seat: Seat): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllSeats(seats: List<Seat>): List<Long>

    @Query("SELECT * FROM seats WHERE showId = :showId ORDER BY rowLabel, seatNumber")
    fun getSeatsForShow(showId: String): LiveData<List<Seat>>

    @Query("UPDATE seats SET isReserved = 0 WHERE showId = :showId")
    suspend fun resetSeatsForShow(showId: String)
}
