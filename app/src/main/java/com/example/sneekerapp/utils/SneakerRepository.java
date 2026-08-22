package com.example.sneekerapp.utils;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sneekerapp.model.Sneaker;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SneakerRepository {
    private static SneakerRepository instance;
    private final MutableLiveData<List<Sneaker>> _sneakers = new MutableLiveData<>(new ArrayList<>());
    private boolean listenerAttached = false;

    private SneakerRepository() {}

    public static synchronized SneakerRepository getInstance() {
        if (instance == null) instance = new SneakerRepository();
        return instance;
    }

    public LiveData<List<Sneaker>> getSneakers() {
        attachListenerIfNeeded();
        return _sneakers;
    }

    /** Attaches a live Firestore listener once. After this, ANY change in the
     *  "sneakers" collection — whether made in the app, the Firebase Console,
     *  or another device — updates every screen automatically. */
    private void attachListenerIfNeeded() {
        if (listenerAttached) return;
        listenerAttached = true;

        FirebaseFirestore.getInstance()
                .collection("sneakers")
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null || querySnapshot == null) return;

                    List<Sneaker> list = new ArrayList<>();
                    for (var doc : querySnapshot) {
                        Sneaker s = doc.toObject(Sneaker.class);
                        if (s != null) list.add(s);
                    }
                    _sneakers.setValue(list);
                });
    }

    /** No longer strictly necessary since the listener is always live,
     *  but harmless to keep calls to this around from other screens. */
    public void invalidate() {
        // intentionally left as a no-op now — the snapshot listener keeps data fresh automatically
    }

    /** Call this once from the FIRST screen that needs sneakers, so data is ready immediately. */
    public void loadIfNeeded(boolean forceRefresh) {
        attachListenerIfNeeded();
    }
}