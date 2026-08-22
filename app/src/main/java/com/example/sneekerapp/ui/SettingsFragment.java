package com.example.sneekerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.example.sneekerapp.databinding.FragmentSettingsBinding;
import com.example.sneekerapp.utils.ThemeManager;
import com.google.firebase.auth.FirebaseAuth;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int savedMode = ThemeManager.getSavedMode(requireContext());
        if (savedMode == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.radioDark.setChecked(true);
        } else if (savedMode == AppCompatDelegate.MODE_NIGHT_NO) {
            binding.radioLight.setChecked(true);
        } else {
            binding.radioSystem.setChecked(true);
        }

        binding.radioTheme.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == binding.radioLight.getId()) {
                ThemeManager.setTheme(requireContext(), AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == binding.radioDark.getId()) {
                ThemeManager.setTheme(requireContext(), AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                ThemeManager.setTheme(requireContext(), AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        });

        binding.btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
    }

    private void showChangePasswordDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("New password (min 6 characters)");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        new AlertDialog.Builder(requireContext())
                .setTitle("Change Password")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {
                    String newPassword = input.getText().toString().trim();
                    if (newPassword.length() < 6) {
                        Toast.makeText(getContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    var user = FirebaseAuth.getInstance().getCurrentUser();
                    if (user != null) {
                        user.updatePassword(newPassword)
                                .addOnSuccessListener(unused ->
                                        Toast.makeText(getContext(), "Password updated", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}