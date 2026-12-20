package com.oatime.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SymptomFragment extends Fragment {

    private RowAdapter adapter;
    private View tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View v = inflater.inflate(R.layout.fragment_symptom, container, false);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        RecyclerView rv = v.findViewById(R.id.rv);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), getResources().getInteger(R.integer.list_columns)));
        adapter = new RowAdapter();
        rv.setAdapter(adapter);
        v.findViewById(R.id.btnNew).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), ComplaintActivity.class)));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        adapter.set(complaintRows());
        tvEmpty.setVisibility(Store.get().complaints.isEmpty() ? View.VISIBLE : View.GONE);
    }

    static List<RowAdapter.Row> complaintRows() {
        List<RowAdapter.Row> rows = new ArrayList<>();
        List<Models.Complaint> list = Store.get().complaints;
        for (int i = list.size() - 1; i >= 0; i--) {
            Models.Complaint c = list.get(i);
            int kind = "Berat".equals(c.severity) ? RowAdapter.DANGER
                    : "Sedang".equals(c.severity) ? RowAdapter.WARN : RowAdapter.NEUTRAL;
            String title = c.symptoms.isEmpty() ? "Keluhan lain" : android.text.TextUtils.join(", ", c.symptoms);
            String sub = Util.prettyStamp(c.when) + "  \u2022  " + c.severity
                    + (c.note.isEmpty() ? "" : "\n" + c.note);
            rows.add(new RowAdapter.Row(title, sub, c.status, kind));
        }
        return rows;
    }
}
