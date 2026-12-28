package com.healthmonitor.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.healthmonitor.R
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DateTimePickerDialog(
    initialDateTime: Calendar,
    onDateTimeSelected: (Calendar) -> Unit,
    onDismiss: () -> Unit
) {
    var calendar by remember { mutableStateOf(initialDateTime.clone() as Calendar) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Date and Time") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Date: ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(calendar.time)}")
                Text("Time: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)}")
                Divider()
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Day")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { calendar.add(Calendar.DAY_OF_MONTH, -1) }) { Text("-") }
                            Text("${calendar.get(Calendar.DAY_OF_MONTH)}")
                            IconButton(onClick = { calendar.add(Calendar.DAY_OF_MONTH, 1) }) { Text("+") }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Month")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { calendar.add(Calendar.MONTH, -1) }) { Text("-") }
                            Text("${calendar.get(Calendar.MONTH) + 1}")
                            IconButton(onClick = { calendar.add(Calendar.MONTH, 1) }) { Text("+") }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Year")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { calendar.add(Calendar.YEAR, -1) }) { Text("-") }
                            Text("${calendar.get(Calendar.YEAR)}")
                            IconButton(onClick = { calendar.add(Calendar.YEAR, 1) }) { Text("+") }
                        }
                    }
                }
                Divider()
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hour")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { calendar.add(Calendar.HOUR_OF_DAY, -1) }) { Text("-") }
                            Text("${calendar.get(Calendar.HOUR_OF_DAY)}".padStart(2, '0'))
                            IconButton(onClick = { calendar.add(Calendar.HOUR_OF_DAY, 1) }) { Text("+") }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Minute")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { calendar.add(Calendar.MINUTE, -1) }) { Text("-") }
                            Text("${calendar.get(Calendar.MINUTE)}".padStart(2, '0'))
                            IconButton(onClick = { calendar.add(Calendar.MINUTE, 1) }) { Text("+") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onDateTimeSelected(calendar) }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        }
    )
}
