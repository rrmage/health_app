package com.healthmonitor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.healthmonitor.data.model.WeightMeasurement
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWeightScreen(
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    database: com.healthmonitor.data.local.AppDatabase
) {
    var weightKg by remember { mutableStateOf("") }
    var heightCm by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weight") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = weightKg,
                onValueChange = { weightKg = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Weight, kg") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = heightCm,
                onValueChange = { heightCm = it.filter { c -> c.isDigit() } },
                label = { Text("Height, cm (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val w = weightKg.toDoubleOrNull() ?: return@Button
                    val h = heightCm.toDoubleOrNull() ?: 0.0
                    val measurement = WeightMeasurement(
                        weightKg = w,
                        heightCm = h,
                        timestamp = Calendar.getInstance().timeInMillis
                    )
                    kotlinx.coroutines.runBlocking {
                        database.weightMeasurementDao().insert(measurement)
                    }
                    onSaveClick()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}
