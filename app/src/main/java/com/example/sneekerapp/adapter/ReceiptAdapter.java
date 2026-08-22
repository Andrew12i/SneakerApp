package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemReceiptSummaryBinding;
import com.example.sneekerapp.model.Receipt;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReceiptAdapter extends ListAdapter<Receipt, ReceiptAdapter.ReceiptViewHolder> {

    public interface OnReceiptClickListener {
        void onClick(Receipt receipt);
    }

    public interface OnDeleteClickListener {
        void onDelete(Receipt receipt);
    }

    private final boolean isAdmin;
    private final OnReceiptClickListener clickListener;
    private final OnDeleteClickListener deleteListener;

    public ReceiptAdapter(boolean isAdmin, OnReceiptClickListener clickListener, OnDeleteClickListener deleteListener) {
        super(DIFF_CALLBACK);
        this.isAdmin = isAdmin;
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReceiptSummaryBinding binding = ItemReceiptSummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ReceiptViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        holder.bind(getItem(position), isAdmin, clickListener, deleteListener);
    }

    static class ReceiptViewHolder extends RecyclerView.ViewHolder {
        private final ItemReceiptSummaryBinding binding;

        public ReceiptViewHolder(@NonNull ItemReceiptSummaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Receipt receipt, boolean isAdmin,
                         OnReceiptClickListener clickListener, OnDeleteClickListener deleteListener) {

            binding.txtReceiptRowId.setText("Receipt #" + receipt.getId().substring(0, 8).toUpperCase());

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault());
            binding.txtReceiptRowDate.setText(sdf.format(new Date(receipt.getTimestamp())));
            binding.txtReceiptRowSoldBy.setText("Sold by: " + receipt.getSoldByName() + " (" + receipt.getPaymentMethod() + ")");
            binding.txtReceiptRowTotal.setText(String.format("KES %,.0f", receipt.getTotal()));

            binding.btnDeleteReceipt.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
            binding.btnDeleteReceipt.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDelete(receipt);
            });

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) clickListener.onClick(receipt);
            });
        }
    }

    private static final DiffUtil.ItemCallback<Receipt> DIFF_CALLBACK = new DiffUtil.ItemCallback<Receipt>() {
        @Override
        public boolean areItemsTheSame(@NonNull Receipt oldItem, @NonNull Receipt newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Receipt oldItem, @NonNull Receipt newItem) {
            return oldItem.getTotal() == newItem.getTotal();
        }
    };
}