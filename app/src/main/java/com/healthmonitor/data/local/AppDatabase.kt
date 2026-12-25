package com.healthmonitor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.healthmonitor.data.model.AppSettings
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.MedicationIntake
import com.healthmonitor.data.model.UricAcidMeasurement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS uric_acid_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                uricAcidLevel REAL NOT NULL,
                timestamp INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
        """)
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add medication_intake table
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS medication_intake (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                medicationId INTEGER NOT NULL,
                medicationName TEXT NOT NULL,
                dosage TEXT NOT NULL,
                scheduledTime INTEGER NOT NULL,
                takenTime INTEGER,
                isTaken INTEGER NOT NULL DEFAULT 0,
                note TEXT NOT NULL DEFAULT ''
            )
        """)
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // This migration is just for version bump to fix schema hash mismatch
        // No actual schema changes needed
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add sugar reminder columns to settings
        db.execSQL("ALTER TABLE settings ADD COLUMN sugarReminderEnabled INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE settings ADD COLUMN sugarReminderTimes TEXT NOT NULL DEFAULT '08:00'")
        db.execSQL("ALTER TABLE settings ADD COLUMN sugarMeasurementsPerDay INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add new columns to blood_pressure_measurements
        db.execSQL("ALTER TABLE blood_pressure_measurements ADD COLUMN medicationNote TEXT NOT NULL DEFAULT ''")

        // Add new columns to blood_sugar_measurements
        db.execSQL("ALTER TABLE blood_sugar_measurements ADD COLUMN medicationNote TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE blood_sugar_measurements ADD COLUMN foodNote TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE blood_sugar_measurements ADD COLUMN breadUnits REAL NOT NULL DEFAULT 0.0")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add notificationSoundUri column to settings
        db.execSQL("ALTER TABLE settings ADD COLUMN notificationSoundUri TEXT NOT NULL DEFAULT 'default'")
    }
}

@Database(
    entities = [
        BloodPressureMeasurement::class,
        BloodSugarMeasurement::class,
        Medication::class,
        MedicationIntake::class,
        UricAcidMeasurement::class,
        AppSettings::class
    ],
    version = 11,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bloodPressureDao(): BloodPressureDao
    abstract fun bloodSugarDao(): BloodSugarDao
    abstract fun medicationDao(): MedicationDao
    abstract fun medicationIntakeDao(): MedicationIntakeDao
    abstract fun uricAcidDao(): UricAcidDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "health_monitor_database"
                )
                .addMigrations(MIGRATION_10_11, MIGRATION_9_10, MIGRATION_8_9, MIGRATION_7_8, MIGRATION_6_7, MIGRATION_5_6)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            // Settings will be created on first access
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
