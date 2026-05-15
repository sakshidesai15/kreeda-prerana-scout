package com.example.kreedaprerana.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AthleteDao {
    @Query("SELECT * FROM athletes ORDER BY name ASC")
    fun getAllAthletes(): Flow<List<Athlete>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAthlete(athlete: Athlete): Long

    @Delete
    suspend fun deleteAthlete(athlete: Athlete)
    
    @Query("SELECT * FROM athletes WHERE name LIKE '%' || :query || '%'")
    fun searchAthletes(query: String): Flow<List<Athlete>>
}
