package com.example.sneekerapp.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import com.example.sneekerapp.R;
import com.example.sneekerapp.adapter.SaleSneakerAdapter;
import com.example.sneekerapp.databinding.DialogSelectSizeBinding;
import com.example.sneekerapp.databinding.FragmentNewSaleBinding;
import com.example.sneekerapp.model.SaleItem;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.model.SizeStock;
import com.example.sneekerapp.utils.SaleCartManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class NewSaleFragment extends Fragment {

    private FragmentNewSaleBinding binding;
    private SaleSneakerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentNewSaleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new SaleSneakerAdapter(this::showSizeDialog);
        binding.recyclerSaleSneakers.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerSaleSneakers.setAdapter(adapter);

        com.example.sneekerapp.utils.SneakerRepository.getInstance().getSneakers().observe(getViewLifecycleOwner(), sneakerList -> {
            List<Sneaker> inStock = new ArrayList<>();
            for (Sneaker s : sneakerList) {
                if (s.getTotalStock() > 0) inStock.add(s);
            }
            adapter.submitList(inStock);
        });
        com.example.sneekerapp.utils.SneakerRepository.getInstance().loadIfNeeded(false);

        SaleCartManager.getInstance().getItems().observe(getViewLifecycleOwner(), items -> {
            int count = SaleCartManager.getInstance().getTotalItemCount();
            binding.btnViewSaleCart.setText("View Sale (" + count + " items)");
        });

        binding.btnViewSaleCart.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.saleSummaryFragment));
    }

    @Override
    public void onResume() {
        super.onResume();
        com.example.sneekerapp.utils.SneakerRepository.getInstance().loadIfNeeded(false); // uses cache unless invalidated
    }

    private void loadSneakers() {
        FirebaseFirestore.getInstance()
                .collection("sneakers")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    List<Sneaker> list = new ArrayList<>();
                    for (var doc : querySnapshot) {
                        Sneaker sneaker = doc.toObject(Sneaker.class);
                        if (sneaker != null && sneaker.getTotalStock() > 0) {
                            list.add(sneaker);
                        }
                    }
                    adapter.submitList(list);
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    Toast.makeText(getContext(), "Failed to load: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showSizeDialog(Sneaker sneaker) {
        List<SizeStock> availableSizes = new ArrayList<>();
        for (SizeStock s : sneaker.getSizes()) {
            if (s.getQuantity() > 0) availableSizes.add(s);
        }

        if (availableSizes.isEmpty()) {
            Toast.makeText(getContext(), "No sizes in stock for this sneaker", Toast.LENGTH_SHORT).show();
            return;
        }

        DialogSelectSizeBinding dialogBinding = DialogSelectSizeBinding.inflate(LayoutInflater.from(getContext()));
        dialogBinding.txtDialogSneakerName.setText(sneaker.getName() + " - KES " + String.format("%,.0f", sneaker.getPrice()));

        List<String> sizeLabels = new ArrayList<>();
        for (SizeStock s : availableSizes) {
            sizeLabels.add("Size " + s.getSize() + " (" + s.getQuantity() + " in stock)");
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, sizeLabels);
        dialogBinding.spinnerSize.setAdapter(spinnerAdapter);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.btnAddToSale.setOnClickListener(v -> {
            int selectedIndex = dialogBinding.spinnerSize.getSelectedItemPosition();
            SizeStock chosenSize = availableSizes.get(selectedIndex);

            String qtyStr = dialogBinding.edtDialogQty.getText().toString().trim();
            int qty;
            try {
                qty = Integer.parseInt(qtyStr);
            } catch (NumberFormatException e) {
                qty = 1;
            }

            if (qty <= 0) {
                Toast.makeText(getContext(), "Quantity must be at least 1", Toast.LENGTH_SHORT).show();
                return;
            }
            if (qty > chosenSize.getQuantity()) {
                Toast.makeText(getContext(), "Only " + chosenSize.getQuantity() + " in stock for this size", Toast.LENGTH_SHORT).show();
                return;
            }

            SaleItem saleItem = new SaleItem(
                    sneaker.getId(), sneaker.getName(), sneaker.getImageBase64(),
                    chosenSize.getSize(), qty, sneaker.getPrice()
            );

            SaleCartManager.getInstance().addItem(saleItem);
            Toast.makeText(getContext(), "Added to sale", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}