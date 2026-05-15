package com.example.kreedaprerana.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirestoreSyncManager(
    private val athleteDao: AthleteDao,
    private val trialDao: TrialDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val syncScope = CoroutineScope(Dispatchers.IO)

    fun startSync() {
        val userId = auth.currentUser?.uid ?: return
        
        syncScope.launch {
            athleteDao.getAllAthletes().collect { localAthletes ->
                pushAthletesToFirestore(userId, localAthletes)
            }
        }

        pullFromFirestore(userId)
    }

    private suspend fun pushAthletesToFirestore(userId: String, athletes: List<Athlete>) {
        val athletesCollection = firestore.collection("users").document(userId).collection("athletes")
        
        for (athlete in athletes) {
            val docId = athlete.remoteId ?: athletesCollection.document().id
            
            val athleteMap = mapOf(
                "name" to athlete.name,
                "age" to athlete.age,
                "sport" to athlete.sport,
                "school" to athlete.school,
                "gender" to athlete.gender,
                "lastModified" to athlete.lastModified
            )
            
            try {
                athletesCollection.document(docId).set(athleteMap, SetOptions.merge()).await()
                
                if (athlete.remoteId == null) {
                    athleteDao.insertAthlete(athlete.copy(remoteId = docId))
                }
            } catch (e: Exception) {
                Log.e("FirestoreSync", "Error syncing athlete", e)
            }
        }
    }

    suspend fun pushTrialToFirestore(userId: String, trial: Trial) {
        val trialsCollection = firestore.collection("users").document(userId).collection("trials")
        val docId = trial.remoteId ?: trialsCollection.document().id
        
        val trialMap = mapOf(
            "athleteId" to trial.athleteId,
            "eventType" to trial.eventType,
            "result" to trial.result,
            "date" to trial.date,
            "lastModified" to trial.lastModified
        )
        
        try {
            trialsCollection.document(docId).set(trialMap, SetOptions.merge()).await()
            if (trial.remoteId == null) {
                trialDao.insertTrial(trial.copy(remoteId = docId))
            }
        } catch (e: Exception) {
            Log.e("FirestoreSync", "Error syncing trial", e)
        }
    }

    private fun pullFromFirestore(userId: String) {
        firestore.collection("users").document(userId).collection("athletes")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.w("FirestoreSync", "Listen failed.", e)
                    return@addSnapshotListener
                }

                syncScope.launch {
                    val localAthletes = athleteDao.getAllAthletes().first()
                    
                    snapshot?.documents?.forEach { doc ->
                        val remoteId = doc.id
                        val name = doc.getString("name") ?: ""
                        val age = doc.getLong("age")?.toInt() ?: 0
                        val sport = doc.getString("sport") ?: ""
                        val school = doc.getString("school") ?: ""
                        val gender = doc.getString("gender") ?: "Not Specified"
                        val remoteModified = doc.getLong("lastModified") ?: 0L

                        val localAthlete = localAthletes.find { it.remoteId == remoteId }

                        if (localAthlete == null) {
                            athleteDao.insertAthlete(
                                Athlete(
                                    name = name, age = age, sport = sport, school = school, gender = gender,
                                    remoteId = remoteId, lastModified = remoteModified
                                )
                            )
                        } else if (remoteModified > localAthlete.lastModified) {
                            athleteDao.insertAthlete(
                                localAthlete.copy(
                                    name = name, age = age, sport = sport, school = school, gender = gender,
                                    lastModified = remoteModified
                                )
                            )
                        }
                    }
                }
            }
    }
}
