package com.example.doctorapp_ttjs;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class DoctorDB extends SQLiteOpenHelper {

    public DoctorDB(Context context) {
        super(context, "DoctorAppDB.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        System.out.println("DB@OnCreate");

        // Existing doctors table
        String doctorSql = "CREATE TABLE doctors ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT,"
                + "qualifications TEXT,"
                + "specialty TEXT,"
                + "hospital TEXT,"
                + "experience TEXT,"
                + "rating TEXT,"
                + "reviewCount TEXT,"
                + "fee INTEGER)";
        db.execSQL(doctorSql);

        String appointmentSql = "CREATE TABLE appointments ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "firebase_id TEXT UNIQUE,"
                + "doctor_id INTEGER,"
                + "user_id TEXT,"
                + "date TEXT,"
                + "time TEXT,"
                + "patient_name TEXT,"
                + "patient_phone TEXT,"
                + "patient_relation TEXT,"
                + "is_report INTEGER,"
                + "fee INTEGER,"
                + "is_synced INTEGER DEFAULT 0,"
                + "created_at INTEGER,"
                + "doctor_name TEXT,"
                + "attending_hospital TEXT,"
                + "specialty TEXT,"
                + "patient_weight TEXT,"
                + "patient_height TEXT,"
                + "FOREIGN KEY(doctor_id) REFERENCES doctors(id))";
        db.execSQL(appointmentSql);

        String familySql = "CREATE TABLE family_members ("
                + "id TEXT PRIMARY KEY UNIQUE,"
                + "user_id TEXT,"
                + "name TEXT,"
                + "phone TEXT,"
                + "date_of_birth TEXT,"
                + "weight TEXT,"
                + "height TEXT,"
                + "relation TEXT,"
                + "is_synced INTEGER DEFAULT 0,"
                + "created_at INTEGER)";
        db.execSQL(familySql);

        insertDefaultDoctors(db);
    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS doctors");
        onCreate(db);
    }

    private void insertDefaultDoctors(SQLiteDatabase db) {
        insertDoctor(db, new Doctor("Dr. Mithun Sarker", "MBBS, BCS (Health), DCH (Pediatrics)",
                "Child Specialist", "Shaheed Suhrawardy Medical College Hospital",
                "11+ Years", "5", "2309", 400));

        insertDoctor(db, new Doctor("Dr. Mamunur Rashid", "MBBS, BCS (Health), MS (Ortho), FCPS (Surgery)",
                "Orthopedist", "Kurmitola General Hospital, Dhaka Cantonment",
                "12+ Years", "5", "106", 400));

        insertDoctor(db, new Doctor("Dr. Rima Roy", "MBBS, FCPS (Dermatology)",
                "Dermatologist", "Dhaka Medical College Hospital",
                "9+ Years", "4.8", "841", 500));

        // Example of doctors with same name
        insertDoctor(db, new Doctor("Dr. S.M. Azad", "MBBS, MS (Neuro Surgery)",
                "Neurosurgeon", "Central Hospital",
                "10+ Years", "4.6", "267", 700));

        insertDoctor(db, new Doctor("Dr. S.M. Azad", "MBBS, MD (Cardiology)",
                "Cardiologist", "Bangabandhu Sheikh Mujib Medical University",
                "15+ Years", "4.9", "524", 600));
    }

    public long insertFamilyMember(FamilyMember member) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", member.getId());
        values.put("user_id", member.getUserId());
        values.put("name", member.getName());
        values.put("phone", member.getPhone());
        values.put("date_of_birth", member.getDateOfBirth());
        values.put("weight", member.getWeight());
        values.put("height", member.getHeight());
        values.put("relation", member.getRelation());
        values.put("is_synced", member.isSynced() ? 1 : 0);
        values.put("created_at", member.getCreatedAt());

        long result = db.insert("family_members", null, values);
        db.close();
        return result;
    }

    public ArrayList<FamilyMember> getFamilyMembers(String userId) {
        ArrayList<FamilyMember> familyMembers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM family_members WHERE user_id = ? ORDER BY created_at DESC",
                new String[]{userId}
        );

        if (cursor.moveToFirst()) {
            do {
                FamilyMember member = new FamilyMember();
                member.setId(cursor.getString(cursor.getColumnIndexOrThrow("id")));
                member.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
                member.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                member.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
                member.setDateOfBirth(cursor.getString(cursor.getColumnIndexOrThrow("date_of_birth")));
                member.setWeight(cursor.getString(cursor.getColumnIndexOrThrow("weight")));
                member.setHeight(cursor.getString(cursor.getColumnIndexOrThrow("height")));
                member.setRelation(cursor.getString(cursor.getColumnIndexOrThrow("relation")));
                member.setSynced(cursor.getInt(cursor.getColumnIndexOrThrow("is_synced")) == 1);
                member.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("created_at")));

                familyMembers.add(member);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return familyMembers;
    }

    public ArrayList<AppointmentModel> getUpcomingAppointments(String userId) {
        ArrayList<AppointmentModel> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM appointments WHERE user_id = ? ORDER BY created_at DESC",
                new String[]{userId}
        );

        Log.d("DB_DEBUG", "🔍 Found " + cursor.getCount() + " appointments for user: " + userId);

        if (cursor.moveToFirst()) {
            do {
                try {
                    AppointmentModel appointment = new AppointmentModel();

                    appointment.setId(cursor.getString(cursor.getColumnIndexOrThrow("id")));
                    appointment.setDoctorId(cursor.getInt(cursor.getColumnIndexOrThrow("doctor_id")));
                    appointment.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
                    appointment.setDate(cursor.getString(cursor.getColumnIndexOrThrow("date")));
                    appointment.setTime(cursor.getString(cursor.getColumnIndexOrThrow("time")));
                    appointment.setPatientName(cursor.getString(cursor.getColumnIndexOrThrow("patient_name")));
                    appointment.setPatientPhone(cursor.getString(cursor.getColumnIndexOrThrow("patient_phone")));
                    appointment.setRelation(cursor.getString(cursor.getColumnIndexOrThrow("patient_relation")));
                    appointment.setIsReport(cursor.getInt(cursor.getColumnIndexOrThrow("is_report")) == 1);
                    appointment.setFee(cursor.getInt(cursor.getColumnIndexOrThrow("fee")));
                    appointment.setDoctorName(cursor.getString(cursor.getColumnIndexOrThrow("doctor_name")));
                    appointment.setAttendingHospital(cursor.getString(cursor.getColumnIndexOrThrow("attending_hospital")));
                    appointment.setSpecialty(cursor.getString(cursor.getColumnIndexOrThrow("specialty")));

                    appointments.add(appointment);

                } catch (Exception e) {}
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return appointments;
    }

    public boolean validatePatientForDoctor(PatientSelection patient, String specialty, int age) {
        if (specialty.toLowerCase().contains("child specialist") && age > 16) {
            return false;
        }

        if (specialty.toLowerCase().contains("geriatric") && age < 65) {
            return false;
        }

        return true;
    }

    public void insertDoctor(SQLiteDatabase db, Doctor doctor) {
        ContentValues values = new ContentValues();
        values.put("name", doctor.getName());
        values.put("qualifications", doctor.getQualifications());
        values.put("specialty", doctor.getSpecialty());
        values.put("hospital", doctor.getHospital());
        values.put("experience", doctor.getExperience());
        values.put("rating", doctor.getRating());
        values.put("reviewCount", doctor.getReviewCount());
        values.put("fee", doctor.getFee());
        db.insert("doctors", null, values);
    }

    public ArrayList<Doctor> getAllDoctors() {
        ArrayList<Doctor> doctors = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM doctors", null);

        if (cursor.moveToFirst()) {
            do {
                Doctor doctor = new Doctor(
                        cursor.getInt(0),    // id
                        cursor.getString(1), // name
                        cursor.getString(2), // qualifications
                        cursor.getString(3), // specialty
                        cursor.getString(4), // hospital
                        cursor.getString(5), // experience
                        cursor.getString(6), // rating
                        cursor.getString(7), // reviewCount
                        cursor.getInt(8)     // fee
                );
                doctors.add(doctor);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return doctors;
    }

    public Doctor getDoctorById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM doctors WHERE id = ?", new String[]{String.valueOf(id)});

        Doctor doctor = null;
        if (cursor.moveToFirst()) {
            doctor = new Doctor(
                    cursor.getInt(0),    // id
                    cursor.getString(1), // name
                    cursor.getString(2), // qualifications
                    cursor.getString(3), // specialty
                    cursor.getString(4), // hospital
                    cursor.getString(5), // experience
                    cursor.getString(6), // rating
                    cursor.getString(7), // reviewCount
                    cursor.getInt(8)     // fee
            );
        }
        cursor.close();
        db.close();
        return doctor;
    }

    public long bookAppointmentWithSync(int doctorId, String userId, String date, String time,
                                        String patientName, String patientPhone, String relation,
                                        boolean isReport, int fee, String doctorName,
                                        String attendingHospital, String specialty,
                                        String patientWeight, String patientHeight) {
        if (isTimeSlotBooked(doctorId, date, time)) {
            return -1;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("doctor_id", doctorId);
        values.put("user_id", userId);
        values.put("date", date);
        values.put("time", time);
        values.put("patient_name", patientName);
        values.put("patient_phone", patientPhone);
        values.put("patient_relation", relation);
        values.put("is_report", isReport ? 1 : 0);
        values.put("fee", fee);
        values.put("is_synced", 0);
        values.put("created_at", System.currentTimeMillis());

        values.put("doctor_name", doctorName);
        values.put("attending_hospital", attendingHospital);
        values.put("specialty", specialty);
        values.put("patient_weight", patientWeight);
        values.put("patient_height", patientHeight);

        long result = db.insert("appointments", null, values);
        db.close();
        return result;
    }

    public boolean isTimeSlotBooked(int doctorId, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND date = ? AND time = ?",
                new String[]{String.valueOf(doctorId), date, time});

        boolean isBooked = false;
        if (cursor.moveToFirst()) {
            isBooked = cursor.getInt(0) > 0;
        }
        cursor.close();
        db.close();
        return isBooked;
    }


    public ArrayList<String> getBookedTimeSlots(int doctorId, String date) {
        ArrayList<String> bookedSlots = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT time FROM appointments WHERE doctor_id = ? AND date = ?",
                new String[]{String.valueOf(doctorId), date});

        if (cursor.moveToFirst()) {
            do {
                bookedSlots.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return bookedSlots;
    }

    public boolean hasExistingAppointmentWithDoctor(String userId, String date, int doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND date = ? AND doctor_id = ?",
                new String[]{userId, date, String.valueOf(doctorId)}
        );

        boolean hasAppointment = false;
        if (cursor.moveToFirst()) {
            hasAppointment = cursor.getInt(0) > 0;
        }

        cursor.close();
        db.close();
        return hasAppointment;
    }

    public boolean hasPatientBookedDoctorOnDate(String loggedInUserId, String patientName, int doctorId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND patient_name = ? AND doctor_id = ? AND date = ?",
                new String[]{loggedInUserId, patientName, String.valueOf(doctorId), date}
        );

        boolean hasAppointment = false;
        if (cursor.moveToFirst()) {
            hasAppointment = cursor.getInt(0) > 0;
        }

        cursor.close();
        db.close();
        return hasAppointment;
    }

    public String getPatientAppointmentDetailsWithDoctorOnDate(String loggedInUserId, String patientName, int doctorId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT time FROM appointments WHERE user_id = ? AND patient_name = ? AND doctor_id = ? AND date = ? LIMIT 1",
                new String[]{loggedInUserId, patientName, String.valueOf(doctorId), date}
        );

        String appointmentTime = "";
        if (cursor.moveToFirst()) {
            appointmentTime = cursor.getString(0);
        }

        cursor.close();
        db.close();
        return appointmentTime;
    }

    public String getExistingAppointmentWithDoctor(String userId, String date, int doctorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT time, doctor_name FROM appointments WHERE user_id = ? AND date = ? AND doctor_id = ? LIMIT 1",
                new String[]{userId, date, String.valueOf(doctorId)}
        );

        String appointmentDetails = "";
        if (cursor.moveToFirst()) {
            String time = cursor.getString(0);
            String doctorName = cursor.getString(1);
            appointmentDetails = "at " + time + " with " + doctorName;
        }

        cursor.close();
        db.close();
        return appointmentDetails;
    }

    public boolean hasExistingAppointmentAtTime(String userId, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM appointments WHERE user_id = ? AND date = ? AND time = ?",
                new String[]{userId, date, time}
        );

        boolean hasAppointment = false;
        if (cursor.moveToFirst()) {
            hasAppointment = cursor.getInt(0) > 0;
        }

        cursor.close();
        db.close();
        return hasAppointment;
    }

    public String getExistingAppointmentAtTime(String userId, String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT doctor_name, specialty FROM appointments WHERE user_id = ? AND date = ? AND time = ? LIMIT 1",
                new String[]{userId, date, time}
        );

        String appointmentDetails = "";
        if (cursor.moveToFirst()) {
            String doctorName = cursor.getString(0);
            String specialty = cursor.getString(1);
            appointmentDetails = doctorName + " (" + specialty + ")";
        }

        cursor.close();
        db.close();
        return appointmentDetails;
    }

    public long addOrUpdateAppointment(AppointmentModel appointment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Add all fields including Firebase ID
        values.put("firebase_id", appointment.getFirebaseId());
        values.put("doctor_id", appointment.getDoctorId());
        values.put("user_id", appointment.getUserId());
        values.put("date", appointment.getDate());
        values.put("time", appointment.getTime());
        values.put("patient_name", appointment.getPatientName());
        values.put("patient_phone", appointment.getPatientPhone());
        values.put("patient_relation", appointment.getRelation());
        values.put("is_report", appointment.getIsReport() ? 1 : 0);
        values.put("fee", appointment.getFee());
        values.put("is_synced", 1);
        values.put("created_at", appointment.getCreatedAt());
        values.put("doctor_name", appointment.getDoctorName());
        values.put("attending_hospital", appointment.getAttendingHospital());
        values.put("specialty", appointment.getSpecialty());
        values.put("patient_weight", appointment.getPatientWeight());
        values.put("patient_height", appointment.getPatientHeight());

        long result = db.insertWithOnConflict("appointments", null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return result;
    }


    public long addOrUpdateFamilyMember(FamilyMember member) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("id", member.getId());
        values.put("user_id", member.getUserId());
        values.put("name", member.getName());
        values.put("phone", member.getPhone());
        values.put("date_of_birth", member.getDateOfBirth());
        values.put("weight", member.getWeight());
        values.put("height", member.getHeight());
        values.put("relation", member.getRelation());
        values.put("is_synced", 1);
        values.put("created_at", member.getCreatedAt());

        long result = db.insertWithOnConflict("family_members", null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return result;
    }


}

