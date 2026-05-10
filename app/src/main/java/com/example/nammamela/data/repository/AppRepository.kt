package com.example.nammamela.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.nammamela.data.model.CastMember
import com.example.nammamela.data.model.FanWallMessage
import com.example.nammamela.data.model.Seat
import com.example.nammamela.data.model.Show
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository private constructor(_context: Context) {
    private val activeShow = MutableLiveData<Show?>(null)
    private val allShows = MutableLiveData<List<Show>>(emptyList())
    private val castByShow = mutableMapOf<String, MutableLiveData<List<CastMember>>>()
    private val seatsByShow = mutableMapOf<String, MutableLiveData<List<Seat>>>()
    private val messagesByShow = mutableMapOf<String, MutableLiveData<List<FanWallMessage>>>()

    fun getActiveShow(): LiveData<Show?> = activeShow
    fun getAllShows(): LiveData<List<Show>> = allShows
    fun getCastForShow(showId: String): LiveData<List<CastMember>> =
        castByShow.getOrPut(showId) { MutableLiveData(emptyList()) }
    fun getSeatsForShow(showId: String): LiveData<List<Seat>> =
        seatsByShow.getOrPut(showId) { MutableLiveData(emptyList()) }
    fun getMessagesForShow(showId: String): LiveData<List<FanWallMessage>> =
        messagesByShow.getOrPut(showId) { MutableLiveData(emptyList()) }

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        if (activeShow.value != null) return@withContext

        val showId = DEFAULT_SHOW_ID
        val seedShow = Show(
            showId = showId,
            title = "Veera Kattabomman Nataka",
            genre = "Historical Drama",
            duration = "2h 15m",
            startTime = "Tonight 8:00 PM",
            posterUri = "",
            description = "A bold and theatrical village performance.",
            isActive = true,
            createdAt = System.currentTimeMillis()
        )
        activeShow.postValue(seedShow)
        allShows.postValue(listOf(seedShow))

        castByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.postValue(
            listOf(
                CastMember(
                    castId = "cast_lead",
                    showId = showId,
                    role = "Lead Actor",
                    name = "Ravi Master",
                    photoUri = "",
                    bio = "Known for powerful stage presence."
                ),
                CastMember(
                    castId = "cast_comedian",
                    showId = showId,
                    role = "Comedian",
                    name = "Muthu Kumar",
                    photoUri = "",
                    bio = "Brings crowd laughter every night."
                ),
                CastMember(
                    castId = "cast_singer",
                    showId = showId,
                    role = "Singer",
                    name = "Kalaimani",
                    photoUri = "",
                    bio = "Folk singer with traditional tunes."
                )
            )
        )

        val seats = buildSeatMap(showId)
        seatsByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.postValue(seats)
    }

    suspend fun addShow(
        title: String,
        genre: String,
        duration: String,
        startTime: String,
        description: String
    ) = withContext(Dispatchers.IO) {
        val showId = "show_${System.currentTimeMillis()}"
        val show = Show(
            showId = showId,
            title = title,
            genre = genre,
            duration = duration,
            startTime = startTime,
            posterUri = "",
            description = description,
            isActive = true,
            createdAt = System.currentTimeMillis()
        )

        val updatedShows = allShows.value.orEmpty().map { it.copy(isActive = false) } + show
        allShows.postValue(updatedShows.sortedByDescending { it.createdAt })
        activeShow.postValue(show)

        castByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.postValue(emptyList())
        seatsByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.postValue(buildSeatMap(showId))
        messagesByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.postValue(emptyList())
    }

    private fun buildSeatMap(showId: String): List<Seat> {
        return buildList {
            listOf("A", "B", "C", "D").forEach { row ->
                for (num in 1..24) {
                    add(
                        Seat(
                            seatId = "${showId}_${row}_$num",
                            showId = showId,
                            rowLabel = row,
                            seatNumber = num,
                            isReserved = false
                        )
                    )
                }
            }
        }
    }

    suspend fun reserveSeat(seat: Seat) = withContext(Dispatchers.IO) {
        val liveData = seatsByShow.getOrPut(seat.showId) { MutableLiveData(emptyList()) }
        val updated = liveData.value.orEmpty().map {
            if (it.seatId == seat.seatId) it.copy(isReserved = true) else it
        }
        liveData.postValue(updated)
    }

    suspend fun resetSeats(showId: String) = withContext(Dispatchers.IO) {
        val liveData = seatsByShow.getOrPut(showId) { MutableLiveData(emptyList()) }
        liveData.postValue(liveData.value.orEmpty().map { it.copy(isReserved = false) })
    }

    suspend fun postFanMessage(showId: String, text: String, tag: String = "Audience") = withContext(Dispatchers.IO) {
        val current = messagesByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.value.orEmpty()
        messagesByShow.getOrPut(showId) { MutableLiveData(emptyList()) }.postValue(
            listOf(
            FanWallMessage(
                messageId = "msg_${System.currentTimeMillis()}",
                showId = showId,
                message = text,
                performerTag = tag,
                timestamp = System.currentTimeMillis()
            )
            ) + current
        )
    }

    companion object {
        const val DEFAULT_SHOW_ID = "show_tonight"

        @Volatile
        private var INSTANCE: AppRepository? = null

        fun getInstance(context: Context): AppRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
