package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemSaleRowBinding;
import com.example.sneekerapp.model.SaleItem;
import com.example.sneekerapp.utils.ImageUtils;

public class SaleItemAdapter extends ListAdapter<SaleItem, SaleItemAdapter.SaleItemViewHolder> {

    public SaleItemAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public SaleItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSaleRowBinding binding = ItemSaleRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new SaleItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleItemViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class SaleItemViewHolder extends RecyclerView.ViewHolder {
        private final ItemSaleRowBinding binding;

        public SaleItemViewHolder(@NonNull ItemSaleRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SaleItem item) {
            binding.txtSaleItemName.setText(item.getSneakerName());
            binding.txtSaleItemDetails.setText("Size " + item.getSize() + " x " + item.getQuantity());
            binding.txtSaleItemSubtotal.setText(String.format("KES %,.0f", item.getSubtotal()));
            ImageUtils.loadBase64Image(binding.imgSaleItem, item.getImageBase64());
        }
    }

    private static final DiffUtil.ItemCallback<SaleItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<SaleItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull SaleItem oldItem, @NonNull SaleItem newItem) {
            return oldItem.getSneakerId().equals(newItem.getSneakerId()) && oldItem.getSize() == newItem.getSize();
        }

        @Override
        public boolean areContentsTheSame(@NonNull SaleItem oldItem, @NonNull SaleItem newItem) {
            return oldItem.getQuantity() == newItem.getQuantity();
        }
    };
}