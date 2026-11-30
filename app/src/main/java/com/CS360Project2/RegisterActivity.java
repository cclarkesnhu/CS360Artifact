package com.CS360Project2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    public static final String EXTRA_SETUP_MODE = "setup_mode";
    private static final int MIN_PASSWORD_LENGTH = 8;

    EditText regUsername, regPassword, regConfirmPassword;
    Button btnCreateAccount;
    TextView tvRegisterTitle;
    DatabaseHelper db;
    boolean setupMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);
        setupMode = getIntent().getBooleanExtra(EXTRA_SETUP_MODE, false);

        regUsername = findViewById(R.id.regUsername);
        regPassword = findViewById(R.id.regPassword);
        regConfirmPassword = findViewById(R.id.regConfirmPassword);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvRegisterTitle = findViewById(R.id.tvRegisterTitle);

        if (setupMode) {
            tvRegisterTitle.setText("First-time setup: create admin account");

            // Block back navigation until an account exists
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    Toast.makeText(RegisterActivity.this,
                            "Create an admin account to continue",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        btnCreateAccount.setOnClickListener(v -> createAccount());
    }

    private void createAccount() {
        String username = regUsername.getText().toString().trim();
        String password = regPassword.getText().toString();
        String confirm = regConfirmPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            toast("Fill all fields");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            toast("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
            return;
        }
        if (!password.equals(confirm)) {
            toast("Passwords do not match");
            return;
        }

        if (db.registerUser(username, password)) {
            toast(setupMode ? "Admin account created" : "Account created!");
            finish(); // Back to login
        } else {
            toast("Username already exists");
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}