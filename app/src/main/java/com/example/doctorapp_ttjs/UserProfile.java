package com.example.doctorapp_ttjs;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserProfile {
    private String id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String dob;
    private String weight;
    private String height;
    private long createdAt;

    public UserProfile() {}

    public UserProfile(String name, String email, String password, String phone, String dob, String height, String weight) {
        this.id = "user_" + System.currentTimeMillis();
        this.name = name;
        this.email = email;
        this.password = hashPassword(password);
        this.phone = phone;
        this.dob = dob;
        this.weight = weight;
        this.height = height;
        this.createdAt = System.currentTimeMillis();
    }
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    public static boolean verifyPassword(String inputPassword, String hashedPassword) {
        UserProfile temp = new UserProfile();
        return temp.hashPassword(inputPassword).equals(hashedPassword);
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getWeight() { return weight; }
    public void setWeight(String weight) { this.weight = weight; }

    public String getHeight() { return height; }
    public void setHeight(String height) { this.height = height; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
