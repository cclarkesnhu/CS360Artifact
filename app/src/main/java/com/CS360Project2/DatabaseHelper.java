package com.CS360Project2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InventoryDB.db";
    private static final int DATABASE_VERSION = 3;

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

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Turn on foreign keys for auditing
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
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

    // Returns the user's id on success, or -1 if credentials are invalid.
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

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        String salt = PasswordUtils.generateSalt();

        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, PasswordUtils.hash(password, salt));
        values.put(COL_SALT, salt);

        return db.insert(TABLE_USERS, null, values) != -1;
    }

    // Helper function to check whether any account exists (first-run setup)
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

    public boolean addProduct(String id, String name, String vendor, int qty) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_PRODUCT_ID, id);
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_VENDOR, vendor);
        values.put(COL_QUANTITY, qty);

        long result = db.insert(TABLE_PRODUCTS, null, values);
        return result != -1;
    }

    public Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PRODUCTS, null);
    }

    public Cursor getProductById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PRODUCTS + " WHERE " + COL_PRODUCT_ID + "=?",
                new String[]{id});
    }

    // ===============================
    // MOVEMENT (AUDIT) METHODS
    // ===============================

    // Updates the quantity and records the audit row in a single transaction
    public boolean applyMovement(String productId, int newQty, long userId, String type) {
        if (newQty < 0) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Read the current quantity inside the transaction so the delta is accurate
            int oldQty;
            try (Cursor c = db.rawQuery(
                    "SELECT " + COL_QUANTITY + " FROM " + TABLE_PRODUCTS +
                            " WHERE " + COL_PRODUCT_ID + "=?", new String[]{productId})) {
                if (!c.moveToFirst()) return false;   // unknown product
                oldQty = c.getInt(0);
            }

            if (oldQty == newQty) return true;        // nothing changed, nothing to log

            ContentValues product = new ContentValues();
            product.put(COL_QUANTITY, newQty);
            if (db.update(TABLE_PRODUCTS, product, COL_PRODUCT_ID + "=?",
                    new String[]{productId}) != 1) {
                return false;
            }

            ContentValues move = new ContentValues();
            move.put(COL_MOVE_PRODUCT_ID, productId);
            if (userId >= 0) move.put(COL_MOVE_USER_ID, userId);
            else move.putNull(COL_MOVE_USER_ID);
            move.put(COL_MOVE_TYPE, type);
            move.put(COL_MOVE_DELTA, newQty - oldQty);
            move.put(COL_MOVE_OLD_QTY, oldQty);
            move.put(COL_MOVE_NEW_QTY, newQty);
            move.put(COL_MOVE_TIME, System.currentTimeMillis());

            if (db.insert(TABLE_MOVEMENTS, null, move) == -1) return false;

            db.setTransactionSuccessful();            // commit only if everything worked
            return true;
        } finally {
            db.endTransaction();                      // rolls back if not marked successful
        }
    }

    // Retrieves inventory movement history (pass null for all products)
    public Cursor getMovementHistory(String productId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT m." + COL_MOVE_TIME + ", p." + COL_PRODUCT_NAME + ", m." +
                COL_MOVE_TYPE + ", m." + COL_MOVE_DELTA + ", m." + COL_MOVE_OLD_QTY +
                ", m." + COL_MOVE_NEW_QTY + ", u." + COL_USERNAME +
                " FROM " + TABLE_MOVEMENTS + " m" +
                " JOIN " + TABLE_PRODUCTS + " p ON p." + COL_PRODUCT_ID + " = m." + COL_MOVE_PRODUCT_ID +
                " LEFT JOIN " + TABLE_USERS + " u ON u." + COL_USER_ID + " = m." + COL_MOVE_USER_ID +
                (productId != null ? " WHERE m." + COL_MOVE_PRODUCT_ID + "=?" : "") +
                " ORDER BY m." + COL_MOVE_TIME + " DESC, m." + COL_MOVE_ID + " DESC";

        return db.rawQuery(sql, productId != null ? new String[]{productId} : null);
    }

    // ===============================
    // SEED DATA
    // ===============================

    // Adds default products (all-or-nothing, only if the table is empty)
    public void insertDefaultProducts() {

        SQLiteDatabase db = this.getWritableDatabase();

        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null)) {
            cursor.moveToFirst();
            if (cursor.getInt(0) > 0) return;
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
        } finally {
            db.endTransaction();
        }
    }

    // Inserts a single product row (used by the seeding method)
    private void insertProduct(SQLiteDatabase db, String id, String name, String vendor, int qty) {

        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_ID, id);
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_VENDOR, vendor);
        values.put(COL_QUANTITY, qty);

        db.insert(TABLE_PRODUCTS, null, values);
    }
}