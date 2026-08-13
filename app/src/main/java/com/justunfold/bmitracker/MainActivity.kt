package com.justunfold.bmitracker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.justunfold.bmitracker.presentation.onboarding.OnboardingScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OnboardingScreen(
                onOnboardingComplete = {
                    Toast.makeText(this, "Onboarding Form Passed!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}