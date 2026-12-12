package com.CS360Project2;

public class Product {
    private final String name;
    private final String id;
    private final String vendor;
    private final int quantity;

    public Product(String name, String id, String vendor, int quantity) {
        this.name = name;
        this.id = id;
        this.vendor = vendor;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public String getId() { return id; }
    public String getVendor() { return vendor; }
    public int getQuantity() { return quantity; }
}