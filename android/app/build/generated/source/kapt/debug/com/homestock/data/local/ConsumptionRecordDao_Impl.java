package com.homestock.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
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
public final class ConsumptionRecordDao_Impl implements ConsumptionRecordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ConsumptionRecordEntity> __insertionAdapterOfConsumptionRecordEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkSynced;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  private final SharedSQLiteStatement __preparedStmtOfMarkSyncedWithVersion;

  public ConsumptionRecordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfConsumptionRecordEntity = new EntityInsertionAdapter<ConsumptionRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `consumption_records` (`id`,`itemId`,`quantity`,`recordType`,`recordDate`,`expiryDate`,`createdAt`,`pendingSync`,`localVersion`,`serverVersion`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ConsumptionRecordEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getItemId());
        statement.bindDouble(3, entity.getQuantity());
        if (entity.getRecordType() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getRecordType());
        }
        if (entity.getRecordDate() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getRecordDate());
        }
        if (entity.getExpiryDate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getExpiryDate());
        }
        if (entity.getCreatedAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getCreatedAt());
        }
        statement.bindLong(8, entity.getPendingSync());
        statement.bindLong(9, entity.getLocalVersion());
        statement.bindLong(10, entity.getServerVersion());
      }
    };
    this.__preparedStmtOfMarkSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE consumption_records SET pendingSync = 0 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM consumption_records";
        return _query;
      }
    };
    this.__preparedStmtOfMarkSyncedWithVersion = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE consumption_records SET pendingSync = 0, serverVersion = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ConsumptionRecordEntity record,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfConsumptionRecordEntity.insertAndReturnId(record);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<ConsumptionRecordEntity> records,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfConsumptionRecordEntity.insert(records);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object markSynced(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkSynced.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfMarkSynced.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markSyncedWithVersion(final long id, final long serverVersion,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkSyncedWithVersion.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, serverVersion);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfMarkSyncedWithVersion.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ConsumptionRecordEntity>> getByItem(final long itemId) {
    final String _sql = "SELECT * FROM consumption_records WHERE itemId = ? ORDER BY recordDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, itemId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"consumption_records"}, new Callable<List<ConsumptionRecordEntity>>() {
      @Override
      @NonNull
      public List<ConsumptionRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfRecordType = CursorUtil.getColumnIndexOrThrow(_cursor, "recordType");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfPendingSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingSync");
          final int _cursorIndexOfLocalVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "localVersion");
          final int _cursorIndexOfServerVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "serverVersion");
          final List<ConsumptionRecordEntity> _result = new ArrayList<ConsumptionRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ConsumptionRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpItemId;
            _tmpItemId = _cursor.getLong(_cursorIndexOfItemId);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpRecordType;
            if (_cursor.isNull(_cursorIndexOfRecordType)) {
              _tmpRecordType = null;
            } else {
              _tmpRecordType = _cursor.getString(_cursorIndexOfRecordType);
            }
            final String _tmpRecordDate;
            if (_cursor.isNull(_cursorIndexOfRecordDate)) {
              _tmpRecordDate = null;
            } else {
              _tmpRecordDate = _cursor.getString(_cursorIndexOfRecordDate);
            }
            final String _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getString(_cursorIndexOfExpiryDate);
            }
            final String _tmpCreatedAt;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmpCreatedAt = null;
            } else {
              _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            final int _tmpPendingSync;
            _tmpPendingSync = _cursor.getInt(_cursorIndexOfPendingSync);
            final long _tmpLocalVersion;
            _tmpLocalVersion = _cursor.getLong(_cursorIndexOfLocalVersion);
            final long _tmpServerVersion;
            _tmpServerVersion = _cursor.getLong(_cursorIndexOfServerVersion);
            _item = new ConsumptionRecordEntity(_tmpId,_tmpItemId,_tmpQuantity,_tmpRecordType,_tmpRecordDate,_tmpExpiryDate,_tmpCreatedAt,_tmpPendingSync,_tmpLocalVersion,_tmpServerVersion);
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
  public Flow<List<ConsumptionRecordEntity>> getByDateRange(final String from, final String to) {
    final String _sql = "SELECT * FROM consumption_records WHERE recordDate BETWEEN ? AND ? ORDER BY recordDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (from == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, from);
    }
    _argIndex = 2;
    if (to == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, to);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"consumption_records"}, new Callable<List<ConsumptionRecordEntity>>() {
      @Override
      @NonNull
      public List<ConsumptionRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfRecordType = CursorUtil.getColumnIndexOrThrow(_cursor, "recordType");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfPendingSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingSync");
          final int _cursorIndexOfLocalVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "localVersion");
          final int _cursorIndexOfServerVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "serverVersion");
          final List<ConsumptionRecordEntity> _result = new ArrayList<ConsumptionRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ConsumptionRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpItemId;
            _tmpItemId = _cursor.getLong(_cursorIndexOfItemId);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpRecordType;
            if (_cursor.isNull(_cursorIndexOfRecordType)) {
              _tmpRecordType = null;
            } else {
              _tmpRecordType = _cursor.getString(_cursorIndexOfRecordType);
            }
            final String _tmpRecordDate;
            if (_cursor.isNull(_cursorIndexOfRecordDate)) {
              _tmpRecordDate = null;
            } else {
              _tmpRecordDate = _cursor.getString(_cursorIndexOfRecordDate);
            }
            final String _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getString(_cursorIndexOfExpiryDate);
            }
            final String _tmpCreatedAt;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmpCreatedAt = null;
            } else {
              _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            final int _tmpPendingSync;
            _tmpPendingSync = _cursor.getInt(_cursorIndexOfPendingSync);
            final long _tmpLocalVersion;
            _tmpLocalVersion = _cursor.getLong(_cursorIndexOfLocalVersion);
            final long _tmpServerVersion;
            _tmpServerVersion = _cursor.getLong(_cursorIndexOfServerVersion);
            _item = new ConsumptionRecordEntity(_tmpId,_tmpItemId,_tmpQuantity,_tmpRecordType,_tmpRecordDate,_tmpExpiryDate,_tmpCreatedAt,_tmpPendingSync,_tmpLocalVersion,_tmpServerVersion);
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
  public Object getByDateRangeOnce(final String from, final String to,
      final Continuation<? super List<ConsumptionRecordEntity>> $completion) {
    final String _sql = "SELECT * FROM consumption_records WHERE recordDate BETWEEN ? AND ? ORDER BY recordDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (from == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, from);
    }
    _argIndex = 2;
    if (to == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, to);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ConsumptionRecordEntity>>() {
      @Override
      @NonNull
      public List<ConsumptionRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfRecordType = CursorUtil.getColumnIndexOrThrow(_cursor, "recordType");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfPendingSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingSync");
          final int _cursorIndexOfLocalVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "localVersion");
          final int _cursorIndexOfServerVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "serverVersion");
          final List<ConsumptionRecordEntity> _result = new ArrayList<ConsumptionRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ConsumptionRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpItemId;
            _tmpItemId = _cursor.getLong(_cursorIndexOfItemId);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpRecordType;
            if (_cursor.isNull(_cursorIndexOfRecordType)) {
              _tmpRecordType = null;
            } else {
              _tmpRecordType = _cursor.getString(_cursorIndexOfRecordType);
            }
            final String _tmpRecordDate;
            if (_cursor.isNull(_cursorIndexOfRecordDate)) {
              _tmpRecordDate = null;
            } else {
              _tmpRecordDate = _cursor.getString(_cursorIndexOfRecordDate);
            }
            final String _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getString(_cursorIndexOfExpiryDate);
            }
            final String _tmpCreatedAt;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmpCreatedAt = null;
            } else {
              _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            final int _tmpPendingSync;
            _tmpPendingSync = _cursor.getInt(_cursorIndexOfPendingSync);
            final long _tmpLocalVersion;
            _tmpLocalVersion = _cursor.getLong(_cursorIndexOfLocalVersion);
            final long _tmpServerVersion;
            _tmpServerVersion = _cursor.getLong(_cursorIndexOfServerVersion);
            _item = new ConsumptionRecordEntity(_tmpId,_tmpItemId,_tmpQuantity,_tmpRecordType,_tmpRecordDate,_tmpExpiryDate,_tmpCreatedAt,_tmpPendingSync,_tmpLocalVersion,_tmpServerVersion);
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

  @Override
  public Object getPendingSync(
      final Continuation<? super List<ConsumptionRecordEntity>> $completion) {
    final String _sql = "SELECT * FROM consumption_records WHERE pendingSync = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ConsumptionRecordEntity>>() {
      @Override
      @NonNull
      public List<ConsumptionRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfRecordType = CursorUtil.getColumnIndexOrThrow(_cursor, "recordType");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfPendingSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingSync");
          final int _cursorIndexOfLocalVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "localVersion");
          final int _cursorIndexOfServerVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "serverVersion");
          final List<ConsumptionRecordEntity> _result = new ArrayList<ConsumptionRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ConsumptionRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpItemId;
            _tmpItemId = _cursor.getLong(_cursorIndexOfItemId);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpRecordType;
            if (_cursor.isNull(_cursorIndexOfRecordType)) {
              _tmpRecordType = null;
            } else {
              _tmpRecordType = _cursor.getString(_cursorIndexOfRecordType);
            }
            final String _tmpRecordDate;
            if (_cursor.isNull(_cursorIndexOfRecordDate)) {
              _tmpRecordDate = null;
            } else {
              _tmpRecordDate = _cursor.getString(_cursorIndexOfRecordDate);
            }
            final String _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getString(_cursorIndexOfExpiryDate);
            }
            final String _tmpCreatedAt;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmpCreatedAt = null;
            } else {
              _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            final int _tmpPendingSync;
            _tmpPendingSync = _cursor.getInt(_cursorIndexOfPendingSync);
            final long _tmpLocalVersion;
            _tmpLocalVersion = _cursor.getLong(_cursorIndexOfLocalVersion);
            final long _tmpServerVersion;
            _tmpServerVersion = _cursor.getLong(_cursorIndexOfServerVersion);
            _item = new ConsumptionRecordEntity(_tmpId,_tmpItemId,_tmpQuantity,_tmpRecordType,_tmpRecordDate,_tmpExpiryDate,_tmpCreatedAt,_tmpPendingSync,_tmpLocalVersion,_tmpServerVersion);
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

  @Override
  public Object getPendingSyncOrdered(
      final Continuation<? super List<ConsumptionRecordEntity>> $completion) {
    final String _sql = "SELECT * FROM consumption_records WHERE pendingSync = 1 ORDER BY localVersion ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ConsumptionRecordEntity>>() {
      @Override
      @NonNull
      public List<ConsumptionRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfRecordType = CursorUtil.getColumnIndexOrThrow(_cursor, "recordType");
          final int _cursorIndexOfRecordDate = CursorUtil.getColumnIndexOrThrow(_cursor, "recordDate");
          final int _cursorIndexOfExpiryDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDate");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfPendingSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingSync");
          final int _cursorIndexOfLocalVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "localVersion");
          final int _cursorIndexOfServerVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "serverVersion");
          final List<ConsumptionRecordEntity> _result = new ArrayList<ConsumptionRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ConsumptionRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpItemId;
            _tmpItemId = _cursor.getLong(_cursorIndexOfItemId);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpRecordType;
            if (_cursor.isNull(_cursorIndexOfRecordType)) {
              _tmpRecordType = null;
            } else {
              _tmpRecordType = _cursor.getString(_cursorIndexOfRecordType);
            }
            final String _tmpRecordDate;
            if (_cursor.isNull(_cursorIndexOfRecordDate)) {
              _tmpRecordDate = null;
            } else {
              _tmpRecordDate = _cursor.getString(_cursorIndexOfRecordDate);
            }
            final String _tmpExpiryDate;
            if (_cursor.isNull(_cursorIndexOfExpiryDate)) {
              _tmpExpiryDate = null;
            } else {
              _tmpExpiryDate = _cursor.getString(_cursorIndexOfExpiryDate);
            }
            final String _tmpCreatedAt;
            if (_cursor.isNull(_cursorIndexOfCreatedAt)) {
              _tmpCreatedAt = null;
            } else {
              _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            }
            final int _tmpPendingSync;
            _tmpPendingSync = _cursor.getInt(_cursorIndexOfPendingSync);
            final long _tmpLocalVersion;
            _tmpLocalVersion = _cursor.getLong(_cursorIndexOfLocalVersion);
            final long _tmpServerVersion;
            _tmpServerVersion = _cursor.getLong(_cursorIndexOfServerVersion);
            _item = new ConsumptionRecordEntity(_tmpId,_tmpItemId,_tmpQuantity,_tmpRecordType,_tmpRecordDate,_tmpExpiryDate,_tmpCreatedAt,_tmpPendingSync,_tmpLocalVersion,_tmpServerVersion);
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
