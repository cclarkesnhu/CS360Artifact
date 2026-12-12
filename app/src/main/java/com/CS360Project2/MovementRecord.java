package com.CS360Project2;

public class MovementRecord {
    final long timestamp;
    final String productName;
    final String type;
    final int delta;
    final int oldQty;
    final int newQty;
    final String username;   // null if the user account was deleted

    public MovementRecord(long timestamp, String productName, String type,
                          int delta, int oldQty, int newQty, String username) {
        this.timestamp = timestamp;
        this.productName = productName;
        this.type = type;
        this.delta = delta;
        this.oldQty = oldQty;
        this.newQty = newQty;
        this.username = username;
    }
}