package com.example.kreedaprerana.repository

import com.example.kreedaprerana.data.Athlete
import com.example.kreedaprerana.data.AthleteDao
import com.example.kreedaprerana.data.FirestoreSyncManager
import com.example.kreedaprerana.data.LeaderboardEntry
import com.example.kreedaprerana.data.Trial
import com.example.kreedaprerana.data.TrialDao
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow

class AthleteRepository(
    private val athleteDao: AthleteDao,
    private val trialDao: TrialDao,
    private val syncManager: FirestoreSyncManager
) {
    val allAthletes: Flow<List<Athlete>> = athleteDao.getAllAthletes()
    private val auth = FirebaseAuth.getInstance()

    suspend fun addAthlete(athlete: Athlete): Long {
        return athleteDao.insertAthlete(athlete)
    }

    suspend fun deleteAthlete(athlete: Athlete) {
        athleteDao.deleteAthlete(athlete)
    }

    fun searchAthletes(query: String): Flow<List<Athlete>> {
        return athleteDao.searchAthletes(query)
    }

    suspend fun addTrial(trial: Trial) {
        trialDao.insertTrial(trial)
        val userId = auth.currentUser?.uid
        if (userId != null) {
            syncManager.pushTrialToFirestore(userId, trial)
        }
    }

    suspend fun addBatchTrials(trials: List<Trial>) {
        trialDao.insertTrials(trials)
        val userId = auth.currentUser?.uid
        if (userId != null) {
            trials.forEach { trial ->
                syncManager.pushTrialToFirestore(userId, trial)
            }
        }
    }

    fun getTrialsForAthlete(athleteId: Int): Flow<List<Trial>> {
        return trialDao.getTrialsForAthlete(athleteId)
    }

    fun getLeaderboard(eventType: String): Flow<List<LeaderboardEntry>> {
        return trialDao.getLeaderboard(eventType)
    }
}
