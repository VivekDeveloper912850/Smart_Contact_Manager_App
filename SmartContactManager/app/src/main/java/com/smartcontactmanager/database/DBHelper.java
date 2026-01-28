package com.smartcontactmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.smartcontactmanager.models.Contact;
import com.smartcontactmanager.models.User;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smart_contact_manager.db";
    private static final int DATABASE_VERSION = 3; // Incremented version to trigger onUpgrade

    // User Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PHONE = "phone";
    public static final String COLUMN_USER_GENDER = "gender";
    public static final String COLUMN_USER_PASSWORD = "password";

    // Contact Table
    public static final String TABLE_CONTACTS = "contacts";
    public static final String COLUMN_CONTACT_ID = "id";
    public static final String COLUMN_CONTACT_NAME = "name";
    public static final String COLUMN_CONTACT_PHONE = "phone";
    public static final String COLUMN_CONTACT_EMAIL = "email";
    public static final String COLUMN_CONTACT_USER_ID = "user_id"; // Foreign key
    public static final String COLUMN_CONTACT_IS_FAVORITE = "is_favorite"; // New favorite column

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PHONE + " TEXT,"
                + COLUMN_USER_GENDER + " TEXT,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_CONTACTS_TABLE = "CREATE TABLE " + TABLE_CONTACTS + "("
                + COLUMN_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CONTACT_NAME + " TEXT,"
                + COLUMN_CONTACT_PHONE + " TEXT,"
                + COLUMN_CONTACT_EMAIL + " TEXT,"
                + COLUMN_CONTACT_USER_ID + " INTEGER,"
                + COLUMN_CONTACT_IS_FAVORITE + " INTEGER DEFAULT 0,"
                + "FOREIGN KEY(" + COLUMN_CONTACT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "))";
        db.execSQL(CREATE_CONTACTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_CONTACTS + " ADD COLUMN " + COLUMN_CONTACT_IS_FAVORITE + " INTEGER DEFAULT 0");
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            onCreate(db);
        }
    }

    // --- User Methods ---
    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, COLUMN_USER_EMAIL + "=?",
                new String[]{email}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            cursor.close();
            return userId;
        }
        if (cursor != null) {
            cursor.close();
        }
        return -1;
    }

    public boolean addUser(String name, String email, String phone, String gender, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PHONE, phone);
        values.put(COLUMN_USER_GENDER, gender);
        values.put(COLUMN_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUserEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, COLUMN_USER_EMAIL + "=?",
                new String[]{email}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public boolean checkUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID}, COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null, COLUMN_USER_EMAIL + "=?", new String[]{email}, null, null, null);
        User user = null;
        if (c.moveToFirst()) {
            user = new User(
                    c.getString(c.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    c.getString(c.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                    c.getString(c.getColumnIndexOrThrow(COLUMN_USER_GENDER))
            );
        }
        c.close();
        return user;
    }

    // --- Contact Methods ---
    public boolean addContact(String name, String phone, String email, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_CONTACT_NAME, name);
        cv.put(COLUMN_CONTACT_PHONE, phone);
        cv.put(COLUMN_CONTACT_EMAIL, email);
        cv.put(COLUMN_CONTACT_USER_ID, userId);
        cv.put(COLUMN_CONTACT_IS_FAVORITE, 0);
        long result = db.insert(TABLE_CONTACTS, null, cv);
        return result != -1;
    }

    public ArrayList<Contact> getAllContacts(int userId) {
        ArrayList<Contact> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_CONTACTS, null, COLUMN_CONTACT_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null);
        if (c.moveToFirst()) {
            do {
                list.add(new Contact(
                        c.getInt(c.getColumnIndexOrThrow(COLUMN_CONTACT_ID)),
                        c.getString(c.getColumnIndexOrThrow(COLUMN_CONTACT_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COLUMN_CONTACT_PHONE)),
                        c.getString(c.getColumnIndexOrThrow(COLUMN_CONTACT_EMAIL)),
                        c.getInt(c.getColumnIndexOrThrow(COLUMN_CONTACT_IS_FAVORITE)) == 1
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public Contact getContactById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_CONTACTS, null, COLUMN_CONTACT_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        Contact contact = null;
        if (c.moveToFirst()) {
            contact = new Contact(
                    c.getInt(c.getColumnIndexOrThrow(COLUMN_CONTACT_ID)),
                    c.getString(c.getColumnIndexOrThrow(COLUMN_CONTACT_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COLUMN_CONTACT_PHONE)),
                    c.getString(c.getColumnIndexOrThrow(COLUMN_CONTACT_EMAIL)),
                    c.getInt(c.getColumnIndexOrThrow(COLUMN_CONTACT_IS_FAVORITE)) == 1
            );
        }
        c.close();
        return contact;
    }

    public void updateContact(int id, String name, String phone, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_CONTACT_NAME, name);
        cv.put(COLUMN_CONTACT_PHONE, phone);
        cv.put(COLUMN_CONTACT_EMAIL, email);
        db.update(TABLE_CONTACTS, cv, COLUMN_CONTACT_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void deleteContact(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        db.delete(TABLE_CONTACTS, COLUMN_CONTACT_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateContactFavoriteStatus(int id, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_CONTACT_IS_FAVORITE, isFavorite ? 1 : 0);
        db.update(TABLE_CONTACTS, cv, COLUMN_CONTACT_ID + "=?", new String[]{String.valueOf(id)});
    }
}
