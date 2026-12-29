package com.healthmonitor.worker

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object NotificationScheduler {

    /**
     * Schedule medication reminder for specific times
     */
    fun scheduleMedicationReminder(context: Context, medicationName: String, time: String, uniqueId: Int) {
        val (hour, minute) = parseTime(time)
        
        val data = Data.Builder()
            .putString(ReminderWorker.EXTRA_TYPE, ReminderWorker.TYPE_MEDICATION)
            .putString("medication_name", medicationName)
            .putLong("medication_id", uniqueId.toLong())
            .build()
        
        scheduleDailyWork(context, "medication_$uniqueId", hour, minute, data)
    }

    /**
     * Schedule blood pressure reminder
     */
    fun scheduleBloodPressureReminder(context: Context, time: String) {
        val (hour, minute) = parseTime(time)
        
        val data = Data.Builder()
            .putString(ReminderWorker.EXTRA_TYPE, ReminderWorker.TYPE_BP)
            .build()
        
        scheduleDailyWork(context, "bp_reminder", hour, minute, data)
    }

    /**
     * Schedule blood sugar reminder
     */
    fun scheduleBloodSugarReminder(context: Context, time: String) {
        val (hour, minute) = parseTime(time)
        
        val data = Data.Builder()
            .putString(ReminderWorker.EXTRA_TYPE, ReminderWorker.TYPE_SUGAR)
            .build()
        
        scheduleDailyWork(context, "sugar_reminder", hour, minute, data)
    }

    /**
     * Schedule low stock check (runs when app starts or medication is updated)
     */
    fun scheduleLowStockCheck(context: Context) {
        val data = Data.Builder()
            .putString(ReminderWorker.EXTRA_TYPE, ReminderWorker.TYPE_LOW_STOCK)
            .build()
        
        val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInputData(data)
            .build()
        
        WorkManager.getInstance(context).enqueue(workRequest)
    }

    private fun scheduleDailyWork(context: Context, uniqueName: String, hour: Int, minute: Int, data: Data) {
        android.util.Log.d("NotificationScheduler", "Scheduling $uniqueName for $hour:$minute")

        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            1, TimeUnit.DAYS
        )
        .setInitialDelay(calculateInitialDelay(hour, minute), TimeUnit.MILLISECONDS)
        .setInputData(data)
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()
        )
        .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            uniqueName,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )

        // Log the scheduled time for debugging
        val scheduledTime = java.util.Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis() + calculateInitialDelay(hour, minute)
        }
        android.util.Log.d("NotificationScheduler", "Work scheduled: $uniqueName, will run at ${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(scheduledTime.time)}")
    }

    /**
     * Cancel all reminders for a medication
     */
    fun cancelMedicationReminder(context: Context, uniqueId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork("medication_$uniqueId")
    }

    /**
     * Cancel all reminders
     */
    fun cancelAllReminders(context: Context) {
        WorkManager.getInstance(context).cancelAllWork()
    }

    private fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return Pair(hour, minute)
    }

    private fun calculateInitialDelay(hour: Int, minute: Int): Long {
        val calendar = java.util.Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, minute)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        val currentTime = System.currentTimeMillis()
        var scheduledTime = calendar.timeInMillis

        // If time has already passed today, schedule for tomorrow
        if (scheduledTime <= currentTime) {
            scheduledTime += TimeUnit.DAYS.toMillis(1)
        }

        return scheduledTime - currentTime
    }
}
