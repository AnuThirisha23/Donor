package com.example.donor;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String TAG = "DBHelper";
    private static final String DB_NAME = "donor.db";
    private static final int DB_VERSION = 6;

    // Table Users
    private static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASS = "password";
    public static final String COL_USER_CONTACT = "contact";
    public static final String COL_USER_LATITUDE = "latitude";
    public static final String COL_USER_LONGITUDE = "longitude";

    // Table Donations
    private static final String TABLE_DONATIONS = "donations";
    public static final String COL_DON_ID = "id";
    public static final String COL_DON_USER_ID = "user_id";
    public static final String COL_DON_CATEGORY = "category";
    public static final String COL_DON_SUBCATEGORY = "subcategory";
    public static final String COL_DON_QTY = "quantity";
    public static final String COL_DON_DESC = "description";
    public static final String COL_DON_IMAGE = "image_uri";
    public static final String COL_DON_STATUS = "status";
    public static final String COL_DON_TIMESTAMP = "timestamp";
    public static final String COL_DON_CONTACT = "contact";
    public static final String COL_DON_LATITUDE = "latitude";
    public static final String COL_DON_LONGITUDE = "longitude";
    public static final String COL_DON_ADDRESS = "address";

    // Table Staff
    private static final String TABLE_STAFF = "staff";
    public static final String COL_STAFF_ID = "id";
    public static final String COL_STAFF_NAME = "name";
    public static final String COL_STAFF_EMAIL = "email";
    public static final String COL_STAFF_PASS = "password";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_EMAIL + " TEXT UNIQUE, " +
                COL_USER_PASS + " TEXT, " +
                COL_USER_CONTACT + " TEXT, " +
                COL_USER_LATITUDE + " TEXT, " +
                COL_USER_LONGITUDE + " TEXT)");

        // Donations table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_DONATIONS + " (" +
                COL_DON_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DON_USER_ID + " INTEGER, " +
                COL_DON_CATEGORY + " TEXT, " +
                COL_DON_SUBCATEGORY + " TEXT, " +
                COL_DON_QTY + " INTEGER, " +
                COL_DON_DESC + " TEXT, " +
                COL_DON_IMAGE + " TEXT, " +
                COL_DON_STATUS + " TEXT, " +
                COL_DON_TIMESTAMP + " TEXT, " +
                COL_DON_CONTACT + " TEXT, " +
                COL_DON_ADDRESS + " TEXT, " +
                COL_DON_LATITUDE + " REAL, " +
                COL_DON_LONGITUDE + " REAL)");

        // Staff table
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_STAFF + " (" +
                COL_STAFF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_STAFF_NAME + " TEXT, " +
                COL_STAFF_EMAIL + " TEXT UNIQUE, " +
                COL_STAFF_PASS + " TEXT)");

        // Default staff
        db.execSQL("INSERT INTO " + TABLE_STAFF + " (name, email, password) VALUES ('Staff 1', 'staff1@gamil.com', 'pass1')");
        db.execSQL("INSERT INTO " + TABLE_STAFF + " (name, email, password) VALUES ('Staff 2', 'staff2@egamil.com', 'pass2')");
        db.execSQL("INSERT INTO " + TABLE_STAFF + " (name, email, password) VALUES ('Staff 3', 'staff3@example.com', 'pass3')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_DONATIONS + " ADD COLUMN " + COL_DON_STATUS + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_DONATIONS + " ADD COLUMN " + COL_DON_TIMESTAMP + " TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_STAFF + " (" +
                    COL_STAFF_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_STAFF_NAME + " TEXT, " +
                    COL_STAFF_EMAIL + " TEXT UNIQUE, " +
                    COL_STAFF_PASS + " TEXT)");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COL_USER_CONTACT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COL_USER_LATITUDE + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COL_USER_LONGITUDE + " TEXT");
        }
        if (oldVersion < 5) {
            db.execSQL("ALTER TABLE " + TABLE_DONATIONS + " ADD COLUMN " + COL_DON_CONTACT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_DONATIONS + " ADD COLUMN " + COL_DON_LATITUDE + " REAL");
            db.execSQL("ALTER TABLE " + TABLE_DONATIONS + " ADD COLUMN " + COL_DON_LONGITUDE + " REAL");
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE " + TABLE_DONATIONS + " ADD COLUMN " + COL_DON_ADDRESS + " TEXT");
        }
    }

    // ================== Add / Update Records ==================

    public long addUser(String name, String email, String password, String contact, String latitude, String longitude, boolean isStaff) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(isStaff ? COL_STAFF_NAME : COL_USER_NAME, name);
        values.put(isStaff ? COL_STAFF_EMAIL : COL_USER_EMAIL, email);
        values.put(isStaff ? COL_STAFF_PASS : COL_USER_PASS, password);
        if (!isStaff) {
            values.put(COL_USER_CONTACT, contact);
            values.put(COL_USER_LATITUDE, latitude);
            values.put(COL_USER_LONGITUDE, longitude);
        }
        return db.insert(isStaff ? TABLE_STAFF : TABLE_USERS, null, values);
    }

    public long addDonation(int userId, String category, String subcategory, int quantity,
                            String description, String imageUri, String status, String timestamp,
                            String contact, String address, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DON_USER_ID, userId);
        values.put(COL_DON_CATEGORY, category);
        values.put(COL_DON_SUBCATEGORY, subcategory);
        values.put(COL_DON_QTY, quantity);
        values.put(COL_DON_DESC, description);
        values.put(COL_DON_IMAGE, imageUri);
        values.put(COL_DON_STATUS, status);
        values.put(COL_DON_TIMESTAMP, timestamp);
        values.put(COL_DON_CONTACT, contact);
        values.put(COL_DON_ADDRESS, address);
        values.put(COL_DON_LATITUDE, latitude);
        values.put(COL_DON_LONGITUDE, longitude);
        return db.insert(TABLE_DONATIONS, null, values);
    }

    public boolean updateUserPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_PASS, newPassword);
        return db.update(TABLE_USERS, values, COL_USER_EMAIL + "=?", new String[]{email}) > 0;
    }

    public boolean updateStaffPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STAFF_PASS, newPassword);
        return db.update(TABLE_STAFF, values, COL_STAFF_EMAIL + "=?", new String[]{email}) > 0;
    }

    // ================== Login & Checks ==================

    public boolean validateUserLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=? AND " + COL_USER_PASS + "=?", new String[]{email, password}, null, null, null);
        boolean valid = cursor != null && cursor.moveToFirst();
        if (cursor != null) cursor.close();
        return valid;
    }

    public boolean validateStaffLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STAFF, new String[]{COL_STAFF_ID},
                COL_STAFF_EMAIL + "=? AND " + COL_STAFF_PASS + "=?", new String[]{email, password}, null, null, null);
        boolean valid = cursor != null && cursor.moveToFirst();
        if (cursor != null) cursor.close();
        return valid;
    }

    public boolean emailExists(String email, boolean isStaff) {
        String table = isStaff ? TABLE_STAFF : TABLE_USERS;
        String colEmail = isStaff ? COL_STAFF_EMAIL : COL_USER_EMAIL;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(table, new String[]{colEmail}, colEmail + "=?", new String[]{email}, null, null, null);
        boolean exists = cursor != null && cursor.moveToFirst();
        if (cursor != null) cursor.close();
        return exists;
    }

    public int getUserId(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=? AND " + COL_USER_PASS +                 "=?", new String[]{email, password}, null, null, null);
        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID));
        }
        if (cursor != null) cursor.close();
        return id;
    }
    public long addStaff(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        return db.insert("staff", null, values);
    }

    public int getStaffId(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STAFF, new String[]{COL_STAFF_ID},
                COL_STAFF_EMAIL + "=? AND " + COL_STAFF_PASS + "=?", new String[]{email, password}, null, null, null);
        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STAFF_ID));
        }
        if (cursor != null) cursor.close();
        return id;
    }

    // ================== Get Donations ==================

    public List<DonationItem> getAllDonations() {
        List<DonationItem> donationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DONATIONS, null, null, null, null, null, COL_DON_TIMESTAMP + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DonationItem item = mapDonation(cursor);
                donationList.add(item);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        return donationList;
    }

    public boolean updateDonationStatus(int donationId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DON_STATUS, status);
        return db.update(TABLE_DONATIONS, values, COL_DON_ID + "=?", new String[]{String.valueOf(donationId)}) > 0;
    }

    public boolean deleteDonation(int donationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_DONATIONS, COL_DON_ID + "=?", new String[]{String.valueOf(donationId)}) > 0;
    }

    public List<DonationItem> getDonationsByStatus(String status) {
        List<DonationItem> donationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DONATIONS, null, COL_DON_STATUS + "=?", new String[]{status}, null, null, COL_DON_TIMESTAMP + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DonationItem item = mapDonation(cursor);
                donationList.add(item);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        return donationList;
    }

    public DonationItem getDonationById(int donationId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DONATIONS, null, COL_DON_ID + "=?", new String[]{String.valueOf(donationId)}, null, null, null);
        DonationItem item = null;
        if (cursor != null && cursor.moveToFirst()) {
            item = mapDonation(cursor);
        }
        if (cursor != null) cursor.close();
        return item;
    }

    public List<DonationItem> getDonationsForUser(int userId, String statusFilter) {
        List<DonationItem> donationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection;
        String[] selectionArgs;

        if ("ALL".equals(statusFilter)) {
            selection = COL_DON_USER_ID + "=?";
            selectionArgs = new String[]{String.valueOf(userId)};
        } else {
            selection = COL_DON_USER_ID + "=? AND " + COL_DON_STATUS + "=?";
            selectionArgs = new String[]{String.valueOf(userId), statusFilter};
        }

        Cursor cursor = db.query(TABLE_DONATIONS, null, selection, selectionArgs, null, null, COL_DON_TIMESTAMP + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DonationItem item = mapDonation(cursor);
                donationList.add(item);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        return donationList;
    }

    public List<DonationItem> getBasketItemsForUser(int userId) {
        return getDonationsForUser(userId, "Pending Approval");
    }

    public List<DonationItem> getDonationHistoryForUser(int userId) {
        List<DonationItem> donationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_DON_USER_ID + "=? AND " + COL_DON_STATUS + "!=?";
        String[] selectionArgs = new String[]{String.valueOf(userId), "Pending Approval"};

        Cursor cursor = db.query(TABLE_DONATIONS, null, selection, selectionArgs, null, null, COL_DON_TIMESTAMP + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DonationItem item = mapDonation(cursor);
                donationList.add(item);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        return donationList;
    }

    // ================== Helper Method ==================

    private DonationItem mapDonation(Cursor cursor) {
        DonationItem item = new DonationItem();
        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DON_ID)));
        item.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DON_USER_ID)));
        item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_CATEGORY)));
        item.setSubcategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_SUBCATEGORY)));
        item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DON_QTY)));
        item.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_DESC)));
        item.setImageUri(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_IMAGE)));
        item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_STATUS)));
        item.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_TIMESTAMP)));
        item.setContact(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_CONTACT)));
        item.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COL_DON_ADDRESS)));
        item.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DON_LATITUDE)));
        item.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DON_LONGITUDE)));
        return item;
    }
}
