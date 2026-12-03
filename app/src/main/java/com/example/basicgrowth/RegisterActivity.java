package com.example.basicgrowth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private EditText registerEmailEditText, registerPasswordEditText, confirmPasswordEditText;
    private Button registerButton;
    private TextView loginRedirectText;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        registerEmailEditText = findViewById(R.id.registerEmailEditText);
        registerPasswordEditText = findViewById(R.id.registerPasswordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        PasswordToggle.attach(registerPasswordEditText);
        PasswordToggle.attach(confirmPasswordEditText);
        loginRedirectText = findViewById(R.id.loginRedirectText);

        registerButton.setOnClickListener(v -> createAccount());

        loginRedirectText.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void createAccount() {
        String email = registerEmailEditText.getText().toString().trim();
        String password = registerPasswordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            registerEmailEditText.setError("Email is required");
            registerEmailEditText.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            registerEmailEditText.setError("Enter a valid email address");
            registerEmailEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            registerPasswordEditText.setError("Password is required");
            registerPasswordEditText.requestFocus();
            return;
        }

        if (password.length() < 6) {
            registerPasswordEditText.setError("Password must be at least 6 characters");
            registerPasswordEditText.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            confirmPasswordEditText.requestFocus();
            return;
        }

        registerButton.setEnabled(false);
        registerButton.setText("Creating account...");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    registerButton.setEnabled(true);
                    registerButton.setText("Create Account");

                    if (task.isSuccessful()) {
                        mAuth.signOut();

                        Toast.makeText(
                                RegisterActivity.this,
                                "Account created! Please sign in with your new credentials.",
                                Toast.LENGTH_LONG
                        ).show();

                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                        intent.putExtra("REGISTERED_EMAIL", email);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed.";
                        Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}