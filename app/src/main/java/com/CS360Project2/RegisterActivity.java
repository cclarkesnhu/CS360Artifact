package com.CS360Project2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class RegisterActivity extends AppCompatActivity {

    public static final String EXTRA_SETUP_MODE = "setup_mode";

    private RegisterViewModel viewModel;
    private boolean setupMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(RegisterViewModel.class);
        setupMode = getIntent().getBooleanExtra(EXTRA_SETUP_MODE, false);

        EditText regUsername = findViewById(R.id.regUsername);
        EditText regPassword = findViewById(R.id.regPassword);
        EditText regConfirmPassword = findViewById(R.id.regConfirmPassword);
        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);
        TextView tvTitle = findViewById(R.id.tvRegisterTitle);

        if (setupMode) {
            tvTitle.setText(R.string.setup_title);

            // Block back navigation until an account exists
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    toast(getString(R.string.setup_back_blocked));
                }
            });
        }

        viewModel.isLoading().observe(this, loading -> btnCreateAccount.setEnabled(!loading));
        viewModel.getResult().observe(this, event -> {
            RegisterViewModel.Status status = event.getContentIfNotHandled();
            if (status != null) handleResult(status);
        });

        btnCreateAccount.setOnClickListener(v -> viewModel.register(
                regUsername.getText().toString(),
                regPassword.getText().toString(),
                regConfirmPassword.getText().toString()));
    }

    private void handleResult(RegisterViewModel.Status status) {
        switch (status) {
            case SUCCESS:
                toast(getString(setupMode ? R.string.admin_created : R.string.account_created));
                finish();   // back to login
                break;
            case EMPTY_FIELDS:
                toast(getString(R.string.register_fill_fields));
                break;
            case PASSWORD_TOO_SHORT:
                toast(getString(R.string.password_too_short, Validator.MIN_PASSWORD_LENGTH));
                break;
            case PASSWORD_MISMATCH:
                toast(getString(R.string.passwords_mismatch));
                break;
            case USERNAME_TAKEN:
                toast(getString(R.string.username_taken));
                break;
            case ERROR:
                toast(getString(R.string.generic_error));
                break;
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}