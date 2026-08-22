package com.example.sneekerapp.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sneekerapp.R;
import com.example.sneekerapp.adapter.ReceiptAdapter;
import com.example.sneekerapp.databinding.FragmentReceiptsListBinding;
import com.example.sneekerapp.model.Receipt;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ReceiptsListFragment extends Fragment {

    private FragmentReceiptsListBinding binding;
    private ReceiptAdapter adapter;
    private boolean isAdmin;
    private List<Receipt> allReceipts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReceiptsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        isAdmin = getArguments() != null && getArguments().getBoolean("isAdmin", false);

        adapter = new ReceiptAdapter(isAdmin,
                receipt -> {
                    Bundle args = new Bundle();
                    args.putString("receiptId", receipt.getId());
                    Navigation.findNavController(view).navigate(R.id.receiptViewFragment, args);
                },
                this::confirmDelete
        );

        binding.recyclerReceipts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerReceipts.setAdapter(adapter);

        binding.edtSearchReceipts.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterReceipts(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        loadReceipts();
    }

    private void loadReceipts() {
        FirebaseFirestore.getInstance()
                .collection("receipts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    allReceipts = new ArrayList<>();
                    for (var doc : querySnapshot) {
                        Receipt r = doc.toObject(Receipt.class);
                        if (r != null) allReceipts.add(r);
                    }
                    adapter.submitList(new ArrayList<>(allReceipts));
                    binding.txtNoReceipts.setVisibility(allReceipts.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Failed to load receipts: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void filterReceipts(String query) {
        String lowerQuery = query.toLowerCase().trim();

        if (lowerQuery.isEmpty()) {
            adapter.submitList(new ArrayList<>(allReceipts));
            binding.txtNoReceipts.setVisibility(allReceipts.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        List<Receipt> filtered = new ArrayList<>();
        for (Receipt r : allReceipts) {
            boolean matchesId = r.getId().toLowerCase().contains(lowerQuery);
            boolean matchesName = r.getSoldByName() != null && r.getSoldByName().toLowerCase().contains(lowerQuery);
            if (matchesId || matchesName) {
                filtered.add(r);
            }
        }
        adapter.submitList(filtered);
        binding.txtNoReceipts.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(Receipt receipt) {
        if (!isAdmin || getContext() == null) return;
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Receipt")
                .setMessage("Are you sure you want to delete this receipt? This cannot be undone.")
                .setPositiveButton("Delete", (d, w) -> {
                    FirebaseFirestore.getInstance()
                            .collection("receipts")
                            .document(receipt.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(getContext(), "Receipt deleted", Toast.LENGTH_SHORT).show();
                                loadReceipts();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(getContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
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