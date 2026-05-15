package com.example.kreedaprerana.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrial(trial: Trial)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrials(trials: List<Trial>)

    @Query("SELECT * FROM trials WHERE athleteId = :athleteId ORDER BY date DESC")
    fun getTrialsForAthlete(athleteId: Int): Flow<List<Trial>>

    @Query("""
        SELECT a.name, a.school, MIN(t.result) as bestResult
        FROM trials t
        INNER JOIN athletes a ON t.athleteId = a.id
        WHERE t.eventType = :eventType
        GROUP BY t.athleteId
        ORDER BY bestResult ASC
    """)
    fun getLeaderboard(eventType: String): Flow<List<LeaderboardEntry>>
}

data class LeaderboardEntry(
    val name: String,
    val school: String,
    val bestResult: Float
)
