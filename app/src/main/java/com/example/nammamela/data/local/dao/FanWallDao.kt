package com.example.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nammamela.data.model.FanWallMessage

@Dao
interface FanWallDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: FanWallMessage): Long

    @Query("SELECT * FROM fanwall_messages WHERE showId = :showId ORDER BY timestamp DESC")
    fun getMessagesForShow(showId: String): LiveData<List<FanWallMessage>>

    @Query("DELETE FROM fanwall_messages WHERE showId = :showId")
    suspend fun deleteAllForShow(showId: String)
}
