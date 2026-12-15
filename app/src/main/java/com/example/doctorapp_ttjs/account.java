package com.example.doctorapp_ttjs;

import androidx.appcompat.app.AppCompatActivity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class account extends AppCompatActivity {

    private SharedPreferences sp;
    private TextView tvUserInitials, tvUserName, tvUserEmail, tvUserWeight, tvUserHeight, tvUserPhone, tvUserDOB;
    private TextView tvNoAppointments;
    private ListView listFamilyMembers, listUpcomingAppointments;
    private Button btnAddFamily, btnLogout;

    private ArrayList<FamilyMember> familyMembers;
    private ArrayList<AppointmentModel> upcomingAppointments;
    private FamilyMemberAdapter familyAdapter;
    private AppointmentsListAdapter appointmentsAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        initializeViews();
        loadUserProfile();
        setupClickListeners();
        loadFamilyMembers();
        loadUpcomingAppointments();

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFamilyMembers();
        loadUpcomingAppointments();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    private void initializeViews() {
        sp = getSharedPreferences("doctor_app_prefs", MODE_PRIVATE);

        tvUserInitials = findViewById(R.id.tvUserInitials);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserWeight = findViewById(R.id.tvUserWeight);
        tvUserHeight = findViewById(R.id.tvUserHeight);
        tvUserPhone = findViewById(R.id.tvUserPhone);
        tvUserDOB = findViewById(R.id.tvUserDOB);

        listFamilyMembers = findViewById(R.id.listFamilyMembers);
        listUpcomingAppointments = findViewById(R.id.listUpcomingAppointments);
        tvNoAppointments = findViewById(R.id.tvNoAppointments);

        btnAddFamily = findViewById(R.id.btnAddFamily);
        btnLogout = findViewById(R.id.btnLogout);

        familyMembers = new ArrayList<>();
        upcomingAppointments = new ArrayList<>();
    }

    private void loadUserProfile() {
        String userName = sp.getString("user_name", "User");
        String userEmail = sp.getString("user_email", "user@example.com");
        String userPhone = sp.getString("user_phone", "01234567890");
        String userDOB = sp.getString("user_dob", "1990-01-01");
        String userWeight = sp.getString("user_weight", "70");
        String userHeight = sp.getString("user_height", "5'8\"");

        String[] nameParts = userName.split(" ");
        String initials = "";
        for (String part : nameParts) {
            if (!part.isEmpty()) {
                initials += part.charAt(0);
            }
        }


        tvUserInitials.setText(initials.toUpperCase());
        tvUserName.setText(userName);
        tvUserEmail.setText(userEmail);
        tvUserWeight.setText("⚖️ " + userWeight + " kg");
        tvUserHeight.setText("📏 " + userHeight);
        tvUserPhone.setText("📞 " + userPhone);
        tvUserDOB.setText("🎂 " + userDOB);
    }

    private void setupClickListeners() {
        btnAddFamily.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(account.this, AddFamily.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sp.edit().clear().apply();
                Toast.makeText(account.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadFamilyMembers() {
        String userId = sp.getString("user_id", "");

        new Thread(new Runnable() {
            @Override
            public void run() {
                DoctorDB db = new DoctorDB(account.this);
                ArrayList<FamilyMember> members = db.getFamilyMembers(userId);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        familyMembers.clear();
                        if (members != null) {
                            familyMembers.addAll(members);
                        }

                        if (familyAdapter == null) {
                            familyAdapter = new FamilyMemberAdapter(account.this, familyMembers);
                            listFamilyMembers.setAdapter(familyAdapter);
                        } else {
                            familyAdapter.notifyDataSetChanged();
                        }

                    }
                });
            }
        }).start();
    }

    private void loadUpcomingAppointments() {
        String userId = sp.getString("user_id", "");

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    DoctorDB db = new DoctorDB(account.this);
                    ArrayList<AppointmentModel> appointments = db.getUpcomingAppointments(userId);

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                upcomingAppointments.clear();

                                if (appointments != null && !appointments.isEmpty()) {
                                    upcomingAppointments.addAll(appointments);


                                    tvNoAppointments.setVisibility(View.GONE);
                                    listUpcomingAppointments.setVisibility(View.VISIBLE);

                                    if (appointmentsAdapter == null) {
                                        appointmentsAdapter = new AppointmentsListAdapter(account.this, upcomingAppointments);
                                        listUpcomingAppointments.setAdapter(appointmentsAdapter);
                                    } else {
                                        appointmentsAdapter.notifyDataSetChanged();
                                    }

                                } else {
                                    tvNoAppointments.setVisibility(View.VISIBLE);
                                    listUpcomingAppointments.setVisibility(View.GONE);
                                }

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

}
