package com.example.test3;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.gms.tasks.Task;
import android.view.View;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.FirebaseNetworkException;

public class AuthActivity extends AppCompatActivity {
    public static class Form extends ViewModel {
        boolean registering;
        Task<?> request;
        String requestedName = "";
    }

    private FirebaseAuth auth;
    private Form form;
    private EditText name, email, password;
    private TextView title, status;
    private Button submit, switchMode;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_auth);
        auth = FirebaseAuth.getInstance();
        form = new ViewModelProvider(this).get(Form.class);
        name = findViewById(R.id.fullName);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        title = findViewById(R.id.title);
        status = findViewById(R.id.status);
        submit = findViewById(R.id.submit);
        switchMode = findViewById(R.id.switchMode);
        switchMode.setOnClickListener(v -> {
            form.registering = !form.registering;
            form.requestedName = "";
            password.setText("");
            status.setText("");
            render();
        });
        submit.setOnClickListener(v -> authenticate());
        render();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (form.request != null) observeRequest();
        else if (auth.getCurrentUser() != null && !needsName()) openDashboard();
        else render();
    }

    private boolean needsName() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && (user.getDisplayName() == null || user.getDisplayName().trim().isEmpty());
    }

    private void render() {
        boolean enabled = form.request == null;
        boolean profileOnly = needsName();
        name.setVisibility(form.registering || profileOnly ? View.VISIBLE : View.GONE);
        name.setEnabled(enabled);
        email.setVisibility(profileOnly ? View.GONE : View.VISIBLE);
        password.setVisibility(profileOnly ? View.GONE : View.VISIBLE);
        switchMode.setVisibility(profileOnly ? View.GONE : View.VISIBLE);
        title.setText(profileOnly ? "What should we call you?" : form.registering ? "Create a TripMate account" : "Log in to TripMate");
        submit.setText(profileOnly ? "Save name" : form.registering ? "Register" : "Log in");
        switchMode.setText(form.registering ? "Already registered? Log in" : "Create an account");
        submit.setEnabled(enabled);
        switchMode.setEnabled(enabled);
        email.setEnabled(enabled);
        password.setEnabled(enabled);
        if (!enabled) status.setText("Connecting…");
    }

    private void authenticate() {
        if (needsName() || form.registering) {
            form.requestedName = name.getText().toString().trim();
            if (form.requestedName.isEmpty()) {
                name.setError("Enter your name.");
                name.requestFocus();
                return;
            }
        }
        if (needsName()) {
            saveName();
            return;
        }
        String address = email.getText().toString().trim();
        String secret = password.getText().toString();
        if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            email.setError("Enter a valid email address.");
            email.requestFocus();
            return;
        }
        if (secret.isEmpty() || (form.registering && secret.length() < 6)) {
            password.setError(form.registering ? "Use at least 6 characters." : "Enter your password.");
            password.requestFocus();
            return;
        }
        form.request = form.registering
                ? auth.createUserWithEmailAndPassword(address, secret)
                : auth.signInWithEmailAndPassword(address, secret);
        render();
        observeRequest();
    }

    private void saveName() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) { render(); return; }
        form.request = user.updateProfile(new UserProfileChangeRequest.Builder()
                .setDisplayName(form.requestedName).build());
        render();
        observeRequest();
    }

    private void observeRequest() {
        form.request.addOnCompleteListener(this, task -> {
            if (task != form.request) return;
            form.request = null;
            if (task.isSuccessful()) {
                if (needsName()) {
                    if (!form.requestedName.isEmpty()) saveName();
                    else { render(); status.setText(""); }
                } else openDashboard();
                return;
            }
            render();
            Exception failure = task.getException();
            if (failure instanceof FirebaseNetworkException) status.setText("Check your internet connection and try again.");
            else if (failure instanceof FirebaseAuthWeakPasswordException)
                status.setText(((FirebaseAuthWeakPasswordException) failure).getReason());
            else {
                String code = failure instanceof FirebaseAuthException
                        ? ((FirebaseAuthException) failure).getErrorCode()
                        : failure == null ? "Unknown error" : failure.getClass().getSimpleName();
                String detail = failure == null ? null : failure.getLocalizedMessage();
                status.setText(detail == null ? code : code + "\n" + detail);
            }
        });
    }

    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
