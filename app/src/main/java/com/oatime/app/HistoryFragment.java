package com.oatime.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RowAdapter adapter;
    private TextView tvEmpty, tvSummary;
    private View btnAddRx;
    private int tab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View v = inflater.inflate(R.layout.fragment_history, container, false);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        tvSummary = v.findViewById(R.id.tvSummary);
        btnAddRx = v.findViewById(R.id.btnAddRx);

        RecyclerView rv = v.findViewById(R.id.rv);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), getResources().getInteger(R.integer.list_columns)));
        adapter = new RowAdapter();
        rv.setAdapter(adapter);

        TabLayout tabs = v.findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("Konsumsi Obat"));
        tabs.addTab(tabs.newTab().setText("Resep"));
        tabs.addTab(tabs.newTab().setText("Keluhan"));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab t) {
                tab = t.getPosition();
                refresh();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab t) { }

            @Override
            public void onTabReselected(TabLayout.Tab t) { }
        });
        btnAddRx.setOnClickListener(x -> showRxDialog());
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        Store st = Store.get();
        int taken = 0, missed = 0;
        for (Models.Intake i : st.intakes) {
            if (Models.Intake.TAKEN.equals(i.status)) taken++;
            else missed++;
        }
        tvSummary.setText("Diminum: " + taken + "  \u2022  Belum diminum: " + missed
                + "  \u2022  Keluhan: " + st.complaints.size());
        btnAddRx.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);

        List<RowAdapter.Row> rows;
        String empty;
        if (tab == 0) {
            rows = intakeRows();
            empty = "Belum ada catatan konsumsi obat.\nKonfirmasi minum obat dari Beranda.";
        } else if (tab == 1) {
            rows = rxRows();
            empty = "Belum ada riwayat resep.";
        } else {
            rows = SymptomFragment.complaintRows();
            empty = "Belum ada keluhan tercatat.";
        }
        adapter.set(rows);
        tvEmpty.setText(empty);
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<RowAdapter.Row> intakeRows() {
        List<Models.Intake> list = new ArrayList<>(Store.get().intakes);
        Collections.sort(list, new Comparator<Models.Intake>() {
            @Override
            public int compare(Models.Intake a, Models.Intake b) {
                return (b.date + b.at).compareTo(a.date + a.at);
            }
        });
        List<RowAdapter.Row> rows = new ArrayList<>();
        for (Models.Intake i : list) {
            Models.Schedule s = Store.get().schedule(i.scheduleId);
            String when = Util.pretty(i.date) + (s == null ? "" : "  \u2022  " + Util.time(s.hour, s.minute));
            String drug = s == null ? "Jadwal telah dihapus" : s.drug;
            boolean ok = Models.Intake.TAKEN.equals(i.status);
            rows.add(new RowAdapter.Row(when, drug + (ok ? "\nDikonfirmasi pukul " + i.at : ""),
                    ok ? "Diminum" : "Belum diminum", ok ? RowAdapter.OK : RowAdapter.WARN));
        }
        return rows;
    }

    private List<RowAdapter.Row> rxRows() {
        List<Models.Prescription> list = new ArrayList<>(Store.get().prescriptions);
        Collections.sort(list, new Comparator<Models.Prescription>() {
            @Override
            public int compare(Models.Prescription a, Models.Prescription b) {
                return b.date.compareTo(a.date);
            }
        });
        List<RowAdapter.Row> rows = new ArrayList<>();
        for (Models.Prescription p : list) {
            String sub = Util.pretty(p.date) + "  \u2022  " + p.source
                    + (p.days > 0 ? "  \u2022  " + p.days + " hari" : "")
                    + (p.dose.isEmpty() ? "" : "\nDosis: " + p.dose)
                    + (p.note.isEmpty() ? "" : "\n" + p.note);
            rows.add(new RowAdapter.Row(p.drug, sub, "Resep", RowAdapter.NEUTRAL));
        }
        return rows;
    }

    private void showRxDialog() {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_prescription, null);
        final TextInputLayout tilDrug = v.findViewById(R.id.tilDrug);
        final TextInputLayout tilDose = v.findViewById(R.id.tilDose);
        final TextInputLayout tilDays = v.findViewById(R.id.tilDays);
        final TextInputLayout tilNote = v.findViewById(R.id.tilNote);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tambah resep")
                .setView(v)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String drug = tilDrug.getEditText().getText().toString().trim();
            if (drug.isEmpty()) {
                tilDrug.setError("Nama obat wajib diisi");
                return;
            }
            int days = 0;
            try {
                days = Integer.parseInt(tilDays.getEditText().getText().toString().trim());
            } catch (NumberFormatException ignored) {
            }
            Models.Prescription p = new Models.Prescription();
            p.id = "RX" + System.currentTimeMillis();
            p.date = Util.todayIso();
            p.drug = drug;
            p.dose = tilDose.getEditText().getText().toString().trim();
            p.days = days;
            p.note = tilNote.getEditText().getText().toString().trim();
            p.source = Store.get().profile == null ? "" : Store.get().profile.puskesmas;
            Store.get().prescriptions.add(p);
            Store.get().save();
            dialog.dismiss();
            refresh();
        });
    }
}
