package com.example.kreedaprerana.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kreedaprerana.viewmodel.AthleteViewModel

@Composable
fun DashboardScreen(
    athleteViewModel: AthleteViewModel,
    onNavigateToStopwatch: () -> Unit,
    onNavigateToBatchEntry: () -> Unit,
    onNavigateToAddAthlete: () -> Unit,
    onNavigateToAthletes: () -> Unit,
    onNavigateToPredictor: () -> Unit
) {
    val athletes by athleteViewModel.allAthletes.collectAsState(initial = emptyList())
    val totalSports = athletes.map { it.sport }.distinct().size
    val totalAthletes = athletes.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Kreeda Prerana",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Digital Scout • Grassroots Talent Tracker",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Athletes Widget (Cyan)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF4DD0E1))
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = "Athletes",
                        tint = Color.Black,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text(
                            text = totalAthletes.toString(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(text = "Athletes", color = Color.Black, fontSize = 14.sp)
                    }
                }

                // Sports Widget (Orange)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFB74D))
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsBasketball,
                        contentDescription = "Sports",
                        tint = Color.Black,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text(
                            text = totalSports.toString(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(text = "Sports", color = Color.Black, fontSize = 14.sp)
                    }
                }
            }
        }

        item {
            Text(
                text = "Quick Actions",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard(
                    icon = Icons.Default.Timer,
                    iconTint = Color(0xFF4DD0E1),
                    title = "Start Trial",
                    subtitle = "Stopwatch & distance logger for sprints, jumps",
                    onClick = onNavigateToStopwatch
                )
                ActionCard(
                    icon = Icons.Default.Groups,
                    iconTint = Color(0xFFFFB74D),
                    title = "Batch Entry",
                    subtitle = "Input data for an entire class of 30 students",
                    onClick = onNavigateToBatchEntry
                )
                ActionCard(
                    icon = Icons.Default.Add,
                    iconTint = Color(0xFF9575CD),
                    title = "Add Athlete",
                    subtitle = "Register a new student athlete profile",
                    onClick = onNavigateToAddAthlete
                )
                ActionCard(
                    icon = Icons.Default.PersonSearch,
                    iconTint = Color(0xFF81C784),
                    title = "View Athletes",
                    subtitle = "Browse, search & manage athlete profiles",
                    onClick = onNavigateToAthletes
                )
                ActionCard(
                    icon = Icons.Default.Insights,
                    iconTint = Color(0xFFE57373),
                    title = "Predict Talent",
                    subtitle = "Run AI analysis on historical trial records",
                    onClick = onNavigateToPredictor
                )
            }
        }
    }
}

@Composable
fun ActionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconTint)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
