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
                val notificationId = intent.getIntExtra("notification_id", 2001)
                NotificationManagerCompat.from(context).cancel(notificationId)
                val pendingResult = goAsync()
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
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            "MEDICATION_SNOOZE" -> {
                val medicationId = intent.getLongExtra("medication_id", 0)
                val medicationName = intent.getStringExtra("medication_name")
                    ?: context.getString(R.string.notification_med_fallback)
                val notificationId = intent.getIntExtra("notification_id", 2001)
                NotificationManagerCompat.from(context).cancel(notificationId)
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
                val medicationName = intent.getStringExtra("medication_name")
                    ?: context.getString(R.string.notification_med_fallback)
                val dosage = intent.getStringExtra("dosage") ?: ""
                val medicationId = intent.getLongExtra("medication_id", 0)

                sendMedicationNotification(context, medicationId, medicationName, dosage)

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val intakeDao = db.medicationIntakeDao()
                        val intake = MedicationIntake(
                            medicationId = medicationId,
                            medicationName = medicationName,
                            dosage = dosage,
                            scheduledTime = System.currentTimeMillis(),
                            takenTime = null,
                            isTaken = false
                        )
                        intakeDao.insert(intake)

                        // Schedule the next occurrence for this medication.
                        val medication = db.medicationDao().getMedicationById(medicationId)
                        if (medication != null) {
                            AlarmScheduler.scheduleMedicationAlarm(context, medication)
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("AlarmReceiver", "Failed to process medication alarm: ${e.message}")
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            "BP_ALARM" -> {
                sendBloodPressureNotification(context)
                val time = intent.getStringExtra("time")
                if (!time.isNullOrBlank()) {
                    val alarmId = intent.getIntExtra("alarm_id", AlarmScheduler.BP_ALARM_BASE_ID)
                    AlarmScheduler.scheduleBloodPressureAlarm(context, time, alarmId)
                }
            }
            "SUGAR_ALARM" -> {
                sendBloodSugarNotification(context)
                val time = intent.getStringExtra("time")
                if (!time.isNullOrBlank()) {
                    val alarmId = intent.getIntExtra("alarm_id", AlarmScheduler.SUGAR_ALARM_BASE_ID)
                    AlarmScheduler.scheduleBloodSugarAlarm(context, time, alarmId)
                }
            }
            "LOW_STOCK_CHECK" -> {
                sendLowStockNotification(context)
            }
        }
    }

    private fun sendMedicationNotification(context: Context, medicationId: Long, name: String, dosage: String) {
        createNotificationChannel(
            context,
            MEDICATION_CHANNEL_ID,
            context.getString(R.string.notification_channel_medication),
            NotificationManagerCompat.IMPORTANCE_HIGH
        )

        val title = context.getString(R.string.notification_med_title, name)
        val message = if (dosage.isNotEmpty()) {
            context.getString(R.string.notification_med_message_dosage, dosage)
        } else {
            context.getString(R.string.notification_med_message)
        }
        val notificationId = if (medicationId > 0) 2001 + medicationId.toInt() else 2001

        sendNotification(
            context = context,
            channelId = MEDICATION_CHANNEL_ID,
            title = title,
            message = message,
            notificationId = notificationId,
            medicationId = medicationId,
            medicationName = name
        )
    }

    private fun sendBloodPressureNotification(context: Context) {
        createNotificationChannel(
            context,
            BP_CHANNEL_ID,
            context.getString(R.string.notification_channel_bp),
            NotificationManagerCompat.IMPORTANCE_HIGH
        )

        sendNotification(
            context,
            BP_CHANNEL_ID,
            context.getString(R.string.notification_bp_title),
            context.getString(R.string.notification_bp_message),
            2002
        )
    }

    private fun sendBloodSugarNotification(context: Context) {
        createNotificationChannel(
            context,
            SUGAR_CHANNEL_ID,
            context.getString(R.string.notification_channel_sugar),
            NotificationManagerCompat.IMPORTANCE_HIGH
        )

        sendNotification(
            context,
            SUGAR_CHANNEL_ID,
            context.getString(R.string.notification_sugar_title),
            context.getString(R.string.notification_sugar_message),
            2003
        )
    }

    private fun sendLowStockNotification(context: Context) {
        createNotificationChannel(
            context,
            MEDICATION_CHANNEL_ID,
            context.getString(R.string.notification_channel_medication),
            NotificationManagerCompat.IMPORTANCE_HIGH
        )

        val pendingResult = goAsync()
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
                        context.getString(R.string.notification_low_stock_title),
                        context.getString(R.string.notification_low_stock_message, medNames),
                        2005
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("AlarmReceiver", "Failed to check low stock: ${e.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun sendNotification(
        context: Context,
        channelId: String,
        title: String,
        message: String,
        notificationId: Int,
        medicationId: Long = 0L,
        medicationName: String = ""
    ) {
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

        val builder = NotificationCompat.Builder(context, channelId)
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

        if (medicationId > 0L) {
            val takenIntent = Intent(context, AlarmReceiver::class.java).apply {
                action = "MEDICATION_TAKEN"
                putExtra("medication_id", medicationId)
                putExtra("medication_name", medicationName)
                putExtra("notification_id", notificationId)
            }
            val takenPending = PendingIntent.getBroadcast(
                context,
                medicationId.toInt(),
                takenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_menu_save, context.getString(R.string.notification_action_taken), takenPending)

            val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
                action = "MEDICATION_SNOOZE"
                putExtra("medication_id", medicationId)
                putExtra("medication_name", medicationName)
                putExtra("notification_id", notificationId)
            }
            val snoozePending = PendingIntent.getBroadcast(
                context,
                medicationId.toInt() + 100000,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(android.R.drawable.ic_menu_recent_history, context.getString(R.string.notification_action_snooze), snoozePending)
        }

        val notification = builder.build()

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
                description = context.getString(R.string.notification_channel_description)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 500)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
