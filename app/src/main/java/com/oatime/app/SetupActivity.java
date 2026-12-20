package com.oatime.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

public class SetupActivity extends AppCompatActivity {

    private boolean edit;
    private TextInputLayout tilName, tilAge, tilPuskesmas, tilStart, tilControl, tilDrug, tilDose;
    private MaterialAutoCompleteTextView acMonths;
    private Button btnTime;
    private String startIso, controlIso;
    private int hour = 7, minute = 0;
    private final String[] monthOptions = {"6 bulan (standar)", "9 bulan", "12 bulan"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Store.get().isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_setup);
        edit = getIntent().getBooleanExtra("edit", false);

        TextView title = findViewById(R.id.tvBarTitle);
        title.setText(edit ? "Ubah Data Pengobatan" : "Data Diri dan Pengobatan");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        if (!edit) findViewById(R.id.btnBack).setVisibility(View.INVISIBLE);

        tilName = findViewById(R.id.tilName);
        tilAge = findViewById(R.id.tilAge);
        tilPuskesmas = findViewById(R.id.tilPuskesmas);
        tilStart = findViewById(R.id.tilStart);
        tilControl = findViewById(R.id.tilControl);
        tilDrug = findViewById(R.id.tilDrug);
        tilDose = findViewById(R.id.tilDose);
        acMonths = findViewById(R.id.acMonths);
        btnTime = findViewById(R.id.btnTime);

        acMonths.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, monthOptions));
        acMonths.setText(monthOptions[0], false);

        startIso = Util.todayIso();
        controlIso = Util.addDays(Util.todayIso(), 30);

        Models.Profile p = Store.get().profile;
        if (edit && p != null) {
            set(tilName, p.name);
            set(tilAge, String.valueOf(p.age));
            set(tilPuskesmas, p.puskesmas);
            startIso = p.startDate;
            controlIso = p.nextControl;
            for (String o : monthOptions) {
                if (o.startsWith(p.months + " ")) acMonths.setText(o, false);
            }
            findViewById(R.id.secFirst).setVisibility(View.GONE);
            ((TextView) findViewById(R.id.tvIntro)).setText("Perbarui data sesuai arahan petugas kesehatan.");
        }
        set(tilStart, Util.pretty(startIso));
        set(tilControl, Util.pretty(controlIso));

        tilStart.getEditText().setOnClickListener(v -> pickDate(true));
        tilControl.getEditText().setOnClickListener(v -> pickDate(false));
        btnTime.setOnClickListener(v -> new TimePickerDialog(this, (view, h, m) -> {
            hour = h;
            minute = m;
            btnTime.setText("Jam minum obat: " + Util.time(h, m));
        }, hour, minute, true).show());

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void set(TextInputLayout til, String text) {
        if (til.getEditText() != null) til.getEditText().setText(text);
    }

    private String val(TextInputLayout til) {
        return til.getEditText() == null ? "" : til.getEditText().getText().toString().trim();
    }

    private void pickDate(boolean isStart) {
        Calendar c = Calendar.getInstance();
        c.setTime(Util.parse(isStart ? startIso : controlIso));
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar n = Calendar.getInstance();
            n.set(y, m, d);
            String iso = Util.iso(n.getTime());
            if (isStart) {
                startIso = iso;
                set(tilStart, Util.pretty(iso));
            } else {
                controlIso = iso;
                set(tilControl, Util.pretty(iso));
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void clearErrors() {
        tilName.setError(null);
        tilAge.setError(null);
        tilPuskesmas.setError(null);
        tilDrug.setError(null);
        tilDose.setError(null);
    }

    private void save() {
        clearErrors();
        String name = val(tilName);
        String puskesmas = val(tilPuskesmas);
        int age;
        try {
            age = Integer.parseInt(val(tilAge));
        } catch (NumberFormatException e) {
            age = 0;
        }
        if (name.isEmpty()) {
            tilName.setError("Nama wajib diisi");
            return;
        }
        if (age < 1 || age > 120) {
            tilAge.setError("Masukkan usia yang benar");
            return;
        }
        if (puskesmas.isEmpty()) {
            tilPuskesmas.setError("Isi nama puskesmas");
            return;
        }
        String drug = val(tilDrug), dose = val(tilDose);
        if (!edit && drug.isEmpty()) {
            tilDrug.setError("Nama obat wajib diisi");
            return;
        }

        Models.Profile p = Store.get().profile == null ? new Models.Profile() : Store.get().profile;
        p.name = name;
        p.age = age;
        p.puskesmas = puskesmas;
        p.startDate = startIso;
        p.nextControl = controlIso;
        p.months = Integer.parseInt(acMonths.getText().toString().split(" ")[0]);
        Store.get().profile = p;

        if (!edit) {
            Models.Schedule s = new Models.Schedule();
            s.id = Store.get().nextScheduleId();
            s.drug = drug;
            s.dose = dose;
            s.hour = hour;
            s.minute = minute;
            s.note = "Minum rutin setiap hari sesuai arahan petugas";
            s.active = true;
            Store.get().schedules.add(s);

            Models.Prescription rx = new Models.Prescription();
            rx.id = "RX" + System.currentTimeMillis();
            rx.date = startIso;
            rx.drug = drug;
            rx.dose = dose;
            rx.days = p.months * 30;
            rx.source = puskesmas;
            rx.note = "Resep awal pengobatan";
            Store.get().prescriptions.add(rx);
        }
        Store.get().save();
        Reminders.scheduleAll(this);

        if (edit) {
            finish();
        } else {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }
}
