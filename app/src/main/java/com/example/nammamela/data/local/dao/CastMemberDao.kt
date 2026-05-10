package com.example.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nammamela.data.model.CastMember

@Dao
interface CastMemberDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCastMember(castMember: CastMember): Long

    @Query("SELECT * FROM cast_members WHERE showId = :showId")
    fun getCastForShow(showId: String): LiveData<List<CastMember>>
}
