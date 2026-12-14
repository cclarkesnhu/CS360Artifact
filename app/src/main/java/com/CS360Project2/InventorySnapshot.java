package com.CS360Project2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Everything the inventory screen needs, built together on the background thread. */
public final class InventorySnapshot {

    private final List<Product> products;
    private final Map<String, Product> byId;
    private final ProductNameTrie trie;

    private InventorySnapshot(List<Product> products, Map<String, Product> byId,
                              ProductNameTrie trie) {
        this.products = products;
        this.byId = byId;
        this.trie = trie;
    }

    public static InventorySnapshot from(List<Product> products) {
        Map<String, Product> byId = new HashMap<>(products.size() * 2);
        for (Product p : products) byId.put(p.getId(), p);
        return new InventorySnapshot(products, byId, ProductNameTrie.fromProducts(products));
    }

    public List<Product> getProducts() { return products; }
    public Map<String, Product> getById() { return byId; }
    public ProductNameTrie getTrie() { return trie; }
}