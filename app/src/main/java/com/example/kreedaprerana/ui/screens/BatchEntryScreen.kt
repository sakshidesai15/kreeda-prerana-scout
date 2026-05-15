package com.example.kreedaprerana.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kreedaprerana.data.Athlete
import com.example.kreedaprerana.data.Trial
import com.example.kreedaprerana.ui.components.GlassCard
import com.example.kreedaprerana.viewmodel.AthleteViewModel

@Composable
fun BatchEntryScreen(viewModel: AthleteViewModel) {
    val athletes by viewModel.allAthletes.collectAsState()
    var eventType by remember { mutableStateOf("100m Sprint") }
    
    // Store results in a mutable map keyed by Athlete ID
    val resultsMap = remember { mutableStateMapOf<Int, String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Batch Entry (30 max)",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = eventType,
            onValueChange = { eventType = it },
            label = { Text("Event Type") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        if (athletes.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No athletes available for batch entry.")
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(athletes.take(30)) { index, athlete ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "${index + 1}. ${athlete.name}", modifier = Modifier.weight(1f))
                            OutlinedTextField(
                                value = resultsMap[athlete.id] ?: "",
                                onValueChange = { resultsMap[athlete.id] = it },
                                label = { Text("Result (s)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(120.dp)
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                val trials = resultsMap.mapNotNull { (athleteId, resultStr) ->
                    val result = resultStr.toFloatOrNull()
                    if (result != null && result > 0) {
                        Trial(athleteId = athleteId, eventType = eventType, result = result)
                    } else null
                }
                if (trials.isNotEmpty()) {
                    viewModel.addBatchTrials(trials)
                    resultsMap.clear()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            enabled = resultsMap.isNotEmpty()
        ) {
            Text("Save Batch Results")
        }
    }
}
