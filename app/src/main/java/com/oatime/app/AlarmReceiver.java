package com.oatime.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationManagerCompat;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        Store.init(context);
        Store store = Store.get();
        int sid = intent.getIntExtra(Reminders.EXTRA_SID, -1);
        String action = intent.getAction();
        if (store == null || !store.isLoggedIn() || sid < 0) return;

        if (Reminders.ACTION_TAKEN.equals(action)) {
            store.setIntake(Util.todayIso(), sid, Models.Intake.TAKEN);
            NotificationManagerCompat.from(context).cancel(sid);
            return;
        }

        Models.Schedule s = store.schedule(sid);
        if (s == null || !s.active) return;
        Reminders.notifyNow(context, s);
        Reminders.schedule(context, s); // jadwalkan lagi untuk besok
    }
}
