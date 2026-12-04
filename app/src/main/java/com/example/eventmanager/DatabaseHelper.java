
package com.example.eventmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "events.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";

    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_DATE = "date";
    private static final String COL_LOCATION = "location";
    private static final String COL_ORGANISER = "organiser";
    private static final String COL_TYPE = "type";
    private static final String COL_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create the events table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_ORGANISER + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL)";

        db.execSQL(createTable);
    }

    // Future database upgrades
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        // Add database migration logic when the schema changes.
    }

    // Convert an Event object into database values
    private ContentValues getEventValues(Event event) {

        ContentValues values = new ContentValues();

        values.put(COL_NAME, event.getName());
        values.put(COL_DATE, event.getDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANISER, event.getOrganiser());
        values.put(COL_TYPE, event.getType());
        values.put(COL_STATUS, event.getStatus());

        return values;
    }

    // CREATE: Insert a new event
    public long insertEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();

        return db.insert(
                TABLE_EVENTS,
                null,
                getEventValues(event)
        );
    }

    // READ: Retrieve all saved events
    public ArrayList<Event> getAllEvents() {

        ArrayList<Event> events = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC")) {

            while (cursor.moveToNext()) {

                Event event = new Event(
                        cursor.getLong(
                                cursor.getColumnIndexOrThrow(COL_ID)),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow(COL_NAME)),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow(COL_DATE)),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow(COL_LOCATION)),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow(COL_ORGANISER)),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow(COL_TYPE)),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow(COL_STATUS))
                );

                events.add(event);
            }
        }

        return events;
    }

    // UPDATE: Edit an existing event
    public int updateEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();

        return db.update(
                TABLE_EVENTS,
                getEventValues(event),
                COL_ID + " = ?",
                new String[]{
                        String.valueOf(event.getId())
                }
        );
    }

    // DELETE: Remove an existing event
    public int deleteEvent(long id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_EVENTS,
                COL_ID + " = ?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }
}
