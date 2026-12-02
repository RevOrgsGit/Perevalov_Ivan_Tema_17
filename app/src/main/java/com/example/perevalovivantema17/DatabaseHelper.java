package com.example.perevalovivantema17;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "library_tema17.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_RECORDS = "library_records";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_BOOK_TITLE = "book_title";
    public static final String COLUMN_BOOK_AUTHOR = "book_author";
    public static final String COLUMN_GENRE = "genre";
    public static final String COLUMN_READER_NAME = "reader_name";
    public static final String COLUMN_TICKET_NUMBER = "ticket_number";
    public static final String COLUMN_ISSUE_TYPE = "issue_type";
    public static final String COLUMN_OPTIONS = "options";
    public static final String COLUMN_LOAN_DAYS = "loan_days";
    public static final String COLUMN_ISSUE_DATE = "issue_date";
    public static final String COLUMN_IS_RETURNED = "is_returned";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_RECORDS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_BOOK_TITLE + " TEXT NOT NULL, " +
                COLUMN_BOOK_AUTHOR + " TEXT NOT NULL, " +
                COLUMN_GENRE + " TEXT, " +
                COLUMN_READER_NAME + " TEXT NOT NULL, " +
                COLUMN_TICKET_NUMBER + " TEXT NOT NULL, " +
                COLUMN_ISSUE_TYPE + " TEXT, " +
                COLUMN_OPTIONS + " TEXT, " +
                COLUMN_LOAN_DAYS + " INTEGER, " +
                COLUMN_ISSUE_DATE + " TEXT, " +
                COLUMN_IS_RETURNED + " INTEGER DEFAULT 0);";
        db.execSQL(createTable);

        // Начальные демонстрационные данные
        insertInitialRecord(db, "Мастер и Маргарита", "М. А. Булгаков", "Художественная литература",
                "Иванов Пётр Сергеевич", "1045", "Абонемент (на дом)", "Твердый переплет", 14, "10.10.2026", 0);
        insertInitialRecord(db, "Преступление и наказание", "Ф. М. Достоевский", "Художественная литература",
                "Смирнова Анна Викторовна", "2089", "Абонемент (на дом)", "Новое издание", 21, "05.10.2026", 1);
        insertInitialRecord(db, "Философия Java", "Брюс Эккель", "Научная и учебная",
                "Перевалов Иван", "3017", "Читальный зал", "Твердый переплет, Ценное издание (залог)", 7, "25.10.2026", 0);
    }

    private void insertInitialRecord(SQLiteDatabase db, String title, String author, String genre,
                                     String reader, String ticket, String issueType, String options,
                                     int days, String date, int returned) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_BOOK_TITLE, title);
        cv.put(COLUMN_BOOK_AUTHOR, author);
        cv.put(COLUMN_GENRE, genre);
        cv.put(COLUMN_READER_NAME, reader);
        cv.put(COLUMN_TICKET_NUMBER, ticket);
        cv.put(COLUMN_ISSUE_TYPE, issueType);
        cv.put(COLUMN_OPTIONS, options);
        cv.put(COLUMN_LOAN_DAYS, days);
        cv.put(COLUMN_ISSUE_DATE, date);
        cv.put(COLUMN_IS_RETURNED, returned);
        db.insert(TABLE_RECORDS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    public long addRecord(LibraryRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = toContentValues(record);
        long id = db.insert(TABLE_RECORDS, null, cv);
        db.close();
        return id;
    }

    public int updateRecord(LibraryRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = toContentValues(record);
        int rows = db.update(TABLE_RECORDS, cv, COLUMN_ID + " = ?",
                new String[]{String.valueOf(record.getId())});
        db.close();
        return rows;
    }

    public int deleteRecord(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_RECORDS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public LibraryRecord getRecordById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECORDS, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        LibraryRecord record = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                record = cursorToRecord(cursor);
            }
            cursor.close();
        }
        db.close();
        return record;
    }

    public List<LibraryRecord> getAllRecords() {
        List<LibraryRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECORDS, null, null, null, null, null, COLUMN_ID + " DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToRecord(cursor));
            }
            cursor.close();
        }
        db.close();
        return list;
    }

    private ContentValues toContentValues(LibraryRecord record) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_BOOK_TITLE, record.getBookTitle());
        cv.put(COLUMN_BOOK_AUTHOR, record.getBookAuthor());
        cv.put(COLUMN_GENRE, record.getGenre());
        cv.put(COLUMN_READER_NAME, record.getReaderName());
        cv.put(COLUMN_TICKET_NUMBER, record.getTicketNumber());
        cv.put(COLUMN_ISSUE_TYPE, record.getIssueType());
        cv.put(COLUMN_OPTIONS, record.getOptions());
        cv.put(COLUMN_LOAN_DAYS, record.getLoanDays());
        cv.put(COLUMN_ISSUE_DATE, record.getIssueDate());
        cv.put(COLUMN_IS_RETURNED, record.isReturned() ? 1 : 0);
        return cv;
    }

    private LibraryRecord cursorToRecord(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_TITLE));
        String author = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_AUTHOR));
        String genre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE));
        String reader = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_READER_NAME));
        String ticket = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TICKET_NUMBER));
        String issueType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ISSUE_TYPE));
        String options = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTIONS));
        int days = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LOAN_DAYS));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ISSUE_DATE));
        boolean returned = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_RETURNED)) == 1;

        return new LibraryRecord(id, title, author, genre, reader, ticket, issueType, options, days, date, returned);
    }
}
