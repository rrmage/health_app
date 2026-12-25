package com.healthmonitor.ui.screens

import android.content.Context
import android.media.RingtoneManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.healthmonitor.R
import com.healthmonitor.ui.theme.BackgroundOptions
import com.healthmonitor.ui.theme.LanguageOptions
import com.healthmonitor.ui.theme.ThemeMode
import com.healthmonitor.ui.theme.getBackgroundBrush
import com.healthmonitor.worker.NotificationScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onNavigateToExportImport: () -> Unit,
    viewModel: SettingsViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var bpReminderEnabled by remember { mutableStateOf(true) }
    var bpMeasurementsPerDay by remember { mutableStateOf("1") }
    var bpReminderTimes by remember { mutableStateOf(listOf("08:00")) }
    var lowStockAlertEnabled by remember { mutableStateOf(true) }
    var purchaseReminderEnabled by remember { mutableStateOf(true) }
    var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
    var backgroundMode by remember { mutableStateOf("GRADIENT_BLUE_PURPLE") }
    var languageCode by remember { mutableStateOf("system") }
    var notificationSoundUri by remember { mutableStateOf("default") }
    var sugarReminderEnabled by remember { mutableStateOf(true) }
    var sugarMeasurementsPerDay by remember { mutableStateOf("1") }
    var sugarReminderTimes by remember { mutableStateOf(listOf("08:00")) }
    var showBackgroundDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showSoundDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is SettingsViewModel.UiState.Loaded) {
            val s = (uiState as SettingsViewModel.UiState.Loaded).settings
            bpReminderEnabled = s.bpReminderEnabled
            bpMeasurementsPerDay = s.bpMeasurementsPerDay.toString()
            bpReminderTimes = if (s.bpReminderTimes.isNotEmpty()) s.bpReminderTimes else listOf("08:00")
            lowStockAlertEnabled = s.lowStockAlertEnabled
            purchaseReminderEnabled = s.purchaseReminderEnabled
            themeMode = try { com.healthmonitor.ui.theme.ThemeMode.valueOf(s.themeMode) } catch (e: Exception) { com.healthmonitor.ui.theme.ThemeMode.SYSTEM }
            backgroundMode = s.backgroundMode
            languageCode = s.languageCode  // Save as-is (could be "system")
            notificationSoundUri = s.notificationSoundUri
            sugarReminderEnabled = s.sugarReminderEnabled
            sugarMeasurementsPerDay = s.sugarMeasurementsPerDay.toString()
            sugarReminderTimes = if (s.sugarReminderTimes.isNotEmpty()) s.sugarReminderTimes else listOf("08:00")
        }
    }

    LaunchedEffect(bpMeasurementsPerDay.toIntOrNull() ?: 1) {
        val count = bpMeasurementsPerDay.toIntOrNull() ?: 1
        if (bpReminderTimes.size < count) {
            bpReminderTimes = bpReminderTimes + List(count - bpReminderTimes.size) { "08:00" }
        } else if (bpReminderTimes.size > count) {
            bpReminderTimes = bpReminderTimes.take(count)
        }
    }

    LaunchedEffect(sugarMeasurementsPerDay.toIntOrNull() ?: 1) {
        val count = sugarMeasurementsPerDay.toIntOrNull() ?: 1
        if (sugarReminderTimes.size < count) {
            sugarReminderTimes = sugarReminderTimes + List(count - sugarReminderTimes.size) { "08:00" }
        } else if (sugarReminderTimes.size > count) {
            sugarReminderTimes = sugarReminderTimes.take(count)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) } },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveSettings(
                            context,
                            bpReminderEnabled, bpReminderTimes,
                            bpMeasurementsPerDay.toIntOrNull() ?: 1,
                            lowStockAlertEnabled, purchaseReminderEnabled,
                            themeMode.name, backgroundMode, languageCode, notificationSoundUri,
                            sugarReminderEnabled, sugarReminderTimes,
                            sugarMeasurementsPerDay.toIntOrNull() ?: 1
                        )
                    }) { Icon(Icons.Default.Save, contentDescription = stringResource(R.string.common_save)) }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp), // Padding for bottom navigation
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Appearance Section
            SettingsSection(stringResource(R.string.settings_appearance)) {
                Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = themeMode == ThemeMode.SYSTEM, onClick = { themeMode = ThemeMode.SYSTEM }, label = { Text(stringResource(R.string.settings_theme_system)) }, modifier = Modifier.weight(1f))
                    FilterChip(selected = themeMode == ThemeMode.LIGHT, onClick = { themeMode = ThemeMode.LIGHT }, label = { Text(stringResource(R.string.settings_theme_light)) }, modifier = Modifier.weight(1f))
                    FilterChip(selected = themeMode == ThemeMode.DARK, onClick = { themeMode = ThemeMode.DARK }, label = { Text(stringResource(R.string.settings_theme_dark)) }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.settings_background), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                val bgName = BackgroundOptions.find { it.id == backgroundMode }?.name ?: stringResource(R.string.settings_choose_background)
                Button(onClick = { showBackgroundDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("$bgName")
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                val langOption = LanguageOptions.find { it.code == languageCode }
                val langName = langOption?.name ?: languageCode
                Button(onClick = { showLanguageDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(langName)
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.settings_notification_sound), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(8.dp))
                val soundName = getSoundName(notificationSoundUri)
                Button(onClick = { showSoundDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(soundName)
                }
            }
            // BP Reminders Section
            SettingsSection(stringResource(R.string.settings_bp_reminders)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.settings_enable_bp)); Switch(checked = bpReminderEnabled, onCheckedChange = { bpReminderEnabled = it })
                }
                if (bpReminderEnabled) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(value = bpMeasurementsPerDay, onValueChange = { bpMeasurementsPerDay = it.filter { c -> c.isDigit() } }, label = { Text(stringResource(R.string.settings_measurements_per_day)) }, placeholder = { Text("1") }, supportingText = { Text(stringResource(R.string.settings_how_many)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.settings_set_times, bpReminderTimes.size), style = MaterialTheme.typography.bodyMedium)
                    bpReminderTimes.forEachIndexed { index, time ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = time, onValueChange = { newValue -> bpReminderTimes = bpReminderTimes.toMutableList().apply { set(index, newValue) } }, label = { Text(stringResource(R.string.med_reminder_time, index + 1)) }, placeholder = { Text("08:00") }, modifier = Modifier.weight(1f), singleLine = true)
                            if (bpReminderTimes.size > 1) { IconButton(onClick = { bpReminderTimes = bpReminderTimes.toMutableList().apply { removeAt(index) } }) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_remove)) } }
                        }
                    }
                }
            }
            // Medication Alerts Section
            SettingsSection(stringResource(R.string.settings_med_alerts)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(stringResource(R.string.settings_low_stock)); Switch(checked = lowStockAlertEnabled, onCheckedChange = { lowStockAlertEnabled = it }) }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(stringResource(R.string.settings_purchase)); Switch(checked = purchaseReminderEnabled, onCheckedChange = { purchaseReminderEnabled = it }) }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.settings_alerts_info), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            // Sugar Reminders Section
            SettingsSection("Blood Sugar Reminders") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable Sugar Reminders"); Switch(checked = sugarReminderEnabled, onCheckedChange = { sugarReminderEnabled = it })
                }
                if (sugarReminderEnabled) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(value = sugarMeasurementsPerDay, onValueChange = { sugarMeasurementsPerDay = it.filter { c -> c.isDigit() } }, label = { Text("Measurements per Day") }, placeholder = { Text("1") }, supportingText = { Text("How many times per day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(16.dp))
                    Text("Set reminder times (${sugarReminderTimes.size}):", style = MaterialTheme.typography.bodyMedium)
                    sugarReminderTimes.forEachIndexed { index, time ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = time, onValueChange = { newValue -> sugarReminderTimes = sugarReminderTimes.toMutableList().apply { set(index, newValue) } }, label = { Text("Time ${index + 1}") }, placeholder = { Text("08:00") }, modifier = Modifier.weight(1f), singleLine = true)
                            if (sugarReminderTimes.size > 1) { IconButton(onClick = { sugarReminderTimes = sugarReminderTimes.toMutableList().apply { removeAt(index) } }) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.common_remove)) } }
                        }
                    }
                }
            }
            // About Section
            SettingsSection(stringResource(R.string.settings_about)) {
                Text(stringResource(R.string.settings_version), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.settings_description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onNavigateToExportImport() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export/Import Data")
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        // Test notification - schedule immediate BP reminder
                        val data = androidx.work.Data.Builder()
                            .putString(com.healthmonitor.worker.ReminderWorker.EXTRA_TYPE, com.healthmonitor.worker.ReminderWorker.TYPE_BP)
                            .build()
                        val workRequest = androidx.work.OneTimeWorkRequestBuilder<com.healthmonitor.worker.ReminderWorker>()
                            .setInputData(data)
                            .build()
                        androidx.work.WorkManager.getInstance(context).enqueue(workRequest)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Test BP Notification")
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        // Test low stock notification
                        NotificationScheduler.scheduleLowStockCheck(context)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Test Low Stock Notification")
                }
            }
        }
    }

    if (showBackgroundDialog) {
        BackgroundSelectionDialog(
            currentBackground = backgroundMode,
            onBackgroundSelected = { backgroundMode = it; showBackgroundDialog = false },
            onDismiss = { showBackgroundDialog = false }
        )
    }
    
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = languageCode,
            onLanguageSelected = { languageCode = it; showLanguageDialog = false },
            onDismiss = { showLanguageDialog = false }
        )
    }
    
    if (showSoundDialog) {
        SoundSelectionDialog(
            currentSound = notificationSoundUri,
            onSoundSelected = { notificationSoundUri = it; showSoundDialog = false },
            onDismiss = { showSoundDialog = false }
        )
    }
}

@Composable
fun BackgroundSelectionDialog(
    currentBackground: String,
    onBackgroundSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.settings_select_background), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BackgroundOptions) { option ->
                        BackgroundOptionItem(
                            option = option,
                            isSelected = option.id == currentBackground,
                            onClick = { onBackgroundSelected(option.id) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
                }
            }
        }
    }
}

@Composable
fun LanguageSelectionDialog(
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Language", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                LanguageOptions.forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageSelected(lang.code) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(lang.name, style = MaterialTheme.typography.bodyLarge)
                            Text(lang.nativeName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (lang.code == currentLanguage) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
                }
            }
        }
    }
}

@Composable
fun getSoundName(uri: String): String {
    val context = LocalContext.current
    return when {
        uri == "default" -> context.getString(R.string.sound_default)
        uri == "silent" -> context.getString(R.string.sound_silent)
        uri.startsWith("content://") -> {
            // Try to get ringtone name from URI
            try {
                val ringtone = RingtoneManager.getRingtone(context, android.net.Uri.parse(uri))
                ringtone?.getTitle(context) ?: "Custom Sound"
            } catch (e: Exception) {
                "Custom Sound"
            }
        }
        else -> context.getString(R.string.sound_default)
    }
}

@Composable
fun SoundSelectionDialog(
    currentSound: String,
    onSoundSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sounds = remember { getAvailableSounds(context) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.settings_select_sound), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                sounds.forEach { (uri, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSoundSelected(uri) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, style = MaterialTheme.typography.bodyLarge)
                        if (uri == currentSound) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
                }
            }
        }
    }
}

fun getAvailableSounds(context: Context): List<Pair<String, String>> {
    val sounds = mutableListOf<Pair<String, String>>()
    
    // Add default
    sounds.add("default" to "Default Alarm")
    sounds.add("silent" to "Silent")
    
    // Add system ringtones
    try {
        val ringtoneManager = RingtoneManager(context)
        ringtoneManager.setType(RingtoneManager.TYPE_ALARM)
        val cursor = ringtoneManager.cursor
        
        var i = 0
        while (cursor.moveToNext() && i < 10) { // Limit to 10 sounds
            val uri = ringtoneManager.getRingtoneUri(i)
            val name = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
            sounds.add(uri.toString() to name)
            i++
        }
        cursor.close()
    } catch (e: Exception) {
        // Use default sounds if can't access system
    }
    
    return sounds
}

@Composable
fun BackgroundOptionItem(
    option: com.healthmonitor.ui.theme.BackgroundOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val brush = getBackgroundBrush(option.id)

    Box(
        modifier = Modifier
            .aspectRatio(1.5f)
            .clip(RoundedCornerShape(8.dp))
            .background(brush)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = stringResource(R.string.common_selected),
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            option.name,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(4.dp)
        )
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Divider()
            content()
        }
    }
}
