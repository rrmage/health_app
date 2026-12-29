package com.healthmonitor.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.healthmonitor.data.model.Medication
import java.util.Calendar

object AlarmScheduler {

    const val BP_ALARM_BASE_ID = 1000
    const val SUGAR_ALARM_BASE_ID = 1100
    const val MAX_DAILY_REMINDERS = 20

    private const val MAX_MEDICATION_REMINDERS = 24
    private const val MEDICATION_ALARM_BASE_ID = 10_000
    private const val MEDICATION_ALARM_RANGE = 9_000_000L
    private const val MAX_DAYS_SEARCH = 366

    internal fun medicationAlarmId(medicationId: Long, index: Int): Int {
        val offset = ((medicationId * 100L) + index) % MEDICATION_ALARM_RANGE
        return (MEDICATION_ALARM_BASE_ID + offset).toInt()
    }

    /**
     * Schedule medication alarm for specific times using AlarmManager.
     * Only the next occurrence of each reminder time is scheduled; after it fires
     * AlarmReceiver calls this method again to schedule the following one.
     */
    fun scheduleMedicationAlarm(context: Context, medication: Medication) {
        // Always drop old alarms first so removed/reduced reminder times do not stay armed.
        cancelMedicationAlarm(context, medication.id)

        if (!medication.reminderEnabled || medication.reminderTimes.isEmpty()) {
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        medication.reminderTimes.forEachIndexed { index, time ->
            val (hour, minute) = parseTime(time)
            val triggerTime = calculateNextAllowedAlarmTime(medication, hour, minute) ?: return@forEachIndexed
            val alarmId = medicationAlarmId(medication.id, index)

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

            setExactAlarmCompat(alarmManager, triggerTime, pendingIntent)

            android.util.Log.d("AlarmScheduler", "Scheduled alarm for ${medication.name} at $time, trigger: ${java.text.SimpleDateFormat("HH:mm dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(triggerTime))}")
        }
    }

    /**
     * Schedule blood pressure reminder alarm (re-scheduled daily by AlarmReceiver).
     */
    fun scheduleBloodPressureAlarm(context: Context, time: String, alarmId: Int = BP_ALARM_BASE_ID) {
        val (hour, minute) = parseTime(time)
        cancelBloodPressureAlarm(context, alarmId)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "BP_ALARM"
            putExtra("alarm_type", "blood_pressure")
            putExtra("time", time)
            putExtra("alarm_id", alarmId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = calculateNextAlarmTime(hour, minute)
        setExactAlarmCompat(alarmManager, triggerTime, pendingIntent)

        android.util.Log.d("AlarmScheduler", "Scheduled BP alarm at $time (id=$alarmId)")
    }

    /**
     * Schedule blood sugar reminder alarm (re-scheduled daily by AlarmReceiver).
     */
    fun scheduleBloodSugarAlarm(context: Context, time: String, alarmId: Int = SUGAR_ALARM_BASE_ID) {
        val (hour, minute) = parseTime(time)
        cancelBloodSugarAlarm(context, alarmId)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "SUGAR_ALARM"
            putExtra("alarm_type", "blood_sugar")
            putExtra("time", time)
            putExtra("alarm_id", alarmId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = calculateNextAlarmTime(hour, minute)
        setExactAlarmCompat(alarmManager, triggerTime, pendingIntent)

        android.util.Log.d("AlarmScheduler", "Scheduled Sugar alarm at $time (id=$alarmId)")
    }

    /**
     * Cancel medication alarm
     */
    fun cancelMedicationAlarm(context: Context, medicationId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (i in 0 until MAX_MEDICATION_REMINDERS) {
            try {
                val alarmId = medicationAlarmId(medicationId, i)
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
    fun cancelBloodPressureAlarm(context: Context, alarmId: Int = BP_ALARM_BASE_ID) {
        cancelAlarm(context, alarmId, "BP_ALARM")
    }

    /**
     * Cancel blood sugar alarm
     */
    fun cancelBloodSugarAlarm(context: Context, alarmId: Int = SUGAR_ALARM_BASE_ID) {
        cancelAlarm(context, alarmId, "SUGAR_ALARM")
    }

    fun cancelBloodPressureAlarms(context: Context) {
        for (i in 0 until MAX_DAILY_REMINDERS) {
            cancelBloodPressureAlarm(context, BP_ALARM_BASE_ID + i)
        }
    }

    fun cancelBloodSugarAlarms(context: Context) {
        for (i in 0 until MAX_DAILY_REMINDERS) {
            cancelBloodSugarAlarm(context, SUGAR_ALARM_BASE_ID + i)
        }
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

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        setExactAlarmCompat(alarmManager, System.currentTimeMillis(), pendingIntent)

        android.util.Log.d("AlarmScheduler", "Scheduled low stock check")
    }

    /**
     * Cancel all alarms
     */
    fun cancelAllAlarms(context: Context) {
        cancelBloodPressureAlarms(context)
        cancelBloodSugarAlarms(context)
        cancelAlarm(context, 2004, "LOW_STOCK_CHECK")
    }

    private fun cancelAlarm(context: Context, alarmId: Int, action: String) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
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

    private fun setExactAlarmCompat(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val canScheduleExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            // Fall back to an inexact alarm instead of crashing when the user revoked exact-alarm access.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private val TIME_REGEX = Regex("^([01]?\\d|2[0-3]):[0-5]\\d$")

    internal fun isValidTime(time: String): Boolean = TIME_REGEX.matches(time.trim())

    internal fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        val hour = (parts.getOrNull(0)?.toIntOrNull() ?: 8).coerceIn(0, 23)
        val minute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)
        return Pair(hour, minute)
    }

    private fun calculateNextAlarmTime(hour: Int, minute: Int, nowMs: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var scheduledTime = calendar.timeInMillis
        if (scheduledTime <= nowMs) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            scheduledTime = calendar.timeInMillis
        }
        return scheduledTime
    }

    /**
     * Returns the next timestamp (after [nowMs]) when this medication reminder is allowed,
     * skipping days excluded by weekly / every-other-day / course schedules.
     * Returns null when the schedule has no future occurrences (e.g. finished course).
     */
    internal fun calculateNextAllowedAlarmTime(
        medication: Medication,
        hour: Int,
        minute: Int,
        nowMs: Long = System.currentTimeMillis()
    ): Long? {
        for (dayOffset in 0 until MAX_DAYS_SEARCH) {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val candidate = calendar.timeInMillis
            if (candidate > nowMs && isAllowedToday(medication, candidate)) {
                return candidate
            }
        }
        return null
    }

    internal fun isAllowedToday(medication: Medication, nowMs: Long = System.currentTimeMillis()): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val todayDow = cal.get(Calendar.DAY_OF_WEEK) // 1=SUN .. 7=SAT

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
