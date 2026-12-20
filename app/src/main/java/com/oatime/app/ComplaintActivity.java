package com.oatime.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

public class ComplaintActivity extends AppCompatActivity {

    private static final String[] SYMPTOMS = {
            "Mual", "Muntah", "Pusing", "Nyeri sendi", "Gatal atau ruam", "Nafsu makan turun",
            "Kesemutan", "Gangguan penglihatan", "Mata atau kulit menguning", "Sesak napas", "Lainnya"
    };

    private ChipGroup cg;
    private MaterialButtonToggleGroup tg;
    private TextInputLayout tilNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((android.widget.TextView) findViewById(R.id.tvBarTitle)).setText("Catat Keluhan");

        cg = findViewById(R.id.cgSymptoms);
        tg = findViewById(R.id.tgSeverity);
        tilNote = findViewById(R.id.tilNote);

        LayoutInflater inf = LayoutInflater.from(this);
        for (String s : SYMPTOMS) {
            Chip c = (Chip) inf.inflate(R.layout.item_chip, cg, false);
            c.setText(s);
            c.setCheckable(true);
            cg.addView(c);
        }
        findViewById(R.id.btnSend).setOnClickListener(v -> send());
    }

    private void send() {
        Models.Complaint c = new Models.Complaint();
        boolean redFlag = false;
        for (int i = 0; i < cg.getChildCount(); i++) {
            Chip chip = (Chip) cg.getChildAt(i);
            if (chip.isChecked()) {
                String t = chip.getText().toString();
                c.symptoms.add(t);
                if (t.startsWith("Mata atau kulit") || t.equals("Sesak napas")) redFlag = true;
            }
        }
        String note = tilNote.getEditText().getText().toString().trim();
        if (c.symptoms.isEmpty() && note.isEmpty()) {
            Toast.makeText(this, "Pilih gejala atau tulis keluhanmu dulu", Toast.LENGTH_SHORT).show();
            return;
        }
        int id = tg.getCheckedButtonId();
        c.severity = id == R.id.btnSevere ? "Berat" : id == R.id.btnMedium ? "Sedang" : "Ringan";
        if ("Berat".equals(c.severity)) redFlag = true;
        c.id = "KL" + System.currentTimeMillis();
        c.when = Util.nowStamp();
        c.note = note;
        c.status = "Terkirim";

        Store.get().complaints.add(c);
        Store.get().save();

        if (redFlag) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Keluhanmu sudah terkirim")
                    .setMessage("Gejala yang kamu pilih perlu perhatian segera. Hubungi petugas puskesmas atau segera ke fasilitas kesehatan terdekat. Jangan menunggu balasan aplikasi.")
                    .setCancelable(false)
                    .setPositiveButton("Mengerti", (d, w) -> finish())
                    .show();
        } else {
            Toast.makeText(this, "Keluhan terkirim ke petugas kesehatan", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
