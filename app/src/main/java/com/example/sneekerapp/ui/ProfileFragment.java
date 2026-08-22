package com.example.sneekerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.sneekerapp.R;
import com.example.sneekerapp.databinding.FragmentProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import androidx.navigation.NavController;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private FirebaseAuth auth;
    private boolean isAdmin = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        auth = FirebaseAuth.getInstance();

        binding.cardAdminPanel.setVisibility(View.GONE); // hidden until role is confirmed

        loadUserInfo(view);

        binding.btnSettings.setOnClickListener(v ->
                com.example.sneekerapp.utils.NavUtils.navigateToHub(Navigation.findNavController(view), R.id.settingsFragment));

        binding.btnAdminPanel.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.manageSneakersFragment));

        binding.btnMyOrders.setOnClickListener(v -> {
            Bundle args = new Bundle();
            NavController navController = Navigation.findNavController(view);
            navController.navigate(R.id.receiptsListFragment, args,
                    new androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, false)
                            .setLaunchSingleTop(true)
                            .build());
        });

        binding.btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Navigation.findNavController(view).navigate(R.id.loginFragment, null,
                    new androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.homeFragment, true)
                            .build());
        });
    }

    private void showChangePasswordDialog() {
        android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setHint("New password (min 6 characters)");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Change Password")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {
                    String newPassword = input.getText().toString().trim();
                    if (newPassword.length() < 6) {
                        android.widget.Toast.makeText(getContext(), "Password must be at least 6 characters", android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                    var user = auth.getCurrentUser();
                    if (user != null) {
                        user.updatePassword(newPassword)
                                .addOnSuccessListener(unused ->
                                        android.widget.Toast.makeText(getContext(), "Password updated", android.widget.Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        android.widget.Toast.makeText(getContext(), "Failed: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadUserInfo(View view) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        binding.txtProfileEmail.setText(user.getEmail() != null ? user.getEmail() : "");

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;

                    String role = doc.exists() ? doc.getString("role") : "employee";
                    isAdmin = "admin".equals(role);
                    binding.cardAdminPanel.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

                    String firestoreName = doc.exists() ? doc.getString("name") : null;
                    binding.txtProfileName.setText(firestoreName != null && !firestoreName.isEmpty() ? firestoreName : "Sneeker Staff");
                })
                .addOnFailureListener(e ->
                        binding.txtProfileName.setText("Sneeker Staff"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}