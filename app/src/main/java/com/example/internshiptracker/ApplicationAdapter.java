package com.example.internshiptracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/**
 * Scenario 2, step 1 - the RecyclerView adapter (Lab 7).
 * The click and long-click listeners are set once, in the ViewHolder constructor,
 * and use getBindingAdapterPosition() to find out which card was touched.
 */
public class ApplicationAdapter
        extends RecyclerView.Adapter<ApplicationAdapter.ViewHolder> {

    public interface OnItemClick {
        void onClick(InternshipApplication app);
    }

    public interface OnItemLongClick {
        void onLongClick(InternshipApplication app);
    }

    private final List<InternshipApplication> items;
    private final OnItemClick clickListener;
    private final OnItemLongClick longClickListener;

    public ApplicationAdapter(List<InternshipApplication> items,
                              OnItemClick clickListener,
                              OnItemLongClick longClickListener) {
        this.items = items;
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InternshipApplication app = items.get(position);

        holder.tvCompany.setText(app.getCompany());
        holder.tvRole.setText(app.getRole());

        String status = app.getStatus() == null ? "" : app.getStatus();
        holder.tvStatus.setText(status.toUpperCase(Locale.US));
        holder.tvStatus.setBackgroundColor(
                ContextCompat.getColor(holder.itemView.getContext(), colorFor(status)));

        String date = app.getAppliedOn();
        holder.tvAppliedOn.setText(date == null || date.isEmpty() ? "No date" : date);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private int colorFor(String status) {
        switch (status) {
            case "Interview": return R.color.status_interview;
            case "Offer":     return R.color.status_offer;
            case "Rejected":  return R.color.status_rejected;
            default:          return R.color.status_applied;
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvCompany, tvRole, tvStatus, tvAppliedOn;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvAppliedOn = itemView.findViewById(R.id.tvAppliedOn);

            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onClick(items.get(pos));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onLongClick(items.get(pos));
                    return true;
                }
                return false;
            });
        }
    }
}
