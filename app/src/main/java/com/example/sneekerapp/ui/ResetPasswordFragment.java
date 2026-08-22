package com.example.sneekerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sneekerapp.adapter.EmployeeAdapter;
import com.example.sneekerapp.databinding.FragmentResetPasswordBinding;
import com.example.sneekerapp.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ResetPasswordFragment extends Fragment {

    private FragmentResetPasswordBinding binding;
    private EmployeeAdapter adapter;
    private List<User> allUsers = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentResetPasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new EmployeeAdapter(this::confirmReset);
        binding.recyclerEmployees.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerEmployees.setAdapter(adapter);

        binding.edtSearchEmployee.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        loadUsers();
    }

    private void loadUsers() {
        FirebaseFirestore.getInstance()
                .collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    allUsers = new ArrayList<>();
                    for (var doc : querySnapshot) {
                        User u = doc.toObject(User.class);
                        if (u != null) allUsers.add(u);
                    }
                    adapter.submitList(new ArrayList<>(allUsers));
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Failed to load users: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void filterUsers(String query) {
        String lower = query.toLowerCase().trim();
        if (lower.isEmpty()) {
            adapter.submitList(new ArrayList<>(allUsers));
            return;
        }
        List<User> filtered = new ArrayList<>();
        for (User u : allUsers) {
            if (u.getName().toLowerCase().contains(lower) || u.getEmail().toLowerCase().contains(lower)) {
                filtered.add(u);
            }
        }
        adapter.submitList(filtered);
    }

    private void confirmReset(User user) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Reset Password")
                .setMessage("Send a password reset email to " + user.getEmail() + "?")
                .setPositiveButton("Send", (d, w) -> sendResetEmail(user))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendResetEmail(User user) {
        FirebaseAuth.getInstance().sendPasswordResetEmail(user.getEmail())
                .addOnSuccessListener(unused -> {
                    if (!isAdded()) return;
                    Toast.makeText(getContext(), "Reset email sent to " + user.getEmail(), Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}