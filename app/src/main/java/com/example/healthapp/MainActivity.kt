package com.example.healthapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.healthapp.ui.navigation.AppNavigation
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.HealthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)[HealthViewModel::class.java]
        viewModel.seedDataIfEmpty()

        setContent {
            HealthAppTheme {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}