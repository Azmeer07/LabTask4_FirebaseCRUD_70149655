package com.example.internshiptracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Scenario 1, step 2 - the launcher activity.
 * Register, log in, remember the email in SharedPreferences, and skip
 * the screen entirely when a user is already signed in.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String PREFS = "login_prefs";
    private static final String KEY_EMAIL = "saved_email";

    private EditText etEmail, etPassword;
    private CheckBox cbRemember;
    private ProgressBar progress;

    private FirebaseAuth auth;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        // Already signed in, so go straight to the list
        if (auth.getCurrentUser() != null) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        progress = findViewById(R.id.progress);

        // SharedPreferences (Lab 8) - fill in the remembered email
        String saved = prefs.getString(KEY_EMAIL, "");
        if (!saved.isEmpty()) {
            etEmail.setText(saved);
            cbRemember.setChecked(true);
        }

        findViewById(R.id.btnLogin).setOnClickListener(v -> submit(true));
        findViewById(R.id.btnRegister).setOnClickListener(v -> submit(false));
    }

    private void submit(boolean isLogin) {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (cbRemember.isChecked()) {
            prefs.edit().putString(KEY_EMAIL, email).apply();
        } else {
            prefs.edit().remove(KEY_EMAIL).apply();
        }

        setBusy(true);

        if (isLogin) {
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setBusy(false);
                        if (task.isSuccessful()) {
                            openMain();
                        } else {
                            showError(task.getException(), "Login failed");
                        }
                    });
        } else {
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setBusy(false);
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();
                            openMain();
                        } else {
                            showError(task.getException(), "Could not create the account");
                        }
                    });
        }
    }

    private void setBusy(boolean busy) {
        progress.setVisibility(busy ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnLogin).setEnabled(!busy);
        findViewById(R.id.btnRegister).setEnabled(!busy);
    }

    private void showError(Exception e, String fallback) {
        Toast.makeText(this, e != null ? e.getMessage() : fallback, Toast.LENGTH_LONG).show();
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
