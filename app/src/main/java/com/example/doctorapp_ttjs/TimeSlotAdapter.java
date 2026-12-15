package com.example.doctorapp_ttjs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class TimeSlotAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<TimeSlot> timeSlots;
    private int selectedPosition = -1;

    public TimeSlotAdapter(Context context, ArrayList<TimeSlot> timeSlots) {
        this.context = context;
        this.timeSlots = timeSlots;
    }

    @Override
    public int getCount() {
        return timeSlots.size();
    }

    @Override
    public Object getItem(int position) {
        return timeSlots.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.timeslot_row, parent, false);
        }

        TextView tvTimeSlot = convertView.findViewById(R.id.tvTimeSlot);
        TimeSlot timeSlot = timeSlots.get(position);

        tvTimeSlot.setText(timeSlot.getTime());

        if (!timeSlot.isAvailable()) {
            tvTimeSlot.setBackgroundColor(0xFFCCCCCC);
            tvTimeSlot.setTextColor(0xFF666666);
            tvTimeSlot.setEnabled(false);
        } else if (position == selectedPosition) {
            tvTimeSlot.setBackgroundColor(0xFF4CAF50);
            tvTimeSlot.setTextColor(0xFFFFFFFF);
            tvTimeSlot.setEnabled(true);
        } else {
            tvTimeSlot.setBackgroundColor(0xFFF0F0F0);
            tvTimeSlot.setTextColor(0xFF000000);
            tvTimeSlot.setEnabled(true);
        }

        return convertView;
    }
}
