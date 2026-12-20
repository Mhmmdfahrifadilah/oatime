package com.oatime.app;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                Entities.UserE.class,
                Entities.ProfileE.class,
                Entities.ScheduleE.class,
                Entities.IntakeE.class,
                Entities.ComplaintE.class,
                Entities.PrescriptionE.class
        },
        version = 1,
        exportSchema = false)
public abstract class AppDb extends RoomDatabase {

    public abstract AppDao dao();

    private static AppDb instance;

    public static synchronized AppDb get(Context c) {
        if (instance == null) {
            instance = Room.databaseBuilder(c.getApplicationContext(), AppDb.class, "oatime.db")
                    .allowMainThreadQueries() // data kecil; dipakai juga oleh AlarmReceiver
                    .build();
        }
        return instance;
    }
}
