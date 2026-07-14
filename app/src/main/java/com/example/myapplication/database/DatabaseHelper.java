package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.models.Task;
import com.example.myapplication.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PriorityVault.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_TASKS = "tasks";

    // User Table Columns
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_USERNAME = "username";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_PHONE = "phone";
    private static final String COL_USER_BIRTHDATE = "birthdate";
    private static final String COL_USER_IMAGE = "profile_image_uri";

    // Task Table Columns
    private static final String COL_TASK_ID = "task_id";
    private static final String COL_TASK_USER_ID = "user_id";
    private static final String COL_TASK_TITLE = "title";
    private static final String COL_TASK_CATEGORY = "category";
    private static final String COL_TASK_PRIORITY = "priority";
    private static final String COL_TASK_DUE_DATE = "due_date";
    private static final String COL_TASK_NOTES = "notes";
    private static final String COL_TASK_LOCATION = "location_address";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USER_NAME + " TEXT NOT NULL,"
                + COL_USER_USERNAME + " TEXT UNIQUE NOT NULL,"
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL,"
                + COL_USER_PASSWORD + " TEXT NOT NULL,"
                + COL_USER_PHONE + " TEXT,"
                + COL_USER_BIRTHDATE + " TEXT,"
                + COL_USER_IMAGE + " TEXT" + ")";

        String CREATE_TASKS_TABLE = "CREATE TABLE " + TABLE_TASKS + "("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_TASK_USER_ID + " INTEGER,"
                + COL_TASK_TITLE + " TEXT NOT NULL,"
                + COL_TASK_CATEGORY + " TEXT,"
                + COL_TASK_PRIORITY + " TEXT,"
                + COL_TASK_DUE_DATE + " TEXT,"
                + COL_TASK_NOTES + " TEXT,"
                + COL_TASK_LOCATION + " TEXT,"
                + "FOREIGN KEY(" + COL_TASK_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_TASKS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- USER CRUD ---

    public long registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, user.getName());
        values.put(COL_USER_USERNAME, user.getUsername());
        values.put(COL_USER_EMAIL, user.getEmail());
        values.put(COL_USER_PASSWORD, user.getPassword());
        values.put(COL_USER_PHONE, user.getPhone());
        values.put(COL_USER_BIRTHDATE, user.getBirthdate());
        values.put(COL_USER_IMAGE, user.getProfileImageUri());
        return db.insert(TABLE_USERS, null, values);
    }

    public int updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, user.getName());
        values.put(COL_USER_PHONE, user.getPhone());
        values.put(COL_USER_BIRTHDATE, user.getBirthdate());
        values.put(COL_USER_PASSWORD, user.getPassword());
        values.put(COL_USER_IMAGE, user.getProfileImageUri());

        return db.update(TABLE_USERS, values, COL_USER_ID + " = ?",
                new String[]{String.valueOf(user.getUserId())});
    }

    public User checkLogin(String identifier, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "(" + COL_USER_USERNAME + "=? OR " + COL_USER_EMAIL + "=?) AND " + COL_USER_PASSWORD + "=?";
        String[] selectionArgs = {identifier, identifier, password};
        
        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            User user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_BIRTHDATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_IMAGE))
            );
            cursor.close();
            return user;
        }
        return null;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            User user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_BIRTHDATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_IMAGE))
            );
            cursor.close();
            return user;
        }
        return null;
    }

    // --- TASK CRUD ---

    public long addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_USER_ID, task.getUserId());
        values.put(COL_TASK_TITLE, task.getTitle());
        values.put(COL_TASK_CATEGORY, task.getCategory());
        values.put(COL_TASK_PRIORITY, task.getPriority());
        values.put(COL_TASK_DUE_DATE, task.getDueDate());
        values.put(COL_TASK_NOTES, task.getNotes());
        values.put(COL_TASK_LOCATION, task.getLocationAddress());
        return db.insert(TABLE_TASKS, null, values);
    }

    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_TITLE, task.getTitle());
        values.put(COL_TASK_CATEGORY, task.getCategory());
        values.put(COL_TASK_PRIORITY, task.getPriority());
        values.put(COL_TASK_DUE_DATE, task.getDueDate());
        values.put(COL_TASK_NOTES, task.getNotes());
        values.put(COL_TASK_LOCATION, task.getLocationAddress());

        return db.update(TABLE_TASKS, values, COL_TASK_ID + " = ?",
                new String[]{String.valueOf(task.getTaskId())});
    }

    public int deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TASKS, COL_TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)});
    }

    public List<Task> getTasksByCategory(int userId, String category) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null, COL_TASK_USER_ID + "=? AND " + COL_TASK_CATEGORY + "=?",
                new String[]{String.valueOf(userId), category}, null, null, COL_TASK_DUE_DATE + " ASC");
        
        if (cursor.moveToFirst()) {
            do {
                list.add(new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_CATEGORY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DUE_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_NOTES)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_LOCATION))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getTaskCount(int userId, String priority, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COL_TASK_USER_ID + "=?";
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(userId));
        
        if (priority != null) { query += " AND " + COL_TASK_PRIORITY + "=?"; args.add(priority); }
        if (date != null) { query += " AND " + COL_TASK_DUE_DATE + "=?"; args.add(date); }

        Cursor cursor = db.rawQuery(query, args.toArray(new String[0]));
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }
}
