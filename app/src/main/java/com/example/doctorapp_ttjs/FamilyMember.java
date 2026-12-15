package com.example.doctorapp_ttjs;

public class FamilyMember {
    private String id;
    private String userId;
    private String name;
    private String phone;
    private String dateOfBirth;
    private String weight;
    private String height;
    private String relation;
    private boolean isSynced;
    private long createdAt;

    public FamilyMember() {}

    public FamilyMember(String userId, String name, String phone, String dateOfBirth,
                        String weight, String height, String relation) {
        this.id = "family_" + System.currentTimeMillis();
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.weight = weight;
        this.height = height;
        this.relation = relation;
        this.isSynced = false;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getWeight() { return weight; }
    public void setWeight(String weight) { this.weight = weight; }

    public String getHeight() { return height; }
    public void setHeight(String height) { this.height = height; }

    public String getRelation() { return relation; }
    public void setRelation(String relation) { this.relation = relation; }

    public boolean isSynced() { return isSynced; }
    public void setSynced(boolean synced) { isSynced = synced; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
