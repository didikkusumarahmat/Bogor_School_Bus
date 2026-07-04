package id.didik.bogorschoolbus;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private List<String[]> historyData;
    private View layoutEmptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.rvTravelHistory);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadHistory();

        view.findViewById(R.id.btnClearHistory).setOnClickListener(v -> showClearAllDialog());

        return view;
    }

    private void loadHistory() {
        historyData = new ArrayList<>();
        if (getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE);
            String history = prefs.getString("trip_history", "");

            if (!history.isEmpty()) {
                String[] items = history.split(";");
                for (String item : items) {
                    String[] parts = item.split("\\|");
                    if (parts.length >= 3) {
                        historyData.add(parts);
                    }
                }
            }
            adapter = new HistoryAdapter(historyData, this::confirmDelete);
            recyclerView.setAdapter(adapter);
            updateEmptyState();
        }
    }

    private void confirmDelete(int position) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus Riwayat?")
                .setMessage("Apakah Anda yakin ingin menghapus catatan perjalanan ini?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteSingleItem(position))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteSingleItem(int position) {
        if (position >= 0 && position < historyData.size()) {
            historyData.remove(position);
            saveHistoryToPrefs();
            adapter.notifyItemRemoved(position);
            adapter.notifyItemRangeChanged(position, historyData.size());
            updateEmptyState();
            Toast.makeText(getContext(), "Item dihapus", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveHistoryToPrefs() {
        if (getContext() == null) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < historyData.size(); i++) {
            String[] parts = historyData.get(i);
            sb.append(parts[0]).append("|").append(parts[1]).append("|").append(parts[2]);
            if (i < historyData.size() - 1) {
                sb.append(";");
            }
        }
        getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE)
                .edit().putString("trip_history", sb.toString()).apply();
    }

    private void showClearAllDialog() {
        if (historyData.isEmpty()) return;
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus Semua Riwayat?")
                .setMessage("Semua catatan perjalanan Anda akan dihapus secara permanen.")
                .setPositiveButton("Hapus Semua", (dialog, which) -> clearHistory())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void clearHistory() {
        if (getContext() != null) {
            getContext().getSharedPreferences("BusPrefs", Context.MODE_PRIVATE)
                    .edit().remove("trip_history").apply();
            historyData.clear();
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            updateEmptyState();
            Toast.makeText(getContext(), "Semua riwayat dihapus", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateEmptyState() {
        if (layoutEmptyState == null) return;
        if (historyData.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}
