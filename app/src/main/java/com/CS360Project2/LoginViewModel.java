package com.CS360Project2;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class LoginViewModel extends ViewModel {

    public enum Status { SUCCESS, EMPTY_FIELDS, INVALID_CREDENTIALS, ERROR }

    public static class LoginResult {
        public final Status status;
        public final long userId;
        public final String username;

        LoginResult(Status status, long userId, String username) {
            this.status = status;
            this.userId = userId;
            this.username = username;
        }
    }

    private final UserRepository userRepository;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Boolean>> setupRequired = new MutableLiveData<>();
    private final MutableLiveData<Event<LoginResult>> loginResult = new MutableLiveData<>();

    public LoginViewModel(UserRepository userRepository, ProductRepository productRepository) {
        this.userRepository = userRepository;

        // Seed the demo catalog on first launch (runs on the background thread)
        productRepository.seedIfEmpty(new RepositoryCallback<Boolean>() {
            @Override public void onSuccess(Boolean seeded) { }
            @Override public void onError(Exception e) { Log.e("LoginViewModel", "Seeding failed", e); }
        });
    }

    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<Event<Boolean>> getSetupRequired() { return setupRequired; }
    public LiveData<Event<LoginResult>> getLoginResult() { return loginResult; }

    /** If no accounts exist yet, tells the UI to start first-run setup. */
    public void checkSetup() {
        userRepository.hasUsers(new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean hasUsers) {
                if (!hasUsers) setupRequired.setValue(new Event<>(true));
            }

            @Override
            public void onError(Exception e) {
                loginResult.setValue(new Event<>(new LoginResult(Status.ERROR, -1, null)));
            }
        });
    }

    public void login(String rawUsername, String password) {
        if (Boolean.TRUE.equals(loading.getValue())) return;   // ignore double taps

        final String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty() || password == null || password.isEmpty()) {
            loginResult.setValue(new Event<>(new LoginResult(Status.EMPTY_FIELDS, -1, null)));
            return;
        }

        loading.setValue(true);
        userRepository.authenticate(username, password, new RepositoryCallback<Long>() {
            @Override
            public void onSuccess(Long userId) {
                loading.setValue(false);
                LoginResult result = userId != -1
                        ? new LoginResult(Status.SUCCESS, userId, username)
                        : new LoginResult(Status.INVALID_CREDENTIALS, -1, null);
                loginResult.setValue(new Event<>(result));
            }

            @Override
            public void onError(Exception e) {
                loading.setValue(false);
                loginResult.setValue(new Event<>(new LoginResult(Status.ERROR, -1, null)));
            }
        });
    }
}