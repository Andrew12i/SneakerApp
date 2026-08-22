package com.example.sneekerapp.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.sneekerapp.databinding.FragmentAddSneakerBinding;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.model.SizeStock;
import com.example.sneekerapp.utils.ImageUtils;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddSneakerFragment extends Fragment {

    private FragmentAddSneakerBinding binding;
    private String compressedBase64Image;
    private Sneaker editingSneaker; // null when adding a new sneaker

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    processImage(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddSneakerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            editingSneaker = (Sneaker) getArguments().getSerializable("sneaker");
        }

        if (editingSneaker != null) {
            binding.txtFormTitle.setText("Edit Sneaker");
            prefillForm(editingSneaker);
            binding.btnSaveSneaker.setText("Update Sneaker");
        }

        binding.btnPickImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        binding.btnSaveSneaker.setOnClickListener(v -> validateAndSave(view));
    }

    private void prefillForm(Sneaker sneaker) {
        binding.edtName.setText(sneaker.getName());
        binding.edtBrand.setText(sneaker.getBrand());
        binding.edtPrice.setText(String.valueOf(sneaker.getPrice()));
        binding.edtRating.setText(String.valueOf(sneaker.getRating()));
        binding.edtCategory.setText(sneaker.getCategory());
        binding.edtDescription.setText(sneaker.getDescription());
        binding.chkFeatured.setChecked(sneaker.isFeatured());

        StringBuilder sizesText = new StringBuilder();
        for (SizeStock s : sneaker.getSizes()) {
            if (sizesText.length() > 0) sizesText.append(",");
            sizesText.append(s.getSize()).append(":").append(s.getQuantity());
        }
        binding.edtSizes.setText(sizesText.toString());

        compressedBase64Image = sneaker.getImageBase64(); // keep existing photo unless a new one is picked
        ImageUtils.loadBase64Image(binding.imgPreview, sneaker.getImageBase64());
    }

    private void processImage(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            Bitmap original = BitmapFactory.decodeStream(inputStream);

            int maxDimension = 600;
            int width = original.getWidth();
            int height = original.getHeight();
            float scale = Math.min((float) maxDimension / width, (float) maxDimension / height);
            int newWidth = Math.round(width * scale);
            int newHeight = Math.round(height * scale);

            Bitmap resized = Bitmap.createScaledBitmap(original, newWidth, newHeight, true);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            resized.compress(Bitmap.CompressFormat.JPEG, 60, baos);
            byte[] bytes = baos.toByteArray();

            compressedBase64Image = Base64.encodeToString(bytes, Base64.DEFAULT);

            binding.imgPreview.setImageBitmap(resized);

            toast("Photo ready (" + (bytes.length / 1024) + " KB)");

        } catch (Exception e) {
            toast("Failed to process image: " + e.getMessage());
        }
    }

    private void validateAndSave(View view) {
        String name = binding.edtName.getText().toString().trim();
        String brand = binding.edtBrand.getText().toString().trim();
        String priceStr = binding.edtPrice.getText().toString().trim();
        String ratingStr = binding.edtRating.getText().toString().trim();
        String category = binding.edtCategory.getText().toString().trim();
        String description = binding.edtDescription.getText().toString().trim();
        String sizesStr = binding.edtSizes.getText().toString().trim();
        boolean isFeatured = binding.chkFeatured.isChecked();


        if (name.isEmpty() || brand.isEmpty() || priceStr.isEmpty() || compressedBase64Image == null) {
            toast("Please fill in name, brand, price, and choose a photo");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            toast("Price must be a number");
            return;
        }

        float rating = 0f;
        if (!ratingStr.isEmpty()) {
            try {
                rating = Float.parseFloat(ratingStr);
            } catch (NumberFormatException ignored) {}
        }

        List<SizeStock> sizes = parseSizes(sizesStr);
        String id = editingSneaker != null ? editingSneaker.getId() : UUID.randomUUID().toString();

        Sneaker sneaker = new Sneaker(id, name, brand, price, "", category,
                description, rating, sizes, isFeatured);
        sneaker.setImageBase64(compressedBase64Image);

        binding.btnSaveSneaker.setEnabled(false);

        FirebaseFirestore.getInstance()
                .collection("sneakers")
                .document(id)
                .set(sneaker)
                .addOnSuccessListener(unused -> {
                    if (!isAdded()) return;
                    com.example.sneekerapp.utils.SneakerRepository.getInstance().invalidate();
                    toast(editingSneaker != null ? "Sneaker updated!" : "Sneaker added!");
                    Navigation.findNavController(view).popBackStack();
                })
                .addOnFailureListener(e -> {
                    binding.btnSaveSneaker.setEnabled(true);
                    toast("Failed: " + e.getMessage());
                });
    }

    private List<SizeStock> parseSizes(String sizesStr) {
        List<SizeStock> list = new ArrayList<>();
        if (sizesStr.isEmpty()) return list;

        for (String pair : sizesStr.split(",")) {
            try {
                String[] parts = pair.trim().split(":");
                int size = Integer.parseInt(parts[0].trim());
                int qty = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
                list.add(new SizeStock(size, qty));
            } catch (Exception ignored) {}
        }
        return list;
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