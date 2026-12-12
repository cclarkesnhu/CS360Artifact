package com.CS360Project2;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class AppExecutors {

    private static final AppExecutors INSTANCE = new AppExecutors();

    private final Executor diskIO = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private AppExecutors() {}

    public static AppExecutors getInstance() {
        return INSTANCE;
    }

    /** Runs work on the background thread and delivers the result on the main thread. */
    public <T> void execute(Callable<T> work, RepositoryCallback<T> callback) {
        diskIO.execute(() -> {
            try {
                T result = work.call();
                mainHandler.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }
}