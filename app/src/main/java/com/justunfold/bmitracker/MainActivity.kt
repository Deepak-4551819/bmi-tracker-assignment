package com.justunfold.bmitracker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.justunfold.bmitracker.presentation.dashboard.DashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DashboardScreen(
                onNavigateToSettings = {
                    Toast.makeText(this, "Settings Tapped", Toast.LENGTH_SHORT).show()
                },
                onNavigateToHistory = {
                    Toast.makeText(this, "History Graph Tapped", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}