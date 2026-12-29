package com.healthmonitor.worker

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.healthmonitor.MainActivity
import com.healthmonitor.R
import com.healthmonitor.data.local.AppDatabase
import com.healthmonitor.data.local.MedicationDao
import com.healthmonitor.data.model.MedicationIntake
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val MEDICATION_CHANNEL_ID = "medication_alarms"
        const val BP_CHANNEL_ID = "bp_alarms"
        const val SUGAR_CHANNEL_ID = "sugar_alarms"
    }

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("AlarmReceiver", "Alarm received: ${intent.action}")

        when (intent.action) {
            "MEDICATION_TAKEN" -> {
                val medicationId = intent.getLongExtra("medication_id", 0)
                val medicationName = intent.getStringExtra("medication_name") ?: "Medication"
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val intake = db.medicationIntakeDao().getPendingIntakes(medicationId).first().firstOrNull()
                        if (intake != null) {
                            db.medicationIntakeDao().update(intake.copy(isTaken = true, takenTime = System.currentTimeMillis()))
                        }
                        val med = db.medicationDao().getMedicationById(medicationId)
                        if (med != null && med.stockQuantity > 0) {
                            db.medicationDao().update(med.copy(stockQuantity = med.stockQuantity - 1))
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("AlarmReceiver", "Failed taken: ${e.message}")
                    }
                }
            }
            "MEDICATION_SNOOZE" -> {
                val medicationId = intent.getLongExtra("medication_id", 0)
                val medicationName = intent.getStringExtra("medication_name") ?: "Medication"
                val dosage = ""
                // schedule one-time reminder after 15 min via WorkManager
                val data = androidx.work.Data.Builder()
                    .putString(ReminderWorker.EXTRA_TYPE, ReminderWorker.TYPE_MEDICATION)
                    .putString("medication_name", medicationName)
                    .putLong("medication_id", medicationId)
                    .build()
                val req = androidx.work.OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(15, java.util.concurrent.TimeUnit.MINUTES)
                    .setInputData(data)
                    .build()
                androidx.work.WorkManager.getInstance(context).enqueue(req)
            }
            "MEDICATION_ALARM" -> {
                val medicationName = intent.getStringExtra("medication_name") ?: "Medication"
                val dosage = intent.getStringExtra("dosage") ?: ""
                val medicationId = intent.getLongExtra("medication_id", 0)

                // Create intake record
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val intakeDao = AppDatabase.getDatabase(context).medicationIntakeDao()
                        val intake = MedicationIntake(
                            medicationId = medicationId,
                            medicationName = medicationName,
                            dosage = dosage,
                            scheduledTime = System.currentTimeMillis(),
                            takenTime = null,
                            isTaken = false
                        )
                        intakeDao.insert(intake)
                    } catch (e: Exception) {
                        android.util.Log.e("AlarmReceiver", "Failed to create intake record: ${e.message}")
                    }
                }

                sendMedicationNotification(context, medicationName, dosage)
            }
            "BP_ALARM" -> {
                sendBloodPressureNotification(context)
            }
            "SUGAR_ALARM" -> {
                sendBloodSugarNotification(context)
            }
            "LOW_STOCK_CHECK" -> {
                sendLowStockNotification(context)
            }
        }
    }

    private fun sendMedicationNotification(context: Context, name: String, dosage: String) {
        createNotificationChannel(context, MEDICATION_CHANNEL_ID, "Medication Reminders", NotificationManagerCompat.IMPORTANCE_HIGH)

        val title = "Time to take $name"
        val message = if (dosage.isNotEmpty()) "Take: $dosage" else "It's time to take your medication"

        sendNotification(context, MEDICATION_CHANNEL_ID, title, message, 2001)
    }

    private fun sendBloodPressureNotification(context: Context) {
        createNotificationChannel(context, BP_CHANNEL_ID, "Blood Pressure Reminders", NotificationManagerCompat.IMPORTANCE_HIGH)

        sendNotification(
            context,
            BP_CHANNEL_ID,
            "Blood Pressure Measurement",
            "It's time to measure your blood pressure",
            2002
        )
    }

    private fun sendBloodSugarNotification(context: Context) {
        createNotificationChannel(context, SUGAR_CHANNEL_ID, "Blood Sugar Reminders", NotificationManagerCompat.IMPORTANCE_HIGH)

        sendNotification(
            context,
            SUGAR_CHANNEL_ID,
            "Blood Sugar Measurement",
            "It's time to measure your blood sugar",
            2003
        )
    }

    private fun sendLowStockNotification(context: Context) {
        createNotificationChannel(context, MEDICATION_CHANNEL_ID, "Medication Reminders", NotificationManagerCompat.IMPORTANCE_HIGH)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = AppDatabase.getDatabase(context)
                val medicationDao: MedicationDao = database.medicationDao()
                val lowStockMeds = medicationDao.getLowStockMedications().first()

                if (lowStockMeds.isNotEmpty()) {
                    val medNames = lowStockMeds.joinToString(", ") { it.name }
                    sendNotification(
                        context,
                        MEDICATION_CHANNEL_ID,
                        "Low Stock Alert",
                        "Low stock: $medNames",
                        2005
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("AlarmReceiver", "Failed to check low stock: ${e.message}")
            }
        }
    }

    private fun sendNotification(context: Context, channelId: String, title: String, message: String, notificationId: Int) {
        // Check notification permission for Android 13+
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            android.util.Log.e("AlarmReceiver", "Notification permission not granted!")
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE or NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_LIGHTS)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            android.util.Log.d("AlarmReceiver", "Notification sent: $title")
        } catch (e: SecurityException) {
            android.util.Log.e("AlarmReceiver", "Failed to send notification: ${e.message}")
        }
    }

    private fun createNotificationChannel(context: Context, channelId: String, channelName: String, importance: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, channelName, importance).apply {
                description = "Reminders for health monitoring"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 500)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
