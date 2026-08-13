package com.justunfold.bmitracker.presentation.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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

    var feetInput by remember { mutableStateOf("5") }
    var inchesInput by remember { mutableStateOf(if (state.heightInput.toDoubleOrNull() != null) state.heightInput else "9") }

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

            // Height Unit Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Height Unit:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = state.heightUnit == HeightUnit.CM,
                        onClick = { viewModel.onHeightUnitToggle(HeightUnit.CM) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("CM") }

                    SegmentedButton(
                        selected = state.heightUnit == HeightUnit.FT_IN,
                        onClick = { viewModel.onHeightUnitToggle(HeightUnit.FT_IN) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("FT / IN") }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Height Input Fields
            AnimatedVisibility(visible = state.heightUnit == HeightUnit.CM) {
                OutlinedTextField(
                    value = state.heightInput,
                    onValueChange = viewModel::onHeightChange,
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            AnimatedVisibility(visible = state.heightUnit == HeightUnit.FT_IN) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = feetInput,
                        onValueChange = {
                            feetInput = it
                            val feet = it.toIntOrNull() ?: 0
                            val inches = inchesInput.toDoubleOrNull() ?: 0.0
                            viewModel.onHeightChange("${(feet * 12) + inches}")
                        },
                        label = { Text("Feet") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedTextField(
                        value = inchesInput,
                        onValueChange = {
                            inchesInput = it
                            val feet = feetInput.toIntOrNull() ?: 0
                            val inches = it.toDoubleOrNull() ?: 0.0
                            viewModel.onHeightChange("${(feet * 12) + inches}")
                        },
                        label = { Text("Inches") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Weight Field & Unit Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.weightInput,
                    onValueChange = viewModel::onWeightChange,
                    label = { Text(if (state.weightUnit == WeightUnit.KGS) "Weight (kg)" else "Weight (lbs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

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
                    .height(52.dp)
            ) {
                Text("Save Changes & Recalculate", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}