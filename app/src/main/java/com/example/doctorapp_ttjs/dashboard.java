package com.example.doctorapp_ttjs;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class dashboard extends AppCompatActivity {

    private TextView tvUserName, tvWelcome, tvUserDOB, tvUserEmail;
    private Button btnGoLogin, btnViewAccount;
    private LinearLayout pnlLoggedIn, pnlLoggedOut;
    private ListView listDoctors;
    private SharedPreferences sp;
    private ArrayList<Doctor> doctorList;
    private DoctorAdapter doctorAdapter;
    private DoctorDB db;
    private boolean isSyncing = false;

    private FirebaseFirestore firestore;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        firestore = FirebaseFirestore.getInstance();

        initializeViews();
        initializeData();
        checkLoginStatus();
        setupClickListeners();
    }

    private void initializeViews() {
        tvUserName = findViewById(R.id.tvUserName);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserDOB = findViewById(R.id.tvUserDOB);
        btnGoLogin = findViewById(R.id.btnGoLogin);
        btnViewAccount = findViewById(R.id.btnViewAccount);
        pnlLoggedIn = findViewById(R.id.pnlLoggedIn);
        pnlLoggedOut = findViewById(R.id.pnlLoggedOut);
        listDoctors = findViewById(R.id.listDoctors);

        sp = getSharedPreferences("doctor_app_prefs", MODE_PRIVATE);
        db = new DoctorDB(this);
    }

    private void initializeData() {
        doctorList = db.getAllDoctors();
        doctorAdapter = new DoctorAdapter(this, doctorList);
        listDoctors.setAdapter(doctorAdapter);
    }

    private void checkLoginStatus() {
        boolean isLoggedIn = sp.getBoolean("is_logged_in", false);
        String userId = sp.getString("user_id", "");

        Log.d("DASHBOARD", "Checking login - isLoggedIn: " + isLoggedIn);

        if (isLoggedIn && !userId.isEmpty()) {

            pnlLoggedIn.setVisibility(View.VISIBLE);
            pnlLoggedOut.setVisibility(View.GONE);
            loadUserProfileFromFirestore(userId);
            syncDataFromFirebase(userId);

        } else {

            pnlLoggedIn.setVisibility(View.GONE);
            pnlLoggedOut.setVisibility(View.VISIBLE);
            if (tvWelcome != null) {
                tvWelcome.setText("Please sign in to book appointments");
            }
        }
    }

    private void syncDataFromFirebase(String userId) {
        if (isSyncing) {
            return;
        }

        isSyncing = true;

        syncAppointmentsFromFirebase(userId, () -> {
            syncFamilyMembersFromFirebase(userId, () -> {
                isSyncing = false;
                Intent intent = new Intent("SYNC_COMPLETE");
                sendBroadcast(intent);
            });
        });
    }

    private void syncAppointmentsFromFirebase(String userId, Runnable onComplete) {
        Log.d("SYNC", "Starting appointment sync for user: " + userId);

        firestore.collection("appointments")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Log.d("SYNC", "Firebase query success. Documents found: " + queryDocumentSnapshots.size());

                    if (!queryDocumentSnapshots.isEmpty()) {
                        new Thread(() -> {
                            DoctorDB database = new DoctorDB(dashboard.this);
                            int syncedCount = 0;

                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                try {
                                    AppointmentModel appointment = new AppointmentModel();

                                    appointment.setFirebaseId(doc.getId());
                                    appointment.setId(doc.getId());

                                    appointment.setUserId(doc.getString("userId"));
                                    appointment.setDoctorId(doc.getLong("doctorId") != null ? doc.getLong("doctorId").intValue() : 0);
                                    appointment.setDate(doc.getString("date"));
                                    appointment.setTime(doc.getString("time"));
                                    appointment.setPatientName(doc.getString("patientName"));
                                    appointment.setPatientPhone(doc.getString("patientPhone"));
                                    appointment.setRelation(doc.getString("relation"));
                                    appointment.setFee(doc.getLong("fee") != null ? doc.getLong("fee").intValue() : 0);
                                    appointment.setDoctorName(doc.getString("doctorName"));
                                    appointment.setAttendingHospital(doc.getString("attendingHospital"));
                                    appointment.setSpecialty(doc.getString("specialty"));
                                    appointment.setPatientWeight(doc.getString("patientWeight"));
                                    appointment.setPatientHeight(doc.getString("patientHeight"));
                                    appointment.setIsReport(doc.getBoolean("isReport") != null ? doc.getBoolean("isReport") : false);
                                    appointment.setCreatedAt(doc.getLong("createdAt") != null ? doc.getLong("createdAt") : System.currentTimeMillis());

                                    long result = database.addOrUpdateAppointment(appointment);
                                    if (result > 0) {
                                        syncedCount++;
                                    }

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            final int finalCount = syncedCount;
                            runOnUiThread(() -> {
                                if (onComplete != null) onComplete.run();
                            });
                        }).start();
                    } else {
                        if (onComplete != null) onComplete.run();
                    }
                })
                .addOnFailureListener(e -> {

                    e.printStackTrace();
                    if (onComplete != null) onComplete.run();
                });
    }

    private void syncFamilyMembersFromFirebase(String userId, Runnable onComplete) {
        firestore.collection("family_members")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        new Thread(() -> {
                            DoctorDB database = new DoctorDB(dashboard.this);

                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                try {
                                    FamilyMember member = doc.toObject(FamilyMember.class);
                                    if (member != null) {
                                        member.setId(doc.getId());
                                        database.addOrUpdateFamilyMember(member);
                                    }
                                } catch (Exception e) {
                                    Log.e("SYNC", "Error syncing family member: " + e.getMessage());
                                }
                            }
                            runOnUiThread(() -> {
                                Log.d("SYNC", " Family members synced from Firebase to SQLite");
                                if (onComplete != null) onComplete.run();
                            });
                        }).start();
                    } else {
                        Log.d("SYNC", "No family members found in Firebase for user: " + userId);
                        if (onComplete != null) onComplete.run();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("SYNC", "Failed to sync family members from Firebase: " + e.getMessage());
                    if (onComplete != null) onComplete.run();
                });
    }

    private void loadUserProfileFromFirestore(String userId) {
        firestore.collection("users").document(userId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        UserProfile profile = document.toObject(UserProfile.class);
                        if (profile != null) {
                            tvUserName.setText(profile.getName());
                            tvUserEmail.setText(profile.getEmail());
                            tvUserDOB.setText(profile.getDob());

                            sp.edit()
                                    .putString("user_name", profile.getName())
                                    .putString("user_email", profile.getEmail())
                                    .putString("user_phone", profile.getPhone())
                                    .putString("user_dob", profile.getDob())
                                    .apply();
                        } else {
                            fallbackToLocalData();
                        }
                    } else {
                        fallbackToLocalData();
                    }
                })
                .addOnFailureListener(e -> {
                    fallbackToLocalData();
                });
    }

    private void fallbackToLocalData() {
        tvUserName.setText(sp.getString("user_name", "User"));
        tvUserEmail.setText(sp.getString("user_email", ""));
        tvUserDOB.setText(sp.getString("user_dob", ""));
    }

    private void setupClickListeners() {
        btnGoLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(dashboard.this, login.class);
                startActivity(intent);
            }
        });

        btnViewAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(dashboard.this, account.class);
                startActivity(intent);
            }
        });

        listDoctors.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Doctor selectedDoctor = doctorList.get(position);
                Intent intent = new Intent(dashboard.this, appointment.class);
                intent.putExtra("doctor_id", selectedDoctor.getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkLoginStatus();
    }
}
