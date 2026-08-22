package com.example.sneekerapp.ui;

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
import com.example.sneekerapp.databinding.FragmentDetailBinding;
import com.example.sneekerapp.model.SaleItem;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.model.SizeStock;
import com.example.sneekerapp.utils.ImageUtils;
import com.example.sneekerapp.utils.SaleCartManager;

import java.util.ArrayList;
import java.util.List;

public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private List<SizeStock> availableSizes = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Sneaker sneaker = (Sneaker) requireArguments().getSerializable("sneaker");
        if (sneaker == null) return;

        binding.txtDetailBrand.setText(sneaker.getBrand());
        binding.txtDetailName.setText(sneaker.getName());
        binding.txtDetailPrice.setText(String.format("KES %,.0f", sneaker.getPrice()));
        binding.txtDetailDescription.setText(sneaker.getDescription());
        ImageUtils.loadBase64Image(binding.imgDetail, sneaker.getImageBase64());

        for (SizeStock s : sneaker.getSizes()) {
            if (s.getQuantity() > 0) availableSizes.add(s);
        }

        if (availableSizes.isEmpty()) {
            binding.txtOutOfStock.setVisibility(View.VISIBLE);
            binding.sellControls.setVisibility(View.GONE);
            return;
        }

        List<String> labels = new ArrayList<>();
        for (SizeStock s : availableSizes) {
            labels.add("Size " + s.getSize() + " (" + s.getQuantity() + " in stock)");
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels);
        binding.spinnerDetailSize.setAdapter(spinnerAdapter);

        binding.btnSell.setOnClickListener(v -> sell(view, sneaker));
    }

    private void sell(View view, Sneaker sneaker) {
        int index = binding.spinnerDetailSize.getSelectedItemPosition();
        SizeStock chosenSize = availableSizes.get(index);

        String qtyStr = binding.edtDetailQty.getText().toString().trim();
        int qty;
        try {
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            qty = 1;
        }

        if (qty <= 0) {
            toast("Quantity must be at least 1");
            return;
        }
        if (qty > chosenSize.getQuantity()) {
            toast("Only " + chosenSize.getQuantity() + " in stock for this size");
            return;
        }

        SaleItem saleItem = new SaleItem(sneaker.getId(), sneaker.getName(), sneaker.getImageBase64(),
                chosenSize.getSize(), qty, sneaker.getPrice());

        SaleCartManager.getInstance().addItem(saleItem);
        toast("Added to sale");
        Navigation.findNavController(view).popBackStack();
    }

    private void toast(String msg) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}