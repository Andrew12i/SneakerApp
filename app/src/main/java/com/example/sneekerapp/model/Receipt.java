package com.example.sneekerapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Receipt implements Serializable {
    private String id = "";
    private String soldByUid = "";
    private String soldByName = "";
    private List<SaleItem> items = new ArrayList<>();
    private double total = 0.0;
    private String paymentMethod = ""; // "Cash", "M-Pesa", "Split"
    private double cashAmount = 0.0;
    private double mpesaAmount = 0.0;
    private String mpesaCode = "";
    private long timestamp = 0L;

    public Receipt() {}

    public Receipt(String id, String soldByUid, String soldByName, List<SaleItem> items,
                   double total, String paymentMethod, double cashAmount,
                   double mpesaAmount, String mpesaCode, long timestamp) {
        this.id = id;
        this.soldByUid = soldByUid;
        this.soldByName = soldByName;
        this.items = items;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.cashAmount = cashAmount;
        this.mpesaAmount = mpesaAmount;
        this.mpesaCode = mpesaCode;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSoldByUid() { return soldByUid; }
    public void setSoldByUid(String soldByUid) { this.soldByUid = soldByUid; }
    public String getSoldByName() { return soldByName; }
    public void setSoldByName(String soldByName) { this.soldByName = soldByName; }
    public List<SaleItem> getItems() { return items; }
    public void setItems(List<SaleItem> items) { this.items = items; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public double getCashAmount() { return cashAmount; }
    public void setCashAmount(double cashAmount) { this.cashAmount = cashAmount; }
    public double getMpesaAmount() { return mpesaAmount; }
    public void setMpesaAmount(double mpesaAmount) { this.mpesaAmount = mpesaAmount; }
    public String getMpesaCode() { return mpesaCode; }
    public void setMpesaCode(String mpesaCode) { this.mpesaCode = mpesaCode; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}