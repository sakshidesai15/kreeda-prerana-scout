package com.example.kreedaprerana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.kreedaprerana.data.AppDatabase
import com.example.kreedaprerana.data.FirestoreSyncManager
import com.example.kreedaprerana.repository.AthleteRepository
import com.example.kreedaprerana.ui.AppNavigation
import com.example.kreedaprerana.ui.theme.KreedaPreranaScoutTheme
import com.example.kreedaprerana.viewmodel.AthleteViewModel
import com.example.kreedaprerana.viewmodel.AthleteViewModelFactory
import com.example.kreedaprerana.viewmodel.AuthState
import com.example.kreedaprerana.viewmodel.AuthViewModel
import com.example.kreedaprerana.viewmodel.ChatViewModel
import com.example.kreedaprerana.viewmodel.StopwatchViewModel
import com.example.kreedaprerana.viewmodel.TalentPredictionViewModel
import com.example.kreedaprerana.viewmodel.TalentPredictionViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Manual dependency injection
        val database = AppDatabase.getDatabase(this)
        val syncManager = FirestoreSyncManager(database.athleteDao(), database.trialDao())
        val repository = AthleteRepository(database.athleteDao(), database.trialDao(), syncManager)
        
        val factory = AthleteViewModelFactory(repository)
        val athleteViewModel = ViewModelProvider(this, factory)[AthleteViewModel::class.java]
        val stopwatchViewModel = ViewModelProvider(this)[StopwatchViewModel::class.java]
        val authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        
        val chatViewModel = ViewModelProvider(this)[ChatViewModel::class.java]
        val talentPredictionFactory = TalentPredictionViewModelFactory(repository)
        val talentPredictionViewModel = ViewModelProvider(this, talentPredictionFactory)[TalentPredictionViewModel::class.java]

        setContent {
            KreedaPreranaScoutTheme {
                val navController = rememberNavController()
                
                // Trigger sync when authenticated
                val authState by authViewModel.authState.collectAsState()
                LaunchedEffect(authState) {
                    if (authState is AuthState.Authenticated) {
                        syncManager.startSync()
                    }
                }

                AppNavigation(
                    navController = navController,
                    athleteViewModel = athleteViewModel,
                    stopwatchViewModel = stopwatchViewModel,
                    authViewModel = authViewModel,
                    talentPredictionViewModel = talentPredictionViewModel
                )
            }
        }
    }
}
