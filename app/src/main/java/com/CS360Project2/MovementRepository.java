package com.CS360Project2;

import java.util.List;

public class MovementRepository {

    private final DatabaseHelper db;
    private final AppExecutors executors;

    public MovementRepository(DatabaseHelper db, AppExecutors executors) {
        this.db = db;
        this.executors = executors;
    }

    public void applyMovement(String productId, int newQty, long userId, String type,
                              RepositoryCallback<MovementResult> callback) {
        executors.execute(() -> db.applyMovement(productId, newQty, userId, type), callback);
    }

    /** Pass null to get history for all products. */
    public void getHistory(String productId, RepositoryCallback<List<MovementRecord>> callback) {
        executors.execute(() -> db.queryMovements(productId), callback);
    }
}