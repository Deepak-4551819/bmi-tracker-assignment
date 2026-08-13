package com.justunfold.bmitracker.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justunfold.bmitracker.utils.HeightUnit
import com.justunfold.bmitracker.utils.WeightUnit
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isSaved, state.errorMessage) {
        if (state.isSaved) {
            Toast.makeText(context, "Profile updated & BMI recalculated!", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
        state.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Update Body Measurements",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Height Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.heightInput,
                    onValueChange = viewModel::onHeightChange,
                    label = { Text("Height") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = state.heightUnit == HeightUnit.CM,
                        onClick = { viewModel.onHeightUnitToggle(HeightUnit.CM) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("CM") }

                    SegmentedButton(
                        selected = state.heightUnit == HeightUnit.INCHES,
                        onClick = { viewModel.onHeightUnitToggle(HeightUnit.INCHES) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("INCHES") }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weight Field
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.weightInput,
                    onValueChange = viewModel::onWeightChange,
                    label = { Text("Weight") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = state.weightUnit == WeightUnit.KGS,
                        onClick = { viewModel.onWeightUnitToggle(WeightUnit.KGS) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("KGS") }

                    SegmentedButton(
                        selected = state.weightUnit == WeightUnit.LBS,
                        onClick = { viewModel.onWeightUnitToggle(WeightUnit.LBS) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("LBS") }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Save Button
            Button(
                onClick = viewModel::updateProfile,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26C6DA)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Changes & Recalculate", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}