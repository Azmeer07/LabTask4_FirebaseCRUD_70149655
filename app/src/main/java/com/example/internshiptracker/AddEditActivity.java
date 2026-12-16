package com.example.internshiptracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Scenario 1, steps 3-4 (Create) and Scenario 2, step 3 (Update).
 * One screen in two modes: with no APP_ID extra it creates with push() + setValue(),
 * with an APP_ID extra it edits with updateChildren() on the same id.
 */
public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_APP_ID = "APP_ID";

    private static final String[] STATUSES = {"Applied", "Interview", "Offer", "Rejected"};

    private EditText etCompany, etRole, etNotes;
    private Spinner spStatus;
    private Button btnDate;

    private DatabaseReference appsRef;
    private String appId;            // null means create mode
    private String appliedOn = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etCompany = findViewById(R.id.etCompany);
        etRole = findViewById(R.id.etRole);
        etNotes = findViewById(R.id.etNotes);
        spStatus = findViewById(R.id.spStatus);
        btnDate = findViewById(R.id.btnDate);

        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, STATUSES));

        // The private node of the signed-in student: users/<uid>/applications
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        appsRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("applications");

        btnDate.setOnClickListener(v -> pickDate());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());

        // Intent extra (Lab 8) tells this screen which record to edit
        appId = getIntent().getStringExtra(EXTRA_APP_ID);
        if (appId == null) {
            setTitle("Add Application");
        } else {
            setTitle("Edit Application");
            loadExisting();
        }
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            appliedOn = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            btnDate.setText("Applied on: " + appliedOn);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** Edit mode: read the record once and fill the fields. */
    private void loadExisting() {
        appsRef.child(appId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                InternshipApplication app = snapshot.getValue(InternshipApplication.class);
                if (app == null) {
                    Toast.makeText(AddEditActivity.this,
                            "That application no longer exists", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                etCompany.setText(app.getCompany());
                etRole.setText(app.getRole());
                etNotes.setText(app.getNotes());

                appliedOn = app.getAppliedOn() == null ? "" : app.getAppliedOn();
                btnDate.setText("Applied on: " + (appliedOn.isEmpty() ? "pick a date" : appliedOn));

                int pos = Arrays.asList(STATUSES).indexOf(app.getStatus());
                if (pos >= 0) spStatus.setSelection(pos);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AddEditActivity.this,
                        error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void save() {
        String company = etCompany.getText().toString().trim();
        String role = etRole.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String status = (String) spStatus.getSelectedItem();

        if (company.isEmpty()) {
            etCompany.setError("Company is required");
            etCompany.requestFocus();
            return;
        }
        if (role.isEmpty()) {
            etRole.setError("Role is required");
            etRole.requestFocus();
            return;
        }

        if (appId == null) {
            createApplication(company, role, status, notes);
        } else {
            updateApplication(company, role, status, notes);
        }
    }

    /** C - Create: push() makes the unique id, setValue() writes the whole object. */
    private void createApplication(String company, String role, String status, String notes) {
        String id = appsRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, "Could not create an id", Toast.LENGTH_LONG).show();
            return;
        }

        InternshipApplication app =
                new InternshipApplication(id, company, role, status, appliedOn, notes);

        appsRef.child(id).setValue(app)
                .addOnSuccessListener(x -> {
                    Toast.makeText(this, "Application added", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }

    /** U - Update: only the edited fields change, the id stays as it is. Never push(). */
    private void updateApplication(String company, String role, String status, String notes) {
        Map<String, Object> map = new HashMap<>();
        map.put("company", company);
        map.put("role", role);
        map.put("status", status);
        map.put("appliedOn", appliedOn);
        map.put("notes", notes);

        appsRef.child(appId).updateChildren(map)
                .addOnSuccessListener(x -> {
                    Toast.makeText(this, "Application updated", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
