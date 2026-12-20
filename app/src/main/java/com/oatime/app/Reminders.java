package com.oatime.app;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

/** Penjadwalan alarm harian dan penampil notifikasi pengingat minum obat. */
public class Reminders {

    // Id channel baru (v2): pengaturan channel Android tidak bisa diubah setelah dibuat,
    // jadi channel lama tanpa suara diganti dengan yang ini.
    public static final String CHANNEL = "oat_reminder_v3";
    private static final String OLD_CHANNEL = "oat_reminder";
    private static final String OLD_CHANNEL_V2 = "oat_reminder_v2";
    private static final long[] VIBRATE = {0, 500, 250, 500, 250, 500};
    public static final String ACTION_REMIND = "com.oatime.app.REMIND";
    public static final String ACTION_TAKEN = "com.oatime.app.TAKEN";
    public static final String EXTRA_SID = "sid";

    /** Nada khas OATime (res/raw/oatimeaudio.wav). */
    public static Uri soundUri(Context c) {
        return Uri.parse("android.resource://" + c.getPackageName() + "/" + R.raw.oatimeaudio);
    }

    public static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            if (nm == null) return;
            nm.deleteNotificationChannel(OLD_CHANNEL);
            nm.deleteNotificationChannel(OLD_CHANNEL_V2);

            NotificationChannel ch = new NotificationChannel(CHANNEL, "Pengingat minum obat",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Pengingat harian untuk minum OAT sesuai jadwal");
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            ch.setSound(soundUri(c), attrs);
            ch.enableVibration(true);
            ch.setVibrationPattern(VIBRATE);
            ch.enableLights(true);
            ch.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
    }

    private static PendingIntent alarmIntent(Context c, int sid) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.setAction(ACTION_REMIND);
        i.putExtra(EXTRA_SID, sid);
        return PendingIntent.getBroadcast(c, sid, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static long nextTrigger(Models.Schedule s) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, s.hour);
        cal.set(Calendar.MINUTE, s.minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis() + 1000) cal.add(Calendar.DAY_OF_YEAR, 1);
        return cal.getTimeInMillis();
    }

    public static boolean canExact(Context c) {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    public static void schedule(Context c, Models.Schedule s) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = alarmIntent(c, s.id);
        if (!s.active) {
            am.cancel(pi);
            return;
        }
        long t = nextTrigger(s);
        try {
            if (canExact(c)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi);
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi);
            }
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi);
        }
    }

    public static void cancel(Context c, Models.Schedule s) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(alarmIntent(c, s.id));
    }

    public static void scheduleAll(Context c) {
        if (Store.get() == null) return;
        for (Models.Schedule s : Store.get().schedules) schedule(c, s);
    }

    public static void notifyNow(Context c, Models.Schedule s) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Intent open = new Intent(c, LoginActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent taken = new Intent(c, AlarmReceiver.class);
        taken.setAction(ACTION_TAKEN);
        taken.putExtra(EXTRA_SID, s.id);
        PendingIntent takenPi = PendingIntent.getBroadcast(c, 10000 + s.id, taken,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String detail = s.drug + (s.dose.isEmpty() ? "" : " \u2022 " + s.dose) + " \u2022 " + Util.time(s.hour, s.minute);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle("Sudah waktunya minum obat TB kamu")
                .setContentText(detail)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(detail + "\nSetelah minum, tekan Sudah Diminum."))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri(c))
                .setVibrate(VIBRATE)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(openPi)
                .addAction(0, "Sudah Diminum", takenPi);
        NotificationManagerCompat.from(c).notify(s.id, b.build());
    }
}