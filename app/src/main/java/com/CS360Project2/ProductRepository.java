package com.CS360Project2;

import java.util.List;

public class ProductRepository {

    private final DatabaseHelper db;
    private final AppExecutors executors;

    public ProductRepository(DatabaseHelper db, AppExecutors executors) {
        this.db = db;
        this.executors = executors;
    }

    public void getAllProducts(RepositoryCallback<List<Product>> callback) {
        executors.execute(db::queryAllProducts, callback);
    }

    /** Loads products and builds the search index in one background pass. */
    public void loadInventorySnapshot(RepositoryCallback<InventorySnapshot> callback) {
        executors.execute(() -> InventorySnapshot.from(db.queryAllProducts()), callback);
    }

    /** Callback receives null if the product does not exist. */
    public void findById(String id, RepositoryCallback<Product> callback) {
        executors.execute(() -> db.queryProductById(id), callback);
    }

    /** Seeds the demo catalog on first launch only. Callback receives true if seeding happened. */
    public void seedIfEmpty(RepositoryCallback<Boolean> callback) {
        executors.execute(db::insertDefaultProducts, callback);
    }

    /** Builds the name-search trie on the background thread. */
    public void buildNameIndex(RepositoryCallback<ProductNameTrie> callback) {
        executors.execute(() -> ProductNameTrie.fromProducts(db.queryAllProducts()), callback);
    }

    /** The k lowest-stock products, most urgent first. Computed on the background thread. */
    public void getReorderList(int limit, RepositoryCallback<List<Product>> callback) {
        executors.execute(() -> ReorderPlanner.topUrgent(db.queryAllProducts(), limit), callback);
    }
    /** calls adding product */
    public void addProduct(String id, String name, String vendor, int qty, long userId,
                           RepositoryCallback<DatabaseHelper.AddProductResult> callback) {
        executors.execute(() -> db.addProduct(id, name, vendor, qty, userId), callback);
    }
}