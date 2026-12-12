package com.CS360Project2;

/** Wraps a value that should be handled once (navigation, toasts), not replayed on rotation. */
public class Event<T> {

    private final T content;
    private boolean handled = false;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content the first time it's called, then null. */
    public T getContentIfNotHandled() {
        if (handled) return null;
        handled = true;
        return content;
    }
}