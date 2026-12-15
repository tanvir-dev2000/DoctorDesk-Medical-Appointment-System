package com.example.doctorapp_ttjs;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class login extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private TextView tvError;
    private Button btnLogin, btnSignUp;
    private SharedPreferences sp;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        checkSavedCredentials();
        setupClickListeners();
    }

    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignUp = findViewById(R.id.btnSignup);

        sp = getSharedPreferences("doctor_app_prefs", MODE_PRIVATE);
        db = FirebaseFirestore.getInstance();
    }

    private void checkSavedCredentials() {
        boolean rememberMe = sp.getBoolean("remember_me", false);
        boolean keepLoggedIn = sp.getBoolean("keep_logged_in", false);
        boolean isLoggedIn = sp.getBoolean("is_logged_in", false);

        if (rememberMe) {
            String savedEmail = sp.getString("saved_email", "");
            String savedPassword = sp.getString("saved_password", "");

            if (!savedEmail.isEmpty() && !savedPassword.isEmpty()) {
                etEmail.setText(savedEmail);
                etPassword.setText(savedPassword);
            }
        }

        if (keepLoggedIn && isLoggedIn) {
            String savedEmail = sp.getString("saved_email", "");
            String savedPassword = sp.getString("saved_password", "");

            if (!savedEmail.isEmpty() && !savedPassword.isEmpty()) {

                performAutoLogin(savedEmail, savedPassword);
            }
        }
    }


    private void setupClickListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(login.this, signup.class);
                startActivity(intent);
            }
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            tvError.setText("Email is required");
            Toast.makeText(this, "Email is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            tvError.setText("Password is required");
            Toast.makeText(this, "Password is required", Toast.LENGTH_SHORT).show();
            return;
        }

        etEmail.setError(null);
        etPassword.setError(null);
        tvError.setText("");

        db.collection("users")
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        QueryDocumentSnapshot document = (QueryDocumentSnapshot) task.getResult().getDocuments().get(0);
                        UserProfile userProfile = document.toObject(UserProfile.class);

                        if (UserProfile.verifyPassword(password, userProfile.getPassword())) {

                            saveLoginSession(userProfile, email, password);
                            Toast.makeText(login.this, "Login successful!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {

                            tvError.setText("Invalid email or password");
                            Toast.makeText(login.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        }
                    } else {

                        tvError.setText("Account doesn't exist. Please sign up first.");
                        Toast.makeText(login.this, "Account doesn't exist. Please sign up first.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    tvError.setText("Login failed: " + e.getMessage());
                    Toast.makeText(login.this, "Login failed. Please try again.", Toast.LENGTH_SHORT).show();
                });
    }

    private void performAutoLogin(String email, String password) {

        db.collection("users")
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        QueryDocumentSnapshot document = (QueryDocumentSnapshot) task.getResult().getDocuments().get(0);
                        UserProfile userProfile = document.toObject(UserProfile.class);

                        if (UserProfile.verifyPassword(password, userProfile.getPassword())) {
                            saveLoginSession(userProfile, email, password);
                            Toast.makeText(login.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                });
    }

    private void saveLoginSession(UserProfile userProfile, String email, String password) {
        SharedPreferences.Editor editor = sp.edit()
                .putString("user_id", userProfile.getId())
                .putString("user_name", userProfile.getName())
                .putString("user_email", userProfile.getEmail())
                .putString("user_phone", userProfile.getPhone())
                .putString("user_dob", userProfile.getDob())
                .putString("user_height", userProfile.getHeight())
                .putString("user_weight", userProfile.getWeight())
                .putBoolean("is_logged_in", true);

        editor.apply();
        Log.d("LOGIN", "User session saved - will stay logged in until logout");
    }




}
