package com.healthmonitor.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.healthmonitor.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * AlarmManager alarms do not survive a reboot or a manual clock/timezone change.
 * Re-register all reminder alarms from persisted settings and medications.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> Unit
            else -> return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val settings = db.settingsDao().getSettingsSync()

                AlarmScheduler.cancelBloodPressureAlarms(context)
                AlarmScheduler.cancelBloodSugarAlarms(context)

                if (settings?.bpReminderEnabled == true) {
                    settings.bpReminderTimes
                        .take(AlarmScheduler.MAX_DAILY_REMINDERS)
                        .forEachIndexed { index, time ->
                            AlarmScheduler.scheduleBloodPressureAlarm(
                                context,
                                time,
                                AlarmScheduler.BP_ALARM_BASE_ID + index
                            )
                        }
                }

                if (settings?.sugarReminderEnabled == true) {
                    settings.sugarReminderTimes
                        .take(AlarmScheduler.MAX_DAILY_REMINDERS)
                        .forEachIndexed { index, time ->
                            AlarmScheduler.scheduleBloodSugarAlarm(
                                context,
                                time,
                                AlarmScheduler.SUGAR_ALARM_BASE_ID + index
                            )
                        }
                }

                db.medicationDao().getAllMedications().first().forEach { medication ->
                    AlarmScheduler.scheduleMedicationAlarm(context, medication)
                }
            } catch (e: Exception) {
                android.util.Log.e("BootReceiver", "Failed to restore alarms: ${e.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }
}
