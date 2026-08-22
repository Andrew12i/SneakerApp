package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemSneakerBinding;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.utils.ImageUtils;

public class SaleSneakerAdapter extends ListAdapter<Sneaker, SaleSneakerAdapter.SaleSneakerViewHolder> {

    public interface OnSneakerClickListener {
        void onSneakerClick(Sneaker sneaker);
    }

    private final OnSneakerClickListener listener;

    public SaleSneakerAdapter(OnSneakerClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SaleSneakerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSneakerBinding binding = ItemSneakerBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new SaleSneakerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleSneakerViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class SaleSneakerViewHolder extends RecyclerView.ViewHolder {
        private final ItemSneakerBinding binding;

        public SaleSneakerViewHolder(@NonNull ItemSneakerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(final Sneaker sneaker, OnSneakerClickListener listener) {
            binding.txtName.setText(sneaker.getName());
            binding.txtBrand.setText(sneaker.getBrand());
            binding.txtPrice.setText("KES " + String.format("%,.0f", sneaker.getPrice()));
            binding.txtRating.setText(String.valueOf(sneaker.getRating()));

            ImageUtils.loadBase64Image(binding.imgSneaker, sneaker.getImageBase64());

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onSneakerClick(sneaker);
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