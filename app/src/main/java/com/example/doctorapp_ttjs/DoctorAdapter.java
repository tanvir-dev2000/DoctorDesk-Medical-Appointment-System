package com.example.doctorapp_ttjs;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class DoctorAdapter extends ArrayAdapter<Doctor> {

    private final Context context;
    private final ArrayList<Doctor> values;

    public DoctorAdapter(@NonNull Context context, @NonNull ArrayList<Doctor> items) {
        super(context, -1, items);
        this.context = context;
        this.values = items;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.doctor_row, parent, false);

        TextView tvInitials = rowView.findViewById(R.id.tvDoctorInitials);
        TextView tvName = rowView.findViewById(R.id.tvDoctorName);
        TextView tvQualifications = rowView.findViewById(R.id.tvDoctorQualifications);
        TextView tvSpecialty = rowView.findViewById(R.id.tvSpecialtyTag);
        TextView tvHospital = rowView.findViewById(R.id.tvHospital);
        TextView tvExperience = rowView.findViewById(R.id.tvExperience);
        TextView tvRating = rowView.findViewById(R.id.tvRating);
        TextView tvFee = rowView.findViewById(R.id.tvFeeInfo);
        Button btnAppointment = rowView.findViewById(R.id.btnAppointment);

        Doctor doctor = values.get(position);

        String[] nameParts = doctor.getName().split(" ");
        String initials = "";
        for (String part : nameParts) {
            if (!part.toLowerCase().equals("dr.")) {
                initials += part.charAt(0);
            }
        }

        tvInitials.setText(initials.toUpperCase());
        tvName.setText(doctor.getName());
        tvQualifications.setText(doctor.getQualifications());
        tvSpecialty.setText(doctor.getSpecialty());
        tvHospital.setText(doctor.getHospital());
        tvExperience.setText(doctor.getExperience());
        tvRating.setText(doctor.getRating() + " (" + doctor.getReviewCount() + ")");
        tvFee.setText("Fee: ৳" + doctor.getFee() + " (inc. VAT)");

        btnAppointment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sp = context.getSharedPreferences("doctor_app_prefs", Context.MODE_PRIVATE);
                boolean isLoggedIn = sp.getBoolean("is_logged_in", false);
                String userId = sp.getString("user_id", "");

                if (isLoggedIn && !userId.isEmpty()) {
                    Intent intent = new Intent(context, appointment.class);
                    intent.putExtra("doctor_id", doctor.getId());
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "Please login first to book an appointment", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(context, login.class);
                    context.startActivity(intent);
                }
            }
        });

        setInitialsBackground(tvInitials, doctor.getSpecialty());

        return rowView;
    }

    private void setInitialsBackground(TextView tvInitials, String specialty) {

        switch (specialty.toLowerCase()) {
            case "child specialist":
            case "pediatrics":
                tvInitials.setBackgroundColor(0xFFE3F2FD);
                tvInitials.setTextColor(0xFF1976D2);
                break;
            case "orthopedist":
            case "ortho":
                tvInitials.setBackgroundColor(0xFFF3E5F5);
                tvInitials.setTextColor(0xFF9C27B0);
                break;
            case "dermatologist":
                tvInitials.setBackgroundColor(0xFFFFE0B2);
                tvInitials.setTextColor(0xFFFF9800);
                break;
            case "cardiologist":
                tvInitials.setBackgroundColor(0xFFE8F5E8);
                tvInitials.setTextColor(0xFF4CAF50);
                break;
            case "neurosurgeon":
                tvInitials.setBackgroundColor(0xFFFFE0B2);
                tvInitials.setTextColor(0xFFFF9800);
                break;
            default:
                tvInitials.setBackgroundColor(0xFFE0E0E0);
                tvInitials.setTextColor(0xFF666666);
        }
    }
}
