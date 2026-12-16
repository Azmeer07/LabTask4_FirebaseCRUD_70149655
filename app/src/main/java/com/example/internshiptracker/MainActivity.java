package com.example.internshiptracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Scenario 2 - the live list.
 * R: addValueEventListener() keeps the list in step with the database by itself.
 * U: tapping a card opens AddEditActivity with the id in an Intent extra.
 * D: long-pressing a card confirms, removeValue()s it, and offers UNDO.
 */
public class MainActivity extends AppCompatActivity {

    private final List<InternshipApplication> applications = new ArrayList<>();

    private ApplicationAdapter adapter;
    private TextView tvEmpty;
    private View rootLayout;

    private DatabaseReference appsRef;
    private ValueEventListener valueListener;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("My Applications");

        tvEmpty = findViewById(R.id.tvEmpty);
        rootLayout = findViewById(R.id.rootLayout);

        RecyclerView rv = findViewById(R.id.rvApplications);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApplicationAdapter(applications, this::openEdit, this::confirmDelete);
        rv.setAdapter(adapter);

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditActivity.class)));

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        appsRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("applications");

        attachReadListener();
    }

    /** R - Read: this listener fires now and again after every change in the database. */
    private void attachReadListener() {
        valueListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applications.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    InternshipApplication app = child.getValue(InternshipApplication.class);
                    if (app != null) {
                        if (app.getId() == null) app.setId(child.getKey());
                        applications.add(app);
                    }
                }
                // push() keys sort oldest first, so reverse for newest first
                Collections.reverse(applications);
                adapter.notifyDataSetChanged();

                tvEmpty.setVisibility(applications.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Snackbar.make(rootLayout, error.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        };
        appsRef.addValueEventListener(valueListener);
    }

    /** U - Update: pass the id along so the same record is edited. */
    private void openEdit(InternshipApplication app) {
        Intent i = new Intent(this, AddEditActivity.class);
        i.putExtra(AddEditActivity.EXTRA_APP_ID, app.getId());
        startActivity(i);
    }

    /** D - Delete: confirm first. */
    private void confirmDelete(InternshipApplication app) {
        new AlertDialog.Builder(this)
                .setTitle("Delete application")
                .setMessage("Delete the application to " + app.getCompany() + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> delete(app))
                .show();
    }

    private void delete(InternshipApplication app) {
        final String id = app.getId();
        appsRef.child(id).removeValue()
                .addOnSuccessListener(x ->
                        Snackbar.make(rootLayout, "Application deleted", Snackbar.LENGTH_LONG)
                                // UNDO writes the same object back under the same id
                                .setAction("UNDO", v -> appsRef.child(id).setValue(app))
                                .show())
                .addOnFailureListener(e ->
                        Snackbar.make(rootLayout, e.getMessage(), Snackbar.LENGTH_LONG).show());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (valueListener != null) {
            appsRef.removeEventListener(valueListener);
        }
    }
}
