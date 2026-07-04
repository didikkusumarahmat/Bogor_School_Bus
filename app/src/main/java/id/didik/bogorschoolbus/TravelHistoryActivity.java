package id.didik.bogorschoolbus;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.ArrayList;
import java.util.List;

public class TravelHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private List<String[]> historyData;
    private View layoutEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel_history);

        recyclerView = findViewById(R.id.rvTravelHistory);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();

        findViewById(R.id.btnBackHistory).setOnClickListener(v -> finish());
        findViewById(R.id.btnClearHistory).setOnClickListener(v -> showClearAllDialog());

        setupSwipeToDelete();
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                confirmDelete(position);
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void loadHistory() {
        historyData = new ArrayList<>();
        SharedPreferences prefs = getSharedPreferences("BusPrefs", Context.MODE_PRIVATE);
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
        adapter = new HistoryAdapter(historyData, position -> confirmDelete(position));
        recyclerView.setAdapter(adapter);
        updateEmptyState();
    }

    private void confirmDelete(int position) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Riwayat?")
                .setMessage("Apakah Anda yakin ingin menghapus catatan perjalanan ini?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteSingleItem(position))
                .setNegativeButton("Batal", (dialog, which) -> {
                    adapter.notifyItemChanged(position); // Reset swipe state
                })
                .setCancelable(false)
                .show();
    }

    private void deleteSingleItem(int position) {
        if (position >= 0 && position < historyData.size()) {
            historyData.remove(position);
            saveHistoryToPrefs();
            adapter.notifyItemRemoved(position);
            adapter.notifyItemRangeChanged(position, historyData.size());
            updateEmptyState();
            Toast.makeText(this, "Item dihapus", Toast.LENGTH_SHORT).show();
        }
    }

    private void showClearAllDialog() {
        if (historyData.isEmpty()) return;
        
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Semua Riwayat?")
                .setMessage("Semua catatan perjalanan Anda akan dihapus secara permanen.")
                .setPositiveButton("Hapus Semua", (dialog, which) -> clearHistory())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void saveHistoryToPrefs() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < historyData.size(); i++) {
            String[] parts = historyData.get(i);
            sb.append(parts[0]).append("|").append(parts[1]).append("|").append(parts[2]);
            if (i < historyData.size() - 1) {
                sb.append(";");
            }
        }
        getSharedPreferences("BusPrefs", Context.MODE_PRIVATE)
                .edit().putString("trip_history", sb.toString()).apply();
    }

    private void clearHistory() {
        getSharedPreferences("BusPrefs", Context.MODE_PRIVATE)
                .edit().remove("trip_history").apply();
        historyData.clear();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateEmptyState();
        Toast.makeText(this, "Semua riwayat dihapus", Toast.LENGTH_SHORT).show();
    }

    private void updateEmptyState() {
        if (historyData.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}
