package com.justunfold.bmitracker.presentation.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justunfold.bmitracker.domain.model.WeightHistoryPoint
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("7-Day Weight History", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                HistoryUiState.Loading -> CircularProgressIndicator()
                HistoryUiState.Empty -> {
                    Text("No weight history recorded yet.", color = Color.Gray)
                }
                is HistoryUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Summary Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatCard(
                                title = "Current Weight",
                                value = "${state.currentWeightKg} kg",
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            StatCard(
                                title = "7-Day Change",
                                value = "${if (state.weightChangeKg >= 0) "+" else ""}${state.weightChangeKg} kg",
                                valueColor = if (state.weightChangeKg <= 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Custom Smooth Line Chart Card
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Weight Progression (kg)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                WeightLineChart(
                                    points = state.historyPoints,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            "Log Entries",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Log List View
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.historyPoints.reversed()) { point ->
                                LogHistoryItem(point)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeightLineChart(points: List<WeightHistoryPoint>, modifier: Modifier = Modifier) {
    if (points.isEmpty()) return

    val minWeight = points.minOf { it.weightKg } - 2.0
    val maxWeight = points.maxOf { it.weightKg } + 2.0
    val lineColor = Color(0xFF26C6DA)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val stepX = width / (points.size.coerceAtLeast(2) - 1)

        val coordinates = points.mapIndexed { index, point ->
            val x = index * stepX
            val y = height - ((point.weightKg - minWeight) / (maxWeight - minWeight) * height).toFloat()
            Offset(x, y)
        }

        // Draw Line Path
        val path = Path().apply {
            coordinates.forEachIndexed { i, offset ->
                if (i == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
            }
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        // Draw Data Points
        coordinates.forEach { offset ->
            drawCircle(color = Color.White, radius = 10f, center = offset)
            drawCircle(color = lineColor, radius = 6f, center = offset)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, valueColor: Color = Color.Black, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F3F5))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}

@Composable
fun LogHistoryItem(point: WeightHistoryPoint) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(point.formattedDate, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("BMI: ${point.bmiValue}", fontSize = 13.sp, color = Color.Gray)
            }
            Text("${point.weightKg} kg", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF26C6DA))
        }
    }
}