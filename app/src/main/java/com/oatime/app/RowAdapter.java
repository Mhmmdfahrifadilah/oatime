package com.oatime.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Adapter baris sederhana untuk riwayat dan daftar keluhan. */
public class RowAdapter extends RecyclerView.Adapter<RowAdapter.VH> {

    public static final int OK = 0, WARN = 1, NEUTRAL = 2, DANGER = 3;

    public static class Row {
        public final String title, sub, badge;
        public final int kind;

        public Row(String title, String sub, String badge, int kind) {
            this.title = title;
            this.sub = sub;
            this.badge = badge;
            this.kind = kind;
        }
    }

    private final List<Row> items = new ArrayList<>();

    public void set(List<Row> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Row r = items.get(position);
        h.title.setText(r.title);
        h.sub.setText(r.sub);
        h.badge.setText(r.badge);
        h.badge.setVisibility(r.badge.isEmpty() ? View.GONE : View.VISIBLE);
        int bg, color;
        switch (r.kind) {
            case OK:
                bg = R.drawable.bg_badge_ok;
                color = R.color.ok;
                break;
            case WARN:
                bg = R.drawable.bg_badge_warn;
                color = R.color.warn;
                break;
            case DANGER:
                bg = R.drawable.bg_badge_danger;
                color = R.color.danger;
                break;
            default:
                bg = R.drawable.bg_badge_neutral;
                color = R.color.teal_dark;
                break;
        }
        h.badge.setBackgroundResource(bg);
        h.badge.setTextColor(ContextCompat.getColor(h.itemView.getContext(), color));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub, badge;

        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            sub = v.findViewById(R.id.tvSub);
            badge = v.findViewById(R.id.tvBadge);
        }
    }
}
