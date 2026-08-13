package com.justunfold.bmitracker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.justunfold.bmitracker.presentation.history.HistoryScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HistoryScreen(
                onNavigateBack = {
                    Toast.makeText(this, "Navigating back to Dashboard", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}