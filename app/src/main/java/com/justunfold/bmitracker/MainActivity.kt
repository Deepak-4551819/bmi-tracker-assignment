package com.justunfold.bmitracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.firebase.auth.FirebaseAuth
import com.justunfold.bmitracker.presentation.navigation.BmiNav3Host
import com.justunfold.bmitracker.presentation.navigation.Screen
import com.justunfold.bmitracker.presentation.navigation.rememberNav3Controller

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auth State Persistence Check (Bonus Requirement)
        val currentUser = FirebaseAuth.getInstance().currentUser
        val initialScreen = if (currentUser != null) {
            Screen.Dashboard
        } else {
            Screen.Login
        }

        setContent {
            val navController = rememberNav3Controller(initialScreen = initialScreen)
            BmiNav3Host(navController = navController)
        }
    }
}