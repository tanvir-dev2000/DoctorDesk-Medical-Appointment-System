package com.example.doctorapp_ttjs;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;

public class signup extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword, etPhone, etDOB, etHeightFeet, etHeightInch, etWeight;
    private TextView tvError;
    private Button btnSignUp, btnLogin;
    private FirebaseFirestore db;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etRe_pass);
        etPhone = findViewById(R.id.etPhone);
        etDOB = findViewById(R.id.etDOB);
        etHeightFeet = findViewById(R.id.etHeightFeet);
        etHeightInch = findViewById(R.id.etHeightInch);
        etWeight = findViewById(R.id.etWeight);
        tvError = findViewById(R.id.tvError);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogin = findViewById(R.id.btnLogin);

        db = FirebaseFirestore.getInstance();
        sp = getSharedPreferences("doctor_app_prefs", MODE_PRIVATE);

        etDOB.setFocusable(false);
        etDOB.setClickable(true);
        etDOB.setCursorVisible(false);
    }

    private void setupClickListeners() {
        etDOB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDateOfBirthPicker();
            }
        });

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (handleSignUpValidation()) {
                    tvError.setText("");
                    performSignUp();
                }
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private boolean handleSignUpValidation() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String heightFeetStr = etHeightFeet.getText().toString().trim();
        String heightInchStr = etHeightInch.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        etName.setError(null);
        etEmail.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
        etPhone.setError(null);
        etDOB.setError(null);
        etHeightFeet.setError(null);
        etHeightInch.setError(null);
        etWeight.setError(null);

        if (name.length() < 2) {
            etName.setError("Name must be at least 2 characters");
            tvError.setText("Name must be at least 2 characters");
            Toast.makeText(this, "Name must be at least 2 characters", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            tvError.setText("Email is required");
            Toast.makeText(this, "Email is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!isValidEmailAddress(email)) {
            etEmail.setError("Invalid email format");
            tvError.setText("Invalid email format");
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            tvError.setText("Password must be at least 6 characters");
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            tvError.setText("Passwords do not match");
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!phone.isEmpty() && phone.length() != 11) {
            etPhone.setError("Phone must be 11 digits");
            tvError.setText("Phone must be 11 digits");
            Toast.makeText(this, "Phone must be 11 digits", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!heightFeetStr.isEmpty() || !heightInchStr.isEmpty()) {
            if (heightFeetStr.isEmpty()) {
                etHeightFeet.setError("Height (feet) is required");
                tvError.setText("Height (feet) is required");
                Toast.makeText(this, "Height (feet) is required", Toast.LENGTH_SHORT).show();
                return false;
            }

            if (heightInchStr.isEmpty()) {
                etHeightInch.setError("Height (inches) is required");
                tvError.setText("Height (inches) is required");
                Toast.makeText(this, "Height (inches) is required", Toast.LENGTH_SHORT).show();
                return false;
            }

            try {
                int feet = Integer.parseInt(heightFeetStr);
                int inches = Integer.parseInt(heightInchStr);

                if (feet < 0 || feet > 8) {
                    etHeightFeet.setError("Invalid feet value (0-8)");
                    tvError.setText("Invalid feet value (0-8)");
                    Toast.makeText(this, "Invalid feet value (0-8)", Toast.LENGTH_SHORT).show();
                    return false;
                }

                if (inches < 0 || inches > 11) {
                    etHeightInch.setError("Invalid inches value (0-11)");
                    tvError.setText("Invalid inches value (0-11)");
                    Toast.makeText(this, "Invalid inches value (0-11)", Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (NumberFormatException e) {
                etHeightFeet.setError("Enter valid numbers");
                etHeightInch.setError("Enter valid numbers");
                tvError.setText("Enter valid numbers for height");
                Toast.makeText(this, "Enter valid numbers for height", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!weightStr.isEmpty()) {
            try {
                float weight = Float.parseFloat(weightStr);
                if (weight < 20 || weight > 300) {
                    etWeight.setError("Enter valid weight (20-300 kg)");
                    tvError.setText("Enter valid weight (20-300 kg)");
                    Toast.makeText(this, "Enter valid weight (20-300 kg)", Toast.LENGTH_SHORT).show();
                    return false;
                }
            } catch (NumberFormatException e) {
                etWeight.setError("Enter valid number for weight");
                tvError.setText("Enter valid number for weight");
                Toast.makeText(this, "Enter valid number for weight", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        return true;
    }

    public boolean isValidEmailAddress(String email) {
        String ePattern = "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@((\\[[0-9]{1,3}\\." +
                "[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\])|(([a-zA-Z\\-0-9]+\\.)+[a-zA-Z]{2,}))$";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(ePattern);
        java.util.regex.Matcher m = p.matcher(email);
        return m.matches();
    }

    private void showDateOfBirthPicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -18);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
                        etDOB.setText(selectedDate);
                        etDOB.setError(null);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void performSignUp() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String dob = etDOB.getText().toString().trim();
        String heightFeetStr = etHeightFeet.getText().toString().trim();
        String heightInchStr = etHeightInch.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        String heightCombined;
        if (!heightFeetStr.isEmpty() && !heightInchStr.isEmpty()) {
            int feet = Integer.parseInt(heightFeetStr);
            int inches = Integer.parseInt(heightInchStr);
            heightCombined = feet + "' " + inches + "\"";
        } else {
            heightCombined = "";
        }


        UserProfile userProfile = new UserProfile(name, email, password, phone, dob, heightCombined, weightStr);
        String userId = userProfile.getId();

        db.collection("users").document(userId)
                .set(userProfile)
                .addOnSuccessListener(aVoid -> {

                    SharedPreferences.Editor editor = sp.edit()
                            .putString("user_id", userId)
                            .putString("user_name", name)
                            .putString("user_email", email)
                            .putString("user_phone", phone)
                            .putString("user_dob", dob)
                            .putString("user_height", heightCombined)
                            .putString("user_weight", weightStr)
                            .putBoolean("is_logged_in", true);

                    editor.apply();

                    Toast.makeText(signup.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    tvError.setText("Account creation failed: " + e.getMessage());
                    Toast.makeText(signup.this, "Account creation failed", Toast.LENGTH_SHORT).show();
                });
    }
}
