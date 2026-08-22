package com.example.sneekerapp.model;

import java.io.Serializable;

public class User implements Serializable {
    private String uid = "";
    private String name = "";
    private String email = "";
    private String role = "employee"; // "admin" or "employee"

    public User() {}

    public User(String uid, String name, String email, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    private boolean hasAgreedToTerms = false;

    public boolean isHasAgreedToTerms() { return hasAgreedToTerms; }
    public void setHasAgreedToTerms(boolean hasAgreedToTerms) { this.hasAgreedToTerms = hasAgreedToTerms; }
}