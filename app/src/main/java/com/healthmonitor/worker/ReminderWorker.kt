package com.healthmonitor.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.healthmonitor.MainActivity
import com.healthmonitor.R
import com.healthmonitor.data.local.AppDatabase
import kotlinx.coroutines.flow.first

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "health_monitor_reminders"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_TYPE = "notification_type"
        const val TYPE_MEDICATION = "medication"
        const val TYPE_BP = "blood_pressure"
        const val TYPE_SUGAR = "blood_sugar"
        const val TYPE_LOW_STOCK = "low_stock"
    }

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val settings = database.settingsDao().getSettingsSync()
        
        // Get notification sound
        val soundUri = settings?.notificationSoundUri ?: "default"
        val notificationSound = getNotificationSound(soundUri)
        
        // Get notification type from input data
        val notificationType = inputData.getString(EXTRA_TYPE) ?: TYPE_MEDICATION
        val medicationName = inputData.getString("medication_name") ?: ""
        val medicationId = inputData.getLong("medication_id", 0L)
        
        android.util.Log.d("ReminderWorker", "Running reminder worker... Type: $notificationType")
        
        try {
            when (notificationType) {
                TYPE_MEDICATION -> {
                    val name = medicationName.ifBlank { applicationContext.getString(R.string.notification_med_fallback) }
                    sendNotification(
                        title = applicationContext.getString(R.string.notification_med_title, name),
                        message = applicationContext.getString(R.string.notification_med_message),
                        soundUri = notificationSound,
                        medicationId = medicationId,
                        medicationName = name
                    )
                }
                TYPE_BP -> {
                    sendNotification(
                        title = applicationContext.getString(R.string.notification_bp_title),
                        message = applicationContext.getString(R.string.notification_bp_message),
                        soundUri = notificationSound
                    )
                }
                TYPE_SUGAR -> {
                    sendNotification(
                        title = applicationContext.getString(R.string.notification_sugar_title),
                        message = applicationContext.getString(R.string.notification_sugar_message),
                        soundUri = notificationSound
                    )
                }
                TYPE_LOW_STOCK -> {
                    val lowStockMeds = database.medicationDao().getLowStockMedications().first()
                    if (lowStockMeds.isNotEmpty()) {
                        val medNames = lowStockMeds.joinToString(", ") { it.name }
                        sendNotification(
                            title = applicationContext.getString(R.string.home_low_stock_alert),
                            message = applicationContext.getString(R.string.notification_low_stock_message, medNames),
                            soundUri = notificationSound
                        )
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ReminderWorker", "Error: ${e.message}")
            e.printStackTrace()
        }
        
        return Result.success()
    }

    private fun getNotificationSound(soundUri: String): Uri? {
        return when {
            soundUri == "default" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            soundUri == "silent" -> null
            soundUri.startsWith("content://") -> {
                try {
                    Uri.parse(soundUri)
                } catch (e: Exception) {
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                }
            }
            else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }
    }

    private fun sendNotification(
        title: String,
        message: String,
        soundUri: Uri?,
        medicationId: Long = 0L,
        medicationName: String = ""
    ) {
        createNotificationChannel()

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE)

        val notificationId = System.currentTimeMillis().toInt()

        // Add interactive actions for medication reminders
        if (medicationId > 0) {
            val takenIntent = Intent(applicationContext, com.healthmonitor.worker.AlarmReceiver::class.java).apply {
                action = "MEDICATION_TAKEN"
                putExtra("medication_id", medicationId)
                putExtra("medication_name", medicationName)
                putExtra("notification_id", notificationId)
            }
            val takenPending = PendingIntent.getBroadcast(
                applicationContext,
                medicationId.toInt(),
                takenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            notificationBuilder.addAction(
                android.R.drawable.ic_menu_save,
                applicationContext.getString(R.string.notification_action_taken),
                takenPending
            )

            val snoozeIntent = Intent(applicationContext, com.healthmonitor.worker.AlarmReceiver::class.java).apply {
                action = "MEDICATION_SNOOZE"
                putExtra("medication_id", medicationId)
                putExtra("medication_name", medicationName)
                putExtra("notification_id", notificationId)
            }
            val snoozePending = PendingIntent.getBroadcast(
                applicationContext,
                medicationId.toInt() + 100000,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            notificationBuilder.addAction(
                android.R.drawable.ic_menu_recent_history,
                applicationContext.getString(R.string.notification_action_snooze),
                snoozePending
            )
        }

        // Add sound if not silent
        soundUri?.let { uri ->
            notificationBuilder.setSound(uri)
        }

        val notification = notificationBuilder.build()

        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Check notification permission for Android 13+
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                applicationContext,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            notificationManager.notify(notificationId, notification)
            android.util.Log.d("ReminderWorker", "Notification sent: $title")
        } else {
            android.util.Log.e("ReminderWorker", "Notification permission not granted!")
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                applicationContext.getString(R.string.notification_channel_general),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = applicationContext.getString(R.string.notification_channel_description)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 250, 250)
            }

            val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
