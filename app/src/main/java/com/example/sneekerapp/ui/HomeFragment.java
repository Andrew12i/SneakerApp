package com.example.sneekerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import com.example.sneekerapp.R;
import com.example.sneekerapp.adapter.SneakerAdapter;
import com.example.sneekerapp.databinding.FragmentHomeBinding;
import com.example.sneekerapp.model.Sneaker;
import com.example.sneekerapp.utils.SaleCartManager;
import android.view.LayoutInflater;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private SneakerAdapter adapter;

    private List<Sneaker> allSneakers = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new SneakerAdapter(sneaker -> {
            Bundle args = new Bundle();
            args.putSerializable("sneaker", sneaker);
            Navigation.findNavController(view).navigate(R.id.action_home_to_detail, args);
        });

        binding.recyclerSneakers.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerSneakers.setAdapter(adapter);

        com.example.sneekerapp.utils.SneakerRepository.getInstance().getSneakers().observe(getViewLifecycleOwner(), sneakerList -> {
            List<Sneaker> filtered = new ArrayList<>();
            for (Sneaker s : sneakerList) {
                filtered.add(s);
            }
            allSneakers = filtered;
            adapter.submitList(filtered);
        });
        com.example.sneekerapp.utils.SneakerRepository.getInstance().loadIfNeeded(false);

        SaleCartManager.getInstance().getItems().observe(getViewLifecycleOwner(), items -> {
            int count = SaleCartManager.getInstance().getTotalItemCount();
            binding.btnViewSaleHome.setText("View Sale (" + count + " items)");
        });

        binding.btnViewSaleHome.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.saleSummaryFragment));

        binding.edtSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase().trim();
                List<Sneaker> filtered = new ArrayList<>();
                for (Sneaker sn : allSneakers) {
                    if (sn.getName().toLowerCase().contains(query) || sn.getBrand().toLowerCase().contains(query)) {
                        filtered.add(sn);
                    }
                }
                adapter.submitList(filtered);
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void loadSneakersFromFirestore() {
        com.google.firebase.firestore.FirebaseFirestore db =
                com.google.firebase.firestore.FirebaseFirestore.getInstance();

        db.collection("sneakers")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!isAdded()) return;
                    List<Sneaker> sneakerList = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot) {
                        Sneaker sneaker = doc.toObject(Sneaker.class);
                        if (sneaker != null) {
                            sneakerList.add(sneaker);
                        }
                    }
                    adapter.submitList(sneakerList);
                    allSneakers = sneakerList;
                })
                .addOnFailureListener(e -> {
                    if (!isAdded() || getContext() == null) return;
                    android.widget.Toast.makeText(getContext(),
                            "Failed to load sneakers: " + e.getMessage(),
                            android.widget.Toast.LENGTH_LONG).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}