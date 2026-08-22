package com.example.sneekerapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.sneekerapp.R;
import com.example.sneekerapp.databinding.FragmentReceiptViewBinding;
import com.example.sneekerapp.databinding.ItemReceiptLineBinding;
import com.example.sneekerapp.model.Receipt;
import com.example.sneekerapp.model.SaleItem;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReceiptViewFragment extends Fragment {

    private FragmentReceiptViewBinding binding;
    private Receipt currentReceipt;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReceiptViewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String receiptId = getArguments() != null ? getArguments().getString("receiptId") : null;
        if (receiptId == null) {
            toast("Receipt not found");
            return;
        }

        loadReceipt(receiptId);

        binding.btnDoneReceipt.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.homeFragment, null,
                        new androidx.navigation.NavOptions.Builder()
                                .setPopUpTo(R.id.homeFragment, true)
                                .build()));

        binding.btnShareReceipt.setOnClickListener(v -> shareReceipt());
        binding.btnPrintReceipt.setOnClickListener(v -> printReceipt());
    }

    private void loadReceipt(String receiptId) {
        FirebaseFirestore.getInstance()
                .collection("receipts")
                .document(receiptId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;
                    currentReceipt = doc.toObject(Receipt.class);
                    if (currentReceipt != null) {
                        displayReceipt(currentReceipt);
                    }
                })
                .addOnFailureListener(e -> toast("Failed to load receipt: " + e.getMessage()));
    }

    private void displayReceipt(Receipt receipt) {
        binding.txtReceiptId.setText("Receipt #" + receipt.getId().substring(0, 8).toUpperCase());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault());
        binding.txtReceiptDate.setText(sdf.format(new Date(receipt.getTimestamp())));
        binding.txtReceiptSoldBy.setText("Sold by: " + receipt.getSoldByName());

        binding.receiptItemsContainer.removeAllViews();
        for (SaleItem item : receipt.getItems()) {
            ItemReceiptLineBinding lineBinding = ItemReceiptLineBinding.inflate(
                    LayoutInflater.from(getContext()), binding.receiptItemsContainer, false);
            lineBinding.txtLineName.setText(item.getSneakerName() + " (Size " + item.getSize() + ") x" + item.getQuantity());
            lineBinding.txtLineSubtotal.setText(String.format("KES %,.0f", item.getSubtotal()));
            binding.receiptItemsContainer.addView(lineBinding.getRoot());
        }

        binding.txtReceiptTotal.setText(String.format("Total: KES %,.0f", receipt.getTotal()));

        String paymentSummary = "Payment: " + receipt.getPaymentMethod();
        binding.txtReceiptPayment.setText(paymentSummary);

        StringBuilder details = new StringBuilder();
        if (receipt.getPaymentMethod().equals("Split")) {
            details.append(String.format("Cash: KES %,.0f | M-Pesa: KES %,.0f", receipt.getCashAmount(), receipt.getMpesaAmount()));
            if (!receipt.getMpesaCode().isEmpty()) details.append("\nM-Pesa Code: ").append(receipt.getMpesaCode());
        } else if (receipt.getPaymentMethod().equals("M-Pesa")) {
            if (!receipt.getMpesaCode().isEmpty()) details.append("M-Pesa Code: ").append(receipt.getMpesaCode());
        }
        binding.txtReceiptPaymentDetails.setText(details.toString());
    }

    private String buildReceiptText() {
        if (currentReceipt == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("SNEEKER STORES\nSale Receipt\n\n");
        sb.append("Receipt #").append(currentReceipt.getId().substring(0, 8).toUpperCase()).append("\n");
        sb.append(binding.txtReceiptDate.getText()).append("\n");
        sb.append(binding.txtReceiptSoldBy.getText()).append("\n\n");

        for (SaleItem item : currentReceipt.getItems()) {
            sb.append(item.getSneakerName()).append(" (Size ").append(item.getSize()).append(") x").append(item.getQuantity())
                    .append(" - KES ").append(String.format("%,.0f", item.getSubtotal())).append("\n");
        }

        sb.append("\nTotal: KES ").append(String.format("%,.0f", currentReceipt.getTotal())).append("\n");
        sb.append("Payment: ").append(currentReceipt.getPaymentMethod()).append("\n");
        if (!binding.txtReceiptPaymentDetails.getText().toString().isEmpty()) {
            sb.append(binding.txtReceiptPaymentDetails.getText()).append("\n");
        }
        sb.append("\nThank you for shopping with us!");
        return sb.toString();
    }

    private void shareReceipt() {
        if (currentReceipt == null) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, buildReceiptText());
        startActivity(Intent.createChooser(shareIntent, "Share Receipt"));
    }

    private void printReceipt() {
        if (getContext() == null) return;

        WebView webView = new WebView(requireContext());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                PrintManager printManager = (PrintManager) requireContext().getSystemService(android.content.Context.PRINT_SERVICE);
                if (printManager != null) {
                    android.print.PrintDocumentAdapter adapter = view.createPrintDocumentAdapter("Receipt");
                    printManager.print("Sneeker Store Receipt", adapter, new PrintAttributes.Builder().build());
                }
            }
        });

        String html = "<html><body style='font-family:sans-serif; padding:16px;'>" +
                buildReceiptText().replace("\n", "<br>") + "</body></html>";
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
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