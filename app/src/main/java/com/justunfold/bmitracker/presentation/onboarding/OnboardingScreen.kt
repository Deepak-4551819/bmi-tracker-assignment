package com.justunfold.bmitracker.presentation.onboarding

import android.widget.Toast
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

    LaunchedEffect(state.isSavedSuccessfully, state.errorMessage) {
        if (state.isSavedSuccessfully) {
            Toast.makeText(context, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show()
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
        Text(
            text = "Enter Your Details",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Name Field
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Weight Section with Unit Toggle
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

        Spacer(modifier = Modifier.height(16.dp))

        // Height Section with Unit Toggle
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

        Spacer(modifier = Modifier.height(20.dp))

        // Gender Selector
        Text(text = "Gender", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Gender.entries.forEach { gender ->
                FilterChip(
                    selected = state.gender == gender,
                    onClick = { viewModel.onGenderSelect(gender) },
                    label = { Text(gender.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Birth Date Selector
        val dateText = state.birthDateInMillis?.let {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it))
        } ?: "Select Date of Birth"

        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = dateText)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Submit Button
        Button(
            onClick = viewModel::submitOnboarding,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26C6DA))
        ) {
            Text("Calculate BMI & Continue", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }

    // Material 3 DatePickerDialog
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