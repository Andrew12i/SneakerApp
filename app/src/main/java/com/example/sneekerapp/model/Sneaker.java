package com.example.sneekerapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Sneaker implements Serializable {
    private String id = "";
    private String name = "";
    private String brand = "";
    private double price = 0.0;
    private String imageUrl = "";
    private String imageBase64 = "";
    private String category = "";
    private String description = "";
    private float rating = 0.0f;
    private List<SizeStock> sizes = new ArrayList<>();
    private boolean isFeatured = false;

    public Sneaker() {}

    public Sneaker(String id, String name, String brand, double price, String imageUrl,
                   String category, String description, float rating,
                   List<SizeStock> sizes, boolean isFeatured) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.imageUrl = imageUrl;
        this.category = category;
        this.description = description;
        this.rating = rating;
        this.sizes = sizes;
        this.isFeatured = isFeatured;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public List<SizeStock> getSizes() { return sizes; }
    public void setSizes(List<SizeStock> sizes) { this.sizes = sizes; }
    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }

    @com.google.firebase.firestore.Exclude
    public int getTotalStock() {
        int total = 0;
        if (sizes != null) {
            for (SizeStock s : sizes) total += s.getQuantity();
        }
        return total;
    }
}