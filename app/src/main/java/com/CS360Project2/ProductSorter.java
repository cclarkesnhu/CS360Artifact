package com.CS360Project2;

import java.util.Comparator;

public final class ProductSorter {

    private ProductSorter() {}

    public static Comparator<Product> comparator(SortField field, boolean ascending) {
        Comparator<Product> byName =
                Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
        Comparator<Product> byId = Comparator.comparing(Product::getId);
        Comparator<Product> byVendor = Comparator.comparing(
                (Product p) -> p.getVendor() == null ? "" : p.getVendor(),
                String.CASE_INSENSITIVE_ORDER);

        // Each sort has tie-breakers so the order is always deterministic
        Comparator<Product> comparator;
        switch (field) {
            case VENDOR:
                comparator = byVendor.thenComparing(byName).thenComparing(byId);
                break;
            case PRODUCT_CODE:
                comparator = byId;
                break;
            case NAME:
            default:
                comparator = byName.thenComparing(byId);
                break;
        }
        return ascending ? comparator : comparator.reversed();
    }
}