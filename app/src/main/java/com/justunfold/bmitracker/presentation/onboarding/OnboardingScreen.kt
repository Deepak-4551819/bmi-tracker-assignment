package com.justunfold.bmitracker.presentation.onboarding

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.justunfold.bmitracker.utils.Gender
import com.justunfold.bmitracker.utils.HeightUnit
import com.justunfold.bmitracker.utils.WeightUnit
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    var feetInput by remember { mutableStateOf("5") }
    var inchesInput by remember { mutableStateOf("9") }

    LaunchedEffect(state.isSavedSuccessfully, state.errorMessage) {
        if (state.isSavedSuccessfully) {
            Toast.makeText(context, "Profile Created Successfully!", Toast.LENGTH_SHORT).show()
            onOnboardingComplete()
        }
        state.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Personal Details",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "Set up your body profile to calculate accurate BMI",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Full Name Field
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Weight Section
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

        Spacer(modifier = Modifier.height(16.dp))

        // Height Unit Segmented Button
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

        // Height Dynamic Inputs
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

        // Gender Selection
        Text(text = "Gender", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Gender.entries.forEach { gender ->
                FilterChip(
                    selected = state.gender == gender,
                    onClick = { viewModel.onGenderSelect(gender) },
                    label = { Text(gender.name) },
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Birth Date Button
        val dateText = state.birthDateInMillis?.let {
            SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(it))
        } ?: "Select Date of Birth"

        OutlinedButton(
            onClick = { showDatePicker = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(text = dateText, fontSize = 15.sp, color = Color.DarkGray)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Submit Button
        Button(
            onClick = viewModel::submitOnboarding,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26C6DA)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Calculate BMI & Continue", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.onBirthDateSelect(it) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}