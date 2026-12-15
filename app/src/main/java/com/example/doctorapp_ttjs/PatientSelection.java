package com.example.doctorapp_ttjs;

import java.util.Calendar;

public class PatientSelection {
    private String id, name, phone, dateOfBirth, weight, height, relation;

    public PatientSelection(String id, String name, String phone, String dateOfBirth,
                            String weight, String height, String relation) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.weight = weight;
        this.height = height;
        this.relation = relation;
    }

    public int getAge() {
        if (dateOfBirth == null || dateOfBirth.isEmpty()) return 0;
        try {
            String[] parts = dateOfBirth.split("/");
            int birthYear = Integer.parseInt(parts[2]);
            return Calendar.getInstance().get(Calendar.YEAR) - birthYear;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public String toString() {
        return relation.equals("Self") ? " Same as user" : "👤 " + name + " (" + relation + ")";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getDateOfBirth() { return dateOfBirth; }
    public String getWeight() { return weight; }
    public String getHeight() { return height; }
    public String getRelation() { return relation; }
}
