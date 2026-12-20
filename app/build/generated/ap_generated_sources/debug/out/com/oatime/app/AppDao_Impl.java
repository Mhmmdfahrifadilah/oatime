package com.oatime.app;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDao_Impl implements AppDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Entities.UserE> __insertionAdapterOfUserE;

  private final EntityInsertionAdapter<Entities.ProfileE> __insertionAdapterOfProfileE;

  private final EntityInsertionAdapter<Entities.ScheduleE> __insertionAdapterOfScheduleE;

  private final EntityInsertionAdapter<Entities.IntakeE> __insertionAdapterOfIntakeE;

  private final EntityInsertionAdapter<Entities.ComplaintE> __insertionAdapterOfComplaintE;

  private final EntityInsertionAdapter<Entities.PrescriptionE> __insertionAdapterOfPrescriptionE;

  private final SharedSQLiteStatement __preparedStmtOfDelProfile;

  private final SharedSQLiteStatement __preparedStmtOfDelSchedules;

  private final SharedSQLiteStatement __preparedStmtOfDelIntakes;

  private final SharedSQLiteStatement __preparedStmtOfDelComplaints;

  private final SharedSQLiteStatement __preparedStmtOfDelPrescriptions;

  public AppDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserE = new EntityInsertionAdapter<Entities.UserE>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `users` (`email`,`password`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final Entities.UserE entity) {
        if (entity.email == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.email);
        }
        if (entity.password == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.password);
        }
      }
    };
    this.__insertionAdapterOfProfileE = new EntityInsertionAdapter<Entities.ProfileE>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `profiles` (`email`,`name`,`puskesmas`,`startDate`,`nextControl`,`age`,`months`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final Entities.ProfileE entity) {
        if (entity.email == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.email);
        }
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.puskesmas == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.puskesmas);
        }
        if (entity.startDate == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.startDate);
        }
        if (entity.nextControl == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.nextControl);
        }
        statement.bindLong(6, entity.age);
        statement.bindLong(7, entity.months);
      }
    };
    this.__insertionAdapterOfScheduleE = new EntityInsertionAdapter<Entities.ScheduleE>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `schedules` (`id`,`email`,`drug`,`dose`,`note`,`hour`,`minute`,`active`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final Entities.ScheduleE entity) {
        statement.bindLong(1, entity.id);
        if (entity.email == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.email);
        }
        if (entity.drug == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.drug);
        }
        if (entity.dose == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.dose);
        }
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
        statement.bindLong(6, entity.hour);
        statement.bindLong(7, entity.minute);
        final int _tmp = entity.active ? 1 : 0;
        statement.bindLong(8, _tmp);
      }
    };
    this.__insertionAdapterOfIntakeE = new EntityInsertionAdapter<Entities.IntakeE>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `intakes` (`pk`,`email`,`date`,`status`,`at`,`scheduleId`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final Entities.IntakeE entity) {
        statement.bindLong(1, entity.pk);
        if (entity.email == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.email);
        }
        if (entity.date == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.date);
        }
        if (entity.status == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.status);
        }
        if (entity.at == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.at);
        }
        statement.bindLong(6, entity.scheduleId);
      }
    };
    this.__insertionAdapterOfComplaintE = new EntityInsertionAdapter<Entities.ComplaintE>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `complaints` (`id`,`email`,`whenAt`,`severity`,`note`,`status`,`symptoms`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final Entities.ComplaintE entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
        if (entity.email == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.email);
        }
        if (entity.whenAt == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.whenAt);
        }
        if (entity.severity == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.severity);
        }
        if (entity.note == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.note);
        }
        if (entity.status == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.status);
        }
        if (entity.symptoms == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.symptoms);
        }
      }
    };
    this.__insertionAdapterOfPrescriptionE = new EntityInsertionAdapter<Entities.PrescriptionE>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `prescriptions` (`id`,`email`,`date`,`drug`,`dose`,`source`,`note`,`days`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final Entities.PrescriptionE entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
        if (entity.email == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.email);
        }
        if (entity.date == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.date);
        }
        if (entity.drug == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.drug);
        }
        if (entity.dose == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.dose);
        }
        if (entity.source == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.source);
        }
        if (entity.note == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.note);
        }
        statement.bindLong(8, entity.days);
      }
    };
    this.__preparedStmtOfDelProfile = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM profiles WHERE email = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelSchedules = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM schedules WHERE email = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelIntakes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM intakes WHERE email = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelComplaints = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM complaints WHERE email = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDelPrescriptions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM prescriptions WHERE email = ?";
        return _query;
      }
    };
  }

  @Override
  public void putUser(final Entities.UserE u) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfUserE.insert(u);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void putProfile(final Entities.ProfileE p) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfProfileE.insert(p);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void putSchedules(final List<Entities.ScheduleE> list) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfScheduleE.insert(list);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void putIntakes(final List<Entities.IntakeE> list) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfIntakeE.insert(list);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void putComplaints(final List<Entities.ComplaintE> list) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfComplaintE.insert(list);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void putPrescriptions(final List<Entities.PrescriptionE> list) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfPrescriptionE.insert(list);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delProfile(final String email) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDelProfile.acquire();
    int _argIndex = 1;
    if (email == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, email);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDelProfile.release(_stmt);
    }
  }

  @Override
  public void delSchedules(final String email) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDelSchedules.acquire();
    int _argIndex = 1;
    if (email == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, email);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDelSchedules.release(_stmt);
    }
  }

  @Override
  public void delIntakes(final String email) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDelIntakes.acquire();
    int _argIndex = 1;
    if (email == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, email);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDelIntakes.release(_stmt);
    }
  }

  @Override
  public void delComplaints(final String email) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDelComplaints.acquire();
    int _argIndex = 1;
    if (email == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, email);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDelComplaints.release(_stmt);
    }
  }

  @Override
  public void delPrescriptions(final String email) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDelPrescriptions.acquire();
    int _argIndex = 1;
    if (email == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, email);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDelPrescriptions.release(_stmt);
    }
  }

  @Override
  public Entities.UserE getUser(final String email) {
    final String _sql = "SELECT * FROM users WHERE email = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfPassword = CursorUtil.getColumnIndexOrThrow(_cursor, "password");
      final Entities.UserE _result;
      if (_cursor.moveToFirst()) {
        _result = new Entities.UserE();
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _result.email = null;
        } else {
          _result.email = _cursor.getString(_cursorIndexOfEmail);
        }
        if (_cursor.isNull(_cursorIndexOfPassword)) {
          _result.password = null;
        } else {
          _result.password = _cursor.getString(_cursorIndexOfPassword);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public Entities.ProfileE getProfile(final String email) {
    final String _sql = "SELECT * FROM profiles WHERE email = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfPuskesmas = CursorUtil.getColumnIndexOrThrow(_cursor, "puskesmas");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfNextControl = CursorUtil.getColumnIndexOrThrow(_cursor, "nextControl");
      final int _cursorIndexOfAge = CursorUtil.getColumnIndexOrThrow(_cursor, "age");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final Entities.ProfileE _result;
      if (_cursor.moveToFirst()) {
        _result = new Entities.ProfileE();
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _result.email = null;
        } else {
          _result.email = _cursor.getString(_cursorIndexOfEmail);
        }
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfPuskesmas)) {
          _result.puskesmas = null;
        } else {
          _result.puskesmas = _cursor.getString(_cursorIndexOfPuskesmas);
        }
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _result.startDate = null;
        } else {
          _result.startDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextControl)) {
          _result.nextControl = null;
        } else {
          _result.nextControl = _cursor.getString(_cursorIndexOfNextControl);
        }
        _result.age = _cursor.getInt(_cursorIndexOfAge);
        _result.months = _cursor.getInt(_cursorIndexOfMonths);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Entities.ScheduleE> getSchedules(final String email) {
    final String _sql = "SELECT * FROM schedules WHERE email = ? ORDER BY hour, minute";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfDrug = CursorUtil.getColumnIndexOrThrow(_cursor, "drug");
      final int _cursorIndexOfDose = CursorUtil.getColumnIndexOrThrow(_cursor, "dose");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
      final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
      final int _cursorIndexOfActive = CursorUtil.getColumnIndexOrThrow(_cursor, "active");
      final List<Entities.ScheduleE> _result = new ArrayList<Entities.ScheduleE>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Entities.ScheduleE _item;
        _item = new Entities.ScheduleE();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _item.email = null;
        } else {
          _item.email = _cursor.getString(_cursorIndexOfEmail);
        }
        if (_cursor.isNull(_cursorIndexOfDrug)) {
          _item.drug = null;
        } else {
          _item.drug = _cursor.getString(_cursorIndexOfDrug);
        }
        if (_cursor.isNull(_cursorIndexOfDose)) {
          _item.dose = null;
        } else {
          _item.dose = _cursor.getString(_cursorIndexOfDose);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        _item.hour = _cursor.getInt(_cursorIndexOfHour);
        _item.minute = _cursor.getInt(_cursorIndexOfMinute);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfActive);
        _item.active = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Entities.IntakeE> getIntakes(final String email) {
    final String _sql = "SELECT * FROM intakes WHERE email = ? ORDER BY date, at";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfPk = CursorUtil.getColumnIndexOrThrow(_cursor, "pk");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfAt = CursorUtil.getColumnIndexOrThrow(_cursor, "at");
      final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleId");
      final List<Entities.IntakeE> _result = new ArrayList<Entities.IntakeE>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Entities.IntakeE _item;
        _item = new Entities.IntakeE();
        _item.pk = _cursor.getLong(_cursorIndexOfPk);
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _item.email = null;
        } else {
          _item.email = _cursor.getString(_cursorIndexOfEmail);
        }
        if (_cursor.isNull(_cursorIndexOfDate)) {
          _item.date = null;
        } else {
          _item.date = _cursor.getString(_cursorIndexOfDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfAt)) {
          _item.at = null;
        } else {
          _item.at = _cursor.getString(_cursorIndexOfAt);
        }
        _item.scheduleId = _cursor.getInt(_cursorIndexOfScheduleId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Entities.ComplaintE> getComplaints(final String email) {
    final String _sql = "SELECT * FROM complaints WHERE email = ? ORDER BY whenAt";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfWhenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "whenAt");
      final int _cursorIndexOfSeverity = CursorUtil.getColumnIndexOrThrow(_cursor, "severity");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
      final List<Entities.ComplaintE> _result = new ArrayList<Entities.ComplaintE>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Entities.ComplaintE _item;
        _item = new Entities.ComplaintE();
        if (_cursor.isNull(_cursorIndexOfId)) {
          _item.id = null;
        } else {
          _item.id = _cursor.getString(_cursorIndexOfId);
        }
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _item.email = null;
        } else {
          _item.email = _cursor.getString(_cursorIndexOfEmail);
        }
        if (_cursor.isNull(_cursorIndexOfWhenAt)) {
          _item.whenAt = null;
        } else {
          _item.whenAt = _cursor.getString(_cursorIndexOfWhenAt);
        }
        if (_cursor.isNull(_cursorIndexOfSeverity)) {
          _item.severity = null;
        } else {
          _item.severity = _cursor.getString(_cursorIndexOfSeverity);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfSymptoms)) {
          _item.symptoms = null;
        } else {
          _item.symptoms = _cursor.getString(_cursorIndexOfSymptoms);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Entities.PrescriptionE> getPrescriptions(final String email) {
    final String _sql = "SELECT * FROM prescriptions WHERE email = ? ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
      final int _cursorIndexOfDrug = CursorUtil.getColumnIndexOrThrow(_cursor, "drug");
      final int _cursorIndexOfDose = CursorUtil.getColumnIndexOrThrow(_cursor, "dose");
      final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
      final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final List<Entities.PrescriptionE> _result = new ArrayList<Entities.PrescriptionE>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Entities.PrescriptionE _item;
        _item = new Entities.PrescriptionE();
        if (_cursor.isNull(_cursorIndexOfId)) {
          _item.id = null;
        } else {
          _item.id = _cursor.getString(_cursorIndexOfId);
        }
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _item.email = null;
        } else {
          _item.email = _cursor.getString(_cursorIndexOfEmail);
        }
        if (_cursor.isNull(_cursorIndexOfDate)) {
          _item.date = null;
        } else {
          _item.date = _cursor.getString(_cursorIndexOfDate);
        }
        if (_cursor.isNull(_cursorIndexOfDrug)) {
          _item.drug = null;
        } else {
          _item.drug = _cursor.getString(_cursorIndexOfDrug);
        }
        if (_cursor.isNull(_cursorIndexOfDose)) {
          _item.dose = null;
        } else {
          _item.dose = _cursor.getString(_cursorIndexOfDose);
        }
        if (_cursor.isNull(_cursorIndexOfSource)) {
          _item.source = null;
        } else {
          _item.source = _cursor.getString(_cursorIndexOfSource);
        }
        if (_cursor.isNull(_cursorIndexOfNote)) {
          _item.note = null;
        } else {
          _item.note = _cursor.getString(_cursorIndexOfNote);
        }
        _item.days = _cursor.getInt(_cursorIndexOfDays);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
