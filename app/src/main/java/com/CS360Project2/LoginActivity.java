package com.CS360Project2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_SESSION_EXPIRED = "session_expired";

    private EditText msUserName, msPassword;
    private Button msButton, btnRegister;
    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Already signed in (and not timed out): go straight to the menu
        if (new SessionManager(this).isLoggedIn()) {
            startActivity(new Intent(this, MainMenuActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        viewModel = new ViewModelProvider(this, new ViewModelFactory(getApplication()))
                .get(LoginViewModel.class);

        msUserName = findViewById(R.id.msUserName);
        msPassword = findViewById(R.id.msPassword);
        msButton = findViewById(R.id.msButton);
        btnRegister = findViewById(R.id.btnRegister);

        // Disable the login button while a login is in progress
        viewModel.isLoading().observe(this, loading -> msButton.setEnabled(!loading));

        // First launch with no accounts: go to setup
        viewModel.getSetupRequired().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                Intent intent = new Intent(this, RegisterActivity.class);
                intent.putExtra(RegisterActivity.EXTRA_SETUP_MODE, true);
                startActivity(intent);
            }
        });

        viewModel.getLoginResult().observe(this, this::handleLoginResult);

        msButton.setOnClickListener(v -> viewModel.login(
                msUserName.getText().toString(),
                msPassword.getText().toString()));

        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // Only on a fresh launch, so rotating the screen doesn't repeat the message
        if (savedInstanceState == null
                && getIntent().getBooleanExtra(EXTRA_SESSION_EXPIRED, false)) {
            toast(R.string.session_expired);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.checkSetup();
    }

    private void handleLoginResult(Event<LoginViewModel.LoginResult> event) {
        LoginViewModel.LoginResult result = event.getContentIfNotHandled();
        if (result == null) return;

        switch (result.status) {
            case SUCCESS:
                new SessionManager(this).saveUser(result.userId, result.username);
                toast(R.string.login_success);
                startActivity(new Intent(this, MainMenuActivity.class));
                finish();
                break;
            case EMPTY_FIELDS:
                toast(R.string.login_enter_credentials);
                break;
            case INVALID_CREDENTIALS:
                toast(R.string.login_invalid);
                break;
            case ERROR:
                toast(R.string.generic_error);
                break;
        }
    }

    private void toast(int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }
}