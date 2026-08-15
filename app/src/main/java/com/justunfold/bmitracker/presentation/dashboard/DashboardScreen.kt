package com.justunfold.bmitracker.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.justunfold.bmitracker.domain.model.UserProfile
import com.justunfold.bmitracker.presentation.dashboard.components.BmiArcGauge
import com.justunfold.bmitracker.ui.theme.*
import com.justunfold.bmitracker.utils.UnitConverter
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("FitMetrics Dashboard", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = (uiState as? DashboardUiState.Success)?.activeProfile?.name ?: "Personal Health",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToProfiles) {
                        Icon(Icons.Outlined.Group, contentDescription = "Family Profiles")
                    }
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Outlined.ShowChart, contentDescription = "History Chart")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is DashboardUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is DashboardUiState.Empty -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No Profile Found. Please complete onboarding.", style = MaterialTheme.typography.bodyLarge)
                }
            }
            is DashboardUiState.Success -> {
                DashboardContent(
                    profile = state.activeProfile,
                    paddingValues = innerPadding,
                    onUpdateWeightClick = onNavigateToSettings
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    profile: UserProfile,
    paddingValues: PaddingValues,
    onUpdateWeightClick: () -> Unit
) {
    val bmiCategory = UnitConverter.getBmiCategory(profile.currentBmi)
    val healthyRange = UnitConverter.getHealthyWeightRangeKg(profile.heightCm)
    val heightMeters = profile.heightCm / 100.0
    val idealWeightKg = (21.7 * heightMeters * heightMeters)
    val weightDiffKg = profile.currentWeightKg - idealWeightKg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Arc Gauge Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BmiArcGauge(
                    bmiValue = profile.currentBmi,
                    categoryName = bmiCategory.title,
                    categoryColor = bmiCategory.color
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = bmiCategory.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Metrics 2x2 Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardMetricCard(
                title = "Healthy Range",
                value = "${healthyRange.first} - ${healthyRange.second} kg",
                icon = Icons.Outlined.HealthAndSafety,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            DashboardMetricCard(
                title = if (weightDiffKg >= 0) "Weight to Lose" else "Weight to Gain",
                value = "${String.format("%.1f", kotlin.math.abs(weightDiffKg))} kg",
                icon = if (weightDiffKg >= 0) Icons.Outlined.TrendingDown else Icons.Outlined.TrendingUp,
                tint = if (kotlin.math.abs(weightDiffKg) < 2.0) BmiNormal else BmiOverweight,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardMetricCard(
                title = "Height",
                value = "${profile.heightCm.toInt()} cm",
                icon = Icons.Outlined.Height,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            DashboardMetricCard(
                title = "Current Weight",
                value = "${profile.currentWeightKg} kg",
                icon = Icons.Outlined.MonitorWeight,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Complete WHO Classification Table
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "WHO BMI Classification Table",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                WhoCategoryRow("Very severely underweight", "< 16.0", BmiVerySeverelyUnderweight, profile.currentBmi < 16.0)
                WhoCategoryRow("Severely underweight", "16.0 – 16.9", BmiSeverelyUnderweight, profile.currentBmi in 16.0..16.9)
                WhoCategoryRow("Underweight", "17.0 – 18.4", BmiUnderweight, profile.currentBmi in 17.0..18.4)
                WhoCategoryRow("Normal weight", "18.5 – 24.9", BmiNormal, profile.currentBmi in 18.5..24.9)
                WhoCategoryRow("Overweight", "25.0 – 29.9", BmiOverweight, profile.currentBmi in 25.0..29.9)
                WhoCategoryRow("Obese Class I", "30.0 – 34.9", BmiObeseI, profile.currentBmi in 30.0..34.9)
                WhoCategoryRow("Obese Class II", "35.0 – 39.9", BmiObeseII, profile.currentBmi in 35.0..39.9)
                WhoCategoryRow("Obese Class III", "≥ 40.0", BmiObeseIII, profile.currentBmi >= 40.0)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Update Action Button
        Button(
            onClick = onUpdateWeightClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Update Weight & Measurements", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DashboardMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WhoCategoryRow(
    category: String,
    range: String,
    indicatorColor: Color,
    isActive: Boolean
) {
    Surface(
        color = if (isActive) indicatorColor.copy(alpha = 0.15f) else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = category,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = range,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
            )
        }
    }
}
