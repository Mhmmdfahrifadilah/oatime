package com.oatime.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.Calendar;
import java.util.List;

public class DashboardFragment extends Fragment {

    private View root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        root = inflater.inflate(R.layout.fragment_dashboard, container, false);
        root.findViewById(R.id.tvAvatar).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProfileActivity.class)));
        root.findViewById(R.id.btnComplaint).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ComplaintActivity.class)));
        root.findViewById(R.id.btnGoSchedule).setOnClickListener(v ->
                ((MainActivity) requireActivity()).select(R.id.nav_schedule));
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private String greeting() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (h < 11) return "Selamat pagi";
        if (h < 15) return "Selamat siang";
        if (h < 19) return "Selamat sore";
        return "Selamat malam";
    }

    private void refresh() {
        Store st = Store.get();
        Models.Profile p = st.profile;
        if (p == null || root == null) return;
        String today = Util.todayIso();

        ((TextView) root.findViewById(R.id.tvGreeting)).setText(greeting());
        String first = p.name.split(" ")[0];
        ((TextView) root.findViewById(R.id.tvName)).setText(first);
        ((TextView) root.findViewById(R.id.tvAvatar)).setText(p.name.substring(0, 1).toUpperCase());
        ((TextView) root.findViewById(R.id.tvDate)).setText(Util.pretty(today));

        // Progres pengobatan
        int total = Math.max(1, p.months * 30);
        int day = Util.daysBetween(p.startDate, today) + 1;
        TextView title = root.findViewById(R.id.tvHeroTitle);
        TextView sub = root.findViewById(R.id.tvHeroSub);
        LinearProgressIndicator bar = root.findViewById(R.id.progress);
        if (day < 1) {
            title.setText("Pengobatan dimulai " + Util.pretty(p.startDate));
            sub.setText("Siapkan jadwal dan pengingatmu");
            bar.setProgressCompat(0, true);
        } else if (day > total) {
            title.setText("Masa pengobatan selesai");
            sub.setText("Konsultasikan hasil akhir dengan petugas puskesmas");
            bar.setProgressCompat(100, true);
        } else {
            int pct = Math.min(100, day * 100 / total);
            title.setText("Hari ke-" + day + " dari " + total);
            sub.setText(pct + "% selesai  \u2022  " + (day <= 60 ? "Fase intensif" : "Fase lanjutan"));
            bar.setProgressCompat(pct, true);
        }

        // Pengingat berikutnya
        List<Models.Schedule> active = st.activeSorted();
        TextView next = root.findViewById(R.id.tvNext);
        if (active.isEmpty()) {
            next.setText("Belum ada jadwal");
        } else {
            long best = Long.MAX_VALUE;
            Models.Schedule bestS = null;
            for (Models.Schedule s : active) {
                long t = Reminders.nextTrigger(s);
                if (t < best) {
                    best = t;
                    bestS = s;
                }
            }
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(best);
            boolean isToday = Util.iso(c.getTime()).equals(today);
            next.setText(Util.time(bestS.hour, bestS.minute) + "  \u2022  " + (isToday ? "hari ini" : "besok"));
        }

        // Daftar dosis hari ini
        LinearLayout ll = root.findViewById(R.id.llDoses);
        ll.removeAllViews();
        root.findViewById(R.id.emptyBox).setVisibility(active.isEmpty() ? View.VISIBLE : View.GONE);
        for (Models.Schedule s : active) addDose(ll, s, today);

        // Statistik
        int adh = st.adherence7();
        ((TextView) root.findViewById(R.id.tvAdh)).setText(adh < 0 ? "-" : adh + "%");
        ((TextView) root.findViewById(R.id.tvStreak)).setText(st.streak() + " hari");

        // Kontrol
        ((TextView) root.findViewById(R.id.tvControl)).setText(Util.pretty(p.nextControl));
        TextView badge = root.findViewById(R.id.tvControlBadge);
        int diff = Util.daysBetween(today, p.nextControl);
        if (diff < 0) {
            badge.setText("Terlewat");
            badge.setBackgroundResource(R.drawable.bg_badge_danger);
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.danger));
        } else if (diff == 0) {
            badge.setText("Hari ini");
            badge.setBackgroundResource(R.drawable.bg_badge_warn);
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.warn));
        } else {
            badge.setText("H-" + diff);
            badge.setBackgroundResource(R.drawable.bg_badge_neutral);
            badge.setTextColor(ContextCompat.getColor(requireContext(), R.color.teal_dark));
        }
    }

    private void addDose(LinearLayout parent, Models.Schedule s, String today) {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.item_dose, parent, false);
        ((TextView) v.findViewById(R.id.tvTime)).setText(Util.time(s.hour, s.minute));
        ((TextView) v.findViewById(R.id.tvDrug)).setText(s.drug);
        ((TextView) v.findViewById(R.id.tvDose)).setText(s.dose.isEmpty() ? "Sesuai resep" : s.dose);

        TextView status = v.findViewById(R.id.tvStatus);
        Button taken = v.findViewById(R.id.btnTaken);
        Button missed = v.findViewById(R.id.btnMissed);
        Models.Intake in = Store.get().intake(today, s.id);

        if (in == null) {
            status.setText("Menunggu konfirmasi");
            status.setBackgroundResource(R.drawable.bg_badge_neutral);
            status.setTextColor(ContextCompat.getColor(requireContext(), R.color.teal_dark));
        } else if (Models.Intake.TAKEN.equals(in.status)) {
            status.setText("Sudah diminum  \u2022  " + in.at);
            status.setBackgroundResource(R.drawable.bg_badge_ok);
            status.setTextColor(ContextCompat.getColor(requireContext(), R.color.ok));
            v.findViewById(R.id.rowButtons).setVisibility(View.GONE);
        } else {
            status.setText("Belum diminum");
            status.setBackgroundResource(R.drawable.bg_badge_warn);
            status.setTextColor(ContextCompat.getColor(requireContext(), R.color.warn));
            missed.setVisibility(View.GONE);
        }

        taken.setOnClickListener(x -> {
            Store.get().setIntake(today, s.id, Models.Intake.TAKEN);
            NotificationManagerCompat.from(requireContext()).cancel(s.id);
            refresh();
            Snackbar.make(root, "Tercatat sudah diminum. Tetap semangat!", Snackbar.LENGTH_LONG).show();
        });
        missed.setOnClickListener(x -> {
            Store.get().setIntake(today, s.id, Models.Intake.MISSED);
            refresh();
            Snackbar.make(root, "Tercatat belum diminum. Minum segera sesuai arahan petugas dan jangan menggandakan dosis.",
                    Snackbar.LENGTH_LONG).show();
        });
        parent.addView(v);
    }
}
