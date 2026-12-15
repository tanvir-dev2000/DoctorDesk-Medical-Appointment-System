# DoctorDesk

DoctorDesk is an Android app for discovering doctors and booking appointments for yourself or a family member. Patients can create an account, browse a locally seeded doctor directory, choose an appointment date and time, and manage family profiles and saved appointments.

## Features

- **Sign up and sign in:** Create a profile with contact and optional height/weight details, then sign in with email and password.
- **Doctor directory:** Browse five sample doctors, their specialties, qualifications, hospitals, experience, ratings, and fees.
- **Appointment booking:** Select a future date and a 15-minute time slot between 5:00 PM and 9:45 PM. Choose yourself or a saved family member as the patient, review patient details, and confirm the booking.
- **Booking rules and fees:** Prevent duplicate bookings for the same patient and doctor on one date, and prevent a user from booking two appointments at the same time. “Report only” and “visited last week” options apply fee discounts.
- **Account management:** View profile information, add family members, review appointments, and log out.
- **Local and cloud data:** SQLite stores the doctor directory, appointments, and family members locally. Firestore stores user profiles and appointment/family-member records; profile data is also cached in SharedPreferences.

## Screenshots

The screenshots below show the implemented app flows. Open an image in a new tab to view it at full size.

| Home and doctor directory | Sign in |
| --- | --- |
| ![DoctorDesk home screen and doctor list](screenshots/home.png) | ![DoctorDesk sign-in screen](screenshots/sign_in.png) |

| Sign up | Booking for yourself |
| --- | --- |
| ![DoctorDesk sign-up form](screenshots/sign_up.png) | ![Appointment form for the signed-in user](screenshots/appointing_for_myself.png) |

| Booking for a family member | Appointment confirmation and account |
| --- | --- |
| ![Appointment form for a family member](screenshots/appointing_for_others.png) | ![Account with family members and upcoming appointment](screenshots/appointment_confirmation.png) |

![DoctorDesk account information](screenshots/account_information.png)

## Tech stack

- Native Android app written in Java with XML layouts
- Android Gradle Plugin and Gradle Kotlin DSL
- Firebase Cloud Firestore
- SQLite (`SQLiteOpenHelper`) for local data
- SharedPreferences for the signed-in profile and session state

## Requirements

- Android Studio with Android SDK 36
- JDK 11
- Android device or emulator running Android 13 (API 33) or newer
- A Firebase project with Cloud Firestore enabled

## Build and run

1. Clone this repository and open it in Android Studio.
2. Register the Android app (`com.example.doctorapp_ttjs`) in your Firebase project, enable Cloud Firestore, and place the project's `google-services.json` in the `app/` directory. Do not commit project-specific Firebase configuration or credentials.
3. Sync the Gradle project, then run the `app` configuration on a device or emulator.

To build a debug APK from the repository root:

```bash
./gradlew assembleDebug
```

## Data collections

The app reads and writes these Firestore collections:

- `users` — user profiles
- `appointments` — appointment records
- `family_members` — family-member records

Doctors are currently sample records inserted into the local SQLite database on first launch; they are not loaded from Firestore.

## Project structure

```text
app/src/main/java/com/example/doctorapp_ttjs/  Activities, models, adapters, and SQLite helper
app/src/main/res/layout/                       Screen and list-item layouts
screenshots/                                   App screenshots
```

## Implementation notes

This README describes the code currently in the repository. The accompanying course report also discusses possible Android components and future business plans; features such as Firebase Authentication, a remote doctor catalog, push notifications, and provider subscriptions are not implemented in this app. The current sign-in flow checks profiles stored in Firestore, while the app uses Toast messages for brief feedback.

This is a course/demo project, not a production healthcare service. Its custom sign-in flow stores SHA-256 password hashes in Firestore rather than using Firebase Authentication. Review authentication, Firestore access rules, and sensitive-data handling before deployment; do not use real patient information with an unreviewed configuration.
