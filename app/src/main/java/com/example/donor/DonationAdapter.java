package com.example.donor;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.DonationViewHolder> {

    private static final String TAG = "DonationAdapter";
    private List<DonationItem> donationList;
    private Context context;

    private boolean isSelectionMode = false;
    private OnItemSelectionChangedListener selectionChangedListener;
    private OnItemClickListener itemClickListener;
    private OnItemLongClickListener itemLongClickListener;

    // Listener interfaces
    public interface OnItemSelectionChangedListener {
        void onSelectionChanged(int selectedCount);
        void onEnterSelectionMode();
    }

    public interface OnItemClickListener {
        void onItemClick(DonationItem item);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(DonationItem item);
    }

    // Constructor
    public DonationAdapter(Context context, List<DonationItem> donationList, OnItemSelectionChangedListener listener) {
        this.context = context;
        this.donationList = (donationList == null) ? new ArrayList<>() : new ArrayList<>(donationList);
        this.selectionChangedListener = listener;
    }

    // Setters for listeners
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.itemLongClickListener = listener;
    }

    @NonNull
    @Override
    public DonationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_donation, parent, false);
        return new DonationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonationViewHolder holder, int position) {
        if (donationList == null || position < 0 || position >= donationList.size()) {
            Log.e(TAG, "Invalid position or donationList is null/empty.");
            return;
        }

        DonationItem item = donationList.get(position);

        holder.tvDescription.setText(item.getDescription());
        holder.tvQuantity.setText("Quantity: " + item.getQuantity());
        holder.tvStatus.setText("Status: " + (item.getStatus() != null ? item.getStatus() : "N/A"));

        if (item.getTimestamp() != null && !item.getTimestamp().isEmpty()) {
            holder.tvTimestamp.setText("Date: " + item.getTimestamp());
            holder.tvTimestamp.setVisibility(View.VISIBLE);
        } else {
            holder.tvTimestamp.setVisibility(View.GONE);
        }

        // ✅ Short click: view details
        holder.itemView.setOnClickListener(v -> {
            Log.d(TAG, "Clicked item id: " + item.getId());
            if (isSelectionMode) {
                toggleSelection(holder.getAdapterPosition());
            } else if (itemClickListener != null) {
                itemClickListener.onItemClick(item);
            }
        });

        // ✅ Long click: either start selection mode or trigger delete
        holder.itemView.setOnLongClickListener(v -> {
            if (itemLongClickListener != null) {
                itemLongClickListener.onItemLongClick(item);
                return true;
            }
            // If not in delete mode, fall back to selection logic
            if (!isSelectionMode && "Pending Approval".equals(item.getStatus())) {
                setSelectionMode(true);
                toggleSelection(holder.getAdapterPosition());
                return true;
            }
            return false;
        });

        boolean isEligibleForSelection = "Pending Approval".equals(item.getStatus());

        if (isSelectionMode && isEligibleForSelection) {
            holder.cbSelectItem.setVisibility(View.VISIBLE);
            holder.cbSelectItem.setChecked(item.isSelected());
            holder.cbSelectItem.setOnClickListener(v -> toggleSelection(holder.getAdapterPosition()));
        } else {
            holder.cbSelectItem.setVisibility(View.GONE);
            holder.cbSelectItem.setChecked(false);
        }
    }

    @Override
    public int getItemCount() {
        return donationList.size();
    }

    // ✅ Update adapter data
    public void updateData(List<DonationItem> newDonationList) {
        this.donationList.clear();
        if (newDonationList != null) {
            this.donationList.addAll(newDonationList);
        }
        notifyDataSetChanged();
    }

    // -------------------- Selection logic (unchanged) --------------------
    public void setSelectionMode(boolean enabled) {
        if (isSelectionMode == enabled) return;
        isSelectionMode = enabled;
        if (isSelectionMode && selectionChangedListener != null) {
            selectionChangedListener.onEnterSelectionMode();
        }
        if (!enabled) {
            clearSelectionsInternal();
        }
        notifyDataSetChanged();
    }

    public boolean isSelectionModeActive() {
        return isSelectionMode;
    }

    private void toggleSelection(int position) {
        if (position >= 0 && position < donationList.size()) {
            DonationItem item = donationList.get(position);
            if (!"Pending Approval".equals(item.getStatus())) {
                Log.d(TAG, "Item not in 'Pending Approval', cannot be selected.");
                return;
            }
            item.setSelected(!item.isSelected());
            notifyItemChanged(position);
            if (selectionChangedListener != null) {
                selectionChangedListener.onSelectionChanged(getSelectedItemsCount());
            }
        }
    }

    private void clearSelectionsInternal() {
        for (DonationItem item : donationList) {
            if (item.isSelected()) {
                item.setSelected(false);
            }
        }
    }

    public void clearSelections() {
        clearSelectionsInternal();
        notifyDataSetChanged();
        if (selectionChangedListener != null) {
            selectionChangedListener.onSelectionChanged(0);
        }
    }

    public void selectAllEligible() {
        if (!isSelectionMode) return;
        boolean selectionMade = false;
        for (DonationItem item : donationList) {
            if ("Pending Approval".equals(item.getStatus()) && !item.isSelected()) {
                item.setSelected(true);
                selectionMade = true;
            }
        }
        if (selectionMade) {
            notifyDataSetChanged();
        }
        if (selectionChangedListener != null) {
            selectionChangedListener.onSelectionChanged(getSelectedItemsCount());
        }
    }

    public List<DonationItem> getSelectedItems() {
        List<DonationItem> selected = new ArrayList<>();
        for (DonationItem item : donationList) {
            if (item.isSelected()) {
                selected.add(item);
            }
        }
        return selected;
    }

    public int getSelectedItemsCount() {
        int count = 0;
        for (DonationItem item : donationList) {
            if (item.isSelected()) {
                count++;
            }
        }
        return count;
    }

    public int getEligibleItemCount() {
        int count = 0;
        for (DonationItem item : donationList) {
            if ("Pending Approval".equals(item.getStatus())) {
                count++;
            }
        }
        return count;
    }

    // -------------------- ViewHolder --------------------
    static class DonationViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvDescription, tvQuantity, tvStatus, tvTimestamp;
        CheckBox cbSelectItem;

        public DonationViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivDonationItemImage);
            tvDescription = itemView.findViewById(R.id.tvDonationItemDescription);
            tvQuantity = itemView.findViewById(R.id.tvDonationItemQuantity);
            tvStatus = itemView.findViewById(R.id.tvDonationItemStatus);
            tvTimestamp = itemView.findViewById(R.id.tvDonationItemTimestamp);
            cbSelectItem = itemView.findViewById(R.id.cbSelectItem);
        }
    }
}
