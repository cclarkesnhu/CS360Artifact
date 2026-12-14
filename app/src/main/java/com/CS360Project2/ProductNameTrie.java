package com.CS360Project2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Prefix index over the words of product names.
 *
 * Build: O(total characters in all names).
 * Search: O(m + k) per query word, where m is the word's length and k is the number of
 * matches, instead of O(n * m) for scanning every name.
 * Immutable after construction, so it is safe to read from any thread.
 */
public final class ProductNameTrie {

    private static final class Node {
        final Map<Character, Node> children = new HashMap<>();
        // Every product with a name-word starting with the prefix that leads to this node
        final List<ProductSuggestion> matches = new ArrayList<>();
    }

    private final Node root = new Node();

    private ProductNameTrie() {}

    public static ProductNameTrie fromProducts(List<Product> products) {
        ProductNameTrie trie = new ProductNameTrie();
        for (Product p : products) {
            trie.insert(new ProductSuggestion(p.getId(), p.getName()));
        }
        return trie;
    }

    private void insert(ProductSuggestion item) {
        for (String word : tokenize(item.getName())) {
            Node node = root;
            for (int i = 0; i < word.length(); i++) {
                node = node.children.computeIfAbsent(word.charAt(i), c -> new Node());

                // An item's words are inserted back to back, so if it is already listed
                // at this node, it is the last entry. That makes the duplicate check O(1).
                List<ProductSuggestion> list = node.matches;
                if (list.isEmpty() || list.get(list.size() - 1) != item) {
                    list.add(item);
                }
            }
        }
    }

    /**
     * Returns up to {@code limit} products where every word of the query is a prefix of
     * some word in the product's name. Case-insensitive.
     */
    public List<ProductSuggestion> search(String query, int limit) {
        List<String> tokens = tokenize(query);
        if (tokens.isEmpty() || limit <= 0) return Collections.emptyList();

        List<ProductSuggestion> first = matchesFor(tokens.get(0));
        if (first.isEmpty()) return Collections.emptyList();

        // Common case: one word, so no intersection is needed
        if (tokens.size() == 1) {
            return new ArrayList<>(first.subList(0, Math.min(limit, first.size())));
        }

        List<ProductSuggestion> result = new ArrayList<>(first);
        for (int t = 1; t < tokens.size(); t++) {
            List<ProductSuggestion> matches = matchesFor(tokens.get(t));
            if (matches.isEmpty()) return Collections.emptyList();

            Set<String> ids = new HashSet<>();
            for (ProductSuggestion s : matches) ids.add(s.getId());
            result.removeIf(s -> !ids.contains(s.getId()));

            if (result.isEmpty()) return Collections.emptyList();
        }

        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }

    private List<ProductSuggestion> matchesFor(String prefix) {
        Node node = root;
        for (int i = 0; i < prefix.length(); i++) {
            node = node.children.get(prefix.charAt(i));
            if (node == null) return Collections.emptyList();
        }
        return node.matches;
    }

    /** Lowercases, drops apostrophes ("Jack Daniel's" becomes "daniels"), splits on non-alphanumerics. */
    static List<String> tokenize(String text) {
        if (text == null) return Collections.emptyList();

        String cleaned = text.toLowerCase(Locale.ROOT).replace("'", "").replace("\u2019", "");
        List<String> tokens = new ArrayList<>();
        for (String part : cleaned.split("[^a-z0-9]+")) {
            if (!part.isEmpty()) tokens.add(part);
        }
        return tokens;
    }
}