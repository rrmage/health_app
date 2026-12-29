package com.healthmonitor.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.healthmonitor.R
import com.healthmonitor.data.export.HealthDataDeduplicator
import com.healthmonitor.data.export.HealthDataExporter
import com.healthmonitor.data.export.HealthDataImporter
import com.healthmonitor.data.export.HealthReportGenerator
import com.healthmonitor.data.export.ValidationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.*
import java.text.SimpleDateFormat
import java.util.*

data class AllHealthData(
    val bloodPressure: List<com.healthmonitor.data.model.BloodPressureMeasurement>,
    val bloodSugar: List<com.healthmonitor.data.model.BloodSugarMeasurement>,
    val medications: List<com.healthmonitor.data.model.Medication>,
    val uricAcid: List<com.healthmonitor.data.model.UricAcidMeasurement>
)

suspend fun loadAllHealthData(database: com.healthmonitor.data.local.AppDatabase): AllHealthData {
    return AllHealthData(
        bloodPressure = database.bloodPressureDao().getAllMeasurements().first(),
        bloodSugar = database.bloodSugarDao().getAllMeasurements().first(),
        medications = database.medicationDao().getAllMedications().first(),
        uricAcid = database.uricAcidDao().getAllMeasurements().first()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportImportScreen(
    onBackClick: () -> Unit,
    database: com.healthmonitor.data.local.AppDatabase
) {
    val context = LocalContext.current
    var exportResult by remember { mutableStateOf<String?>(null) }
    var exportResultSuccess by remember { mutableStateOf(false) }
    var importResult by remember { mutableStateOf<String?>(null) }
    var importResultSuccess by remember { mutableStateOf(false) }
    var validationResult by remember { mutableStateOf<ValidationResult?>(null) }
    var showImportConfirm by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    val scope = rememberCoroutineScope()
    var isImporting by remember { mutableStateOf(false) }

    var autoBackupEnabled by remember { mutableStateOf(com.healthmonitor.worker.AutoBackupPreferences.isEnabled(context)) }
    var autoBackupFolderUri by remember { mutableStateOf(com.healthmonitor.worker.AutoBackupPreferences.getFolderUri(context)) }
    var lastAutoBackupMs by remember { mutableStateOf(com.healthmonitor.worker.AutoBackupPreferences.getLastBackupTimestamp(context)) }
    var autoBackupStatus by remember { mutableStateOf<String?>(null) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            try {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(it, flags)
            } catch (_: SecurityException) {
            }
            com.healthmonitor.worker.AutoBackupPreferences.setFolderUri(context, it.toString())
            autoBackupFolderUri = it.toString()
            if (autoBackupEnabled) {
                com.healthmonitor.worker.AutoBackupScheduler.scheduleDailyBackup(context)
            }
        }
    }

    LaunchedEffect(Unit) {
        val reportsDir = java.io.File(context.cacheDir, "reports")
        val maxAgeMs = 24L * 60L * 60L * 1000L
        val now = System.currentTimeMillis()
        reportsDir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(".pdf") && (now - file.lastModified()) > maxAgeMs) {
                file.delete()
            }
        }
    }

    // Export launcher
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/xml")
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val data = loadAllHealthData(database)
                    val bpList = data.bloodPressure
                    val sugarList = data.bloodSugar
                    val medsList = data.medications
                    val uaList = data.uricAcid
                    val intakesList = database.medicationIntakeDao().getAllIntakesSync()

                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(it)?.use { outputStream ->
                            val writer = OutputStreamWriter(outputStream, Charsets.UTF_8)
                            HealthDataExporter().export(bpList, sugarList, medsList, uaList, intakesList, writer)
                            writer.close()
                        }
                    }
                    exportResult = context.getString(R.string.export_success, "${SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.getDefault()).format(Date())}.xml")
                    exportResultSuccess = true
                } catch (e: Exception) {
                    exportResult = context.getString(R.string.export_failed, e.message ?: "unknown error")
                    exportResultSuccess = false
                }
            }
        }
    }

    // Export CSV report launcher (for doctor / spreadsheet)
    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val data = loadAllHealthData(database)
                    val bpList = data.bloodPressure
                    val sugarList = data.bloodSugar
                    val medsList = data.medications
                    val uaList = data.uricAcid

                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(it)?.use { outputStream ->
                            val writer = OutputStreamWriter(outputStream, Charsets.UTF_8)
                            HealthReportGenerator.exportCsv(bpList, sugarList, uaList, medsList, writer)
                            writer.flush()
                        }
                    }
                    exportResult = context.getString(R.string.csv_export_success, "${SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.getDefault()).format(Date())}.csv")
                    exportResultSuccess = true
                } catch (e: Exception) {
                    exportResult = context.getString(R.string.csv_export_failed, e.message ?: "unknown error")
                    exportResultSuccess = false
                }
            }
        }
    }

    // Import launcher
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                // First validate
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val reader = InputStreamReader(inputStream, Charsets.UTF_8)
                    val result = HealthDataImporter().validate(reader)
                    validationResult = result
                    reader.close()
                }

                if (validationResult?.isValid == true) {
                    pendingImportUri = uri
                    showImportConfirm = true
                } else {
                    importResult = context.getString(R.string.validation_failed, validationResult?.errors?.joinToString("\n") ?: "")
                    importResultSuccess = false
                }
            } catch (e: Exception) {
                importResult = context.getString(R.string.import_failed, e.message ?: "unknown error")
                importResultSuccess = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.export_import_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Export Section
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Text(stringResource(R.string.export_section_title), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        stringResource(R.string.export_section_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val fileName = "HealthMonitor_${SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.getDefault()).format(Date())}.xml"
                            exportLauncher.launch(fileName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.export_button))
                    }
                    OutlinedButton(
                        onClick = {
                            val fileName = "HealthMonitor_Report_${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}.csv"
                            csvExportLauncher.launch(fileName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.export_csv_button))
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                try {
                                    val data = loadAllHealthData(database)
                                    val bpList = data.bloodPressure
                                    val sugarList = data.bloodSugar
                                    val medsList = data.medications
                                    val uaList = data.uricAcid

                                    val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
                                    val tempFile = File(reportsDir, "health_report_share_${System.currentTimeMillis()}.pdf")
                                    withContext(Dispatchers.IO) {
                                        HealthReportGenerator.generatePdf(
                                            context = context,
                                            bloodPressure = bpList,
                                            bloodSugar = sugarList,
                                            uricAcid = uaList,
                                            medications = medsList,
                                            outputFile = tempFile
                                        )
                                    }

                                    val contentUri = androidx.core.content.FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.healthmonitor.fileprovider",
                                        tempFile
                                    )

                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        setType("application/pdf")
                                        putExtra(Intent.EXTRA_STREAM, contentUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_pdf_title))
                                        putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_pdf_title))
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.share_pdf_title)))

                                    exportResult = context.getString(
                                        R.string.pdf_export_success,
                                        "${SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.getDefault()).format(Date())}.pdf"
                                    )
                                    exportResultSuccess = true
                                } catch (e: Exception) {
                                    exportResult = context.getString(R.string.pdf_export_failed, e.message ?: "unknown error")
                                    exportResultSuccess = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.export_pdf_button))
                    }
                    if (exportResult != null) {
                        Text(
                            exportResult ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (exportResultSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Import Section
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Text(stringResource(R.string.import_section_title), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        stringResource(R.string.import_section_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "⚠️ ${stringResource(R.string.import_validation_warning)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(
                        onClick = { importLauncher.launch("text/xml") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.import_button))
                    }
                    if (importResult != null && !showImportConfirm) {
                        Text(
                            importResult ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (importResultSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Validation Results
            if (validationResult != null && showImportConfirm) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(stringResource(R.string.import_validation_results), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }

                        if (validationResult?.warnings?.isNotEmpty() == true) {
                            Text(
                                stringResource(R.string.import_warnings),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            validationResult?.warnings?.forEach { warning ->
                                Text("${stringResource(R.string.import_item_prefix)}$warning", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            stringResource(R.string.import_confirm_prompt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            TextButton(onClick = {
                                showImportConfirm = false
                                validationResult = null
                                pendingImportUri = null
                            }) {
                                Text(stringResource(R.string.settings_cancel))
                            }
                            Button(onClick = {
                                val uriToImport = pendingImportUri
                                showImportConfirm = false
                                validationResult = null
                                pendingImportUri = null
                                uriToImport?.let { uri ->
                                    scope.launch {
                                        isImporting = true
                                        try {
                                            val counts = withContext(Dispatchers.IO) {
                                                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                                                    val reader = InputStreamReader(inputStream, Charsets.UTF_8)
                                                    val importData = HealthDataImporter().import(reader)
                                                    reader.close()

                                                    val existingData = loadAllHealthData(database)
                                                    val existingBp = existingData.bloodPressure
                                                    val existingSugar = existingData.bloodSugar
                                                    val existingMeds = existingData.medications
                                                    val existingUa = existingData.uricAcid
                                                    val existingIntakes = database.medicationIntakeDao().getAllIntakesSync()

                                                    val dedup = HealthDataDeduplicator.deduplicate(
                                                        importData = importData,
                                                        existingBp = existingBp,
                                                        existingSugar = existingSugar,
                                                        existingMeds = existingMeds,
                                                        existingUricAcid = existingUa,
                                                        existingIntakes = existingIntakes
                                                    )

                                                    val idMap = dedup.existingMedicationIdMap.toMutableMap()
                                                    for ((origId, med) in dedup.newMedications) {
                                                        val newId = database.medicationDao().insert(med.copy(id = 0))
                                                        idMap[origId] = newId
                                                    }

                                                    dedup.newBloodPressure.forEach { database.bloodPressureDao().insert(it) }
                                                    dedup.newBloodSugar.forEach { database.bloodSugarDao().insert(it) }
                                                    dedup.newUricAcid.forEach { database.uricAcidDao().insert(it) }

                                                    dedup.newIntakes.forEach { intake ->
                                                        val newMedId = idMap[intake.medicationId] ?: intake.medicationId
                                                        database.medicationIntakeDao().insert(intake.copy(medicationId = newMedId))
                                                    }

                                                    intArrayOf(
                                                        dedup.newBloodPressure.size,
                                                        dedup.newBloodSugar.size,
                                                        dedup.newMedications.size,
                                                        dedup.newUricAcid.size,
                                                        dedup.newIntakes.size,
                                                        dedup.skippedCount
                                                    )
                                                } ?: intArrayOf(0, 0, 0, 0, 0, 0)
                                            }
                                            isImporting = false
                                            val c = counts
                                            importResult = context.getString(
                                                R.string.import_success,
                                                c[0], c[1], c[2], c[3], c[4], c[5]
                                            )
                                            importResultSuccess = true
                                        } catch (e: Exception) {
                                            isImporting = false
                                            importResult = context.getString(R.string.import_failed, e.message ?: "unknown error")
                                            importResultSuccess = false
                                        }
                                    }
                                }
                            }) {
                                Text(stringResource(R.string.import_confirm_button))
                            }
                        }
                        if (isImporting) {
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            // Auto-Backup Section
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Text(stringResource(R.string.auto_backup_title), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = if (autoBackupFolderUri != null) {
                            stringResource(R.string.auto_backup_folder_selected)
                        } else {
                            stringResource(R.string.auto_backup_no_folder)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (lastAutoBackupMs > 0L) {
                        Text(
                            text = stringResource(
                                R.string.auto_backup_last,
                                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(lastAutoBackupMs))
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = { folderPickerLauncher.launch(null) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(
                                if (autoBackupFolderUri == null) R.string.auto_backup_choose_folder
                                else R.string.auto_backup_change_folder
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.auto_backup_enable))
                        Switch(
                            checked = autoBackupEnabled,
                            enabled = autoBackupFolderUri != null,
                            onCheckedChange = { enabled ->
                                autoBackupEnabled = enabled
                                com.healthmonitor.worker.AutoBackupPreferences.setEnabled(context, enabled)
                                if (enabled) {
                                    com.healthmonitor.worker.AutoBackupScheduler.scheduleDailyBackup(context)
                                } else {
                                    com.healthmonitor.worker.AutoBackupScheduler.cancelBackup(context)
                                }
                            }
                        )
                    }
                    if (autoBackupFolderUri != null) {
                        TextButton(
                            onClick = {
                                com.healthmonitor.worker.AutoBackupScheduler.runBackupNow(context)
                                autoBackupStatus = context.getString(R.string.auto_backup_scheduled)
                                lastAutoBackupMs = com.healthmonitor.worker.AutoBackupPreferences.getLastBackupTimestamp(context)
                            }
                        ) {
                            Text(stringResource(R.string.auto_backup_run_now))
                        }
                    }
                    autoBackupStatus?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Info Section
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Help, contentDescription = null)
                        Text(stringResource(R.string.export_import_about_title), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        stringResource(R.string.export_import_about_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
