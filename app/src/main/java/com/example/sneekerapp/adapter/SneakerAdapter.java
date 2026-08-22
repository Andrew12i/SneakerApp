package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemSneakerBinding;
import com.example.sneekerapp.model.Sneaker;

public class SneakerAdapter extends ListAdapter<Sneaker, SneakerAdapter.SneakerViewHolder> {
    private final OnSneakerClickListener listener;

    public interface OnSneakerClickListener {
        void onSneakerClick(Sneaker sneaker);
    }

    public SneakerAdapter(OnSneakerClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SneakerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSneakerBinding binding = ItemSneakerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new SneakerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SneakerViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class SneakerViewHolder extends RecyclerView.ViewHolder {
        private final ItemSneakerBinding binding;

        public SneakerViewHolder(@NonNull ItemSneakerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(final Sneaker sneaker) {
            binding.txtName.setText(sneaker.getName());
            binding.txtBrand.setText(sneaker.getBrand());
            binding.txtPrice.setText("KES " + String.format("%,.0f", sneaker.getPrice()));
            binding.txtRating.setText(String.valueOf(sneaker.getRating()));
            com.example.sneekerapp.utils.ImageUtils.loadBase64Image(binding.imgSneaker, sneaker.getImageBase64());
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSneakerClick(sneaker);
                }

                if (sneaker.getTotalStock() <= 0) {
                    binding.txtOutOfStockBadge.setVisibility(android.view.View.VISIBLE);
                } else {
                    binding.txtOutOfStockBadge.setVisibility(android.view.View.GONE);
                }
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
                    oldItem.getBrand().equals(newItem.getBrand()) &&
                    oldItem.getPrice() == newItem.getPrice() &&
                    oldItem.getImageUrl().equals(newItem.getImageUrl()) &&
                    oldItem.getRating() == newItem.getRating();
        }
    };
}