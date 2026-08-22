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
import com.example.sneekerapp.adapter.SaleItemAdapter;
import com.example.sneekerapp.databinding.FragmentSaleSummaryBinding;
import com.example.sneekerapp.model.Receipt;
import com.example.sneekerapp.model.SaleItem;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.model.SizeStock;
import com.example.sneekerapp.utils.SaleCartManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.UUID;

public class SaleSummaryFragment extends Fragment {

    private FragmentSaleSummaryBinding binding;
    private SaleItemAdapter adapter;
    private boolean isUpdating = false; // prevents Cash/M-Pesa fields from looping updates infinitely

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSaleSummaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new SaleItemAdapter();
        binding.recyclerSaleItems.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerSaleItems.setAdapter(adapter);

        List<SaleItem> items = SaleCartManager.getInstance().getItems().getValue();
        adapter.submitList(items);

        double total = SaleCartManager.getInstance().getTotal();
        binding.txtSaleTotal.setText(String.format("Total: KES %,.0f", total));

        binding.radioPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> updatePaymentFieldsVisibility(checkedId));

        setupSplitAutoCalculate(total);

        binding.btnCompleteSale.setOnClickListener(v -> completeSale(view));
    }

    private void updatePaymentFieldsVisibility(int checkedId) {
        boolean isCash = checkedId == R.id.radioCash;
        boolean isMpesa = checkedId == R.id.radioMpesa;
        boolean isSplit = checkedId == R.id.radioSplit;

        binding.layoutCashAmount.setVisibility(isSplit ? View.VISIBLE : View.GONE);
        binding.layoutMpesaAmount.setVisibility((isMpesa || isSplit) ? View.VISIBLE : View.GONE);
        binding.layoutMpesaCode.setVisibility((isMpesa || isSplit) ? View.VISIBLE : View.GONE);
    }

    private void setupSplitAutoCalculate(double total) {

        binding.edtCashAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;
                isUpdating = true;

                String cashStr = s.toString().trim();
                if (!cashStr.isEmpty()) {
                    try {
                        double cash = Double.parseDouble(cashStr);
                        double remaining = Math.max(total - cash, 0);
                        binding.edtMpesaAmount.setText(String.format("%.0f", remaining));
                    } catch (NumberFormatException ignored) {}
                }

                isUpdating = false;
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        binding.edtMpesaAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;
                isUpdating = true;

                String mpesaStr = s.toString().trim();
                if (!mpesaStr.isEmpty()) {
                    try {
                        double mpesa = Double.parseDouble(mpesaStr);
                        double remaining = Math.max(total - mpesa, 0);
                        binding.edtCashAmount.setText(String.format("%.0f", remaining));
                    } catch (NumberFormatException ignored) {}
                }

                isUpdating = false;
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void completeSale(View view) {
        List<SaleItem> items = SaleCartManager.getInstance().getItems().getValue();
        if (items == null || items.isEmpty()) {
            toast("No items in this sale");
            return;
        }

        int checkedId = binding.radioPaymentMethod.getCheckedRadioButtonId();
        if (checkedId == -1) {
            toast("Please select a payment method");
            return;
        }

        double total = SaleCartManager.getInstance().getTotal();
        String paymentMethod;
        double cashAmount = 0;
        double mpesaAmount = 0;
        String mpesaCode = "";

        if (checkedId == R.id.radioCash) {
            paymentMethod = "Cash";
            cashAmount = total;
        } else if (checkedId == R.id.radioMpesa) {
            paymentMethod = "M-Pesa";
            mpesaAmount = total;
            mpesaCode = binding.edtMpesaCode.getText().toString().trim();
            if (mpesaCode.isEmpty()) {
                toast("Please enter the M-Pesa confirmation code");
                return;
            }
        } else {
            paymentMethod = "Split";
            String cashStr = binding.edtCashAmount.getText().toString().trim();
            String mpesaStr = binding.edtMpesaAmount.getText().toString().trim();
            mpesaCode = binding.edtMpesaCode.getText().toString().trim();

            if (cashStr.isEmpty() || mpesaStr.isEmpty() || mpesaCode.isEmpty()) {
                toast("Fill in cash amount, M-Pesa amount, and M-Pesa code");
                return;
            }
            try {
                cashAmount = Double.parseDouble(cashStr);
                mpesaAmount = Double.parseDouble(mpesaStr);
            } catch (NumberFormatException e) {
                toast("Amounts must be numbers");
                return;
            }
            if (Math.abs((cashAmount + mpesaAmount) - total) > 1) {
                toast("Cash + M-Pesa must add up to the total (KES " + String.format("%,.0f", total) + ")");
                return;
            }
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            toast("You must be logged in");
            return;
        }

        binding.btnCompleteSale.setEnabled(false);
        decrementStockThenSaveReceipt(view, items, total, paymentMethod, cashAmount, mpesaAmount, mpesaCode, user);
    }

    private void decrementStockThenSaveReceipt(View view, List<SaleItem> items, double total,
                                               String paymentMethod, double cashAmount,
                                               double mpesaAmount, String mpesaCode, FirebaseUser user) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        decrementNextItem(db, items, 0, view, items, total, paymentMethod, cashAmount, mpesaAmount, mpesaCode, user);
    }

    private void decrementNextItem(FirebaseFirestore db, List<SaleItem> allItems, int index,
                                   View view, List<SaleItem> items, double total,
                                   String paymentMethod, double cashAmount,
                                   double mpesaAmount, String mpesaCode, FirebaseUser user) {

        if (index >= allItems.size()) {
            saveReceipt(view, items, total, paymentMethod, cashAmount, mpesaAmount, mpesaCode, user);
            return;
        }

        SaleItem item = allItems.get(index);
        var ref = db.collection("sneakers").document(item.getSneakerId());

        ref.get(com.google.firebase.firestore.Source.CACHE).addOnSuccessListener(doc -> {
            Sneaker sneaker = doc.toObject(Sneaker.class);
            if (sneaker != null) {
                for (SizeStock stock : sneaker.getSizes()) {
                    if (stock.getSize() == item.getSize()) {
                        int newQty = stock.getQuantity() - item.getQuantity();
                        stock.setQuantity(Math.max(newQty, 0));
                    }
                }
                ref.set(sneaker);
            }
            decrementNextItem(db, allItems, index + 1, view, items, total, paymentMethod, cashAmount, mpesaAmount, mpesaCode, user);
        }).addOnFailureListener(e -> {
            decrementNextItem(db, allItems, index + 1, view, items, total, paymentMethod, cashAmount, mpesaAmount, mpesaCode, user);
        });
    }

    private void saveReceipt(View view, List<SaleItem> items, double total, String paymentMethod,
                             double cashAmount, double mpesaAmount, String mpesaCode, FirebaseUser user) {

        String receiptId = UUID.randomUUID().toString();
        String employeeName = user.getDisplayName() != null ? user.getDisplayName() : user.getEmail();

        Receipt receipt = new Receipt(receiptId, user.getUid(), employeeName, items, total,
                paymentMethod, cashAmount, mpesaAmount, mpesaCode, System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("receipts")
                .document(receiptId)
                .set(receipt)
                .addOnSuccessListener(unused -> {
                    if (!isAdded()) return;
                    com.example.sneekerapp.utils.SneakerRepository.getInstance().invalidate();
                    SaleCartManager.getInstance().clear();
                    toast("Sale completed!");

                    Bundle args = new Bundle();
                    args.putString("receiptId", receiptId);
                    Navigation.findNavController(view).navigate(R.id.receiptViewFragment, args,
                            new androidx.navigation.NavOptions.Builder()
                                    .setPopUpTo(R.id.homeFragment, false)
                                    .build());
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    binding.btnCompleteSale.setEnabled(true);
                    toast("Stock updated but failed to save receipt: " + e.getMessage());
                });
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