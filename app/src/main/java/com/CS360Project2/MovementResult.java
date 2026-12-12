package com.CS360Project2;

public class MovementResult {
    private final int oldQty;
    private final int newQty;

    public MovementResult(int oldQty, int newQty) {
        this.oldQty = oldQty;
        this.newQty = newQty;
    }

    public int getOldQty() { return oldQty; }
    public int getNewQty() { return newQty; }
}