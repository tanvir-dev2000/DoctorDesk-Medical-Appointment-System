package com.example.doctorapp_ttjs;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Calendar;

public class appointment extends AppCompatActivity {

    private String doctorName, doctorQualifications, doctorSpecialty, doctorHospital;
    private String doctorExperience, doctorRating, doctorReviews;
    private int doctorFee;

    private TextView tvDoctorTitle, tvDocName, tvDocQualifications, tvSpecialtyBadge, tvDocHospital;
    private TextView tvDocExperience, tvDocRating, tvDocFee, tvExpectedFee,tvCalculatedFee;

    private TextView tvReportDC, tvVisitedDC;

    private EditText etAppointmentDate, etPatientName, etWeightKg, etHeightFeet;
    private EditText etHeightInch, etPhone, etDateOfBirth;
    private Spinner spinnerPatient;
    private ArrayList<PatientSelection> patientList;
    private PatientSelection selectedPatient;
    private ArrayAdapter<PatientSelection> patientAdapter;


    private CheckBox cbVisitedWithinWeek, cbReportOnly;

    private Button btnConfirmAppointment, btnCancel;
    private GridView gridTimeSlots;

    private SharedPreferences sp;
    private TimeSlotAdapter timeSlotAdapter;
    private ArrayList<TimeSlot> timeSlots;
    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment);

        Intent intent = getIntent();
        int doctorId = intent.getIntExtra("doctor_id", -1);
        if (doctorId == -1) {
            finish();
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                DoctorDB db = new DoctorDB(appointment.this);
                Doctor selectedDoctor = db.getDoctorById(doctorId);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (selectedDoctor == null) {
                            finish();
                            return;
                        }

                        doctorName = selectedDoctor.getName();
                        doctorQualifications = selectedDoctor.getQualifications();
                        doctorSpecialty = selectedDoctor.getSpecialty();
                        doctorHospital = selectedDoctor.getHospital();
                        doctorExperience = selectedDoctor.getExperience();
                        doctorRating = selectedDoctor.getRating();
                        doctorReviews = selectedDoctor.getReviewCount();
                        doctorFee = selectedDoctor.getFee();

                        initializeViews();
                        initializeData();
                        setupClickListeners();
                        displayDoctorInfo();
                    }
                });
            }
        }).start();
    }

    private void initializeViews() {

        tvDoctorTitle = findViewById(R.id.tvDoctorTitle);
        tvDocName = findViewById(R.id.tvDocName);
        tvDocQualifications = findViewById(R.id.tvDocQualifications);
        tvSpecialtyBadge = findViewById(R.id.tvSpecialtyBadge);
        tvDocHospital = findViewById(R.id.tvDocHospital);
        tvDocExperience = findViewById(R.id.tvDocExperience);
        tvDocRating = findViewById(R.id.tvDocRating);
        tvDocFee = findViewById(R.id.tvDocFee);
        tvExpectedFee = findViewById(R.id.tvExpectedFee);

        tvReportDC = findViewById(R.id.tvReportDC);
        tvVisitedDC = findViewById(R.id.tvVisitedDC);
        tvVisitedDC = findViewById(R.id.tvVisitedDC);
        spinnerPatient = findViewById(R.id.spinnerPatient);
        etPatientName = findViewById(R.id.etPatientName);
        patientList = new ArrayList<>();

        etAppointmentDate = findViewById(R.id.etAppointmentDate);
        etPatientName = findViewById(R.id.etPatientName);
        etWeightKg = findViewById(R.id.etWeightKg);
        etHeightFeet = findViewById(R.id.etHeightFeet);
        etHeightInch = findViewById(R.id.etHeightInch);
        etPhone = findViewById(R.id.etPhone);
        etDateOfBirth = findViewById(R.id.etDateOfBirth);

        tvCalculatedFee = findViewById(R.id.tvCalculatedFee);

        cbVisitedWithinWeek = findViewById(R.id.cbVisitedWithinWeek);
        cbReportOnly = findViewById(R.id.cbReportOnly);

        btnConfirmAppointment = findViewById(R.id.btnConfirmAppointment);
        btnCancel = findViewById(R.id.btnCancel);
        gridTimeSlots = findViewById(R.id.gridTimeSlots);

        sp = getSharedPreferences("doctor_app_prefs", MODE_PRIVATE);
        tvDoctorTitle.setText(doctorName);
        loadPatientList();
    }

    private void loadPatientList() {
        String userId = sp.getString("user_id", "");

        PatientSelection userPatient = new PatientSelection(
                userId,
                sp.getString("user_name", "User"),
                sp.getString("user_phone", ""),
                sp.getString("user_dob", ""),
                sp.getString("user_weight", ""),
                sp.getString("user_height", ""),
                "Self"
        );
        patientList.add(userPatient);

        new Thread(() -> {
            DoctorDB db = new DoctorDB(this);
            ArrayList<FamilyMember> familyMembers = db.getFamilyMembers(userId);

            runOnUiThread(() -> {
                for (FamilyMember member : familyMembers) {
                    PatientSelection patient = new PatientSelection(
                            member.getId(), member.getName(), member.getPhone(),
                            member.getDateOfBirth(), member.getWeight(), member.getHeight(),
                            member.getRelation()
                    );
                    patientList.add(patient);
                }

                setupSpinner();
            });
        }).start();
    }

    private void setupSpinner() {
        patientAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, patientList);
        patientAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPatient.setAdapter(patientAdapter);

        spinnerPatient.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPatient = patientList.get(position);
                fillPatientFields(selectedPatient);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerPatient.setSelection(0);
    }

    private void fillPatientFields(PatientSelection patient) {
        etPatientName.setText(patient.getName());
        etPhone.setText(patient.getPhone());
        etDateOfBirth.setText(patient.getDateOfBirth());
        etWeightKg.setText(patient.getWeight());

        if (patient.getHeight() != null && patient.getHeight().contains("'")) {
            String[] parts = patient.getHeight().split("'");
            etHeightFeet.setText(parts[0].trim());
            if (parts.length > 1) {
                etHeightInch.setText(parts[1].replace("\"", "").trim());
            }
        }
    }

    private void initializeData() {

        timeSlots = generateTimeSlots();
        timeSlotAdapter = new TimeSlotAdapter(this, timeSlots);
        gridTimeSlots.setAdapter(timeSlotAdapter);

    }

    private void setupClickListeners() {

        etAppointmentDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAppointmentDatePicker();
            }
        });

        etDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDateOfBirthPicker();
            }
        });

        if (cbReportOnly != null) {
            cbReportOnly.setOnCheckedChangeListener(new CheckBox.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    updateExpectedFeeAndDiscounts();
                }
            });
        }

        if (cbVisitedWithinWeek != null) {
            cbVisitedWithinWeek.setOnCheckedChangeListener(new CheckBox.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    updateExpectedFeeAndDiscounts();
                }
            });
        }

        btnConfirmAppointment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmAppointment();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to dashboard
            }
        });

        gridTimeSlots.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                TimeSlot selectedSlot = timeSlots.get(position);
                if (selectedSlot.isAvailable()) {
                    selectedTime = selectedSlot.getTime();
                    timeSlotAdapter.setSelectedPosition(position);
                    timeSlotAdapter.notifyDataSetChanged();
                }
            }
        });
    }

    private void updateExpectedFeeAndDiscounts() {
        int baseFee = doctorFee;
        int finalFee = baseFee;
        int reportDiscount = 0;
        int visitedDiscount = 0;

        if (cbReportOnly != null && cbReportOnly.isChecked()) {
            reportDiscount = (int) (baseFee * 0.3);
            finalFee = baseFee - reportDiscount;
        }

        if (cbVisitedWithinWeek != null && cbVisitedWithinWeek.isChecked()) {
            visitedDiscount = (int) (finalFee * 0.2);
            finalFee = finalFee - visitedDiscount;
        }

        tvCalculatedFee.setText("Expected Fee: ৳" + finalFee + " (inc. VAT)");

        if (tvReportDC != null) {
            if (reportDiscount > 0) {
                tvReportDC.setText("Report Only Discount: -৳" + reportDiscount);
                tvReportDC.setVisibility(View.VISIBLE);
                tvReportDC.setTextColor(0xFF4CAF50);
            } else {
                tvReportDC.setVisibility(View.GONE);
            }
        }

        if (tvVisitedDC != null) {
            if (visitedDiscount > 0) {
                tvVisitedDC.setText("Visited Within Week Discount: -৳" + visitedDiscount);
                tvVisitedDC.setVisibility(View.VISIBLE);
                tvVisitedDC.setTextColor(0xFF4CAF50);
            } else {
                tvVisitedDC.setVisibility(View.GONE);
            }
        }
    }

    private void confirmAppointment() {
        if (!handleAppointmentValidation()) {
            return;
        }

        if (selectedPatient != null) {
            DoctorDB db = new DoctorDB(this);

            if (!db.validatePatientForDoctor(selectedPatient, doctorSpecialty, selectedPatient.getAge())) {
                if (doctorSpecialty.toLowerCase().contains("child specialist") && selectedPatient.getAge() > 16) {
                    Toast.makeText(this, selectedPatient.getName() + " is " + selectedPatient.getAge() +
                            " years old. Child specialists treat patients 16 years and under.", Toast.LENGTH_LONG).show();
                    return;
                }

                if (doctorSpecialty.toLowerCase().contains("geriatric") && selectedPatient.getAge() < 65) {
                    Toast.makeText(this, selectedPatient.getName() + " is " + selectedPatient.getAge() +
                            " years old. Geriatricians treat patients 65 years and older.", Toast.LENGTH_LONG).show();
                    return;
                }
            }
        }

        String userId = sp.getString("user_id", "");
        if (userId.isEmpty()) {
            Toast.makeText(this, "Please login to book appointment", Toast.LENGTH_SHORT).show();
            return;
        }

        final int doctorId = getDoctorIdFromIntent();
        final String patientName = selectedPatient != null ? selectedPatient.getName() : etPatientName.getText().toString().trim();

        new Thread(new Runnable() {
            @Override
            public void run() {
                DoctorDB db = new DoctorDB(appointment.this);

                boolean hasPatientBookedDoctorOnDate = db.hasPatientBookedDoctorOnDate(userId, patientName, doctorId, selectedDate);
                String existingAppointmentTime;

                if (hasPatientBookedDoctorOnDate) {
                    existingAppointmentTime = db.getPatientAppointmentDetailsWithDoctorOnDate(userId, patientName, doctorId, selectedDate);
                } else {
                    existingAppointmentTime = "";
                }

                boolean hasAppointmentAtTime = db.hasExistingAppointmentAtTime(userId, selectedDate, selectedTime);
                String timeConflictDetails;

                if (hasAppointmentAtTime) {
                    timeConflictDetails = db.getExistingAppointmentAtTime(userId, selectedDate, selectedTime);
                } else {
                    timeConflictDetails = "";
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        if (hasPatientBookedDoctorOnDate) {
                            Toast.makeText(appointment.this,
                                    "🚫 Booking Restriction\n\n" +
                                            patientName + " already has an appointment with " + doctorName +
                                            " on " + selectedDate + " at " + existingAppointmentTime + ".\n\n" +
                                            "📋 Rule: One patient can only book the same doctor once per day.\n\n" +
                                            "Please choose:\n• Different date with " + doctorName + "\n• Different doctor on " + selectedDate,
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        if (hasAppointmentAtTime) {
                            Toast.makeText(appointment.this,
                                    patientName + " already has an appointment at " + selectedTime + " on " + selectedDate +
                                            " with " + timeConflictDetails + ".\n" +
                                            "Please choose a different time slot.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        proceedWithBooking();
                    }
                });
            }
        }).start();
    }



    private void proceedWithBooking() {
        String userId = sp.getString("user_id", "");
        final String patientName = etPatientName.getText().toString().trim();
        final String phone = etPhone.getText().toString().trim();

        final String relation = selectedPatient != null ? selectedPatient.getRelation() : "Self";

        final boolean isReport = cbReportOnly != null && cbReportOnly.isChecked();
        final boolean visitedWithinWeek = cbVisitedWithinWeek != null && cbVisitedWithinWeek.isChecked();
        final int finalFee = calculateFinalFee();
        final int docId = getDoctorIdFromIntent();

        final String patientWeight = etWeightKg.getText().toString().trim();
        final String patientHeight = etHeightFeet.getText().toString().trim() + "' " +
                etHeightInch.getText().toString().trim() + "\"";

        AppointmentModel appointment = new AppointmentModel(
                docId, userId, selectedDate, selectedTime,
                patientName, phone, relation, isReport, finalFee,
                doctorName, doctorHospital, doctorSpecialty,
                patientWeight, patientHeight
        );

        new Thread(new Runnable() {
            @Override
            public void run() {
                DoctorDB db = new DoctorDB(appointment.this);

                long localId = db.bookAppointmentWithSync(
                        docId, userId, selectedDate, selectedTime,
                        patientName, phone, relation, isReport, finalFee,
                        doctorName, doctorHospital, doctorSpecialty,
                        patientWeight, patientHeight
                );

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (localId > 0) {
                            FirebaseFirestore.getInstance()
                                    .collection("appointments")
                                    .add(appointment)
                                    .addOnSuccessListener(documentReference -> {
                                        Toast.makeText(appointment.this,
                                                "Appointment booked successfully!", Toast.LENGTH_LONG).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(appointment.this,
                                                "Appointment saved locally, will sync later", Toast.LENGTH_SHORT).show();
                                        finish();
                                    });
                        } else {
                            Toast.makeText(appointment.this,
                                    "Time slot no longer available", Toast.LENGTH_SHORT).show();
                            loadAvailableTimeSlots(selectedDate, getDoctorIdFromIntent());
                        }
                    }
                });
            }
        }).start();
    }

    private int calculateFinalFee() {
        int baseFee = doctorFee;
        int finalFee = baseFee;

        if (cbReportOnly != null && cbReportOnly.isChecked()) {
            finalFee = (int) (finalFee * 0.7);
        }
        if (cbVisitedWithinWeek != null && cbVisitedWithinWeek.isChecked()) {
            finalFee = (int) (finalFee * 0.8);
        }

        return finalFee;
    }

    private ArrayList<TimeSlot> generateTimeSlots() {
        ArrayList<TimeSlot> slots = new ArrayList<>();
        for (int hour = 17; hour < 22; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                String time = formatTo12Hour(hour, minute);
                slots.add(new TimeSlot(time, true));
            }
        }
        return slots;
    }

    private String formatTo12Hour(int hour, int minute) {
        int displayHour = hour;
        String ampm = "AM";
        if (hour == 0) {
            displayHour = 12;
        } else if (hour < 12) {
            ampm = "AM";
        } else if (hour == 12) {
            ampm = "PM";
        } else {
            displayHour = hour - 12;
            ampm = "PM";
        }
        return String.format("%d:%02d %s", displayHour, minute, ampm);
    }

    private void loadAvailableTimeSlots(String date, int doctorId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                DoctorDB db = new DoctorDB(appointment.this);
                ArrayList<String> bookedSlots = db.getBookedTimeSlots(doctorId, date);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        for (TimeSlot slot : timeSlots) {
                            boolean isBooked = bookedSlots.contains(slot.getTime());
                            slot.setAvailable(!isBooked);
                        }
                        timeSlotAdapter.notifyDataSetChanged();
                    }
                });
            }
        }).start();
    }

    private void showAppointmentDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                        etAppointmentDate.setText(selectedDate);
                        loadAvailableTimeSlots(selectedDate, getDoctorIdFromIntent());
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMinDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }

    private void showDateOfBirthPicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -18);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int dayOfMonth) {
                        String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                        etDateOfBirth.setText(date);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.show();
    }

    private void displayDoctorInfo() {
        tvDocName.setText(doctorName);
        tvDocQualifications.setText(doctorQualifications);
        tvSpecialtyBadge.setText(doctorSpecialty);
        tvDocHospital.setText(doctorHospital);
        tvDocExperience.setText(doctorExperience);
        tvDocRating.setText(doctorRating + " (" + doctorReviews + ")");
        tvDocFee.setText("Fee: ৳" + doctorFee);
        updateExpectedFeeAndDiscounts();
    }

    private boolean handleAppointmentValidation() {
        String patientName = etPatientName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        etPatientName.setError(null);
        etPhone.setError(null);

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select appointment date", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select appointment time", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (patientName.length() < 2) {
            etPatientName.setError("Patient name must be at least 2 characters");
            Toast.makeText(this, "Patient name must be at least 2 characters", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (phone.length() != 11) {
            etPhone.setError("Phone must be 11 digits");
            Toast.makeText(this, "Phone must be 11 digits", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private int getDoctorIdFromIntent() {
        return getIntent().getIntExtra("doctor_id", -1);
    }
}
