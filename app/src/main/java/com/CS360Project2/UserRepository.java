package com.CS360Project2;

public class UserRepository {

    private final DatabaseHelper db;
    private final AppExecutors executors;

    public UserRepository(DatabaseHelper db, AppExecutors executors) {
        this.db = db;
        this.executors = executors;
    }

    public void hasUsers(RepositoryCallback<Boolean> callback) {
        executors.execute(db::hasUsers, callback);
    }

    /** Callback receives the user's id, or -1 if the credentials are invalid. */
    public void authenticate(String username, String password,
                             RepositoryCallback<Long> callback) {
        executors.execute(() -> db.authenticate(username, password), callback);
    }

    /** Callback receives false if the username is already taken. */
    public void register(String username, String password,
                         RepositoryCallback<Boolean> callback) {
        executors.execute(() -> db.registerUser(username, password), callback);
    }
}