package com.CS360Project2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InventoryDB.db";
    private static final int DATABASE_VERSION = 4;

    private static DatabaseHelper instance;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";   // stores the salted hash
    private static final String COL_SALT = "salt";

    // Products Table
    private static final String TABLE_PRODUCTS = "products";
    private static final String COL_PRODUCT_ID = "productId";
    private static final String COL_PRODUCT_NAME = "name";
    private static final String COL_VENDOR = "vendor";
    private static final String COL_QUANTITY = "quantity";

    // Movements (Audit) Table
    private static final String TABLE_MOVEMENTS = "inventory_movements";
    private static final String COL_MOVE_ID = "id";
    private static final String COL_MOVE_PRODUCT_ID = "productId";
    private static final String COL_MOVE_USER_ID = "userId";
    private static final String COL_MOVE_TYPE = "movementType";
    private static final String COL_MOVE_DELTA = "delta";
    private static final String COL_MOVE_OLD_QTY = "oldQty";
    private static final String COL_MOVE_NEW_QTY = "newQty";
    private static final String COL_MOVE_TIME = "timestamp";

    public enum AddProductResult { ADDED, DUPLICATE_ID }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    // Turn on foreign keys so the audit table's references are enforced
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL COLLATE NOCASE, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_SALT + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" +
                COL_PRODUCT_ID + " TEXT PRIMARY KEY, " +
                COL_PRODUCT_NAME + " TEXT NOT NULL, " +
                COL_VENDOR + " TEXT, " +
                COL_QUANTITY + " INTEGER NOT NULL CHECK(" + COL_QUANTITY + " >= 0))");

        db.execSQL("CREATE TABLE " + TABLE_MOVEMENTS + " (" +
                COL_MOVE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MOVE_PRODUCT_ID + " TEXT NOT NULL, " +
                COL_MOVE_USER_ID + " INTEGER, " +
                COL_MOVE_TYPE + " TEXT NOT NULL, " +
                COL_MOVE_DELTA + " INTEGER NOT NULL, " +
                COL_MOVE_OLD_QTY + " INTEGER NOT NULL, " +
                COL_MOVE_NEW_QTY + " INTEGER NOT NULL, " +
                COL_MOVE_TIME + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_MOVE_PRODUCT_ID + ") REFERENCES " +
                TABLE_PRODUCTS + "(" + COL_PRODUCT_ID + "), " +
                "FOREIGN KEY(" + COL_MOVE_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE SET NULL)");

        db.execSQL("CREATE INDEX idx_movements_product ON " + TABLE_MOVEMENTS +
                "(" + COL_MOVE_PRODUCT_ID + ")");
        db.execSQL("CREATE INDEX idx_movements_time ON " + TABLE_MOVEMENTS +
                "(" + COL_MOVE_TIME + ")");
    }

    // Temporary drop-and-rebuild; to be replaced with a real data-preserving migration
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVEMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ===============================
    // USER METHODS
    // ===============================

    /** Returns the user's id on success, or -1 if credentials are invalid. */
    public long authenticate(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + ", " + COL_PASSWORD + ", " + COL_SALT +
                        " FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + "=?",
                new String[]{username})) {

            if (!cursor.moveToFirst()) return -1;

            long id = cursor.getLong(0);
            String storedHash = cursor.getString(1);
            String salt = cursor.getString(2);

            return PasswordUtils.matches(password, salt, storedHash) ? id : -1;
        }
    }

    /** Returns false if the username is already taken (case-insensitive). */
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        String salt = PasswordUtils.generateSalt();

        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, PasswordUtils.hash(password, salt));
        values.put(COL_SALT, salt);

        return db.insert(TABLE_USERS, null, values) != -1;
    }

    /** Whether any account exists (used for first-run setup). */
    public boolean hasUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null)) {
            cursor.moveToFirst();
            return cursor.getInt(0) > 0;
        }
    }

    // ===============================
    // PRODUCT METHODS
    // ===============================

    public List<Product> queryAllProducts() {
        List<Product> products = new ArrayList<>();
        try (Cursor c = getAllProducts()) {
            while (c.moveToNext()) products.add(productFromCursor(c));
        }
        return products;
    }

    /** Returns null if no product has this id. */
    public Product queryProductById(String id) {
        try (Cursor c = getProductById(id)) {
            return c.moveToFirst() ? productFromCursor(c) : null;
        }
    }

    private Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS +
                " ORDER BY " + COL_PRODUCT_ID, null);
    }

    private Cursor getProductById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PRODUCT_ID + "=?",
                new String[]{id});
    }

    private Product productFromCursor(Cursor c) {
        return new Product(
                c.getString(c.getColumnIndexOrThrow(COL_PRODUCT_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_PRODUCT_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_VENDOR)),
                c.getInt(c.getColumnIndexOrThrow(COL_QUANTITY)));
    }

    // ===============================
    // MOVEMENT (AUDIT) METHODS
    // ===============================

    /**
     * Updates the quantity and records the audit row in a single transaction.
     * Returns null if the product doesn't exist, the quantity is invalid, or a write fails.
     */
    public MovementResult applyMovement(String productId, int newQty, long userId, String type) {
        if (newQty < 0) return null;

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            int oldQty;
            try (Cursor c = db.rawQuery(
                    "SELECT " + COL_QUANTITY + " FROM " + TABLE_PRODUCTS +
                            " WHERE " + COL_PRODUCT_ID + "=?", new String[]{productId})) {
                if (!c.moveToFirst()) return null;       // unknown product
                oldQty = c.getInt(0);
            }

            if (oldQty == newQty) return new MovementResult(oldQty, newQty);   // nothing to log

            ContentValues product = new ContentValues();
            product.put(COL_QUANTITY, newQty);
            if (db.update(TABLE_PRODUCTS, product, COL_PRODUCT_ID + "=?",
                    new String[]{productId}) != 1) {
                return null;
            }

            if (insertMovement(db, productId, userId, type, newQty - oldQty, oldQty, newQty) == -1) {
                return null;
            }

            db.setTransactionSuccessful();
            return new MovementResult(oldQty, newQty);
        } finally {
            db.endTransaction();
        }
    }

    /** Pass null to get history for all products. Newest first. */
    public List<MovementRecord> queryMovements(String productId) {
        List<MovementRecord> records = new ArrayList<>();

        try (Cursor c = getMovementHistory(productId)) {
            int tsCol = c.getColumnIndexOrThrow("ts");
            int nameCol = c.getColumnIndexOrThrow("productName");
            int typeCol = c.getColumnIndexOrThrow("type");
            int deltaCol = c.getColumnIndexOrThrow("delta");
            int oldCol = c.getColumnIndexOrThrow("oldQty");
            int newCol = c.getColumnIndexOrThrow("newQty");
            int userCol = c.getColumnIndexOrThrow("username");

            while (c.moveToNext()) {
                records.add(new MovementRecord(
                        c.getLong(tsCol),
                        c.getString(nameCol),
                        c.getString(typeCol),
                        c.getInt(deltaCol),
                        c.getInt(oldCol),
                        c.getInt(newCol),
                        c.isNull(userCol) ? null : c.getString(userCol)));
            }
        }
        return records;
    }

    private Cursor getMovementHistory(String productId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT m." + COL_MOVE_TIME + " AS ts, " +
                "p." + COL_PRODUCT_NAME + " AS productName, " +
                "m." + COL_MOVE_TYPE + " AS type, " +
                "m." + COL_MOVE_DELTA + " AS delta, " +
                "m." + COL_MOVE_OLD_QTY + " AS oldQty, " +
                "m." + COL_MOVE_NEW_QTY + " AS newQty, " +
                "u." + COL_USERNAME + " AS username" +
                " FROM " + TABLE_MOVEMENTS + " m" +
                " JOIN " + TABLE_PRODUCTS + " p ON p." + COL_PRODUCT_ID + " = m." + COL_MOVE_PRODUCT_ID +
                " LEFT JOIN " + TABLE_USERS + " u ON u." + COL_USER_ID + " = m." + COL_MOVE_USER_ID +
                (productId != null ? " WHERE m." + COL_MOVE_PRODUCT_ID + "=?" : "") +
                " ORDER BY m." + COL_MOVE_TIME + " DESC, m." + COL_MOVE_ID + " DESC";

        return db.rawQuery(sql, productId != null ? new String[]{productId} : null);
    }
    /** Inserts a new product inside of the database */


    private long insertMovement(SQLiteDatabase db, String productId, long userId, String type,
                                int delta, int oldQty, int newQty) {
        ContentValues move = new ContentValues();
        move.put(COL_MOVE_PRODUCT_ID, productId);
        if (userId >= 0) move.put(COL_MOVE_USER_ID, userId);
        else move.putNull(COL_MOVE_USER_ID);
        move.put(COL_MOVE_TYPE, type);
        move.put(COL_MOVE_DELTA, delta);
        move.put(COL_MOVE_OLD_QTY, oldQty);
        move.put(COL_MOVE_NEW_QTY, newQty);
        move.put(COL_MOVE_TIME, System.currentTimeMillis());
        return db.insert(TABLE_MOVEMENTS, null, move);
    }

    // ===============================
    // SEED DATA
    // ===============================

    /**
     * Seeds the demo catalog if the products table is empty. All-or-nothing: any failed
     * insert throws and rolls back the whole batch. Returns true if seeding happened.
     */
    public boolean insertDefaultProducts() {

        SQLiteDatabase db = this.getWritableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null)) {
            cursor.moveToFirst();
            if (cursor.getInt(0) > 0) return false;
        }

        db.beginTransaction();
        try {
            insertProduct(db, "W001", "Macallan 18 Year Old Sherry Oak", "Macallan", 15);
            insertProduct(db, "W002", "Johnnie Walker Blue Label", "Johnnie Walker", 20);
            insertProduct(db, "W003", "Lagavulin 16 Year Old", "Lagavulin", 12);
            insertProduct(db, "W004", "Glenfiddich 18 Year Old", "Glenfiddich", 10);
            insertProduct(db, "W005", "Jameson Black Barrel", "Jameson", 25);
            insertProduct(db, "W006", "Bulleit Bourbon Frontier Whiskey", "Bulleit", 30);
            insertProduct(db, "W007", "Jack Daniel's Old No. 7", "Jack Daniel's", 50);
            insertProduct(db, "W008", "Crown Royal Deluxe", "Crown Royal", 22);
            insertProduct(db, "W009", "Wild Turkey 101", "Wild Turkey", 18);
            insertProduct(db, "W010", "The Glenlivet 12 Year Old", "Glenlivet", 14);
            insertProduct(db, "W011", "Balvenie DoubleWood 12 Year", "Balvenie", 8);
            insertProduct(db, "W012", "Highland Park 12 Year Old", "Highland Park", 11);
            insertProduct(db, "W013", "Talisker 10 Year Old", "Talisker", 1);
            insertProduct(db, "W014", "Oban 14 Year Old", "Oban", 6);
            insertProduct(db, "W015", "Laphroaig 10 Year Old", "Laphroaig", 9);
            insertProduct(db, "W016", "Bushmills Black Bush", "Bushmills", 16);
            insertProduct(db, "W017", "Chivas Regal 18 Year Old", "Chivas Regal", 13);
            insertProduct(db, "W018", "Jim Beam White Label", "Jim Beam", 40);
            insertProduct(db, "W019", "Maker's Mark", "Maker's Mark", 24);
            insertProduct(db, "W020", "Woodford Reserve Double Oaked", "Woodford Reserve", 10);
            insertProduct(db, "W021", "Knob Creek 9 Year Old", "Knob Creek", 15);
            insertProduct(db, "W022", "Glenmorangie The Original", "Glenmorangie", 18);
            insertProduct(db, "W023", "Dalmore 12 Year Old", "Dalmore", 7);
            insertProduct(db, "W024", "Yamazaki 12 Year Old", "Yamazaki", 2);
            insertProduct(db, "W025", "Hibiki Japanese Harmony", "Hibiki", 8);

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    private void insertProduct(SQLiteDatabase db, String id, String name, String vendor, int qty) {
        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_ID, id);
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_VENDOR, vendor);
        values.put(COL_QUANTITY, qty);

        db.insertOrThrow(TABLE_PRODUCTS, null, values);
    }

    /**
     * Adds a product and, if it starts with stock, records a CREATE audit row, all in one
     * transaction. Any unexpected failure throws and rolls everything back.
     */
    public AddProductResult addProduct(String id, String name, String vendor, int qty, long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            try (Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_PRODUCTS +
                    " WHERE " + COL_PRODUCT_ID + "=?", new String[]{id})) {
                if (c.moveToFirst()) return AddProductResult.DUPLICATE_ID;
            }

            insertProduct(db, id, name, vendor, qty);      // insertOrThrow

            if (qty > 0 && insertMovement(db, id, userId, "CREATE", qty, 0, qty) == -1) {
                throw new android.database.SQLException("Could not record audit entry");
            }

            db.setTransactionSuccessful();
            return AddProductResult.ADDED;
        } finally {
            db.endTransaction();
        }
    }
}