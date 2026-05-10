package com.example.nammamela.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nammamela.data.local.dao.CastMemberDao
import com.example.nammamela.data.local.dao.FanWallDao
import com.example.nammamela.data.local.dao.SeatDao
import com.example.nammamela.data.local.dao.ShowDao
import com.example.nammamela.data.model.CastMember
import com.example.nammamela.data.model.FanWallMessage
import com.example.nammamela.data.model.Seat
import com.example.nammamela.data.model.Show

@Database(
    entities = [Show::class, CastMember::class, Seat::class, FanWallMessage::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun showDao(): ShowDao
    abstract fun castMemberDao(): CastMemberDao
    abstract fun seatDao(): SeatDao
    abstract fun fanWallDao(): FanWallDao

    companion object {
        private const val DATABASE_NAME = "namma_mela_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
