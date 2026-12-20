package com.oatime.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Penyimpanan data OATime. Data disimpan di database Room (SQLite) "oatime.db",
 * dipisah per akun (kolom email). SharedPreferences hanya menyimpan sesi login
 * dan penghitung id jadwal.
 */
public class Store {

    private static Store instance;

    public static Store get() { return instance; }

    public static void init(Context c) {
        if (instance == null) instance = new Store(c.getApplicationContext());
    }

    private final SharedPreferences prefs;
    private final AppDb db;
    private final AppDao dao;

    public String email;
    public Models.Profile profile;
    public final List<Models.Schedule> schedules = new ArrayList<>();
    public final List<Models.Intake> intakes = new ArrayList<>();
    public final List<Models.Complaint> complaints = new ArrayList<>();
    public final List<Models.Prescription> prescriptions = new ArrayList<>();

    private Store(Context c) {
        prefs = c.getSharedPreferences("oatime", Context.MODE_PRIVATE);
        db = AppDb.get(c);
        dao = db.dao();
        String cur = prefs.getString("current", "");
        if (!cur.isEmpty() && dao.getUser(cur) != null) loadFor(cur);
    }

    // ---------- Akun ----------

    /** Dipanggil setelah login Supabase berhasil: menyiapkan data lokal (Room) untuk akun tersebut. */
    public void loginLocal(String mail) {
        if (dao.getUser(mail) == null) {
            Entities.UserE u = new Entities.UserE();
            u.email = mail;
            u.password = "";
            dao.putUser(u);
        }
        loadFor(mail);
    }

    public void logout() {
        email = null;
        profile = null;
        schedules.clear();
        intakes.clear();
        complaints.clear();
        prescriptions.clear();
        prefs.edit().putString("current", "").apply();
    }

    public boolean isLoggedIn() {
        return email != null;
    }

    // ---------- Database <-> objek ----------

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private void loadFor(String mail) {
        email = mail;
        profile = null;
        schedules.clear();
        intakes.clear();
        complaints.clear();
        prescriptions.clear();
        prefs.edit().putString("current", mail).apply();

        Entities.ProfileE pe = dao.getProfile(mail);
        if (pe != null) {
            Models.Profile p = new Models.Profile();
            p.name = nz(pe.name);
            p.puskesmas = nz(pe.puskesmas);
            p.startDate = nz(pe.startDate);
            p.nextControl = nz(pe.nextControl);
            p.age = pe.age;
            p.months = pe.months;
            profile = p;
        }
        for (Entities.ScheduleE e : dao.getSchedules(mail)) {
            Models.Schedule s = new Models.Schedule();
            s.id = e.id;
            s.hour = e.hour;
            s.minute = e.minute;
            s.drug = nz(e.drug);
            s.dose = nz(e.dose);
            s.note = nz(e.note);
            s.active = e.active;
            schedules.add(s);
        }
        for (Entities.IntakeE e : dao.getIntakes(mail)) {
            Models.Intake i = new Models.Intake();
            i.date = nz(e.date);
            i.status = nz(e.status);
            i.at = nz(e.at);
            i.scheduleId = e.scheduleId;
            intakes.add(i);
        }
        for (Entities.ComplaintE e : dao.getComplaints(mail)) {
            Models.Complaint c = new Models.Complaint();
            c.id = e.id;
            c.when = nz(e.whenAt);
            c.severity = nz(e.severity);
            c.note = nz(e.note);
            c.status = nz(e.status);
            String sy = nz(e.symptoms);
            if (!sy.isEmpty()) {
                for (String part : sy.split("\\|")) c.symptoms.add(part);
            }
            complaints.add(c);
        }
        for (Entities.PrescriptionE e : dao.getPrescriptions(mail)) {
            Models.Prescription p = new Models.Prescription();
            p.id = e.id;
            p.date = nz(e.date);
            p.drug = nz(e.drug);
            p.dose = nz(e.dose);
            p.source = nz(e.source);
            p.note = nz(e.note);
            p.days = e.days;
            prescriptions.add(p);
        }
    }

    /** Menyimpan ke Room lalu mengirim perubahan ke Supabase di latar belakang. */
    public void save() {
        saveLocal();
        SyncManager.push(this);
    }

    /** Menulis seluruh data akun aktif ke database lokal dalam satu transaksi. */
    public void saveLocal() {
        if (email == null) return;
        final String mail = email;

        final List<Entities.ScheduleE> sl = new ArrayList<>();
        for (Models.Schedule s : schedules) {
            Entities.ScheduleE e = new Entities.ScheduleE();
            e.id = s.id;
            e.email = mail;
            e.drug = s.drug;
            e.dose = s.dose;
            e.note = s.note;
            e.hour = s.hour;
            e.minute = s.minute;
            e.active = s.active;
            sl.add(e);
        }
        final List<Entities.IntakeE> il = new ArrayList<>();
        for (Models.Intake i : intakes) {
            Entities.IntakeE e = new Entities.IntakeE();
            e.email = mail;
            e.date = i.date;
            e.status = i.status;
            e.at = i.at;
            e.scheduleId = i.scheduleId;
            il.add(e);
        }
        final List<Entities.ComplaintE> cl = new ArrayList<>();
        for (Models.Complaint c : complaints) {
            Entities.ComplaintE e = new Entities.ComplaintE();
            e.id = c.id;
            e.email = mail;
            e.whenAt = c.when;
            e.severity = c.severity;
            e.note = c.note;
            e.status = c.status;
            e.symptoms = TextUtils.join("|", c.symptoms);
            cl.add(e);
        }
        final List<Entities.PrescriptionE> rl = new ArrayList<>();
        for (Models.Prescription p : prescriptions) {
            Entities.PrescriptionE e = new Entities.PrescriptionE();
            e.id = p.id;
            e.email = mail;
            e.date = p.date;
            e.drug = p.drug;
            e.dose = p.dose;
            e.source = p.source;
            e.note = p.note;
            e.days = p.days;
            rl.add(e);
        }
        final Entities.ProfileE pe;
        if (profile != null) {
            pe = new Entities.ProfileE();
            pe.email = mail;
            pe.name = profile.name;
            pe.puskesmas = profile.puskesmas;
            pe.startDate = profile.startDate;
            pe.nextControl = profile.nextControl;
            pe.age = profile.age;
            pe.months = profile.months;
        } else {
            pe = null;
        }

        db.runInTransaction(() -> {
            dao.delProfile(mail);
            if (pe != null) dao.putProfile(pe);
            dao.delSchedules(mail);
            dao.putSchedules(sl);
            dao.delIntakes(mail);
            dao.putIntakes(il);
            dao.delComplaints(mail);
            dao.putComplaints(cl);
            dao.delPrescriptions(mail);
            dao.putPrescriptions(rl);
        });
    }

    // ---------- Data dari cloud ----------

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }

    /**
     * Menerapkan data dari Supabase ke data lokal. Dipanggil di thread utama.
     * Bila ada perubahan lokal yang belum terkirim, data lokal menang dan dikirim ulang.
     * Mengembalikan true bila data lokal berubah.
     */
    public boolean applyCloud(SyncManager.Cloud c) {
        if (email == null) return false;
        if (SupabaseClient.isDirty()) {
            SyncManager.push(this);
            return false;
        }
        if (c.profiles.length() == 0) {
            // cloud masih kosong (akun baru atau data lokal lama): kirim data lokal ke cloud
            if (profile != null) SyncManager.push(this);
            return false;
        }

        JSONObject po = c.profiles.optJSONObject(0);
        Models.Profile p = new Models.Profile();
        p.name = str(po, "name");
        p.age = po.optInt("age");
        p.puskesmas = str(po, "puskesmas");
        p.startDate = str(po, "start_date");
        p.nextControl = str(po, "next_control");
        p.months = po.optInt("months", 6);
        profile = p;

        schedules.clear();
        int maxId = 100;
        for (int i = 0; i < c.schedules.length(); i++) {
            JSONObject o = c.schedules.optJSONObject(i);
            if (o == null) continue;
            Models.Schedule s = new Models.Schedule();
            s.id = o.optInt("id");
            s.hour = o.optInt("hour");
            s.minute = o.optInt("minute");
            s.drug = str(o, "drug");
            s.dose = str(o, "dose");
            s.note = str(o, "note");
            s.active = o.optBoolean("active", true);
            schedules.add(s);
            if (s.id > maxId) maxId = s.id;
        }
        if (prefs.getInt("sid_counter", 100) < maxId) prefs.edit().putInt("sid_counter", maxId).apply();

        intakes.clear();
        for (int i = 0; i < c.intakes.length(); i++) {
            JSONObject o = c.intakes.optJSONObject(i);
            if (o == null) continue;
            Models.Intake in = new Models.Intake();
            in.date = str(o, "intake_date");
            in.scheduleId = o.optInt("schedule_id");
            in.status = str(o, "status");
            in.at = str(o, "confirmed_at");
            intakes.add(in);
        }

        complaints.clear();
        for (int i = 0; i < c.complaints.length(); i++) {
            JSONObject o = c.complaints.optJSONObject(i);
            if (o == null) continue;
            Models.Complaint cm = new Models.Complaint();
            cm.id = str(o, "id");
            cm.when = str(o, "when_at");
            cm.severity = str(o, "severity");
            cm.note = str(o, "note");
            cm.status = str(o, "status");
            JSONArray sy = o.optJSONArray("symptoms");
            if (sy != null) for (int k = 0; k < sy.length(); k++) cm.symptoms.add(sy.optString(k));
            complaints.add(cm);
        }
        // urutkan lama -> baru agar daftar keluhan tetap berurutan
        Collections.sort(complaints, new Comparator<Models.Complaint>() {
            @Override
            public int compare(Models.Complaint a, Models.Complaint b) {
                return a.when.compareTo(b.when);
            }
        });

        prescriptions.clear();
        for (int i = 0; i < c.prescriptions.length(); i++) {
            JSONObject o = c.prescriptions.optJSONObject(i);
            if (o == null) continue;
            Models.Prescription rx = new Models.Prescription();
            rx.id = str(o, "id");
            rx.date = str(o, "rx_date");
            rx.drug = str(o, "drug");
            rx.dose = str(o, "dose");
            rx.days = o.optInt("days");
            rx.source = str(o, "source");
            rx.note = str(o, "note");
            prescriptions.add(rx);
        }

        saveLocal(); // simpan ke Room tanpa memicu kirim ulang ke cloud
        return true;
    }

    // ---------- Jadwal & konsumsi ----------

    public int nextScheduleId() {
        int n = prefs.getInt("sid_counter", 100) + 1;
        prefs.edit().putInt("sid_counter", n).apply();
        return n;
    }

    public Models.Schedule schedule(int id) {
        for (Models.Schedule s : schedules) if (s.id == id) return s;
        return null;
    }

    public List<Models.Schedule> activeSorted() {
        List<Models.Schedule> r = new ArrayList<>();
        for (Models.Schedule s : schedules) if (s.active) r.add(s);
        sortByTime(r);
        return r;
    }

    public List<Models.Schedule> allSorted() {
        List<Models.Schedule> r = new ArrayList<>(schedules);
        sortByTime(r);
        return r;
    }

    private void sortByTime(List<Models.Schedule> list) {
        Collections.sort(list, new Comparator<Models.Schedule>() {
            @Override
            public int compare(Models.Schedule a, Models.Schedule b) {
                return (a.hour * 60 + a.minute) - (b.hour * 60 + b.minute);
            }
        });
    }

    public Models.Intake intake(String date, int scheduleId) {
        for (Models.Intake i : intakes) {
            if (i.date.equals(date) && i.scheduleId == scheduleId) return i;
        }
        return null;
    }

    public void setIntake(String date, int scheduleId, String status) {
        Models.Intake i = intake(date, scheduleId);
        if (i == null) {
            i = new Models.Intake();
            i.date = date;
            i.scheduleId = scheduleId;
            intakes.add(i);
        }
        i.status = status;
        i.at = Util.nowTime();
        save();
    }

    // ---------- Statistik ----------

    private int nowMinutes() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    /** Persentase kepatuhan 7 hari terakhir, atau -1 bila belum ada dosis yang jatuh tempo. */
    public int adherence7() {
        if (profile == null) return -1;
        String today = Util.todayIso();
        int now = nowMinutes();
        int expected = 0, taken = 0;
        for (int d = 0; d < 7; d++) {
            String day = Util.addDays(today, -d);
            if (Util.daysBetween(profile.startDate, day) < 0) continue;
            for (Models.Schedule s : schedules) {
                if (!s.active) continue;
                if (d == 0 && s.hour * 60 + s.minute > now) continue;
                expected++;
                Models.Intake in = intake(day, s.id);
                if (in != null && Models.Intake.TAKEN.equals(in.status)) taken++;
            }
        }
        return expected == 0 ? -1 : Math.round(taken * 100f / expected);
    }

    /** Jumlah hari berturut-turut seluruh dosis diminum. */
    public int streak() {
        if (profile == null) return 0;
        String today = Util.todayIso();
        int now = nowMinutes();
        int streak = 0;
        for (int d = 0; d < 400; d++) {
            String day = Util.addDays(today, -d);
            if (Util.daysBetween(profile.startDate, day) < 0) break;
            int due = 0, ok = 0;
            for (Models.Schedule s : schedules) {
                if (!s.active) continue;
                if (d == 0 && s.hour * 60 + s.minute > now) continue;
                due++;
                Models.Intake in = intake(day, s.id);
                if (in != null && Models.Intake.TAKEN.equals(in.status)) ok++;
            }
            if (due == 0) {
                if (d == 0) continue;
                break;
            }
            if (ok == due) {
                streak++;
            } else {
                if (d == 0) continue;
                break;
            }
        }
        return streak;
    }
}
