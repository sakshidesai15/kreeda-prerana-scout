package com.example.kreedaprerana.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.kreedaprerana.data.Athlete
import com.example.kreedaprerana.viewmodel.AthleteViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphScreen(athleteId: Int, viewModel: AthleteViewModel, onNavigateBack: () -> Unit) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    val athlete = athletes.find { it.id == athleteId }
    
    val allTrials by viewModel.getTrialsForAthlete(athleteId).collectAsState(initial = emptyList())
    
    val events = allTrials.map { it.eventType }.distinct().ifEmpty { listOf("100m Sprint") }
    var selectedEvent by remember { mutableStateOf(events.firstOrNull() ?: "100m Sprint") }
    
    // Update selected event if trials change and current is not in list
    LaunchedEffect(events) {
        if (selectedEvent !in events && events.isNotEmpty()) {
            selectedEvent = events.first()
        }
    }
    
    var eventDropdownExpanded by remember { mutableStateOf(false) }

    val trialsForEvent = remember(allTrials, selectedEvent) {
        allTrials.filter { it.eventType == selectedEvent }.sortedBy { it.date }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(athlete?.name ?: "Talent Curve") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                
                // Athlete Info Card (Cyan)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF4DD0E1).copy(alpha = 0.8f))
                        .padding(24.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = athlete?.name?.firstOrNull()?.uppercase() ?: "T",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF006064)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = athlete?.name ?: "test",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF006064)
                            )
                            Text(
                                text = "${athlete?.sport ?: "running"} • Age: ${athlete?.age ?: 20} • ${athlete?.gender ?: "male"}",
                                fontSize = 14.sp,
                                color = Color(0xFF006064).copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            item {
                // Talent Curve Header & Dropdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("Talent Curve", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Event for graph", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    
                    ExposedDropdownMenuBox(
                        expanded = eventDropdownExpanded,
                        onExpandedChange = { eventDropdownExpanded = it },
                        modifier = Modifier.width(160.dp)
                    ) {
                        OutlinedTextField(
                            value = selectedEvent,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = eventDropdownExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = eventDropdownExpanded,
                            onDismissRequest = { eventDropdownExpanded = false }
                        ) {
                            events.forEach { event ->
                                DropdownMenuItem(
                                    text = { Text(event) },
                                    onClick = {
                                        selectedEvent = event
                                        eventDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                // The Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(16.dp)
                ) {
                    if (trialsForEvent.isEmpty()) {
                        Text("No data to plot.", modifier = Modifier.align(Alignment.Center))
                    } else {
                        val primaryColor = android.graphics.Color.parseColor("#4DD0E1")
                        
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                LineChart(ctx).apply {
                                    description.isEnabled = false
                                    setTouchEnabled(false) // Disabled to prevent scroll conflict
                                    isDragEnabled = false
                                    setScaleEnabled(false)
                                    setPinchZoom(false)
                                    
                                    xAxis.position = XAxis.XAxisPosition.BOTTOM
                                    xAxis.setDrawGridLines(false)
                                    xAxis.textColor = android.graphics.Color.WHITE
                                    xAxis.valueFormatter = object : ValueFormatter() {
                                        private val format = SimpleDateFormat("MM/dd", Locale.getDefault())
                                        override fun getFormattedValue(value: Float): String {
                                            val index = value.toInt()
                                            return if (index in trialsForEvent.indices) {
                                                format.format(Date(trialsForEvent[index].date))
                                            } else ""
                                        }
                                    }
                                    
                                    axisLeft.textColor = android.graphics.Color.WHITE
                                    axisRight.isEnabled = false
                                    legend.isEnabled = false
                                }
                            },
                            update = { chart ->
                                val currentHash = trialsForEvent.hashCode()
                                if (chart.tag != currentHash) {
                                    chart.tag = currentHash
                                    if (trialsForEvent.isNotEmpty()) {
                                        val entries = trialsForEvent.mapIndexed { index, trial ->
                                            Entry(index.toFloat(), trial.result)
                                        }
                                        
                                        val dataSet = LineDataSet(entries, "Result (s)").apply {
                                            color = primaryColor
                                            setCircleColor(primaryColor)
                                            lineWidth = 3f
                                            circleRadius = 5f
                                            setDrawCircleHole(false)
                                            valueTextSize = 10f
                                            valueTextColor = android.graphics.Color.WHITE
                                            mode = LineDataSet.Mode.CUBIC_BEZIER // Smooth curve
                                        }
                                        
                                        chart.data = LineData(dataSet)
                                        chart.invalidate()
                                    } else {
                                        chart.clear()
                                    }
                                }
                            }
                        )
                    }
                }
            }

            item {
                Text("Milestone Badges", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Mock badges based on image
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE57373))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Top 10 National Prospect", color = Color.White, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF81C784))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Long Jump District Ready", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            item {
                Text("Performance History", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            items(trialsForEvent.reversed()) { trial ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(trial.date)))
                        Text("${String.format("%.2f", trial.result)}s", fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
