package com.example.doctorapp_ttjs;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class AppointmentsListAdapter extends ArrayAdapter<AppointmentModel> {

    private final Context context;
    private final ArrayList<AppointmentModel> appointments;

    public AppointmentsListAdapter(@NonNull Context context, @NonNull ArrayList<AppointmentModel> appointments) {
        super(context, -1, appointments);
        this.context = context;
        this.appointments = appointments;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        try {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View rowView = inflater.inflate(R.layout.appointment_row, parent, false);

            TextView tvApptDocInitials = rowView.findViewById(R.id.tvApptDocInitials);
            TextView tvApptDoctor = rowView.findViewById(R.id.tvApptDoctor);
            TextView tvApptQualifications = rowView.findViewById(R.id.tvApptQualifications);
            TextView tvApptSpecialty = rowView.findViewById(R.id.tvApptSpecialty);
            TextView tvApptHospital = rowView.findViewById(R.id.tvApptHospital);
            TextView tvApptExperience = rowView.findViewById(R.id.tvApptExperience);
            TextView tvApptRating = rowView.findViewById(R.id.tvApptRating);
            TextView tvApptStatus = rowView.findViewById(R.id.tvApptStatus);
            TextView tvApptDetails = rowView.findViewById(R.id.tvApptDetails);

            AppointmentModel appointment = appointments.get(position);

            if (appointment.getDoctorName() == null || appointment.getPatientName() == null) {
                return rowView;
            }

            String[] nameParts = appointment.getDoctorName().split(" ");
            String initials = "";
            for (String part : nameParts) {
                if (!part.toLowerCase().equals("dr.") && !part.isEmpty()) {
                    initials += part.charAt(0);
                }
            }
            tvApptDocInitials.setText(initials.toUpperCase());

            tvApptDoctor.setText(appointment.getDoctorName());
            tvApptQualifications.setText(appointment.getQualifications());
            tvApptSpecialty.setText(appointment.getSpecialty());
            tvApptHospital.setText(appointment.getAttendingHospital());
            tvApptExperience.setText(appointment.getExperience() + " yrs");
            tvApptRating.setText(appointment.getRating() + " (" + appointment.getReviewCount() + ")");
            tvApptStatus.setText("Paid: ৳" + appointment.getFee());

            String appointmentDetails = String.format(
                    "Date: %s, at %s\nPatient: %s - %s - %s",
                    appointment.getDate(),
                    appointment.getTime(),
                    appointment.getPatientName(),
                    appointment.getRelation(),
                    appointment.getPatientPhone()
            );
            tvApptDetails.setText(appointmentDetails);

            setSpecialtyColors(tvApptDocInitials, appointment.getSpecialty());

            return rowView;

        } catch (Exception e) {
            e.printStackTrace();
            return convertView != null ? convertView : new View(context);
        }
    }

    private void setSpecialtyColors(TextView tvInitials, String specialty) {
        switch (specialty.toLowerCase()) {
            case "child specialist":
            case "pediatrics":
                tvInitials.setBackgroundColor(Color.parseColor("#E3F2FD"));
                tvInitials.setTextColor(Color.parseColor("#1976D2"));
                break;
            case "orthopedist":
            case "ortho":
                tvInitials.setBackgroundColor(Color.parseColor("#F3E5F5"));
                tvInitials.setTextColor(Color.parseColor("#9C27B0"));
                break;
            case "dermatologist":
                tvInitials.setBackgroundColor(Color.parseColor("#FFE0B2"));
                tvInitials.setTextColor(Color.parseColor("#FF9800"));
                break;
            case "cardiologist":
                tvInitials.setBackgroundColor(Color.parseColor("#E8F5E8"));
                tvInitials.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "neurosurgeon":
                tvInitials.setBackgroundColor(Color.parseColor("#FFE0B2"));
                tvInitials.setTextColor(Color.parseColor("#FF9800"));
                break;
            default:
                tvInitials.setBackgroundColor(Color.parseColor("#E0E0E0"));
                tvInitials.setTextColor(Color.parseColor("#666666"));
        }
    }
}
