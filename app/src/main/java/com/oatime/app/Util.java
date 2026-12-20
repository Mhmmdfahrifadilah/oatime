package com.oatime.app;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Util {

    private static final Locale ID = new Locale("id", "ID");

    public static String todayIso() {
        return iso(new Date());
    }

    public static String iso(Date d) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d);
    }

    public static Date parse(String iso) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
        } catch (Exception e) {
            return new Date();
        }
    }

    public static String pretty(String iso) {
        if (iso == null || iso.isEmpty()) return "-";
        return new SimpleDateFormat("dd MMM yyyy", ID).format(parse(iso));
    }

    public static String prettyLong(String iso) {
        return new SimpleDateFormat("EEEE, dd MMMM yyyy", ID).format(parse(iso));
    }

    private static long midnight(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Selisih hari dari 'from' ke 'to' (positif bila 'to' lebih baru). */
    public static int daysBetween(String fromIso, String toIso) {
        long a = midnight(parse(fromIso));
        long b = midnight(parse(toIso));
        return (int) Math.round((b - a) / 86400000.0);
    }

    public static String addDays(String iso, int days) {
        Calendar c = Calendar.getInstance();
        c.setTime(parse(iso));
        c.add(Calendar.DAY_OF_YEAR, days);
        return iso(c.getTime());
    }

    public static String time(int h, int m) {
        return String.format(Locale.US, "%02d.%02d", h, m);
    }

    public static String nowTime() {
        return new SimpleDateFormat("HH.mm", Locale.US).format(new Date());
    }

    public static String nowStamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH.mm", Locale.US).format(new Date());
    }

    public static String prettyStamp(String stamp) {
        if (stamp == null || stamp.length() < 10) return "-";
        return pretty(stamp.substring(0, 10)) + ", " + (stamp.length() > 11 ? stamp.substring(11) : "");
    }

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }
}
