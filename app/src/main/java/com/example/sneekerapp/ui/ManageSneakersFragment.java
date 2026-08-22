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
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sneekerapp.R;
import com.example.sneekerapp.adapter.ManageSneakerAdapter;
import com.example.sneekerapp.databinding.FragmentManageSneakersBinding;
import com.example.sneekerapp.model.Sneaker;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ManageSneakersFragment extends Fragment {

    private FragmentManageSneakersBinding binding;
    private ManageSneakerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentManageSneakersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ManageSneakerAdapter(
                sneaker -> confirmDelete(sneaker),
                sneaker -> openEditScreen(view, sneaker)
        );
        binding.recyclerManageSneakers.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerManageSneakers.setAdapter(adapter);

        loadSneakers();

        binding.fabAddSneaker.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.addSneakerFragment));
    }

    private void openEditScreen(View view, Sneaker sneaker) {
        Bundle args = new Bundle();
        args.putSerializable("sneaker", sneaker);
        Navigation.findNavController(view).navigate(R.id.addSneakerFragment, args);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSneakers(); // refresh list every time we come back (e.g. after adding/deleting)
    }

    private void loadSneakers() {
        FirebaseFirestore.getInstance()
                .collection("sneakers")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Sneaker> list = new ArrayList<>();
                    for (var doc : querySnapshot) {
                        Sneaker sneaker = doc.toObject(Sneaker.class);
                        if (sneaker != null) list.add(sneaker);
                    }
                    adapter.submitList(list);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void confirmDelete(Sneaker sneaker) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Sneaker")
                .setMessage("Remove \"" + sneaker.getName() + "\" from the store?")
                .setPositiveButton("Delete", (dialog, which) -> deleteSneaker(sneaker))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteSneaker(Sneaker sneaker) {
        FirebaseFirestore.getInstance()
                .collection("sneakers")
                .document(sneaker.getId())
                .delete()
                .addOnSuccessListener(unused -> {
                    com.example.sneekerapp.utils.SneakerRepository.getInstance().invalidate();
                    Toast.makeText(getContext(), "Sneaker removed", Toast.LENGTH_SHORT).show();
                    loadSneakers();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}