package com.healthmonitor.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile BloodPressureDao _bloodPressureDao;

  private volatile BloodSugarDao _bloodSugarDao;

  private volatile MedicationDao _medicationDao;

  private volatile MedicationIntakeDao _medicationIntakeDao;

  private volatile UricAcidDao _uricAcidDao;

  private volatile SettingsDao _settingsDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(11) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `blood_pressure_measurements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `systolic` INTEGER NOT NULL, `diastolic` INTEGER NOT NULL, `pulse` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `note` TEXT NOT NULL, `medicationNote` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `blood_sugar_measurements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `glucoseLevel` REAL NOT NULL, `measurementType` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `note` TEXT NOT NULL, `medicationNote` TEXT NOT NULL, `foodNote` TEXT NOT NULL, `breadUnits` REAL NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `medications` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `dosage` TEXT NOT NULL, `timesPerDay` INTEGER NOT NULL, `stockQuantity` INTEGER NOT NULL, `minStockThreshold` INTEGER NOT NULL, `lastPurchaseDate` INTEGER NOT NULL, `purchaseIntervalDays` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderTimes` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `medication_intake` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicationId` INTEGER NOT NULL, `medicationName` TEXT NOT NULL, `dosage` TEXT NOT NULL, `scheduledTime` INTEGER NOT NULL, `takenTime` INTEGER, `isTaken` INTEGER NOT NULL, `note` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `uric_acid_measurements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `uricAcidLevel` REAL NOT NULL, `timestamp` INTEGER NOT NULL, `note` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `settings` (`id` INTEGER NOT NULL, `bpReminderEnabled` INTEGER NOT NULL, `bpReminderTimes` TEXT NOT NULL, `bpMeasurementsPerDay` INTEGER NOT NULL, `lowStockAlertEnabled` INTEGER NOT NULL, `purchaseReminderEnabled` INTEGER NOT NULL, `themeMode` TEXT NOT NULL, `backgroundMode` TEXT NOT NULL, `languageCode` TEXT NOT NULL, `notificationSoundUri` TEXT NOT NULL, `sugarReminderEnabled` INTEGER NOT NULL, `sugarReminderTimes` TEXT NOT NULL, `sugarMeasurementsPerDay` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '5eee1a04d89475665451398227bfa7bc')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `blood_pressure_measurements`");
        db.execSQL("DROP TABLE IF EXISTS `blood_sugar_measurements`");
        db.execSQL("DROP TABLE IF EXISTS `medications`");
        db.execSQL("DROP TABLE IF EXISTS `medication_intake`");
        db.execSQL("DROP TABLE IF EXISTS `uric_acid_measurements`");
        db.execSQL("DROP TABLE IF EXISTS `settings`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsBloodPressureMeasurements = new HashMap<String, TableInfo.Column>(7);
        _columnsBloodPressureMeasurements.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodPressureMeasurements.put("systolic", new TableInfo.Column("systolic", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodPressureMeasurements.put("diastolic", new TableInfo.Column("diastolic", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodPressureMeasurements.put("pulse", new TableInfo.Column("pulse", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodPressureMeasurements.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodPressureMeasurements.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodPressureMeasurements.put("medicationNote", new TableInfo.Column("medicationNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBloodPressureMeasurements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBloodPressureMeasurements = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBloodPressureMeasurements = new TableInfo("blood_pressure_measurements", _columnsBloodPressureMeasurements, _foreignKeysBloodPressureMeasurements, _indicesBloodPressureMeasurements);
        final TableInfo _existingBloodPressureMeasurements = TableInfo.read(db, "blood_pressure_measurements");
        if (!_infoBloodPressureMeasurements.equals(_existingBloodPressureMeasurements)) {
          return new RoomOpenHelper.ValidationResult(false, "blood_pressure_measurements(com.healthmonitor.data.model.BloodPressureMeasurement).\n"
                  + " Expected:\n" + _infoBloodPressureMeasurements + "\n"
                  + " Found:\n" + _existingBloodPressureMeasurements);
        }
        final HashMap<String, TableInfo.Column> _columnsBloodSugarMeasurements = new HashMap<String, TableInfo.Column>(8);
        _columnsBloodSugarMeasurements.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("glucoseLevel", new TableInfo.Column("glucoseLevel", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("measurementType", new TableInfo.Column("measurementType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("medicationNote", new TableInfo.Column("medicationNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("foodNote", new TableInfo.Column("foodNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBloodSugarMeasurements.put("breadUnits", new TableInfo.Column("breadUnits", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBloodSugarMeasurements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBloodSugarMeasurements = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBloodSugarMeasurements = new TableInfo("blood_sugar_measurements", _columnsBloodSugarMeasurements, _foreignKeysBloodSugarMeasurements, _indicesBloodSugarMeasurements);
        final TableInfo _existingBloodSugarMeasurements = TableInfo.read(db, "blood_sugar_measurements");
        if (!_infoBloodSugarMeasurements.equals(_existingBloodSugarMeasurements)) {
          return new RoomOpenHelper.ValidationResult(false, "blood_sugar_measurements(com.healthmonitor.data.model.BloodSugarMeasurement).\n"
                  + " Expected:\n" + _infoBloodSugarMeasurements + "\n"
                  + " Found:\n" + _existingBloodSugarMeasurements);
        }
        final HashMap<String, TableInfo.Column> _columnsMedications = new HashMap<String, TableInfo.Column>(10);
        _columnsMedications.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("dosage", new TableInfo.Column("dosage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("timesPerDay", new TableInfo.Column("timesPerDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("stockQuantity", new TableInfo.Column("stockQuantity", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("minStockThreshold", new TableInfo.Column("minStockThreshold", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("lastPurchaseDate", new TableInfo.Column("lastPurchaseDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("purchaseIntervalDays", new TableInfo.Column("purchaseIntervalDays", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("reminderEnabled", new TableInfo.Column("reminderEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("reminderTimes", new TableInfo.Column("reminderTimes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedications = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedications = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedications = new TableInfo("medications", _columnsMedications, _foreignKeysMedications, _indicesMedications);
        final TableInfo _existingMedications = TableInfo.read(db, "medications");
        if (!_infoMedications.equals(_existingMedications)) {
          return new RoomOpenHelper.ValidationResult(false, "medications(com.healthmonitor.data.model.Medication).\n"
                  + " Expected:\n" + _infoMedications + "\n"
                  + " Found:\n" + _existingMedications);
        }
        final HashMap<String, TableInfo.Column> _columnsMedicationIntake = new HashMap<String, TableInfo.Column>(8);
        _columnsMedicationIntake.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("medicationId", new TableInfo.Column("medicationId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("medicationName", new TableInfo.Column("medicationName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("dosage", new TableInfo.Column("dosage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("scheduledTime", new TableInfo.Column("scheduledTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("takenTime", new TableInfo.Column("takenTime", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("isTaken", new TableInfo.Column("isTaken", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicationIntake.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedicationIntake = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedicationIntake = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedicationIntake = new TableInfo("medication_intake", _columnsMedicationIntake, _foreignKeysMedicationIntake, _indicesMedicationIntake);
        final TableInfo _existingMedicationIntake = TableInfo.read(db, "medication_intake");
        if (!_infoMedicationIntake.equals(_existingMedicationIntake)) {
          return new RoomOpenHelper.ValidationResult(false, "medication_intake(com.healthmonitor.data.model.MedicationIntake).\n"
                  + " Expected:\n" + _infoMedicationIntake + "\n"
                  + " Found:\n" + _existingMedicationIntake);
        }
        final HashMap<String, TableInfo.Column> _columnsUricAcidMeasurements = new HashMap<String, TableInfo.Column>(4);
        _columnsUricAcidMeasurements.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUricAcidMeasurements.put("uricAcidLevel", new TableInfo.Column("uricAcidLevel", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUricAcidMeasurements.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUricAcidMeasurements.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUricAcidMeasurements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUricAcidMeasurements = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUricAcidMeasurements = new TableInfo("uric_acid_measurements", _columnsUricAcidMeasurements, _foreignKeysUricAcidMeasurements, _indicesUricAcidMeasurements);
        final TableInfo _existingUricAcidMeasurements = TableInfo.read(db, "uric_acid_measurements");
        if (!_infoUricAcidMeasurements.equals(_existingUricAcidMeasurements)) {
          return new RoomOpenHelper.ValidationResult(false, "uric_acid_measurements(com.healthmonitor.data.model.UricAcidMeasurement).\n"
                  + " Expected:\n" + _infoUricAcidMeasurements + "\n"
                  + " Found:\n" + _existingUricAcidMeasurements);
        }
        final HashMap<String, TableInfo.Column> _columnsSettings = new HashMap<String, TableInfo.Column>(13);
        _columnsSettings.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("bpReminderEnabled", new TableInfo.Column("bpReminderEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("bpReminderTimes", new TableInfo.Column("bpReminderTimes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("bpMeasurementsPerDay", new TableInfo.Column("bpMeasurementsPerDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("lowStockAlertEnabled", new TableInfo.Column("lowStockAlertEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("purchaseReminderEnabled", new TableInfo.Column("purchaseReminderEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("themeMode", new TableInfo.Column("themeMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("backgroundMode", new TableInfo.Column("backgroundMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("languageCode", new TableInfo.Column("languageCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("notificationSoundUri", new TableInfo.Column("notificationSoundUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("sugarReminderEnabled", new TableInfo.Column("sugarReminderEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("sugarReminderTimes", new TableInfo.Column("sugarReminderTimes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSettings.put("sugarMeasurementsPerDay", new TableInfo.Column("sugarMeasurementsPerDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSettings = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSettings = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSettings = new TableInfo("settings", _columnsSettings, _foreignKeysSettings, _indicesSettings);
        final TableInfo _existingSettings = TableInfo.read(db, "settings");
        if (!_infoSettings.equals(_existingSettings)) {
          return new RoomOpenHelper.ValidationResult(false, "settings(com.healthmonitor.data.model.AppSettings).\n"
                  + " Expected:\n" + _infoSettings + "\n"
                  + " Found:\n" + _existingSettings);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "5eee1a04d89475665451398227bfa7bc", "ca5bb4da77b99b3fc30ba055bd38c5d7");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "blood_pressure_measurements","blood_sugar_measurements","medications","medication_intake","uric_acid_measurements","settings");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `blood_pressure_measurements`");
      _db.execSQL("DELETE FROM `blood_sugar_measurements`");
      _db.execSQL("DELETE FROM `medications`");
      _db.execSQL("DELETE FROM `medication_intake`");
      _db.execSQL("DELETE FROM `uric_acid_measurements`");
      _db.execSQL("DELETE FROM `settings`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(BloodPressureDao.class, BloodPressureDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BloodSugarDao.class, BloodSugarDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicationDao.class, MedicationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicationIntakeDao.class, MedicationIntakeDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UricAcidDao.class, UricAcidDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SettingsDao.class, SettingsDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public BloodPressureDao bloodPressureDao() {
    if (_bloodPressureDao != null) {
      return _bloodPressureDao;
    } else {
      synchronized(this) {
        if(_bloodPressureDao == null) {
          _bloodPressureDao = new BloodPressureDao_Impl(this);
        }
        return _bloodPressureDao;
      }
    }
  }

  @Override
  public BloodSugarDao bloodSugarDao() {
    if (_bloodSugarDao != null) {
      return _bloodSugarDao;
    } else {
      synchronized(this) {
        if(_bloodSugarDao == null) {
          _bloodSugarDao = new BloodSugarDao_Impl(this);
        }
        return _bloodSugarDao;
      }
    }
  }

  @Override
  public MedicationDao medicationDao() {
    if (_medicationDao != null) {
      return _medicationDao;
    } else {
      synchronized(this) {
        if(_medicationDao == null) {
          _medicationDao = new MedicationDao_Impl(this);
        }
        return _medicationDao;
      }
    }
  }

  @Override
  public MedicationIntakeDao medicationIntakeDao() {
    if (_medicationIntakeDao != null) {
      return _medicationIntakeDao;
    } else {
      synchronized(this) {
        if(_medicationIntakeDao == null) {
          _medicationIntakeDao = new MedicationIntakeDao_Impl(this);
        }
        return _medicationIntakeDao;
      }
    }
  }

  @Override
  public UricAcidDao uricAcidDao() {
    if (_uricAcidDao != null) {
      return _uricAcidDao;
    } else {
      synchronized(this) {
        if(_uricAcidDao == null) {
          _uricAcidDao = new UricAcidDao_Impl(this);
        }
        return _uricAcidDao;
      }
    }
  }

  @Override
  public SettingsDao settingsDao() {
    if (_settingsDao != null) {
      return _settingsDao;
    } else {
      synchronized(this) {
        if(_settingsDao == null) {
          _settingsDao = new SettingsDao_Impl(this);
        }
        return _settingsDao;
      }
    }
  }
}
