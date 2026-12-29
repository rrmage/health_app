package com.healthmonitor.worker

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.healthmonitor.data.export.HealthDataExporter
import com.healthmonitor.data.local.AppDatabase
import kotlinx.coroutines.flow.first
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AutoBackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!AutoBackupPreferences.isEnabled(applicationContext)) {
            return Result.success()
        }

        val folderUriString = AutoBackupPreferences.getFolderUri(applicationContext)
            ?: return Result.failure()

        return try {
            val treeUri = Uri.parse(folderUriString)
            val parentDocumentId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocumentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocumentId)

            val dateStamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
            val fileName = "HealthMonitor_AutoBackup_$dateStamp.xml"

            val docUri = DocumentsContract.createDocument(
                applicationContext.contentResolver,
                parentDocumentUri,
                "text/xml",
                fileName
            ) ?: return Result.retry()

            val db = AppDatabase.getDatabase(applicationContext)
            val bpList = db.bloodPressureDao().getAllMeasurements().first()
            val sugarList = db.bloodSugarDao().getAllMeasurements().first()
            val medsList = db.medicationDao().getAllMedications().first()
            val uaList = db.uricAcidDao().getAllMeasurements().first()
            val intakesList = db.medicationIntakeDao().getAllIntakesSync()
            val weightList = db.weightMeasurementDao().getAllMeasurements().first()
            val temperatureList = db.bodyTemperatureDao().getAllMeasurements().first()
            val oxygenList = db.bloodOxygenDao().getAllMeasurements().first()
            val cholesterolList = db.cholesterolDao().getAllMeasurements().first()

            val outputStream = applicationContext.contentResolver.openOutputStream(docUri)
                ?: return Result.retry()

            outputStream.use { stream ->
                OutputStreamWriter(stream, Charsets.UTF_8).use { writer ->
                    HealthDataExporter().export(
                        bloodPressure = bpList,
                        bloodSugar = sugarList,
                        medications = medsList,
                        uricAcid = uaList,
                        intakes = intakesList,
                        writer = writer,
                        weight = weightList,
                        temperature = temperatureList,
                        bloodOxygen = oxygenList,
                        cholesterol = cholesterolList
                    )
                }
            }

            cleanupOldBackups(treeUri, parentDocumentId)
            AutoBackupPreferences.setLastBackupTimestamp(applicationContext, System.currentTimeMillis())
            Result.success()
        } catch (e: SecurityException) {
            android.util.Log.e("AutoBackupWorker", "Lost folder permission: ${e.message}")
            Result.failure()
        } catch (e: Exception) {
            android.util.Log.e("AutoBackupWorker", "Auto-backup failed: ${e.message}")
            Result.retry()
        }
    }

    /**
     * Keeps only the newest [MAX_BACKUPS] auto-backup files in the chosen SAF folder.
     * File names contain a sortable timestamp, so lexicographic order is chronological.
     */
    private fun cleanupOldBackups(treeUri: Uri, parentDocumentId: String) {
        val resolver = applicationContext.contentResolver
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId)
        val backups = mutableListOf<Pair<String, String>>() // displayName to documentId

        resolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null,
            null,
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val docId = cursor.getString(0)
                val displayName = cursor.getString(1) ?: continue
                if (displayName.startsWith(BACKUP_FILE_PREFIX) && displayName.endsWith(".xml")) {
                    backups.add(displayName to docId)
                }
            }
        }

        backups.sortByDescending { it.first }
        backups.drop(MAX_BACKUPS).forEach { (_, docId) ->
            try {
                DocumentsContract.deleteDocument(
                    resolver,
                    DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                )
            } catch (e: Exception) {
                android.util.Log.w("AutoBackupWorker", "Failed to delete old backup: ${e.message}")
            }
        }
    }

    companion object {
        private const val BACKUP_FILE_PREFIX = "HealthMonitor_AutoBackup_"
        private const val MAX_BACKUPS = 7
    }
}
