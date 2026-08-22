package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemStaffRowBinding;
import com.example.sneekerapp.model.User;

public class StaffAdapter extends ListAdapter<User, StaffAdapter.StaffViewHolder> {

    public interface OnDeleteClickListener {
        void onDelete(User user);
    }

    private final OnDeleteClickListener listener;

    public StaffAdapter(OnDeleteClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStaffRowBinding binding = ItemStaffRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new StaffViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class StaffViewHolder extends RecyclerView.ViewHolder {
        private final ItemStaffRowBinding binding;

        public StaffViewHolder(@NonNull ItemStaffRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user, OnDeleteClickListener listener) {
            binding.txtStaffName.setText(user.getName());
            binding.txtStaffEmail.setText(user.getEmail());
            binding.txtStaffRole.setText(user.getRole().toUpperCase());

            binding.btnDeleteStaff.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(user);
            });
        }
    }

    private static final DiffUtil.ItemCallback<User> DIFF_CALLBACK = new DiffUtil.ItemCallback<User>() {
        @Override
        public boolean areItemsTheSame(@NonNull User oldItem, @NonNull User newItem) {
            return oldItem.getUid().equals(newItem.getUid());
        }

        @Override
        public boolean areContentsTheSame(@NonNull User oldItem, @NonNull User newItem) {
            return oldItem.getRole().equals(newItem.getRole());
        }
    };
}