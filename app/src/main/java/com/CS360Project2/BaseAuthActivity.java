package com.CS360Project2;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/** Base class for screens that require a logged-in user. */
public abstract class BaseAuthActivity extends AppCompatActivity {

    protected SessionManager session;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        SessionManager.State state = session.getState();
        if (state != SessionManager.State.ACTIVE) {
            goToLogin(state == SessionManager.State.EXPIRED);
            return;
        }
        session.touch();
    }

    protected void logout() {
        session.clear();
        goToLogin(false);
    }

    private void goToLogin(boolean expired) {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_SESSION_EXPIRED, expired);
        // Clear the back stack so Back can't return to a protected screen
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}