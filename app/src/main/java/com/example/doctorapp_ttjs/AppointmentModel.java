package com.example.doctorapp_ttjs;

public class AppointmentModel {
    private String id;
    private String firebaseId;
    private int doctorId;
    private String userId;
    private String date;
    private String time;
    private String patientName;
    private String patientPhone;
    private String relation;
    private boolean isReport;
    private int fee;
    private boolean isSynced;
    private long createdAt;
    private String doctorName;
    private String attendingHospital;
    private String specialty;
    private String patientWeight;
    private String patientHeight;

    private String qualifications;
    private String experience;
    private String rating;
    private String reviewCount;

    public AppointmentModel() {}

    public AppointmentModel(int doctorId, String userId, String date, String time,
                            String patientName, String patientPhone, String relation,
                            boolean isReport, int fee, String doctorName,
                            String attendingHospital, String specialty,
                            String patientWeight, String patientHeight) {
        this.doctorId = doctorId;
        this.userId = userId;
        this.date = date;
        this.time = time;
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.relation = relation;
        this.isReport = isReport;
        this.fee = fee;
        this.isSynced = false;
        this.createdAt = System.currentTimeMillis();
        this.doctorName = doctorName;
        this.attendingHospital = attendingHospital;
        this.specialty = specialty;
        this.patientWeight = patientWeight;
        this.patientHeight = patientHeight;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirebaseId() { return firebaseId; }
    public void setFirebaseId(String firebaseId) { this.firebaseId = firebaseId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientPhone() { return patientPhone; }
    public void setPatientPhone(String patientPhone) { this.patientPhone = patientPhone; }

    public String getRelation() { return relation; }
    public void setRelation(String relation) { this.relation = relation; }

    public boolean getIsReport() { return isReport; }
    public void setIsReport(boolean isReport) { this.isReport = isReport; }

    public int getFee() { return fee; }
    public void setFee(int fee) { this.fee = fee; }

    public void setIsSynced(boolean isSynced) { this.isSynced = isSynced; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getAttendingHospital() { return attendingHospital; }
    public void setAttendingHospital(String attendingHospital) { this.attendingHospital = attendingHospital; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getPatientWeight() { return patientWeight; }
    public void setPatientWeight(String patientWeight) { this.patientWeight = patientWeight; }

    public String getPatientHeight() { return patientHeight; }
    public void setPatientHeight(String patientHeight) { this.patientHeight = patientHeight; }

    public String getQualifications() { return qualifications != null ? qualifications : "MBBS"; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; }

    public String getExperience() { return experience != null ? experience : "5"; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getRating() { return rating != null ? rating : "4.5"; }
    public void setRating(String rating) { this.rating = rating; }

    public String getReviewCount() { return reviewCount != null ? reviewCount : "100"; }
    public void setReviewCount(String reviewCount) { this.reviewCount = reviewCount; }
}

