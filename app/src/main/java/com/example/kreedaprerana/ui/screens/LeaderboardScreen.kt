package com.example.kreedaprerana.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kreedaprerana.ui.components.GlassCard
import com.example.kreedaprerana.utils.BadgeUtils
import com.example.kreedaprerana.viewmodel.AthleteViewModel

@Composable
fun LeaderboardScreen(viewModel: AthleteViewModel) {
    var selectedEvent by remember { mutableStateOf("100m Sprint") }
    
    // In a real app we'd fetch the leaderboard dynamically based on the event
    val leaderboard by viewModel.getLeaderboard(selectedEvent).collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Leaderboard",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Event Selector could go here
        OutlinedTextField(
            value = selectedEvent,
            onValueChange = { selectedEvent = it },
            label = { Text("Event Type") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        if (leaderboard.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No data available for this event.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(leaderboard) { index, entry ->
                    val badge = BadgeUtils.getBadge(selectedEvent, entry.bestResult)
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                                Column {
                                    Text(text = entry.name, fontWeight = FontWeight.Bold)
                                    Text(text = entry.school, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = String.format("%.2fs", entry.bestResult),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = badge.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badge.color
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
