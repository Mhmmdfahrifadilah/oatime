package com.oatime.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private NavigationBarView nav;
    private int currentId = R.id.nav_home;

    private final ActivityResultLauncher<String> notifPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Store.get().isLoggedIn() || Store.get().profile == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            currentId = item.getItemId();
            show(currentId);
            return true;
        });
        if (savedInstanceState == null) nav.setSelectedItemId(R.id.nav_home);

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        Reminders.scheduleAll(this);

        // Ambil data terbaru dari Supabase (mis. status keluhan yang dibalas petugas)
        SyncManager.pull(Store.get(), (ok, changed, msg) -> {
            if (isFinishing() || isDestroyed()) return;
            if (changed) {
                Reminders.scheduleAll(this);
                show(currentId);
            }
        });
    }

    private void show(int id) {
        Fragment f;
        if (id == R.id.nav_home) {
            f = new DashboardFragment();
        } else if (id == R.id.nav_schedule) {
            f = new ScheduleFragment();
        } else if (id == R.id.nav_symptom) {
            f = new SymptomFragment();
        } else {
            f = new HistoryFragment();
        }
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.container, f)
                .commitAllowingStateLoss();
    }

    public void select(int menuId) {
        nav.setSelectedItemId(menuId);
    }
}
