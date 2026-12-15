package com.example.doctorapp_ttjs;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;

public class AddFamily extends AppCompatActivity {

    private EditText etName, etWeight, etHeightFeet, etHeightInch, etPhone, etDOB;
    private TextView tvError;
    private Button btnBack, btnSave;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_family);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {

        etName = findViewById(R.id.etName);
        etWeight = findViewById(R.id.etWeight);
        etHeightFeet = findViewById(R.id.etHeightFeet);
        etHeightInch = findViewById(R.id.etHeightInch);
        etPhone = findViewById(R.id.etPhone);
        etDOB = findViewById(R.id.etDOB);
        tvError = findViewById(R.id.tvError);
        btnBack = findViewById(R.id.btnBack);
        btnSave = findViewById(R.id.btnSave);

        sp = getSharedPreferences("doctor_app_prefs", MODE_PRIVATE);

        etDOB.setFocusable(false);
        etDOB.setClickable(true);
        etDOB.setCursorVisible(false);
    }

    private void setupClickListeners() {
        etDOB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndSave();
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    etDOB.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void validateAndSave() {

        String name = etName.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();
        String heightFeet = etHeightFeet.getText().toString().trim();
        String heightInch = etHeightInch.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String dob = etDOB.getText().toString().trim();

        tvError.setVisibility(View.GONE);
        tvError.setText("");

        if (name.isEmpty()) {
            showError("Please enter full name");
            etName.requestFocus();
            return;
        }

        if (name.length() < 2) {
            showError("Name must be at least 2 characters");
            etName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            showError("Please enter phone number");
            etPhone.requestFocus();
            return;
        }

        if (phone.length() != 11 || !phone.matches("\\d+")) {
            showError("Please enter a valid 11-digit phone number");
            etPhone.requestFocus();
            return;
        }

        if (dob.isEmpty()) {
            showError("Please select date of birth");
            return;
        }

        String height = "";
        if (!heightFeet.isEmpty()) {
            height += heightFeet + "'";
        }
        if (!heightInch.isEmpty()) {
            if (!height.isEmpty()) {
                height += " ";
            }
            height += heightInch + "\"";
        }

        if (!weight.isEmpty() && !weight.toLowerCase().contains("kg")) {
            weight += " kg";
        }

        String userId = sp.getString("user_id", "");
        FamilyMember familyMember = new FamilyMember(userId, name, phone, dob, weight, height, "Family Member");

        saveFamilyMember(familyMember);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void saveFamilyMember(FamilyMember familyMember) {

        btnSave.setEnabled(false);
        btnSave.setText("Saving...");
        tvError.setVisibility(View.GONE);

        new Thread(new Runnable() {
            @Override
            public void run() {
                DoctorDB db = new DoctorDB(AddFamily.this);
                long result = db.insertFamilyMember(familyMember);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        btnSave.setEnabled(true);
                        btnSave.setText("Save");

                        if (result > 0) {
                            syncToFirestore(familyMember);
                        } else {
                            showError("Failed to save family member");
                        }
                    }
                });
            }
        }).start();
    }

    private void syncToFirestore(FamilyMember familyMember) {
        FirebaseFirestore.getInstance()
                .collection("family_members")
                .add(familyMember)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(AddFamily.this,
                            "Family member added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AddFamily.this,
                            "Saved locally. Will sync when online.", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

}
