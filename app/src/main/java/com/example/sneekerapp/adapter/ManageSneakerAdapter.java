package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemManageSneakerBinding;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.utils.ImageUtils;

public class ManageSneakerAdapter extends ListAdapter<Sneaker, ManageSneakerAdapter.ManageViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(Sneaker sneaker);
    }

    public interface OnRowClickListener {
        void onRowClick(Sneaker sneaker);
    }

    private final OnDeleteClickListener deleteListener;
    private final OnRowClickListener rowListener;

    public ManageSneakerAdapter(OnDeleteClickListener deleteListener, OnRowClickListener rowListener) {
        super(DIFF_CALLBACK);
        this.deleteListener = deleteListener;
        this.rowListener = rowListener;
    }

    @NonNull
    @Override
    public ManageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemManageSneakerBinding binding = ItemManageSneakerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ManageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ManageViewHolder holder, int position) {
        holder.bind(getItem(position), deleteListener, rowListener);
    }

    static class ManageViewHolder extends RecyclerView.ViewHolder {
        private final ItemManageSneakerBinding binding;

        public ManageViewHolder(@NonNull ItemManageSneakerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Sneaker sneaker, OnDeleteClickListener deleteListener, OnRowClickListener rowListener) {
            binding.txtManageName.setText(sneaker.getName());
            binding.txtManagePrice.setText(String.format("KES %,.0f", sneaker.getPrice()));
            binding.txtManageStock.setText(sneaker.getTotalStock() + " pairs in stock");

            ImageUtils.loadBase64Image(binding.imgManageSneaker, sneaker.getImageBase64());

            binding.btnDeleteSneaker.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDeleteClick(sneaker);
            });

            binding.cardManageRow.setOnClickListener(v -> {
                if (rowListener != null) rowListener.onRowClick(sneaker);
            });
        }
    }

    private static final DiffUtil.ItemCallback<Sneaker> DIFF_CALLBACK = new DiffUtil.ItemCallback<Sneaker>() {
        @Override
        public boolean areItemsTheSame(@NonNull Sneaker oldItem, @NonNull Sneaker newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Sneaker oldItem, @NonNull Sneaker newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                    oldItem.getPrice() == newItem.getPrice();
        }
    };
}