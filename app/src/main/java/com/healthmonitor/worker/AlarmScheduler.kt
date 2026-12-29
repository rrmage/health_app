package com.healthmonitor.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.healthmonitor.data.model.Medication

object AlarmScheduler {

    /**
     * Schedule medication alarm for specific times using AlarmManager
     */
    fun scheduleMedicationAlarm(context: Context, medication: Medication) {
        if (!medication.reminderEnabled || medication.reminderTimes.isEmpty()) {
            cancelMedicationAlarm(context, medication.id)
            return
        }
        if (!isAllowedToday(medication)) {
            cancelMedicationAlarm(context, medication.id)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        medication.reminderTimes.forEachIndexed { index, time ->
            val (hour, minute) = parseTime(time)
            // Use unique alarm ID: medication ID * 100 + index (e.g., 100, 101, 102 for medication 1)
            val alarmId = (medication.id * 100 + index).toInt()

            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = "MEDICATION_ALARM"
                putExtra("medication_id", medication.id)
                putExtra("medication_name", medication.name)
                putExtra("dosage", medication.dosage)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarmId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Calculate next alarm time
            val triggerTime = calculateNextAlarmTime(hour, minute)

            // Set exact alarm (works even in Doze mode for INTERACTIVE category)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }

            android.util.Log.d("AlarmScheduler", "Scheduled alarm for ${medication.name} at $time, trigger: ${java.text.SimpleDateFormat("HH:mm dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(triggerTime))}")
        }
    }

    /**
     * Schedule blood pressure reminder alarm
     */
    fun scheduleBloodPressureAlarm(context: Context, time: String, alarmId: Int = 1000) {
        val (hour, minute) = parseTime(time)
        cancelBloodPressureAlarm(context, alarmId)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "BP_ALARM"
            putExtra("alarm_type", "blood_pressure")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = calculateNextAlarmTime(hour, minute)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }

        android.util.Log.d("AlarmScheduler", "Scheduled BP alarm at $time")
    }

    /**
     * Schedule blood sugar reminder alarm
     */
    fun scheduleBloodSugarAlarm(context: Context, time: String, alarmId: Int = 1001) {
        val (hour, minute) = parseTime(time)
        cancelBloodSugarAlarm(context, alarmId)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "SUGAR_ALARM"
            putExtra("alarm_type", "blood_sugar")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = calculateNextAlarmTime(hour, minute)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }

        android.util.Log.d("AlarmScheduler", "Scheduled Sugar alarm at $time")
    }

    /**
     * Cancel medication alarm
     */
    fun cancelMedicationAlarm(context: Context, medicationId: Long) {
        for (i in 0..5) { // Cancel up to 6 alarms per medication
            val alarmId = (medicationId * 100 + i).toInt()
            try {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val intent = Intent(context, AlarmReceiver::class.java)
                intent.action = "MEDICATION_ALARM"
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    alarmId,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pendingIntent != null) {
                    alarmManager.cancel(pendingIntent)
                }
            } catch (e: Exception) {
                // PendingIntent doesn't exist, nothing to cancel
            }
        }
    }

    /**
     * Cancel blood pressure alarm
     */
    fun cancelBloodPressureAlarm(context: Context, alarmId: Int = 1000) {
        cancelAlarm(context, alarmId, "BP_ALARM")
    }

    /**
     * Cancel blood sugar alarm
     */
    fun cancelBloodSugarAlarm(context: Context, alarmId: Int = 1001) {
        cancelAlarm(context, alarmId, "SUGAR_ALARM")
    }

    /**
     * Schedule low stock check notification (one-time, runs immediately)
     */
    fun scheduleLowStockCheck(context: Context) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "LOW_STOCK_CHECK"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            2004,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis(),
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis(),
                pendingIntent
            )
        }

        android.util.Log.d("AlarmScheduler", "Scheduled low stock check")
    }

    /**
     * Cancel all alarms
     */
    fun cancelAllAlarms(context: Context) {
        // Cancel medication alarms (IDs 1-999)
        for (id in 1..999) {
            try {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val intent = Intent(context, AlarmReceiver::class.java).apply {
                    action = "MEDICATION_ALARM"
                }
                PendingIntent.getBroadcast(
                    context,
                    id,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )?.let { pendingIntent ->
                    alarmManager.cancel(pendingIntent)
                }
            } catch (e: Exception) {
                // PendingIntent doesn't exist, nothing to cancel
            }
        }

        // Cancel BP and Sugar alarms
        cancelBloodPressureAlarm(context)
        cancelBloodSugarAlarm(context)

        // Cancel low stock check alarm
        cancelAlarm(context, 2004, "LOW_STOCK_CHECK")
    }

    private fun cancelAlarm(context: Context, alarmId: Int, action: String) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java)
            intent.action = action
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarmId,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        } catch (e: Exception) {
            // PendingIntent doesn't exist, nothing to cancel
        }
    }

    private fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return Pair(hour, minute)
    }

    private fun calculateNextAlarmTime(hour: Int, minute: Int): Long {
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
            scheduledTime += java.util.concurrent.TimeUnit.DAYS.toMillis(1)
        }

        return scheduledTime
    }

    internal fun isAllowedToday(medication: Medication, nowMs: Long = System.currentTimeMillis()): Boolean {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMs }
        val todayDow = cal.get(java.util.Calendar.DAY_OF_WEEK) // 1=SUN .. 7=SAT

        return when (medication.scheduleType) {
            "every_other_day" -> {
                val lastPurchase = medication.lastPurchaseDate
                if (lastPurchase <= 0) true
                else {
                    val daysSince = (nowMs - lastPurchase) / java.util.concurrent.TimeUnit.DAYS.toMillis(1)
                    daysSince % 2L == 0L
                }
            }
            "weekly" -> {
                val days = medication.scheduleDaysOfWeek.split(",").filter { it.isNotEmpty() }.mapNotNull { it.toIntOrNull() }
                if (days.isEmpty()) true else days.contains(todayDow)
            }
            "course" -> {
                val start = medication.lastPurchaseDate
                if (start <= 0 || medication.courseDays <= 0) true
                else {
                    val daysSince = (nowMs - start) / java.util.concurrent.TimeUnit.DAYS.toMillis(1)
                    daysSince >= 0 && daysSince < medication.courseDays
                }
            }
            else -> true // daily
        }
    }
}
