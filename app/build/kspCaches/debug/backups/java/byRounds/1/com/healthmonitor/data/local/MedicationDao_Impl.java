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
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.healthmonitor.data.model.Medication;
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
public final class MedicationDao_Impl implements MedicationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Medication> __insertionAdapterOfMedication;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<Medication> __deletionAdapterOfMedication;

  private final EntityDeletionOrUpdateAdapter<Medication> __updateAdapterOfMedication;

  public MedicationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMedication = new EntityInsertionAdapter<Medication>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `medications` (`id`,`name`,`dosage`,`timesPerDay`,`stockQuantity`,`minStockThreshold`,`lastPurchaseDate`,`purchaseIntervalDays`,`reminderEnabled`,`reminderTimes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Medication entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDosage());
        statement.bindLong(4, entity.getTimesPerDay());
        statement.bindLong(5, entity.getStockQuantity());
        statement.bindLong(6, entity.getMinStockThreshold());
        statement.bindLong(7, entity.getLastPurchaseDate());
        statement.bindLong(8, entity.getPurchaseIntervalDays());
        final int _tmp = entity.getReminderEnabled() ? 1 : 0;
        statement.bindLong(9, _tmp);
        final String _tmp_1 = __converters.fromStringList(entity.getReminderTimes());
        statement.bindString(10, _tmp_1);
      }
    };
    this.__deletionAdapterOfMedication = new EntityDeletionOrUpdateAdapter<Medication>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `medications` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Medication entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfMedication = new EntityDeletionOrUpdateAdapter<Medication>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `medications` SET `id` = ?,`name` = ?,`dosage` = ?,`timesPerDay` = ?,`stockQuantity` = ?,`minStockThreshold` = ?,`lastPurchaseDate` = ?,`purchaseIntervalDays` = ?,`reminderEnabled` = ?,`reminderTimes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Medication entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDosage());
        statement.bindLong(4, entity.getTimesPerDay());
        statement.bindLong(5, entity.getStockQuantity());
        statement.bindLong(6, entity.getMinStockThreshold());
        statement.bindLong(7, entity.getLastPurchaseDate());
        statement.bindLong(8, entity.getPurchaseIntervalDays());
        final int _tmp = entity.getReminderEnabled() ? 1 : 0;
        statement.bindLong(9, _tmp);
        final String _tmp_1 = __converters.fromStringList(entity.getReminderTimes());
        statement.bindString(10, _tmp_1);
        statement.bindLong(11, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final Medication medication, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMedication.insertAndReturnId(medication);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Medication medication, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMedication.handle(medication);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Medication medication, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMedication.handle(medication);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Medication>> getAllMedications() {
    final String _sql = "SELECT * FROM medications ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"medications"}, new Callable<List<Medication>>() {
      @Override
      @NonNull
      public List<Medication> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfTimesPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "timesPerDay");
          final int _cursorIndexOfStockQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "stockQuantity");
          final int _cursorIndexOfMinStockThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "minStockThreshold");
          final int _cursorIndexOfLastPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPurchaseDate");
          final int _cursorIndexOfPurchaseIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseIntervalDays");
          final int _cursorIndexOfReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderEnabled");
          final int _cursorIndexOfReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderTimes");
          final List<Medication> _result = new ArrayList<Medication>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medication _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final int _tmpTimesPerDay;
            _tmpTimesPerDay = _cursor.getInt(_cursorIndexOfTimesPerDay);
            final int _tmpStockQuantity;
            _tmpStockQuantity = _cursor.getInt(_cursorIndexOfStockQuantity);
            final int _tmpMinStockThreshold;
            _tmpMinStockThreshold = _cursor.getInt(_cursorIndexOfMinStockThreshold);
            final long _tmpLastPurchaseDate;
            _tmpLastPurchaseDate = _cursor.getLong(_cursorIndexOfLastPurchaseDate);
            final int _tmpPurchaseIntervalDays;
            _tmpPurchaseIntervalDays = _cursor.getInt(_cursorIndexOfPurchaseIntervalDays);
            final boolean _tmpReminderEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfReminderEnabled);
            _tmpReminderEnabled = _tmp != 0;
            final List<String> _tmpReminderTimes;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfReminderTimes);
            _tmpReminderTimes = __converters.toStringList(_tmp_1);
            _item = new Medication(_tmpId,_tmpName,_tmpDosage,_tmpTimesPerDay,_tmpStockQuantity,_tmpMinStockThreshold,_tmpLastPurchaseDate,_tmpPurchaseIntervalDays,_tmpReminderEnabled,_tmpReminderTimes);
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
  public Object getMedicationById(final long id,
      final Continuation<? super Medication> $completion) {
    final String _sql = "SELECT * FROM medications WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Medication>() {
      @Override
      @Nullable
      public Medication call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfTimesPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "timesPerDay");
          final int _cursorIndexOfStockQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "stockQuantity");
          final int _cursorIndexOfMinStockThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "minStockThreshold");
          final int _cursorIndexOfLastPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPurchaseDate");
          final int _cursorIndexOfPurchaseIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseIntervalDays");
          final int _cursorIndexOfReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderEnabled");
          final int _cursorIndexOfReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderTimes");
          final Medication _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final int _tmpTimesPerDay;
            _tmpTimesPerDay = _cursor.getInt(_cursorIndexOfTimesPerDay);
            final int _tmpStockQuantity;
            _tmpStockQuantity = _cursor.getInt(_cursorIndexOfStockQuantity);
            final int _tmpMinStockThreshold;
            _tmpMinStockThreshold = _cursor.getInt(_cursorIndexOfMinStockThreshold);
            final long _tmpLastPurchaseDate;
            _tmpLastPurchaseDate = _cursor.getLong(_cursorIndexOfLastPurchaseDate);
            final int _tmpPurchaseIntervalDays;
            _tmpPurchaseIntervalDays = _cursor.getInt(_cursorIndexOfPurchaseIntervalDays);
            final boolean _tmpReminderEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfReminderEnabled);
            _tmpReminderEnabled = _tmp != 0;
            final List<String> _tmpReminderTimes;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfReminderTimes);
            _tmpReminderTimes = __converters.toStringList(_tmp_1);
            _result = new Medication(_tmpId,_tmpName,_tmpDosage,_tmpTimesPerDay,_tmpStockQuantity,_tmpMinStockThreshold,_tmpLastPurchaseDate,_tmpPurchaseIntervalDays,_tmpReminderEnabled,_tmpReminderTimes);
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
  public Flow<List<Medication>> getLowStockMedications() {
    final String _sql = "SELECT * FROM medications WHERE stockQuantity < minStockThreshold";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"medications"}, new Callable<List<Medication>>() {
      @Override
      @NonNull
      public List<Medication> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfTimesPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "timesPerDay");
          final int _cursorIndexOfStockQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "stockQuantity");
          final int _cursorIndexOfMinStockThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "minStockThreshold");
          final int _cursorIndexOfLastPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPurchaseDate");
          final int _cursorIndexOfPurchaseIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseIntervalDays");
          final int _cursorIndexOfReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderEnabled");
          final int _cursorIndexOfReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderTimes");
          final List<Medication> _result = new ArrayList<Medication>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medication _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final int _tmpTimesPerDay;
            _tmpTimesPerDay = _cursor.getInt(_cursorIndexOfTimesPerDay);
            final int _tmpStockQuantity;
            _tmpStockQuantity = _cursor.getInt(_cursorIndexOfStockQuantity);
            final int _tmpMinStockThreshold;
            _tmpMinStockThreshold = _cursor.getInt(_cursorIndexOfMinStockThreshold);
            final long _tmpLastPurchaseDate;
            _tmpLastPurchaseDate = _cursor.getLong(_cursorIndexOfLastPurchaseDate);
            final int _tmpPurchaseIntervalDays;
            _tmpPurchaseIntervalDays = _cursor.getInt(_cursorIndexOfPurchaseIntervalDays);
            final boolean _tmpReminderEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfReminderEnabled);
            _tmpReminderEnabled = _tmp != 0;
            final List<String> _tmpReminderTimes;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfReminderTimes);
            _tmpReminderTimes = __converters.toStringList(_tmp_1);
            _item = new Medication(_tmpId,_tmpName,_tmpDosage,_tmpTimesPerDay,_tmpStockQuantity,_tmpMinStockThreshold,_tmpLastPurchaseDate,_tmpPurchaseIntervalDays,_tmpReminderEnabled,_tmpReminderTimes);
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
  public Flow<List<Medication>> getMedicationsNeedingPurchase() {
    final String _sql = "SELECT * FROM medications WHERE stockQuantity < minStockThreshold OR (julianday('now') - julianday(datetime(lastPurchaseDate/1000, 'unixepoch')) >= purchaseIntervalDays - 5)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"medications"}, new Callable<List<Medication>>() {
      @Override
      @NonNull
      public List<Medication> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDosage = CursorUtil.getColumnIndexOrThrow(_cursor, "dosage");
          final int _cursorIndexOfTimesPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "timesPerDay");
          final int _cursorIndexOfStockQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "stockQuantity");
          final int _cursorIndexOfMinStockThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "minStockThreshold");
          final int _cursorIndexOfLastPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPurchaseDate");
          final int _cursorIndexOfPurchaseIntervalDays = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseIntervalDays");
          final int _cursorIndexOfReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderEnabled");
          final int _cursorIndexOfReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderTimes");
          final List<Medication> _result = new ArrayList<Medication>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medication _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDosage;
            _tmpDosage = _cursor.getString(_cursorIndexOfDosage);
            final int _tmpTimesPerDay;
            _tmpTimesPerDay = _cursor.getInt(_cursorIndexOfTimesPerDay);
            final int _tmpStockQuantity;
            _tmpStockQuantity = _cursor.getInt(_cursorIndexOfStockQuantity);
            final int _tmpMinStockThreshold;
            _tmpMinStockThreshold = _cursor.getInt(_cursorIndexOfMinStockThreshold);
            final long _tmpLastPurchaseDate;
            _tmpLastPurchaseDate = _cursor.getLong(_cursorIndexOfLastPurchaseDate);
            final int _tmpPurchaseIntervalDays;
            _tmpPurchaseIntervalDays = _cursor.getInt(_cursorIndexOfPurchaseIntervalDays);
            final boolean _tmpReminderEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfReminderEnabled);
            _tmpReminderEnabled = _tmp != 0;
            final List<String> _tmpReminderTimes;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfReminderTimes);
            _tmpReminderTimes = __converters.toStringList(_tmp_1);
            _item = new Medication(_tmpId,_tmpName,_tmpDosage,_tmpTimesPerDay,_tmpStockQuantity,_tmpMinStockThreshold,_tmpLastPurchaseDate,_tmpPurchaseIntervalDays,_tmpReminderEnabled,_tmpReminderTimes);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
