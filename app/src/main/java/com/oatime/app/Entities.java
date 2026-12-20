package com.oatime.app;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Tabel-tabel database OATime (Room / SQLite). */
public class Entities {

    @Entity(tableName = "users")
    public static class UserE {
        @PrimaryKey
        @NonNull
        public String email = "";
        public String password;
    }

    @Entity(tableName = "profiles")
    public static class ProfileE {
        @PrimaryKey
        @NonNull
        public String email = "";
        public String name, puskesmas, startDate, nextControl;
        public int age, months;
    }

    @Entity(tableName = "schedules", indices = {@Index("email")})
    public static class ScheduleE {
        @PrimaryKey
        public int id;
        public String email, drug, dose, note;
        public int hour, minute;
        public boolean active;
    }

    @Entity(tableName = "intakes", indices = {@Index("email")})
    public static class IntakeE {
        @PrimaryKey(autoGenerate = true)
        public long pk;
        public String email, date, status, at;
        public int scheduleId;
    }

    @Entity(tableName = "complaints", indices = {@Index("email")})
    public static class ComplaintE {
        @PrimaryKey
        @NonNull
        public String id = "";
        public String email, whenAt, severity, note, status, symptoms;
    }

    @Entity(tableName = "prescriptions", indices = {@Index("email")})
    public static class PrescriptionE {
        @PrimaryKey
        @NonNull
        public String id = "";
        public String email, date, drug, dose, source, note;
        public int days;
    }
}
