package com.oatime.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.VH> {

    public interface Listener {
        void onToggle(Models.Schedule s, boolean active);

        void onEdit(Models.Schedule s);

        void onDelete(Models.Schedule s);
    }

    private final List<Models.Schedule> items = new ArrayList<>();
    private final Listener listener;

    public ScheduleAdapter(Listener listener) {
        this.listener = listener;
    }

    public void set(List<Models.Schedule> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Models.Schedule s = items.get(position);
        h.time.setText(Util.time(s.hour, s.minute));
        h.drug.setText(s.drug);
        h.dose.setText(s.dose.isEmpty() ? "Sesuai resep" : s.dose);
        h.note.setText(s.note);
        h.note.setVisibility(s.note.isEmpty() ? View.GONE : View.VISIBLE);
        h.itemView.setAlpha(s.active ? 1f : 0.55f);

        h.sw.setOnCheckedChangeListener(null);
        h.sw.setChecked(s.active);
        h.sw.setOnCheckedChangeListener((b, checked) -> {
            h.itemView.setAlpha(checked ? 1f : 0.55f);
            listener.onToggle(s, checked);
        });
        h.edit.setOnClickListener(v -> listener.onEdit(s));
        h.delete.setOnClickListener(v -> listener.onDelete(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView time, drug, dose, note;
        MaterialSwitch sw;
        ImageButton edit, delete;

        VH(@NonNull View v) {
            super(v);
            time = v.findViewById(R.id.tvTime);
            drug = v.findViewById(R.id.tvDrug);
            dose = v.findViewById(R.id.tvDose);
            note = v.findViewById(R.id.tvNote);
            sw = v.findViewById(R.id.sw);
            edit = v.findViewById(R.id.btnEdit);
            delete = v.findViewById(R.id.btnDelete);
        }
    }
}
