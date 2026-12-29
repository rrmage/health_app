package com.healthmonitor.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.healthmonitor.data.model.AppSettings
import com.healthmonitor.data.model.BloodOxygenMeasurement
import com.healthmonitor.data.model.BloodPressureMeasurement
import com.healthmonitor.data.model.BloodSugarMeasurement
import com.healthmonitor.data.model.BodyTemperatureMeasurement
import com.healthmonitor.data.model.CholesterolMeasurement
import com.healthmonitor.data.model.CycleRecord
import com.healthmonitor.data.model.Medication
import com.healthmonitor.data.model.MedicationIntake
import com.healthmonitor.data.model.UricAcidMeasurement
import com.healthmonitor.data.model.WeightMeasurement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Adds a column to a table only if it does not already exist, making migrations
 * idempotent and safe against repeated application.
 */
private fun SupportSQLiteDatabase.addColumnIfNotExists(
    table: String,
    column: String,
    definition: String
) {
    val cursor = query("PRAGMA table_info($table)")
    var exists = false
    try {
        while (cursor.moveToNext()) {
            if (cursor.getString(1) == column) {
                exists = true
                break
            }
        }
    } finally {
        cursor.close()
    }
    if (!exists) {
        execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
    }
}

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
        // Add sugar reminder columns to settings (idempotent)
        db.addColumnIfNotExists("settings", "sugarReminderEnabled", "INTEGER NOT NULL DEFAULT 1")
        db.addColumnIfNotExists("settings", "sugarReminderTimes", "TEXT NOT NULL DEFAULT '08:00'")
        db.addColumnIfNotExists("settings", "sugarMeasurementsPerDay", "INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add new columns to blood_pressure_measurements (idempotent)
        db.addColumnIfNotExists("blood_pressure_measurements", "medicationNote", "TEXT NOT NULL DEFAULT ''")

        // Add new columns to blood_sugar_measurements (idempotent)
        db.addColumnIfNotExists("blood_sugar_measurements", "medicationNote", "TEXT NOT NULL DEFAULT ''")
        db.addColumnIfNotExists("blood_sugar_measurements", "foodNote", "TEXT NOT NULL DEFAULT ''")
        db.addColumnIfNotExists("blood_sugar_measurements", "breadUnits", "REAL NOT NULL DEFAULT 0.0")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add notificationSoundUri column to settings (idempotent)
        db.addColumnIfNotExists("settings", "notificationSoundUri", "TEXT NOT NULL DEFAULT 'default'")
    }
}

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS weight_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                weightKg REAL NOT NULL,
                heightCm REAL NOT NULL DEFAULT 0,
                timestamp INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
        """)
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.addColumnIfNotExists("medications", "scheduleType", "TEXT NOT NULL DEFAULT 'daily'")
        db.addColumnIfNotExists("medications", "scheduleDaysOfWeek", "TEXT NOT NULL DEFAULT ''")
        db.addColumnIfNotExists("medications", "courseDays", "INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS body_temperature_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                temperatureC REAL NOT NULL,
                timestamp INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS blood_oxygen_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                spo2Percent INTEGER NOT NULL,
                pulse INTEGER NOT NULL DEFAULT 0,
                timestamp INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS cholesterol_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                totalCholesterol REAL NOT NULL,
                ldl REAL NOT NULL DEFAULT 0.0,
                hdl REAL NOT NULL DEFAULT 0.0,
                triglycerides REAL NOT NULL DEFAULT 0.0,
                timestamp INTEGER NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
        """)
    }
}

val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS cycle_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                startEpochDay INTEGER NOT NULL,
                endEpochDay INTEGER,
                flowIntensity TEXT,
                symptoms TEXT,
                notes TEXT,
                createdAt INTEGER NOT NULL
            )
        """)
        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_cycle_records_startEpochDay ON cycle_records (startEpochDay)
        """)
    }
}

val MIGRATION_15_16 = object : Migration(15, 16) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Ensure app_settings table exists before adding column
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS app_settings (
                id INTEGER PRIMARY KEY NOT NULL,
                bpReminderEnabled INTEGER NOT NULL DEFAULT 1,
                bpReminderTimes TEXT NOT NULL DEFAULT '08:00',
                bpMeasurementsPerDay INTEGER NOT NULL DEFAULT 1,
                lowStockAlertEnabled INTEGER NOT NULL DEFAULT 1,
                purchaseReminderEnabled INTEGER NOT NULL DEFAULT 1,
                themeMode TEXT NOT NULL DEFAULT 'SYSTEM',
                backgroundMode TEXT NOT NULL DEFAULT 'GRADIENT_BLUE_PURPLE',
                languageCode TEXT NOT NULL DEFAULT 'system',
                notificationSoundUri TEXT NOT NULL DEFAULT 'default',
                sugarReminderEnabled INTEGER NOT NULL DEFAULT 1,
                sugarReminderTimes TEXT NOT NULL DEFAULT '08:00',
                sugarMeasurementsPerDay INTEGER NOT NULL DEFAULT 1,
                cycleTrackerEnabled INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.addColumnIfNotExists("app_settings", "cycleTrackerEnabled", "INTEGER NOT NULL DEFAULT 0")
    }
}

@Database(
    entities = [
        BloodPressureMeasurement::class,
        BloodSugarMeasurement::class,
        Medication::class,
        MedicationIntake::class,
        UricAcidMeasurement::class,
        WeightMeasurement::class,
        BodyTemperatureMeasurement::class,
        BloodOxygenMeasurement::class,
        CholesterolMeasurement::class,
        CycleRecord::class,
        AppSettings::class
    ],
    version = 16,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bloodPressureDao(): BloodPressureDao
    abstract fun bloodSugarDao(): BloodSugarDao
    abstract fun medicationDao(): MedicationDao
    abstract fun medicationIntakeDao(): MedicationIntakeDao
    abstract fun uricAcidDao(): UricAcidDao
    abstract fun weightMeasurementDao(): WeightMeasurementDao
    abstract fun bodyTemperatureDao(): BodyTemperatureDao
    abstract fun bloodOxygenDao(): BloodOxygenDao
    abstract fun cholesterolDao(): CholesterolDao
    abstract fun cycleRecordDao(): CycleRecordDao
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
                .addMigrations(MIGRATION_10_11, MIGRATION_9_10, MIGRATION_8_9, MIGRATION_7_8, MIGRATION_6_7, MIGRATION_5_6, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16)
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
