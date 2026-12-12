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

    /** Callback receives null if the product does not exist. */
    public void findById(String id, RepositoryCallback<Product> callback) {
        executors.execute(() -> db.queryProductById(id), callback);
    }


    public void seedIfEmpty(RepositoryCallback<Boolean> callback) {
        executors.execute(db::insertDefaultProducts, callback);
    }
}