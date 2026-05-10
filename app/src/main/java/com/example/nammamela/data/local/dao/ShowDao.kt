package com.example.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nammamela.data.model.Show

@Dao
interface ShowDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShow(show: Show): Long

    @Query("SELECT * FROM shows WHERE isActive = 1 LIMIT 1")
    fun getActiveShow(): LiveData<Show?>

    @Query("SELECT * FROM shows WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveShowOnce(): Show?
}
