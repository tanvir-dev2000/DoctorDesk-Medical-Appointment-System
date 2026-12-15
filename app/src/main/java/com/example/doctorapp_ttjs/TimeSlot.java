package com.example.doctorapp_ttjs;

public class TimeSlot {
    String time;
    boolean isAvailable;
    boolean isSelected;

    public TimeSlot(String time, boolean isAvailable) {
        this.time = time;
        this.isAvailable = isAvailable;
        this.isSelected = false;
    }

    public String getTime() { return time; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) {
        isAvailable = available;
    }

}