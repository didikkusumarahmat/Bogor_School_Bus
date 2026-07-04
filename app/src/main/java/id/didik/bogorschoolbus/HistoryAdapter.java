package id.didik.bogorschoolbus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<String[]> historyList;
    private OnItemDeleteClickListener deleteClickListener;

    public interface OnItemDeleteClickListener {
        void onDeleteClick(int position);
    }

    public void setOnItemDeleteClickListener(OnItemDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    public HistoryAdapter(List<String[]> historyList) {
        this.historyList = historyList;
    }

    public HistoryAdapter(List<String[]> historyList, OnItemDeleteClickListener deleteClickListener) {
        this.historyList = historyList;
        this.deleteClickListener = deleteClickListener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_travel_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        String[] data = historyList.get(position);
        if (data.length >= 3) {
            holder.tvRoute.setText(data[0]);
            holder.tvDate.setText(data[1]);
            holder.tvFare.setText(data[2]);
        }
        
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    deleteClickListener.onDeleteClick(currentPos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoute, tvDate, tvFare;
        View btnDelete;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoute = itemView.findViewById(R.id.tvHistoryRoute);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvFare = itemView.findViewById(R.id.tvHistoryFare);
            btnDelete = itemView.findViewById(R.id.btnDeleteItem);
        }
    }
}
