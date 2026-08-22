package com.example.sneekerapp.utils;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sneekerapp.model.SaleItem;

import java.util.ArrayList;
import java.util.List;

public class SaleCartManager {
    private static SaleCartManager instance;
    private final MutableLiveData<List<SaleItem>> _items = new MutableLiveData<>(new ArrayList<>());

    private SaleCartManager() {}

    public static synchronized SaleCartManager getInstance() {
        if (instance == null) instance = new SaleCartManager();
        return instance;
    }

    public LiveData<List<SaleItem>> getItems() {
        return _items;
    }

    public void addItem(SaleItem newItem) {
        List<SaleItem> current = new ArrayList<>(_items.getValue() != null ? _items.getValue() : new ArrayList<>());

        for (SaleItem item : current) {
            if (item.getSneakerId().equals(newItem.getSneakerId()) && item.getSize() == newItem.getSize()) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                _items.setValue(current);
                return;
            }
        }
        current.add(newItem);
        _items.setValue(current);
    }

    public void removeItem(String sneakerId, int size) {
        List<SaleItem> current = new ArrayList<>(_items.getValue() != null ? _items.getValue() : new ArrayList<>());
        current.removeIf(item -> item.getSneakerId().equals(sneakerId) && item.getSize() == size);
        _items.setValue(current);
    }

    public void clear() {
        _items.setValue(new ArrayList<>());
    }

    public double getTotal() {
        List<SaleItem> current = _items.getValue();
        if (current == null) return 0.0;
        double total = 0;
        for (SaleItem item : current) total += item.getSubtotal();
        return total;
    }

    public int getTotalItemCount() {
        List<SaleItem> current = _items.getValue();
        if (current == null) return 0;
        int count = 0;
        for (SaleItem item : current) count += item.getQuantity();
        return count;
    }
}