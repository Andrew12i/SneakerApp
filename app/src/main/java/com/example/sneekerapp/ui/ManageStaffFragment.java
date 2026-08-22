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
import com.example.sneekerapp.adapter.StaffAdapter;
import com.example.sneekerapp.databinding.FragmentManageStaffBinding;
import com.example.sneekerapp.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ManageStaffFragment extends Fragment {

    private FragmentManageStaffBinding binding;
    private StaffAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentManageStaffBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new StaffAdapter(this::confirmDelete);
        binding.recyclerStaff.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerStaff.setAdapter(adapter);

        loadStaff();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStaff();
    }

    private void loadStaff() {
        FirebaseFirestore.getInstance()
                .collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    List<User> users = new ArrayList<>();
                    int adminCount = 0;
                    int employeeCount = 0;

                    for (var doc : querySnapshot) {
                        User u = doc.toObject(User.class);
                        if (u != null) {
                            users.add(u);
                            if ("admin".equals(u.getRole())) adminCount++;
                            else employeeCount++;
                        }
                    }

                    adapter.submitList(users);
                    binding.txtStaffCounts.setText(
                            "Total: " + users.size() + "  |  Admins: " + adminCount + "  |  Employees: " + employeeCount
                    );
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Failed to load staff: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void confirmDelete(User user) {
        String currentUid = FirebaseAuth.getInstance().getUid();
        if (user.getUid().equals(currentUid)) {
            Toast.makeText(getContext(), "You cannot remove your own account", Toast.LENGTH_SHORT).show();
            return;
        }

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Remove Staff Access")
                .setMessage("Remove " + user.getName() + " (" + user.getRole() + ")? They will lose access to the app immediately, though their login will remain in Firebase Authentication.")
                .setPositiveButton("Remove", (d, w) -> removeStaff(user))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void removeStaff(User user) {
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(), "Access removed for " + user.getName(), Toast.LENGTH_SHORT).show();
                    loadStaff();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}