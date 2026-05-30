package com.shopease.app.data.model;

public class User {
    private String id;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String photoUrl;
    private long createdAt;

    public User() {}

    public User(String id, String email, String fullName) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getInitials() {
        if (fullName != null && !fullName.isEmpty()) {
            String[] parts = fullName.split(" ");
            if (parts.length >= 2) {
                return String.valueOf(parts[0].charAt(0)) + parts[parts.length - 1].charAt(0);
            }
            return String.valueOf(fullName.charAt(0));
        }
        if (email != null && !email.isEmpty()) {
            return String.valueOf(email.charAt(0)).toUpperCase();
        }
        return "U";
    }
}
