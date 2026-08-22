package com.example.sneekerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.sneekerapp.databinding.FragmentAddEmployeeBinding;
import com.example.sneekerapp.model.User;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddEmployeeFragment extends Fragment {

    private FragmentAddEmployeeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddEmployeeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnCreateEmployee.setOnClickListener(v -> createEmployee(view));
    }

    private void createEmployee(View view) {
        String name = binding.edtEmpName.getText().toString().trim();
        String email = binding.edtEmpEmail.getText().toString().trim();
        String password = binding.edtEmpPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            toast("Fill in all fields");
            return;
        }
        if (password.length() < 6) {
            toast("Password must be at least 6 characters");
            return;
        }

        // Use a SECOND Firebase app instance so creating this account
        // does not sign the Admin out of their own session.
        FirebaseApp secondaryApp;
        try {
            secondaryApp = FirebaseApp.getInstance("EmployeeCreator");
        } catch (IllegalStateException e) {
            FirebaseOptions options = FirebaseApp.getInstance().getOptions();
            secondaryApp = FirebaseApp.initializeApp(requireContext(), options, "EmployeeCreator");
        }

        FirebaseAuth secondaryAuth = FirebaseAuth.getInstance(secondaryApp);

        secondaryAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    if (result.getUser() == null) return;
                    String newUid = result.getUser().getUid();

                    String role = binding.radioAdminRole.isChecked() ? "admin" : "employee";
                    User employee = new User(newUid, name, email, role);

                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(newUid)
                            .set(employee)
                            .addOnSuccessListener(unused -> {
                                if (!isAdded()) return;
                                toast(role.equals("admin") ? "Admin account created!" : "Employee account created!");
                                secondaryAuth.signOut(); // clean up secondary session
                                Navigation.findNavController(view).popBackStack();
                            })
                            .addOnFailureListener(e -> toast("Saved auth but failed to save role: " + e.getMessage()));
                })
                .addOnFailureListener(e -> toast("Failed: " + e.getMessage()));
    }

    private void toast(String msg) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}