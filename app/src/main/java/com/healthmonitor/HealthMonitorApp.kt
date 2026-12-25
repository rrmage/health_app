package com.healthmonitor

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkManager
import com.healthmonitor.data.local.AppDatabase
import com.healthmonitor.worker.AlarmScheduler
import com.healthmonitor.worker.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HealthMonitorApp : Application(), Configuration.Provider {

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Schedule reminders after a short delay (after DB is ready)
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            scheduleAllReminders()
        }

        android.util.Log.d("HealthMonitorApp", "App initialized")
    }

    private suspend fun scheduleAllReminders() {
        try {
            val database = AppDatabase.getDatabase(this)
            val settings = database.settingsDao().getSettingsSync()

            // Cancel all existing alarms first
            AlarmScheduler.cancelAllAlarms(this)

            // Schedule BP alarms using AlarmManager
            settings?.bpReminderTimes?.filter { it.isNotEmpty() }?.forEach { time ->
                AlarmScheduler.scheduleBloodPressureAlarm(this, time)
                android.util.Log.d("HealthMonitorApp", "Scheduled BP alarm for $time")
            }

            // Schedule Sugar alarms using AlarmManager
            settings?.sugarReminderTimes?.filter { it.isNotEmpty() }?.forEach { time ->
                AlarmScheduler.scheduleBloodSugarAlarm(this, time)
                android.util.Log.d("HealthMonitorApp", "Scheduled Sugar alarm for $time")
            }

            // Schedule medication alarms using AlarmManager
            val medications = database.medicationDao().getAllMedications().first()
            android.util.Log.d("HealthMonitorApp", "Found ${medications.size} medications")
            medications.forEach { med ->
                android.util.Log.d("HealthMonitorApp", "Medication: ${med.name}, Enabled: ${med.reminderEnabled}, Times: ${med.reminderTimes}")
                if (med.reminderEnabled && med.reminderTimes.isNotEmpty()) {
                    AlarmScheduler.scheduleMedicationAlarm(this, med)
                    med.reminderTimes.filter { it.isNotEmpty() }.forEach { time ->
                        android.util.Log.d("HealthMonitorApp", "Scheduled ${med.name} alarm for $time")
                    }
                }
            }

            // Check low stock on app start (using WorkManager)
            NotificationScheduler.scheduleLowStockCheck(this)

            android.util.Log.d("HealthMonitorApp", "All alarms scheduled")
        } catch (e: Exception) {
            android.util.Log.e("HealthMonitorApp", "Error scheduling reminders: ${e.message}")
            e.printStackTrace()
        }
    }

    companion object {
        lateinit var instance: HealthMonitorApp
            private set
    }
}
