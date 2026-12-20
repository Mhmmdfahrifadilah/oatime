package com.oatime.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

public class ProfileActivity extends AppCompatActivity {

    private View btnExact;
    private TextView tvSync;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Store.get().isLoggedIn() || Store.get().profile == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_profile);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvBarTitle)).setText("Profil");
        btnExact = findViewById(R.id.btnExact);
        tvSync = findViewById(R.id.tvSync);

        findViewById(R.id.btnSync).setOnClickListener(v -> {
            if (!SupabaseClient.isConfigured() || !SupabaseClient.isSignedIn()) {
                Toast.makeText(this, "Belum tersambung ke cloud. Keluar lalu masuk lagi.", Toast.LENGTH_LONG).show();
                return;
            }
            tvSync.setText("Menyinkronkan...");
            SyncManager.syncNow(Store.get(), (ok, changed, msg) -> {
                if (isFinishing() || isDestroyed()) return;
                refreshSyncText();
                Toast.makeText(this, ok ? "Sinkronisasi selesai" : "Gagal: " + msg, Toast.LENGTH_SHORT).show();
            });
        });

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, SetupActivity.class);
            i.putExtra("edit", true);
            startActivity(i);
        });

        findViewById(R.id.btnTest).setOnClickListener(v -> {
            if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                Toast.makeText(this, "Notifikasi dimatikan. Aktifkan lewat Pengaturan Notifikasi.", Toast.LENGTH_LONG).show();
                return;
            }
            Models.Schedule s = new Models.Schedule();
            s.id = 99999;
            s.drug = "OAT (tes pengingat)";
            s.dose = "Ini hanya contoh notifikasi";
            s.hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
            s.minute = java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE);
            Reminders.notifyNow(this, s);
        });

        findViewById(R.id.btnNotifSettings).setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            i.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(i);
        });

        btnExact.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 31) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            }
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            for (Models.Schedule s : Store.get().schedules) Reminders.cancel(this, s);
            SupabaseClient.signOut();
            Store.get().logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void refreshSyncText() {
        if (!SupabaseClient.isConfigured()) {
            tvSync.setText("Supabase belum diatur (isi Config.java)");
        } else if (!SupabaseClient.isSignedIn()) {
            tvSync.setText("Belum tersambung ke cloud. Keluar lalu masuk lagi.");
        } else if (SyncManager.status.isEmpty()) {
            tvSync.setText("Tersambung ke Supabase");
        } else {
            tvSync.setText(SyncManager.status);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Models.Profile p = Store.get().profile;
        if (p == null) return;
        ((TextView) findViewById(R.id.tvInitial)).setText(p.name.substring(0, 1).toUpperCase());
        ((TextView) findViewById(R.id.tvName)).setText(p.name);
        ((TextView) findViewById(R.id.tvEmail)).setText(Store.get().email);
        ((TextView) findViewById(R.id.tvInfo)).setText(
                "Usia: " + p.age + " tahun"
                        + "\nPuskesmas: " + p.puskesmas
                        + "\nMulai pengobatan: " + Util.pretty(p.startDate)
                        + "\nLama pengobatan: " + p.months + " bulan"
                        + "\nKontrol berikutnya: " + Util.pretty(p.nextControl));
        btnExact.setVisibility(Reminders.canExact(this) ? View.GONE : View.VISIBLE);
        refreshSyncText();
        Reminders.scheduleAll(this);
    }
}
