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
import com.example.sneekerapp.R;
import com.example.sneekerapp.databinding.FragmentLoginBinding;
import com.google.firebase.auth.FirebaseAuth;
import android.view.LayoutInflater;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        auth = FirebaseAuth.getInstance();

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.edtLoginEmail.getText().toString().trim();
            String password = binding.edtLoginPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Enter email and password", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        if (!isAdded() || getContext() == null || result.getUser() == null) return;
                        checkRoleAndNavigate(view, result.getUser().getUid());
                    })
                    .addOnFailureListener(e -> {
                        if (!isAdded() || getContext() == null) return;
                        Toast.makeText(getContext(), "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    private void checkRoleAndNavigate(View view, String uid) {
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;
                    String role = doc.exists() ? doc.getString("role") : "employee";
                    int destination = "admin".equals(role) ? R.id.homeFragment : R.id.homeFragment;

                    com.example.sneekerapp.utils.TermsManager.checkHasAgreed(uid, hasAgreed -> {
                        if (!isAdded()) return;
                        if (!hasAgreed) {
                            showTermsDialog(view, destination, uid);
                        } else {
                            proceedToDestination(view, destination);
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Could not verify account role: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showTermsDialog(View view, int destination, String uid) {
        com.example.sneekerapp.databinding.DialogTermsNoticeBinding dialogBinding =
                com.example.sneekerapp.databinding.DialogTermsNoticeBinding.inflate(LayoutInflater.from(getContext()));

        String fullText = "By tapping \"Agree\", you accept the Terms of Service and confirm that you have read the Privacy Policy.";
        android.text.SpannableString spannable = new android.text.SpannableString(fullText);

        String termsWord = "Terms of Service";
        String policyWord = "Privacy Policy";
        String url = "https://sites.google.com/view/sneaker-stores-legal/home";

        int termsStart = fullText.indexOf(termsWord);
        int termsEnd = termsStart + termsWord.length();
        int policyStart = fullText.indexOf(policyWord);
        int policyEnd = policyStart + policyWord.length();

        android.text.style.ClickableSpan termsSpan = new android.text.style.ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            }
        };

        android.text.style.ClickableSpan policySpan = new android.text.style.ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            }
        };

        spannable.setSpan(termsSpan, termsStart, termsEnd, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(policySpan, policyStart, policyEnd, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        dialogBinding.txtTermsBody.setText(spannable);
        dialogBinding.txtTermsBody.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                .setView(dialogBinding.getRoot())
                .setCancelable(false)
                .create();

        dialogBinding.btnAgreeTerms.setOnClickListener(v -> {
            com.example.sneekerapp.utils.TermsManager.setAgreed(uid);
            dialog.dismiss();
            proceedToDestination(view, destination);
        });

        dialog.show();
    }

    private void proceedToDestination(View view, int destination) {
        Toast.makeText(getContext(), "Welcome back!", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(view).navigate(destination, null,
                new androidx.navigation.NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build());
    }
}