package com.oatime.app;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

public class ScheduleFragment extends Fragment {

    private ScheduleAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View v = inflater.inflate(R.layout.fragment_schedule, container, false);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        RecyclerView rv = v.findViewById(R.id.rvSchedule);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), getResources().getInteger(R.integer.list_columns)));
        adapter = new ScheduleAdapter(new ScheduleAdapter.Listener() {
            @Override
            public void onToggle(Models.Schedule s, boolean active) {
                s.active = active;
                Store.get().save();
                Reminders.schedule(requireContext(), s);
            }

            @Override
            public void onEdit(Models.Schedule s) {
                showDialog(s);
            }

            @Override
            public void onDelete(Models.Schedule s) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Hapus jadwal?")
                        .setMessage("Pengingat pukul " + Util.time(s.hour, s.minute) + " akan dihapus.")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Hapus", (d, w) -> {
                            Reminders.cancel(requireContext(), s);
                            Store.get().schedules.remove(s);
                            Store.get().save();
                            refresh();
                        })
                        .show();
            }
        });
        rv.setAdapter(adapter);

        v.findViewById(R.id.fabAdd).setOnClickListener(x -> showDialog(null));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Models.Schedule> list = Store.get().allSorted();
        adapter.set(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDialog(@Nullable final Models.Schedule existing) {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_schedule, null);
        final TextInputLayout tilDrug = v.findViewById(R.id.tilDrug);
        final TextInputLayout tilDose = v.findViewById(R.id.tilDose);
        final TextInputLayout tilNote = v.findViewById(R.id.tilNote);
        final Button btnTime = v.findViewById(R.id.btnTime);
        final int[] t = {7, 0};

        if (existing != null) {
            tilDrug.getEditText().setText(existing.drug);
            tilDose.getEditText().setText(existing.dose);
            tilNote.getEditText().setText(existing.note);
            t[0] = existing.hour;
            t[1] = existing.minute;
        } else {
            tilDrug.getEditText().setText("OAT (Obat Anti Tuberkulosis)");
        }
        btnTime.setText("Jam minum obat: " + Util.time(t[0], t[1]));
        btnTime.setOnClickListener(x -> new TimePickerDialog(requireContext(), (view, h, m) -> {
            t[0] = h;
            t[1] = m;
            btnTime.setText("Jam minum obat: " + Util.time(h, m));
        }, t[0], t[1], true).show());

        final AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existing == null ? "Tambah jadwal obat" : "Ubah jadwal obat")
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
            Models.Schedule s = existing;
            if (s == null) {
                s = new Models.Schedule();
                s.id = Store.get().nextScheduleId();
                s.active = true;
                Store.get().schedules.add(s);
            }
            s.drug = drug;
            s.dose = tilDose.getEditText().getText().toString().trim();
            s.note = tilNote.getEditText().getText().toString().trim();
            s.hour = t[0];
            s.minute = t[1];
            Store.get().save();
            Reminders.schedule(requireContext(), s);
            refresh();
            dialog.dismiss();
        });
    }
}
