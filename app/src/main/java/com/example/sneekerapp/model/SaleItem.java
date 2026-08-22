package com.example.sneekerapp.model;

import java.io.Serializable;

public class SaleItem implements Serializable {
    private String sneakerId = "";
    private String sneakerName = "";
    private String imageBase64 = "";
    private int size;
    private int quantity;
    private double unitPrice;

    public SaleItem() {}

    public SaleItem(String sneakerId, String sneakerName, String imageBase64,
                    int size, int quantity, double unitPrice) {
        this.sneakerId = sneakerId;
        this.sneakerName = sneakerName;
        this.imageBase64 = imageBase64;
        this.size = size;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getSneakerId() { return sneakerId; }
    public void setSneakerId(String sneakerId) { this.sneakerId = sneakerId; }
    public String getSneakerName() { return sneakerName; }
    public void setSneakerName(String sneakerName) { this.sneakerName = sneakerName; }
    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getSubtotal() {
        return unitPrice * quantity;
    }
}