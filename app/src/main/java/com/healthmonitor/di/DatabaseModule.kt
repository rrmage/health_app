package com.healthmonitor.di

import android.content.Context
import androidx.room.Room
import com.healthmonitor.data.local.AppDatabase
import com.healthmonitor.data.repository.DefaultHealthRepository
import com.healthmonitor.data.repository.HealthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "health_monitor_database"
        )
            .addMigrations(
                com.healthmonitor.data.local.MIGRATION_10_11,
                com.healthmonitor.data.local.MIGRATION_9_10,
                com.healthmonitor.data.local.MIGRATION_8_9,
                com.healthmonitor.data.local.MIGRATION_7_8,
                com.healthmonitor.data.local.MIGRATION_6_7,
                com.healthmonitor.data.local.MIGRATION_5_6,
                com.healthmonitor.data.local.MIGRATION_11_12,
                com.healthmonitor.data.local.MIGRATION_12_13,
                com.healthmonitor.data.local.MIGRATION_13_14,
                com.healthmonitor.data.local.MIGRATION_14_15,
                com.healthmonitor.data.local.MIGRATION_15_16
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideHealthRepository(
        appDatabase: AppDatabase
    ): HealthRepository {
        return DefaultHealthRepository(
            bloodPressureDao = appDatabase.bloodPressureDao(),
            bloodSugarDao = appDatabase.bloodSugarDao(),
            uricAcidDao = appDatabase.uricAcidDao(),
            weightMeasurementDao = appDatabase.weightMeasurementDao(),
            bodyTemperatureDao = appDatabase.bodyTemperatureDao(),
            bloodOxygenDao = appDatabase.bloodOxygenDao(),
            cholesterolDao = appDatabase.cholesterolDao(),
            cycleRecordDao = appDatabase.cycleRecordDao(),
            medicationDao = appDatabase.medicationDao(),
            medicationIntakeDao = appDatabase.medicationIntakeDao(),
            settingsDao = appDatabase.settingsDao()
        )
    }
}