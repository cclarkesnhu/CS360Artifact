package com.CS360Project2;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class RegisterViewModel extends ViewModel {

    public enum Status {
        SUCCESS, EMPTY_FIELDS, PASSWORD_TOO_SHORT, PASSWORD_MISMATCH, USERNAME_TAKEN, ERROR
    }

    private final UserRepository userRepository;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Status>> result = new MutableLiveData<>();

    public RegisterViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<Event<Status>> getResult() { return result; }

    public void register(String rawUsername, String password, String confirm) {
        if (Boolean.TRUE.equals(loading.getValue())) return;

        String username = rawUsername == null ? "" : rawUsername.trim();

        if (username.isEmpty() || password == null || password.isEmpty()
                || confirm == null || confirm.isEmpty()) {
            result.setValue(new Event<>(Status.EMPTY_FIELDS));
            return;
        }
        if (!Validator.isValidPassword(password)) {
            result.setValue(new Event<>(Status.PASSWORD_TOO_SHORT));
            return;
        }
        if (!password.equals(confirm)) {
            result.setValue(new Event<>(Status.PASSWORD_MISMATCH));
            return;
        }

        loading.setValue(true);
        userRepository.register(username, password, new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean created) {
                loading.setValue(false);
                result.setValue(new Event<>(created ? Status.SUCCESS : Status.USERNAME_TAKEN));
            }

            @Override
            public void onError(Exception e) {
                loading.setValue(false);
                result.setValue(new Event<>(Status.ERROR));
            }
        });
    }
}