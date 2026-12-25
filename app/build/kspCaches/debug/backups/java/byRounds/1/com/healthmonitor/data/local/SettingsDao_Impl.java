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
import com.healthmonitor.data.model.AppSettings;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SettingsDao_Impl implements SettingsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppSettings> __insertionAdapterOfAppSettings;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<AppSettings> __updateAdapterOfAppSettings;

  public SettingsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppSettings = new EntityInsertionAdapter<AppSettings>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `settings` (`id`,`bpReminderEnabled`,`bpReminderTimes`,`bpMeasurementsPerDay`,`lowStockAlertEnabled`,`purchaseReminderEnabled`,`themeMode`,`backgroundMode`,`languageCode`,`notificationSoundUri`,`sugarReminderEnabled`,`sugarReminderTimes`,`sugarMeasurementsPerDay`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppSettings entity) {
        statement.bindLong(1, entity.getId());
        final int _tmp = entity.getBpReminderEnabled() ? 1 : 0;
        statement.bindLong(2, _tmp);
        final String _tmp_1 = __converters.fromStringList(entity.getBpReminderTimes());
        statement.bindString(3, _tmp_1);
        statement.bindLong(4, entity.getBpMeasurementsPerDay());
        final int _tmp_2 = entity.getLowStockAlertEnabled() ? 1 : 0;
        statement.bindLong(5, _tmp_2);
        final int _tmp_3 = entity.getPurchaseReminderEnabled() ? 1 : 0;
        statement.bindLong(6, _tmp_3);
        statement.bindString(7, entity.getThemeMode());
        statement.bindString(8, entity.getBackgroundMode());
        statement.bindString(9, entity.getLanguageCode());
        statement.bindString(10, entity.getNotificationSoundUri());
        final int _tmp_4 = entity.getSugarReminderEnabled() ? 1 : 0;
        statement.bindLong(11, _tmp_4);
        final String _tmp_5 = __converters.fromStringList(entity.getSugarReminderTimes());
        statement.bindString(12, _tmp_5);
        statement.bindLong(13, entity.getSugarMeasurementsPerDay());
      }
    };
    this.__updateAdapterOfAppSettings = new EntityDeletionOrUpdateAdapter<AppSettings>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `settings` SET `id` = ?,`bpReminderEnabled` = ?,`bpReminderTimes` = ?,`bpMeasurementsPerDay` = ?,`lowStockAlertEnabled` = ?,`purchaseReminderEnabled` = ?,`themeMode` = ?,`backgroundMode` = ?,`languageCode` = ?,`notificationSoundUri` = ?,`sugarReminderEnabled` = ?,`sugarReminderTimes` = ?,`sugarMeasurementsPerDay` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppSettings entity) {
        statement.bindLong(1, entity.getId());
        final int _tmp = entity.getBpReminderEnabled() ? 1 : 0;
        statement.bindLong(2, _tmp);
        final String _tmp_1 = __converters.fromStringList(entity.getBpReminderTimes());
        statement.bindString(3, _tmp_1);
        statement.bindLong(4, entity.getBpMeasurementsPerDay());
        final int _tmp_2 = entity.getLowStockAlertEnabled() ? 1 : 0;
        statement.bindLong(5, _tmp_2);
        final int _tmp_3 = entity.getPurchaseReminderEnabled() ? 1 : 0;
        statement.bindLong(6, _tmp_3);
        statement.bindString(7, entity.getThemeMode());
        statement.bindString(8, entity.getBackgroundMode());
        statement.bindString(9, entity.getLanguageCode());
        statement.bindString(10, entity.getNotificationSoundUri());
        final int _tmp_4 = entity.getSugarReminderEnabled() ? 1 : 0;
        statement.bindLong(11, _tmp_4);
        final String _tmp_5 = __converters.fromStringList(entity.getSugarReminderTimes());
        statement.bindString(12, _tmp_5);
        statement.bindLong(13, entity.getSugarMeasurementsPerDay());
        statement.bindLong(14, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final AppSettings settings, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppSettings.insert(settings);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final AppSettings settings, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfAppSettings.handle(settings);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<AppSettings> getSettings() {
    final String _sql = "SELECT * FROM settings WHERE id = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"settings"}, new Callable<AppSettings>() {
      @Override
      @Nullable
      public AppSettings call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBpReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "bpReminderEnabled");
          final int _cursorIndexOfBpReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "bpReminderTimes");
          final int _cursorIndexOfBpMeasurementsPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "bpMeasurementsPerDay");
          final int _cursorIndexOfLowStockAlertEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "lowStockAlertEnabled");
          final int _cursorIndexOfPurchaseReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseReminderEnabled");
          final int _cursorIndexOfThemeMode = CursorUtil.getColumnIndexOrThrow(_cursor, "themeMode");
          final int _cursorIndexOfBackgroundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "backgroundMode");
          final int _cursorIndexOfLanguageCode = CursorUtil.getColumnIndexOrThrow(_cursor, "languageCode");
          final int _cursorIndexOfNotificationSoundUri = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationSoundUri");
          final int _cursorIndexOfSugarReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarReminderEnabled");
          final int _cursorIndexOfSugarReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarReminderTimes");
          final int _cursorIndexOfSugarMeasurementsPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarMeasurementsPerDay");
          final AppSettings _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final boolean _tmpBpReminderEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfBpReminderEnabled);
            _tmpBpReminderEnabled = _tmp != 0;
            final List<String> _tmpBpReminderTimes;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfBpReminderTimes);
            _tmpBpReminderTimes = __converters.toStringList(_tmp_1);
            final int _tmpBpMeasurementsPerDay;
            _tmpBpMeasurementsPerDay = _cursor.getInt(_cursorIndexOfBpMeasurementsPerDay);
            final boolean _tmpLowStockAlertEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfLowStockAlertEnabled);
            _tmpLowStockAlertEnabled = _tmp_2 != 0;
            final boolean _tmpPurchaseReminderEnabled;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfPurchaseReminderEnabled);
            _tmpPurchaseReminderEnabled = _tmp_3 != 0;
            final String _tmpThemeMode;
            _tmpThemeMode = _cursor.getString(_cursorIndexOfThemeMode);
            final String _tmpBackgroundMode;
            _tmpBackgroundMode = _cursor.getString(_cursorIndexOfBackgroundMode);
            final String _tmpLanguageCode;
            _tmpLanguageCode = _cursor.getString(_cursorIndexOfLanguageCode);
            final String _tmpNotificationSoundUri;
            _tmpNotificationSoundUri = _cursor.getString(_cursorIndexOfNotificationSoundUri);
            final boolean _tmpSugarReminderEnabled;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfSugarReminderEnabled);
            _tmpSugarReminderEnabled = _tmp_4 != 0;
            final List<String> _tmpSugarReminderTimes;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfSugarReminderTimes);
            _tmpSugarReminderTimes = __converters.toStringList(_tmp_5);
            final int _tmpSugarMeasurementsPerDay;
            _tmpSugarMeasurementsPerDay = _cursor.getInt(_cursorIndexOfSugarMeasurementsPerDay);
            _result = new AppSettings(_tmpId,_tmpBpReminderEnabled,_tmpBpReminderTimes,_tmpBpMeasurementsPerDay,_tmpLowStockAlertEnabled,_tmpPurchaseReminderEnabled,_tmpThemeMode,_tmpBackgroundMode,_tmpLanguageCode,_tmpNotificationSoundUri,_tmpSugarReminderEnabled,_tmpSugarReminderTimes,_tmpSugarMeasurementsPerDay);
          } else {
            _result = null;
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
  public Object getSettingsSync(final Continuation<? super AppSettings> $completion) {
    final String _sql = "SELECT * FROM settings WHERE id = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AppSettings>() {
      @Override
      @Nullable
      public AppSettings call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBpReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "bpReminderEnabled");
          final int _cursorIndexOfBpReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "bpReminderTimes");
          final int _cursorIndexOfBpMeasurementsPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "bpMeasurementsPerDay");
          final int _cursorIndexOfLowStockAlertEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "lowStockAlertEnabled");
          final int _cursorIndexOfPurchaseReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseReminderEnabled");
          final int _cursorIndexOfThemeMode = CursorUtil.getColumnIndexOrThrow(_cursor, "themeMode");
          final int _cursorIndexOfBackgroundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "backgroundMode");
          final int _cursorIndexOfLanguageCode = CursorUtil.getColumnIndexOrThrow(_cursor, "languageCode");
          final int _cursorIndexOfNotificationSoundUri = CursorUtil.getColumnIndexOrThrow(_cursor, "notificationSoundUri");
          final int _cursorIndexOfSugarReminderEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarReminderEnabled");
          final int _cursorIndexOfSugarReminderTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarReminderTimes");
          final int _cursorIndexOfSugarMeasurementsPerDay = CursorUtil.getColumnIndexOrThrow(_cursor, "sugarMeasurementsPerDay");
          final AppSettings _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final boolean _tmpBpReminderEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfBpReminderEnabled);
            _tmpBpReminderEnabled = _tmp != 0;
            final List<String> _tmpBpReminderTimes;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfBpReminderTimes);
            _tmpBpReminderTimes = __converters.toStringList(_tmp_1);
            final int _tmpBpMeasurementsPerDay;
            _tmpBpMeasurementsPerDay = _cursor.getInt(_cursorIndexOfBpMeasurementsPerDay);
            final boolean _tmpLowStockAlertEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfLowStockAlertEnabled);
            _tmpLowStockAlertEnabled = _tmp_2 != 0;
            final boolean _tmpPurchaseReminderEnabled;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfPurchaseReminderEnabled);
            _tmpPurchaseReminderEnabled = _tmp_3 != 0;
            final String _tmpThemeMode;
            _tmpThemeMode = _cursor.getString(_cursorIndexOfThemeMode);
            final String _tmpBackgroundMode;
            _tmpBackgroundMode = _cursor.getString(_cursorIndexOfBackgroundMode);
            final String _tmpLanguageCode;
            _tmpLanguageCode = _cursor.getString(_cursorIndexOfLanguageCode);
            final String _tmpNotificationSoundUri;
            _tmpNotificationSoundUri = _cursor.getString(_cursorIndexOfNotificationSoundUri);
            final boolean _tmpSugarReminderEnabled;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfSugarReminderEnabled);
            _tmpSugarReminderEnabled = _tmp_4 != 0;
            final List<String> _tmpSugarReminderTimes;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfSugarReminderTimes);
            _tmpSugarReminderTimes = __converters.toStringList(_tmp_5);
            final int _tmpSugarMeasurementsPerDay;
            _tmpSugarMeasurementsPerDay = _cursor.getInt(_cursorIndexOfSugarMeasurementsPerDay);
            _result = new AppSettings(_tmpId,_tmpBpReminderEnabled,_tmpBpReminderTimes,_tmpBpMeasurementsPerDay,_tmpLowStockAlertEnabled,_tmpPurchaseReminderEnabled,_tmpThemeMode,_tmpBackgroundMode,_tmpLanguageCode,_tmpNotificationSoundUri,_tmpSugarReminderEnabled,_tmpSugarReminderTimes,_tmpSugarMeasurementsPerDay);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
