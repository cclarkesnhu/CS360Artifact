package com.CS360Project2;

public interface RepositoryCallback<T> {
    void onSuccess(T result);
    void onError(Exception e);
}