package com.example.sneekerapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sneekerapp.databinding.ItemEmployeeRowBinding;
import com.example.sneekerapp.model.User;

public class EmployeeAdapter extends ListAdapter<User, EmployeeAdapter.EmployeeViewHolder> {

    public interface OnResetClickListener {
        void onReset(User user);
    }

    private final OnResetClickListener listener;

    public EmployeeAdapter(OnResetClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEmployeeRowBinding binding = ItemEmployeeRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new EmployeeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        private final ItemEmployeeRowBinding binding;

        public EmployeeViewHolder(@NonNull ItemEmployeeRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user, OnResetClickListener listener) {
            binding.txtEmployeeName.setText(user.getName());
            binding.txtEmployeeEmail.setText(user.getEmail());
            binding.btnResetPassword.setOnClickListener(v -> {
                if (listener != null) listener.onReset(user);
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
            return oldItem.getName().equals(newItem.getName());
        }
    };
}