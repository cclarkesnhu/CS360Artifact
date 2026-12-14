package com.CS360Project2;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Selects the k products most in need of restocking.
 *
 * Time: O(n log k). Space: O(k). A full sort would be O(n log n).
 */
public final class ReorderPlanner {

    public static final int DEFAULT_LIMIT = 10;

    // Most urgent = lowest quantity. Ties broken by name, then id, so results are deterministic.
    private static final Comparator<Product> MOST_URGENT_FIRST =
            Comparator.comparingInt(Product::getQuantity)
                    .thenComparing(Product::getName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Product::getId);

    private ReorderPlanner() {}

    /** Returns up to k products, most urgent first. */
    public static List<Product> topUrgent(List<Product> products, int k) {
        if (k <= 0 || products.isEmpty()) return Collections.emptyList();

        // Max-heap by urgency: the head is the LEAST urgent of the products kept so far
        PriorityQueue<Product> heap =
                new PriorityQueue<>(Math.min(k, products.size()), MOST_URGENT_FIRST.reversed());

        for (Product p : products) {
            if (heap.size() < k) {
                heap.add(p);
            } else if (MOST_URGENT_FIRST.compare(p, heap.peek()) < 0) {
                heap.poll();      // evict the least urgent
                heap.add(p);
            }
        }

        // Draining a max-heap yields least urgent first, so fill the array from the back
        Product[] ordered = new Product[heap.size()];
        for (int i = ordered.length - 1; i >= 0; i--) {
            ordered[i] = heap.poll();
        }
        return Arrays.asList(ordered);
    }
}