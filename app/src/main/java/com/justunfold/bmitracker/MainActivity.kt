package com.justunfold.bmitracker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.justunfold.bmitracker.presentation.auth.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoginScreen(
                onLoginSuccess = {
                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}