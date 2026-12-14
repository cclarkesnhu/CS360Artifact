package com.CS360Project2;

public final class ProductSuggestion {
    private final String id;
    private final String name;

    public ProductSuggestion(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public String getDisplayText() { return name + " (" + id + ")"; }
}