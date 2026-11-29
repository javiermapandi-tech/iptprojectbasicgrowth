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

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText resetEmailEditText;
    private Button sendResetButton;
    private TextView backToLoginText;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        resetEmailEditText = findViewById(R.id.resetEmailEditText);
        sendResetButton = findViewById(R.id.sendResetButton);
        backToLoginText = findViewById(R.id.backToLoginText);

        String prefilledEmail = getIntent().getStringExtra("USER_EMAIL");
        if (prefilledEmail != null && !prefilledEmail.isEmpty()) {
            resetEmailEditText.setText(prefilledEmail);
        }

        sendResetButton.setOnClickListener(v -> resetPassword());

        backToLoginText.setOnClickListener(v -> navigateToLogin());
    }

    private void resetPassword() {
        String email = resetEmailEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            resetEmailEditText.setError("Email is required");
            resetEmailEditText.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            resetEmailEditText.setError("Enter a valid email address");
            resetEmailEditText.requestFocus();
            return;
        }

        sendResetButton.setEnabled(false);
        sendResetButton.setText("Sending...");

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    sendResetButton.setEnabled(true);
                    sendResetButton.setText("Send Reset Link");

                    if (task.isSuccessful()) {
                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Reset link sent! Check your email to renew your password, then sign in.",
                                Toast.LENGTH_LONG
                        ).show();
                        navigateToLogin();
                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Failed to send reset email.";
                        Toast.makeText(ForgotPasswordActivity.this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(ForgotPasswordActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}