package com.example.doctorapp_ttjs;

import java.util.ArrayList;

public class Doctor {
    int id;
    String name;
    String qualifications;
    String specialty;
    String hospital;
    String experience;
    String rating;
    String reviewCount;
    int fee;
    ArrayList<String> availableTimeSlots;

    public Doctor(String name, String qualifications, String specialty, String hospital, String experience, String rating, String reviewCount, int fee) {
        this.name = name;
        this.qualifications = qualifications;
        this.specialty = specialty;
        this.hospital = hospital;
        this.experience = experience;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.fee = fee;
        this.availableTimeSlots = generateDefaultTimeSlots();
    }

    public Doctor(int id, String name, String qualifications, String specialty, String hospital, String experience, String rating, String reviewCount, int fee) {
        this.id = id;
        this.name = name;
        this.qualifications = qualifications;
        this.specialty = specialty;
        this.hospital = hospital;
        this.experience = experience;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.fee = fee;
        this.availableTimeSlots = generateDefaultTimeSlots();
    }

    private ArrayList<String> generateDefaultTimeSlots() {
        ArrayList<String> slots = new ArrayList<>();

        for (int hour = 17; hour < 22; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                String time = String.format("%02d:%02d", hour, minute);
                slots.add(time);
            }
        }
        return slots;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getQualifications() { return qualifications; }
    public String getSpecialty() { return specialty; }
    public String getHospital() { return hospital; }
    public String getExperience() { return experience; }
    public String getRating() { return rating; }
    public String getReviewCount() { return reviewCount; }
    public int getFee() { return fee; }

    public String toString() {
        return id + ";" + name + ";" + qualifications + ";" + specialty + ";" + hospital + ";" + experience + ";" + rating + ";" + reviewCount + ";" + fee;
    }
}


