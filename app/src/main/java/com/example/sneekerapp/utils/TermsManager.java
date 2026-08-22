package com.example.sneekerapp.utils;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.tasks.Task;

public class TermsManager {

    public interface TermsCheckCallback {
        void onResult(boolean hasAgreed);
    }

    public static void checkHasAgreed(String uid, TermsCheckCallback callback) {
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    boolean agreed = doc.exists() && Boolean.TRUE.equals(doc.getBoolean("hasAgreedToTerms"));
                    callback.onResult(agreed);
                })
                .addOnFailureListener(e -> callback.onResult(false)); // fail-safe: show dialog if we can't confirm
    }

    public static void setAgreed(String uid) {
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update("hasAgreedToTerms", true);
    }
}