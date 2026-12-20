package com.oatime.app;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Sinkronisasi Room (lokal) <-> Supabase (cloud).
 * Aturan: Room selalu jadi sumber yang dipakai aplikasi (tetap jalan offline).
 * Perubahan lokal dikirim ke cloud di latar belakang. Bila ada perubahan lokal yang
 * belum terkirim, data lokal menang. Selain itu data cloud menggantikan data lokal.
 */
public class SyncManager {

    public interface Callback {
        void done(boolean ok, boolean changed, String message);
    }

    /** Salinan data dari cloud, siap diterapkan di thread utama. */
    public static class Cloud {
        public JSONArray profiles = new JSONArray();
        public JSONArray schedules = new JSONArray();
        public JSONArray intakes = new JSONArray();
        public JSONArray complaints = new JSONArray();
        public JSONArray prescriptions = new JSONArray();
    }

    private static class Snapshot {
        String uid;
        JSONArray profile = new JSONArray();
        JSONArray schedules = new JSONArray();
        JSONArray intakes = new JSONArray();
        JSONArray complaints = new JSONArray();
        JSONArray prescriptions = new JSONArray();
        List<Integer> scheduleIds = new ArrayList<>();
    }

    private static final ExecutorService EX = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicReference<Snapshot> LATEST = new AtomicReference<>();
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    /** Status terakhir untuk ditampilkan di Profil. */
    public static volatile String status = "";

    // ---------- Kirim ke cloud ----------

    /** Panggil dari thread utama. Mengambil salinan data lalu mengirimnya di latar belakang. */
    public static void push(Store st) {
        if (!SupabaseClient.isConfigured() || !SupabaseClient.isSignedIn() || st.email == null) return;
        Snapshot s = buildSnapshot(st);
        if (s == null) return;
        LATEST.set(s);
        SupabaseClient.setDirty(true);
        kick();
    }

    private static void kick() {
        if (!RUNNING.compareAndSet(false, true)) return;
        EX.execute(() -> {
            try {
                while (true) {
                    Snapshot s = LATEST.getAndSet(null);
                    if (s == null) break;
                    try {
                        doPush(s);
                        if (LATEST.get() == null) SupabaseClient.setDirty(false);
                        status = "Tersinkron " + Util.nowTime();
                    } catch (Exception e) {
                        status = "Gagal sinkron: " + friendly(e) + ". Akan dicoba lagi.";
                        break;
                    }
                }
            } finally {
                RUNNING.set(false);
            }
            if (LATEST.get() != null) kick();
        });
    }

    private static Snapshot buildSnapshot(Store st) {
        try {
            Snapshot s = new Snapshot();
            s.uid = SupabaseClient.userId();

            Models.Profile p = st.profile;
            if (p != null) {
                JSONObject o = new JSONObject();
                o.put("user_id", s.uid);
                o.put("name", p.name);
                o.put("age", p.age);
                o.put("puskesmas", p.puskesmas);
                o.put("start_date", p.startDate);
                o.put("next_control", p.nextControl.isEmpty() ? JSONObject.NULL : p.nextControl);
                o.put("months", p.months);
                s.profile.put(o);
            }
            for (Models.Schedule x : st.schedules) {
                JSONObject o = new JSONObject();
                o.put("user_id", s.uid);
                o.put("id", x.id);
                o.put("drug", x.drug);
                o.put("dose", x.dose);
                o.put("note", x.note);
                o.put("hour", x.hour);
                o.put("minute", x.minute);
                o.put("active", x.active);
                s.schedules.put(o);
                s.scheduleIds.add(x.id);
            }
            for (Models.Intake x : st.intakes) {
                JSONObject o = new JSONObject();
                o.put("user_id", s.uid);
                o.put("intake_date", x.date);
                o.put("schedule_id", x.scheduleId);
                o.put("status", x.status);
                o.put("confirmed_at", x.at);
                s.intakes.put(o);
            }
            for (Models.Complaint x : st.complaints) {
                JSONObject o = new JSONObject();
                o.put("user_id", s.uid);
                o.put("id", x.id);
                o.put("when_at", x.when);
                o.put("severity", x.severity);
                o.put("note", x.note);
                JSONArray sy = new JSONArray();
                for (String t : x.symptoms) sy.put(t);
                o.put("symptoms", sy);
                // 'status' sengaja tidak dikirim agar balasan petugas tidak tertimpa
                s.complaints.put(o);
            }
            for (Models.Prescription x : st.prescriptions) {
                JSONObject o = new JSONObject();
                o.put("user_id", s.uid);
                o.put("id", x.id);
                o.put("rx_date", x.date);
                o.put("drug", x.drug);
                o.put("dose", x.dose);
                o.put("days", x.days);
                o.put("source", x.source);
                o.put("note", x.note);
                s.prescriptions.put(o);
            }
            return s;
        } catch (JSONException e) {
            return null;
        }
    }

    private static void doPush(Snapshot s) throws IOException, SupabaseClient.ApiException {
        SupabaseClient.upsert("profiles", s.profile, "user_id");
        SupabaseClient.upsert("schedules", s.schedules, "user_id,id");
        if (s.scheduleIds.isEmpty()) {
            SupabaseClient.deleteWhere("schedules", "user_id=eq." + s.uid);
        } else {
            SupabaseClient.deleteWhere("schedules",
                    "user_id=eq." + s.uid + "&id=not.in.(" + TextUtils.join(",", s.scheduleIds) + ")");
        }
        SupabaseClient.upsert("intakes", s.intakes, "user_id,intake_date,schedule_id");
        SupabaseClient.upsert("complaints", s.complaints, "user_id,id");
        SupabaseClient.upsert("prescriptions", s.prescriptions, "user_id,id");
    }

    // ---------- Tarik dari cloud ----------

    public static void pull(final Store st, final Callback cb) {
        if (!SupabaseClient.isConfigured() || !SupabaseClient.isSignedIn()) {
            cb.done(false, false, "Belum tersambung ke cloud");
            return;
        }
        EX.execute(() -> {
            final Cloud c = new Cloud();
            try {
                c.profiles = SupabaseClient.select("profiles");
                c.schedules = SupabaseClient.select("schedules");
                c.intakes = SupabaseClient.select("intakes");
                c.complaints = SupabaseClient.select("complaints");
                c.prescriptions = SupabaseClient.select("prescriptions");
            } catch (Exception e) {
                final String m = friendly(e);
                status = "Gagal sinkron: " + m;
                MAIN.post(() -> cb.done(false, false, m));
                return;
            }
            MAIN.post(() -> {
                boolean changed = st.applyCloud(c);
                status = "Tersinkron " + Util.nowTime();
                cb.done(true, changed, "Berhasil");
            });
        });
    }

    /** Kirim perubahan lokal lalu tarik data terbaru (untuk tombol Sinkronkan Sekarang). */
    public static void syncNow(Store st, Callback cb) {
        push(st);
        pull(st, cb);
    }

    public static String friendly(Exception e) {
        if (e instanceof IOException) return "Tidak ada koneksi internet";
        return e.getMessage() == null ? "Kesalahan tidak dikenal" : e.getMessage();
    }
}
