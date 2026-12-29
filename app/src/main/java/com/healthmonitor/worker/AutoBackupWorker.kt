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

            val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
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
                        writer = writer
                    )
                }
            }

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
}
