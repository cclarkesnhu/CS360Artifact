package com.CS360Project2;

public final class StockPolicy {

    public static final int LOW_STOCK_THRESHOLD = 5;

    private StockPolicy() {}

    /** Alert when stock was reduced and is now at or below the threshold. */
    public static boolean shouldAlert(int oldQty, int newQty) {
        return newQty < oldQty && isLow(newQty);
    }
    /** Boolean for checking if stock is Low */
    public static boolean isLow(int quantity) {
        return quantity <= LOW_STOCK_THRESHOLD;
    }
}