package com.healthmonitor.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.healthmonitor.data.model.BloodSugarMeasurement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BloodSugarDao_Impl implements BloodSugarDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BloodSugarMeasurement> __insertionAdapterOfBloodSugarMeasurement;

  private final EntityDeletionOrUpdateAdapter<BloodSugarMeasurement> __deletionAdapterOfBloodSugarMeasurement;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBeforeDate;

  public BloodSugarDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBloodSugarMeasurement = new EntityInsertionAdapter<BloodSugarMeasurement>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `blood_sugar_measurements` (`id`,`glucoseLevel`,`measurementType`,`timestamp`,`note`,`medicationNote`,`foodNote`,`breadUnits`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BloodSugarMeasurement entity) {
        statement.bindLong(1, entity.getId());
        statement.bindDouble(2, entity.getGlucoseLevel());
        statement.bindString(3, entity.getMeasurementType());
        statement.bindLong(4, entity.getTimestamp());
        statement.bindString(5, entity.getNote());
        statement.bindString(6, entity.getMedicationNote());
        statement.bindString(7, entity.getFoodNote());
        statement.bindDouble(8, entity.getBreadUnits());
      }
    };
    this.__deletionAdapterOfBloodSugarMeasurement = new EntityDeletionOrUpdateAdapter<BloodSugarMeasurement>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `blood_sugar_measurements` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BloodSugarMeasurement entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteBeforeDate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM blood_sugar_measurements WHERE timestamp < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final BloodSugarMeasurement measurement,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfBloodSugarMeasurement.insertAndReturnId(measurement);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final BloodSugarMeasurement measurement,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfBloodSugarMeasurement.handle(measurement);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteBeforeDate(final long beforeDate,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBeforeDate.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, beforeDate);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteBeforeDate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BloodSugarMeasurement>> getAllMeasurements() {
    final String _sql = "SELECT * FROM blood_sugar_measurements ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"blood_sugar_measurements"}, new Callable<List<BloodSugarMeasurement>>() {
      @Override
      @NonNull
      public List<BloodSugarMeasurement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfGlucoseLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "glucoseLevel");
          final int _cursorIndexOfMeasurementType = CursorUtil.getColumnIndexOrThrow(_cursor, "measurementType");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfMedicationNote = CursorUtil.getColumnIndexOrThrow(_cursor, "medicationNote");
          final int _cursorIndexOfFoodNote = CursorUtil.getColumnIndexOrThrow(_cursor, "foodNote");
          final int _cursorIndexOfBreadUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "breadUnits");
          final List<BloodSugarMeasurement> _result = new ArrayList<BloodSugarMeasurement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BloodSugarMeasurement _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final double _tmpGlucoseLevel;
            _tmpGlucoseLevel = _cursor.getDouble(_cursorIndexOfGlucoseLevel);
            final String _tmpMeasurementType;
            _tmpMeasurementType = _cursor.getString(_cursorIndexOfMeasurementType);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final String _tmpMedicationNote;
            _tmpMedicationNote = _cursor.getString(_cursorIndexOfMedicationNote);
            final String _tmpFoodNote;
            _tmpFoodNote = _cursor.getString(_cursorIndexOfFoodNote);
            final double _tmpBreadUnits;
            _tmpBreadUnits = _cursor.getDouble(_cursorIndexOfBreadUnits);
            _item = new BloodSugarMeasurement(_tmpId,_tmpGlucoseLevel,_tmpMeasurementType,_tmpTimestamp,_tmpNote,_tmpMedicationNote,_tmpFoodNote,_tmpBreadUnits);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<BloodSugarMeasurement>> getMeasurementsByDateRange(final long startDate,
      final long endDate) {
    final String _sql = "SELECT * FROM blood_sugar_measurements WHERE timestamp >= ? AND timestamp < ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startDate);
    _argIndex = 2;
    _statement.bindLong(_argIndex, endDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"blood_sugar_measurements"}, new Callable<List<BloodSugarMeasurement>>() {
      @Override
      @NonNull
      public List<BloodSugarMeasurement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfGlucoseLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "glucoseLevel");
          final int _cursorIndexOfMeasurementType = CursorUtil.getColumnIndexOrThrow(_cursor, "measurementType");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfMedicationNote = CursorUtil.getColumnIndexOrThrow(_cursor, "medicationNote");
          final int _cursorIndexOfFoodNote = CursorUtil.getColumnIndexOrThrow(_cursor, "foodNote");
          final int _cursorIndexOfBreadUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "breadUnits");
          final List<BloodSugarMeasurement> _result = new ArrayList<BloodSugarMeasurement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BloodSugarMeasurement _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final double _tmpGlucoseLevel;
            _tmpGlucoseLevel = _cursor.getDouble(_cursorIndexOfGlucoseLevel);
            final String _tmpMeasurementType;
            _tmpMeasurementType = _cursor.getString(_cursorIndexOfMeasurementType);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final String _tmpMedicationNote;
            _tmpMedicationNote = _cursor.getString(_cursorIndexOfMedicationNote);
            final String _tmpFoodNote;
            _tmpFoodNote = _cursor.getString(_cursorIndexOfFoodNote);
            final double _tmpBreadUnits;
            _tmpBreadUnits = _cursor.getDouble(_cursorIndexOfBreadUnits);
            _item = new BloodSugarMeasurement(_tmpId,_tmpGlucoseLevel,_tmpMeasurementType,_tmpTimestamp,_tmpNote,_tmpMedicationNote,_tmpFoodNote,_tmpBreadUnits);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getMeasurementById(final long id,
      final Continuation<? super BloodSugarMeasurement> $completion) {
    final String _sql = "SELECT * FROM blood_sugar_measurements WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BloodSugarMeasurement>() {
      @Override
      @Nullable
      public BloodSugarMeasurement call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfGlucoseLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "glucoseLevel");
          final int _cursorIndexOfMeasurementType = CursorUtil.getColumnIndexOrThrow(_cursor, "measurementType");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfMedicationNote = CursorUtil.getColumnIndexOrThrow(_cursor, "medicationNote");
          final int _cursorIndexOfFoodNote = CursorUtil.getColumnIndexOrThrow(_cursor, "foodNote");
          final int _cursorIndexOfBreadUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "breadUnits");
          final BloodSugarMeasurement _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final double _tmpGlucoseLevel;
            _tmpGlucoseLevel = _cursor.getDouble(_cursorIndexOfGlucoseLevel);
            final String _tmpMeasurementType;
            _tmpMeasurementType = _cursor.getString(_cursorIndexOfMeasurementType);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final String _tmpMedicationNote;
            _tmpMedicationNote = _cursor.getString(_cursorIndexOfMedicationNote);
            final String _tmpFoodNote;
            _tmpFoodNote = _cursor.getString(_cursorIndexOfFoodNote);
            final double _tmpBreadUnits;
            _tmpBreadUnits = _cursor.getDouble(_cursorIndexOfBreadUnits);
            _result = new BloodSugarMeasurement(_tmpId,_tmpGlucoseLevel,_tmpMeasurementType,_tmpTimestamp,_tmpNote,_tmpMedicationNote,_tmpFoodNote,_tmpBreadUnits);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getMeasurementsByDateRangeSync(final long startDate, final long endDate,
      final Continuation<? super List<BloodSugarMeasurement>> $completion) {
    final String _sql = "SELECT * FROM blood_sugar_measurements WHERE timestamp >= ? AND timestamp < ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startDate);
    _argIndex = 2;
    _statement.bindLong(_argIndex, endDate);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BloodSugarMeasurement>>() {
      @Override
      @NonNull
      public List<BloodSugarMeasurement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfGlucoseLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "glucoseLevel");
          final int _cursorIndexOfMeasurementType = CursorUtil.getColumnIndexOrThrow(_cursor, "measurementType");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfMedicationNote = CursorUtil.getColumnIndexOrThrow(_cursor, "medicationNote");
          final int _cursorIndexOfFoodNote = CursorUtil.getColumnIndexOrThrow(_cursor, "foodNote");
          final int _cursorIndexOfBreadUnits = CursorUtil.getColumnIndexOrThrow(_cursor, "breadUnits");
          final List<BloodSugarMeasurement> _result = new ArrayList<BloodSugarMeasurement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BloodSugarMeasurement _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final double _tmpGlucoseLevel;
            _tmpGlucoseLevel = _cursor.getDouble(_cursorIndexOfGlucoseLevel);
            final String _tmpMeasurementType;
            _tmpMeasurementType = _cursor.getString(_cursorIndexOfMeasurementType);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final String _tmpMedicationNote;
            _tmpMedicationNote = _cursor.getString(_cursorIndexOfMedicationNote);
            final String _tmpFoodNote;
            _tmpFoodNote = _cursor.getString(_cursorIndexOfFoodNote);
            final double _tmpBreadUnits;
            _tmpBreadUnits = _cursor.getDouble(_cursorIndexOfBreadUnits);
            _item = new BloodSugarMeasurement(_tmpId,_tmpGlucoseLevel,_tmpMeasurementType,_tmpTimestamp,_tmpNote,_tmpMedicationNote,_tmpFoodNote,_tmpBreadUnits);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
