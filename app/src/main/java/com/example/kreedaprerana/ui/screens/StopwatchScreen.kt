package com.example.kreedaprerana.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kreedaprerana.utils.BadgeUtils
import com.example.kreedaprerana.viewmodel.AthleteViewModel
import com.example.kreedaprerana.viewmodel.StopwatchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    initialAthleteId: Int?,
    stopwatchViewModel: StopwatchViewModel,
    athleteViewModel: AthleteViewModel,
    onNavigateBack: () -> Unit,
    onTrialSaved: (Int) -> Unit
) {
    val elapsedTime by stopwatchViewModel.elapsedTime.collectAsState()
    val isRunning by stopwatchViewModel.isRunning.collectAsState()
    
    // Format to MM:SS.d
    val minutes = (elapsedTime / 60000).toInt()
    val seconds = ((elapsedTime % 60000) / 1000).toInt()
    val deciseconds = ((elapsedTime % 1000) / 100).toInt()
    val formattedTime = String.format("%02d:%02d.%d", minutes, seconds, deciseconds)

    var showSaveDialog by remember { mutableStateOf(false) }

    val bgColor = Color(0xFF0F172A)
    val boxBgColor = Color(0xFF333E50)
    val orangeColor = Color(0xFFFF8A00)
    val lightBlueColor = Color(0xFF29B6F6)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stopwatch", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Timer Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(boxBgColor)
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formattedTime,
                    fontSize = 72.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = orangeColor,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Start / Reset Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (isRunning) stopwatchViewModel.stop() else stopwatchViewModel.start()
                    },
                    modifier = Modifier
                        .width(140.dp)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
                ) {
                    Text(if (isRunning) "Stop" else "Start", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = { stopwatchViewModel.reset() },
                    modifier = Modifier
                        .width(140.dp)
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = lightBlueColor)
                ) {
                    Text("Reset", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Save Trial Button
            Button(
                onClick = { showSaveDialog = true },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp),
                shape = CircleShape,
                enabled = !isRunning && elapsedTime > 0,
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
            ) {
                Text("Save Trial Result", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Save Dialog
        if (showSaveDialog) {
            var eventType by remember { mutableStateOf("100m Sprint") }
            val resultInSeconds = elapsedTime / 1000f
            val badge = BadgeUtils.getBadge(eventType, resultInSeconds)

            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text("Save Result") },
                text = {
                    Column {
                        Text("Time: ${String.format("%.2f", resultInSeconds)}s")
                        Text("Earned Badge: ${badge.name}", color = badge.color, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = eventType,
                            onValueChange = { eventType = it },
                            label = { Text("Event Type") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        // Ensure we have an athlete ID to save to
                        val targetAthleteId = initialAthleteId ?: 1 // Default fallback
                        athleteViewModel.addTrial(targetAthleteId, eventType, resultInSeconds)
                        stopwatchViewModel.reset()
                        showSaveDialog = false
                        onTrialSaved(targetAthleteId)
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}
