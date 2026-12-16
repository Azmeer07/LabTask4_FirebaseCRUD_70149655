# UOL Internship Tracker

Lab Task No. 04 - Firebase Realtime Database CRUD
Mobile Application Development (CS02310), Section S

Student: Azmeer Arif
SAP ID: 70149655

## What you must do before it runs

1. Open the project in Android Studio (File > Open, pick this folder) and let Gradle sync.
2. In the Firebase Console, create a project and add an Android app with the package
   name `com.example.internshiptracker`.
3. Download `google-services.json` and put it in `app/`. It is in `.gitignore`
   on purpose and must not be pushed to GitHub (Lab 9).
4. Authentication > Sign-in method > enable Email/Password.
5. Realtime Database > Create database.
6. Realtime Database > Rules > paste `database.rules.json` from this folder > Publish.

## Where each part of the task lives

| Task step | File |
|---|---|
| S1.2 - login, register, SharedPreferences | `LoginActivity.java`, `activity_login.xml` |
| S1.3 - model class | `InternshipApplication.java` |
| S1.3 - form, Spinner, DatePickerDialog | `AddEditActivity.java`, `activity_add_edit.xml` |
| S1.4 - Create, push() + setValue() | `AddEditActivity.createApplication()` |
| S2.1 - card and adapter | `item_application.xml`, `ApplicationAdapter.java` |
| S2.2 - live Read | `MainActivity.attachReadListener()` |
| S2.3 - Update, updateChildren() | `AddEditActivity.updateApplication()` |
| S2.4 - Delete with UNDO | `MainActivity.confirmDelete()` / `delete()` |
| S2.5 - Logout | `MainActivity.onOptionsItemSelected()`, `menu_main.xml` |

## Data layout

    users/<uid>/applications/<push key>
        id, company, role, status, appliedOn, notes
