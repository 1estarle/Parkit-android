package com.parkit.utils;

import android.database.Cursor;
import androidx.lifecycle.LiveData;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.parkit.models.Booking;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BookingDao_Impl implements BookingDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Booking> __insertionAdapterOfBooking;

  private final SharedSQLiteStatement __preparedStmtOfCancelBooking;

  public BookingDao_Impl(RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBooking = new EntityInsertionAdapter<Booking>(__db) {
      @Override
      public String createQuery() {
        return "INSERT OR ABORT INTO `bookings` (`id`,`spotId`,`spotTitle`,`spotAddress`,`entryTime`,`exitTime`,`totalPrice`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      public void bind(SupportSQLiteStatement stmt, Booking value) {
        stmt.bindLong(1, value.getId());
        if (value.getSpotId() == null) {
          stmt.bindNull(2);
        } else {
          stmt.bindString(2, value.getSpotId());
        }
        if (value.getSpotTitle() == null) {
          stmt.bindNull(3);
        } else {
          stmt.bindString(3, value.getSpotTitle());
        }
        if (value.getSpotAddress() == null) {
          stmt.bindNull(4);
        } else {
          stmt.bindString(4, value.getSpotAddress());
        }
        stmt.bindLong(5, value.getEntryTime());
        stmt.bindLong(6, value.getExitTime());
        stmt.bindLong(7, value.getTotalPrice());
        if (value.getStatus() == null) {
          stmt.bindNull(8);
        } else {
          stmt.bindString(8, value.getStatus());
        }
      }
    };
    this.__preparedStmtOfCancelBooking = new SharedSQLiteStatement(__db) {
      @Override
      public String createQuery() {
        final String _query = "UPDATE bookings SET status = 'cancelled' WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public void insert(final Booking booking) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfBooking.insert(booking);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void cancelBooking(final int bookingId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfCancelBooking.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, bookingId);
    __db.beginTransaction();
    try {
      _stmt.executeUpdateDelete();
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
      __preparedStmtOfCancelBooking.release(_stmt);
    }
  }

  @Override
  public LiveData<List<Booking>> getAllBookings() {
    final String _sql = "SELECT * FROM bookings ORDER BY entryTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[]{"bookings"}, false, new Callable<List<Booking>>() {
      @Override
      public List<Booking> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSpotId = CursorUtil.getColumnIndexOrThrow(_cursor, "spotId");
          final int _cursorIndexOfSpotTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "spotTitle");
          final int _cursorIndexOfSpotAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "spotAddress");
          final int _cursorIndexOfEntryTime = CursorUtil.getColumnIndexOrThrow(_cursor, "entryTime");
          final int _cursorIndexOfExitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "exitTime");
          final int _cursorIndexOfTotalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "totalPrice");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<Booking> _result = new ArrayList<Booking>(_cursor.getCount());
          while(_cursor.moveToNext()) {
            final Booking _item;
            _item = new Booking();
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            _item.setId(_tmpId);
            final String _tmpSpotId;
            if (_cursor.isNull(_cursorIndexOfSpotId)) {
              _tmpSpotId = null;
            } else {
              _tmpSpotId = _cursor.getString(_cursorIndexOfSpotId);
            }
            _item.setSpotId(_tmpSpotId);
            final String _tmpSpotTitle;
            if (_cursor.isNull(_cursorIndexOfSpotTitle)) {
              _tmpSpotTitle = null;
            } else {
              _tmpSpotTitle = _cursor.getString(_cursorIndexOfSpotTitle);
            }
            _item.setSpotTitle(_tmpSpotTitle);
            final String _tmpSpotAddress;
            if (_cursor.isNull(_cursorIndexOfSpotAddress)) {
              _tmpSpotAddress = null;
            } else {
              _tmpSpotAddress = _cursor.getString(_cursorIndexOfSpotAddress);
            }
            _item.setSpotAddress(_tmpSpotAddress);
            final long _tmpEntryTime;
            _tmpEntryTime = _cursor.getLong(_cursorIndexOfEntryTime);
            _item.setEntryTime(_tmpEntryTime);
            final long _tmpExitTime;
            _tmpExitTime = _cursor.getLong(_cursorIndexOfExitTime);
            _item.setExitTime(_tmpExitTime);
            final int _tmpTotalPrice;
            _tmpTotalPrice = _cursor.getInt(_cursorIndexOfTotalPrice);
            _item.setTotalPrice(_tmpTotalPrice);
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            _item.setStatus(_tmpStatus);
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
  public LiveData<List<Booking>> getActiveBookings() {
    final String _sql = "SELECT * FROM bookings WHERE status = 'active' ORDER BY entryTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[]{"bookings"}, false, new Callable<List<Booking>>() {
      @Override
      public List<Booking> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSpotId = CursorUtil.getColumnIndexOrThrow(_cursor, "spotId");
          final int _cursorIndexOfSpotTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "spotTitle");
          final int _cursorIndexOfSpotAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "spotAddress");
          final int _cursorIndexOfEntryTime = CursorUtil.getColumnIndexOrThrow(_cursor, "entryTime");
          final int _cursorIndexOfExitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "exitTime");
          final int _cursorIndexOfTotalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "totalPrice");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<Booking> _result = new ArrayList<Booking>(_cursor.getCount());
          while(_cursor.moveToNext()) {
            final Booking _item;
            _item = new Booking();
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            _item.setId(_tmpId);
            final String _tmpSpotId;
            if (_cursor.isNull(_cursorIndexOfSpotId)) {
              _tmpSpotId = null;
            } else {
              _tmpSpotId = _cursor.getString(_cursorIndexOfSpotId);
            }
            _item.setSpotId(_tmpSpotId);
            final String _tmpSpotTitle;
            if (_cursor.isNull(_cursorIndexOfSpotTitle)) {
              _tmpSpotTitle = null;
            } else {
              _tmpSpotTitle = _cursor.getString(_cursorIndexOfSpotTitle);
            }
            _item.setSpotTitle(_tmpSpotTitle);
            final String _tmpSpotAddress;
            if (_cursor.isNull(_cursorIndexOfSpotAddress)) {
              _tmpSpotAddress = null;
            } else {
              _tmpSpotAddress = _cursor.getString(_cursorIndexOfSpotAddress);
            }
            _item.setSpotAddress(_tmpSpotAddress);
            final long _tmpEntryTime;
            _tmpEntryTime = _cursor.getLong(_cursorIndexOfEntryTime);
            _item.setEntryTime(_tmpEntryTime);
            final long _tmpExitTime;
            _tmpExitTime = _cursor.getLong(_cursorIndexOfExitTime);
            _item.setExitTime(_tmpExitTime);
            final int _tmpTotalPrice;
            _tmpTotalPrice = _cursor.getInt(_cursorIndexOfTotalPrice);
            _item.setTotalPrice(_tmpTotalPrice);
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            _item.setStatus(_tmpStatus);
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
  public LiveData<List<Booking>> getPastBookings() {
    final String _sql = "SELECT * FROM bookings WHERE status != 'active' ORDER BY entryTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[]{"bookings"}, false, new Callable<List<Booking>>() {
      @Override
      public List<Booking> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSpotId = CursorUtil.getColumnIndexOrThrow(_cursor, "spotId");
          final int _cursorIndexOfSpotTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "spotTitle");
          final int _cursorIndexOfSpotAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "spotAddress");
          final int _cursorIndexOfEntryTime = CursorUtil.getColumnIndexOrThrow(_cursor, "entryTime");
          final int _cursorIndexOfExitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "exitTime");
          final int _cursorIndexOfTotalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "totalPrice");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<Booking> _result = new ArrayList<Booking>(_cursor.getCount());
          while(_cursor.moveToNext()) {
            final Booking _item;
            _item = new Booking();
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            _item.setId(_tmpId);
            final String _tmpSpotId;
            if (_cursor.isNull(_cursorIndexOfSpotId)) {
              _tmpSpotId = null;
            } else {
              _tmpSpotId = _cursor.getString(_cursorIndexOfSpotId);
            }
            _item.setSpotId(_tmpSpotId);
            final String _tmpSpotTitle;
            if (_cursor.isNull(_cursorIndexOfSpotTitle)) {
              _tmpSpotTitle = null;
            } else {
              _tmpSpotTitle = _cursor.getString(_cursorIndexOfSpotTitle);
            }
            _item.setSpotTitle(_tmpSpotTitle);
            final String _tmpSpotAddress;
            if (_cursor.isNull(_cursorIndexOfSpotAddress)) {
              _tmpSpotAddress = null;
            } else {
              _tmpSpotAddress = _cursor.getString(_cursorIndexOfSpotAddress);
            }
            _item.setSpotAddress(_tmpSpotAddress);
            final long _tmpEntryTime;
            _tmpEntryTime = _cursor.getLong(_cursorIndexOfEntryTime);
            _item.setEntryTime(_tmpEntryTime);
            final long _tmpExitTime;
            _tmpExitTime = _cursor.getLong(_cursorIndexOfExitTime);
            _item.setExitTime(_tmpExitTime);
            final int _tmpTotalPrice;
            _tmpTotalPrice = _cursor.getInt(_cursorIndexOfTotalPrice);
            _item.setTotalPrice(_tmpTotalPrice);
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            _item.setStatus(_tmpStatus);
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

  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
