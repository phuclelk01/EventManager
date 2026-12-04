
package com.example.eventmanager.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME =
            "event_manager.db";

    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";
    private static final String TABLE_SESSIONS = "sessions";

    // Constructor
    public DatabaseHelper(Context context) {

        super(context, DATABASE_NAME,
                null, DATABASE_VERSION);
    }

    // Enable foreign keys
    @Override
    public void onConfigure(SQLiteDatabase db) {

        super.onConfigure(db);

        db.setForeignKeyConstraintsEnabled(true);
    }

    // Create database tables
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createEventsTable =
                "CREATE TABLE " + TABLE_EVENTS + " (" +

                        "event_id INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        "event_name TEXT NOT NULL COLLATE NOCASE, " +

                        "event_date TEXT NOT NULL, " +

                        "organiser TEXT NOT NULL, " +

                        "location TEXT NOT NULL, " +

                        "description TEXT, " +

                        "contact_email TEXT, " +

                        "contact_phone TEXT, " +

                        "UNIQUE(event_name, event_date)" +

                        ")";

        db.execSQL(createEventsTable);

        String createSessionsTable =
                "CREATE TABLE " + TABLE_SESSIONS + " (" +

                        "session_id INTEGER PRIMARY KEY AUTOINCREMENT, " +

                        "event_id INTEGER NOT NULL, " +

                        "session_name TEXT NOT NULL, " +

                        "session_time TEXT NOT NULL, " +

                        "speaker TEXT, " +

                        "room TEXT, " +

                        "session_type TEXT NOT NULL, " +

                        "description TEXT, " +

                        "FOREIGN KEY(event_id) " +

                        "REFERENCES events(event_id) " +

                        "ON DELETE CASCADE" +

                        ")";

        db.execSQL(createSessionsTable);

        db.execSQL(
                "CREATE INDEX idx_session_event " +
                        "ON sessions(event_id)"
        );
    }

    // Database upgrade
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Add migration code when the database changes.
    }

    // ==========================
    // EVENT MANAGEMENT
    // ==========================

    // Convert event object to database values
    private ContentValues getEventValues(Event event) {

        ContentValues values = new ContentValues();

        values.put(
                "event_name",
                event.getEventName().trim()
        );

        values.put(
                "event_date",
                event.getEventDate().trim()
        );

        values.put(
                "organiser",
                event.getOrganiser()
        );

        values.put(
                "location",
                event.getLocation()
        );

        values.put(
                "description",
                event.getDescription()
        );

        values.put(
                "contact_email",
                event.getContactEmail()
        );

        values.put(
                "contact_phone",
                event.getContactPhone()
        );

        return values;
    }

    // Add new event
    public long addEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = getEventValues(event);

        return db.insert(
                TABLE_EVENTS,
                null,
                values
        );
    }

    // Update event
    public int updateEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = getEventValues(event);

        return db.update(
                TABLE_EVENTS,
                values,
                "event_id = ?",
                new String[]{
                        String.valueOf(event.getEventId())
                }
        );
    }

    // Delete event
    public int deleteEvent(int eventId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_EVENTS,
                "event_id = ?",
                new String[]{
                        String.valueOf(eventId)
                }
        );
    }

    // Check duplicate event
    public boolean isDuplicateEvent(
            String name,
            String date,
            int currentEventId) {

        SQLiteDatabase db = getReadableDatabase();

        String sql =
                "SELECT event_id FROM events " +
                        "WHERE event_name = ? COLLATE NOCASE " +
                        "AND event_date = ? " +
                        "AND event_id != ?";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        name.trim(),
                        date.trim(),
                        String.valueOf(currentEventId)
                }
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();

        return exists;
    }

    // Convert cursor to event object
    private Event readEvent(Cursor cursor) {

        Event event = new Event();

        event.setEventId(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("event_id")
                )
        );

        event.setEventName(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("event_name")
                )
        );

        event.setEventDate(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("event_date")
                )
        );

        event.setOrganiser(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("organiser")
                )
        );

        event.setLocation(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("location")
                )
        );

        event.setDescription(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                )
        );

        event.setContactEmail(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("contact_email")
                )
        );

        event.setContactPhone(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("contact_phone")
                )
        );

        event.setTotalSessions(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("total_sessions")
                )
        );

        return event;
    }

    // Base query with session count
    private String eventQuery() {

        return "SELECT e.*, " +

                "(SELECT COUNT(*) FROM sessions s " +

                "WHERE s.event_id = e.event_id) " +

                "AS total_sessions " +

                "FROM events e ";
    }

    // Get all events
    public ArrayList<Event> getAllEvents() {

        SQLiteDatabase db = getReadableDatabase();

        ArrayList<Event> events = new ArrayList<>();

        String sql = eventQuery() +
                "ORDER BY e.event_id DESC";

        Cursor cursor = db.rawQuery(sql, null);

        while (cursor.moveToNext()) {

            events.add(readEvent(cursor));
        }

        cursor.close();

        return events;
    }

    // Get event by ID
    public Event getEventById(int eventId) {

        SQLiteDatabase db = getReadableDatabase();

        String sql = eventQuery() +
                "WHERE e.event_id = ?";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(eventId)
                }
        );

        Event event = null;

        if (cursor.moveToFirst()) {

            event = readEvent(cursor);
        }

        cursor.close();

        return event;
    }

    // Count all events
    public int getTotalEvents() {

        SQLiteDatabase db = getReadableDatabase();

        return (int) DatabaseUtils.queryNumEntries(
                db,
                TABLE_EVENTS
        );
    }

    // ==========================
    // SESSION MANAGEMENT
    // ==========================

    // Convert session object to database values
    private ContentValues getSessionValues(Session session) {

        ContentValues values = new ContentValues();

        values.put(
                "event_id",
                session.getEventId()
        );

        values.put(
                "session_name",
                session.getSessionName()
        );

        values.put(
                "session_time",
                session.getSessionTime()
        );

        values.put(
                "speaker",
                session.getSpeaker()
        );

        values.put(
                "room",
                session.getRoom()
        );

        values.put(
                "session_type",
                session.getSessionType()
        );

        values.put(
                "description",
                session.getDescription()
        );

        return values;
    }

    // Add new session
    public long addSession(Session session) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values =
                getSessionValues(session);

        return db.insert(
                TABLE_SESSIONS,
                null,
                values
        );
    }

    // Update session
    public int updateSession(Session session) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values =
                getSessionValues(session);

        return db.update(
                TABLE_SESSIONS,
                values,
                "session_id = ?",
                new String[]{
                        String.valueOf(session.getSessionId())
                }
        );
    }

    // Delete session
    public int deleteSession(int sessionId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_SESSIONS,
                "session_id = ?",
                new String[]{
                        String.valueOf(sessionId)
                }
        );
    }

    // Convert cursor to session object
    private Session readSession(Cursor cursor) {

        Session session = new Session();

        session.setSessionId(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("session_id")
                )
        );

        session.setEventId(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("event_id")
                )
        );

        session.setSessionName(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("session_name")
                )
        );

        session.setSessionTime(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("session_time")
                )
        );

        session.setSpeaker(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("speaker")
                )
        );

        session.setRoom(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("room")
                )
        );

        session.setSessionType(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("session_type")
                )
        );

        session.setDescription(
                cursor.getString(
                        cursor.getColumnIndexOrThrow("description")
                )
        );

        return session;
    }

    // Get all sessions
    public ArrayList<Session> getAllSessions() {

        SQLiteDatabase db = getReadableDatabase();

        ArrayList<Session> sessions = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM sessions " +
                        "ORDER BY session_time ASC",
                null
        );

        while (cursor.moveToNext()) {

            sessions.add(readSession(cursor));
        }

        cursor.close();

        return sessions;
    }

    // Get sessions belonging to an event
    public ArrayList<Session> getSessionsByEvent(
            int eventId) {

        SQLiteDatabase db = getReadableDatabase();

        ArrayList<Session> sessions = new ArrayList<>();

        String sql =
                "SELECT * FROM sessions " +
                        "WHERE event_id = ? " +
                        "ORDER BY session_time ASC";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(eventId)
                }
        );

        while (cursor.moveToNext()) {

            sessions.add(readSession(cursor));
        }

        cursor.close();

        return sessions;
    }

    // Get session by ID
    public Session getSessionById(int sessionId) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM sessions " +
                        "WHERE session_id = ?",
                new String[]{
                        String.valueOf(sessionId)
                }
        );

        Session session = null;

        if (cursor.moveToFirst()) {

            session = readSession(cursor);
        }

        cursor.close();

        return session;
    }

    // Count sessions belonging to an event
    public int getSessionCount(int eventId) {

        SQLiteDatabase db = getReadableDatabase();

        return (int) DatabaseUtils.queryNumEntries(
                db,
                TABLE_SESSIONS,
                "event_id = ?",
                new String[]{
                        String.valueOf(eventId)
                }
        );
    }

    // Count all sessions
    public int getTotalSessions() {

        SQLiteDatabase db = getReadableDatabase();

        return (int) DatabaseUtils.queryNumEntries(
                db,
                TABLE_SESSIONS
        );
    }

    // ==========================
    // SEARCH FUNCTIONS
    // ==========================

    // Search events by name or description
    public ArrayList<Event> searchEvents(String keyword) {

        SQLiteDatabase db = getReadableDatabase();

        ArrayList<Event> events = new ArrayList<>();

        String search = "%" + keyword.trim() + "%";

        String sql = eventQuery() +

                "WHERE e.event_name LIKE ? " +

                "OR e.description LIKE ? " +

                "ORDER BY e.event_id DESC";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        search,
                        search
                }
        );

        while (cursor.moveToNext()) {

            events.add(readEvent(cursor));
        }

        cursor.close();

        return events;
    }

    // Search sessions inside an event
    public ArrayList<Session> searchSessions(
            int eventId,
            String keyword) {

        SQLiteDatabase db = getReadableDatabase();

        ArrayList<Session> sessions = new ArrayList<>();

        String search = "%" + keyword.trim() + "%";

        String sql =
                "SELECT * FROM sessions " +

                        "WHERE event_id = ? " +

                        "AND (session_name LIKE ? " +

                        "OR description LIKE ?) " +

                        "ORDER BY session_time ASC";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(eventId),
                        search,
                        search
                }
        );

        while (cursor.moveToNext()) {

            sessions.add(readSession(cursor));
        }

        cursor.close();

        return sessions;
    }
    // Count sessions belonging to an event
    public int getSessionCountByEvent(int eventId) {

        SQLiteDatabase db = getReadableDatabase();

        String query =
                "SELECT COUNT(*) FROM sessions " +
                        "WHERE event_id = ?";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(eventId)
                }
        )) {

            if (cursor.moveToFirst()) {

                return cursor.getInt(0);
            }

            return 0;
        }
    }

    // Advanced event search
    public ArrayList<Event> advancedSearchEvents(
            String keyword,
            String date,
            String organiser) {

        SQLiteDatabase db = getReadableDatabase();

        ArrayList<Event> events = new ArrayList<>();

        String sql = eventQuery() + "WHERE 1 = 1";

        ArrayList<String> arguments = new ArrayList<>();

        if (!keyword.trim().isEmpty()) {

            sql += " AND (e.event_name LIKE ? " +
                    "OR e.description LIKE ?)";

            arguments.add(
                    "%" + keyword.trim() + "%"
            );

            arguments.add(
                    "%" + keyword.trim() + "%"
            );
        }

        if (!date.trim().isEmpty()) {

            sql += " AND e.event_date = ?";

            arguments.add(date.trim());
        }

        if (!organiser.trim().isEmpty()) {

            sql += " AND e.organiser LIKE ?";

            arguments.add(
                    "%" + organiser.trim() + "%"
            );
        }

        sql += " ORDER BY e.event_id DESC";

        Cursor cursor = db.rawQuery(
                sql,
                arguments.toArray(new String[0])
        );

        while (cursor.moveToNext()) {

            events.add(readEvent(cursor));
        }

        cursor.close();

        return events;
    }
    // Advanced event search
    public ArrayList<Event> searchEventsAdvanced(
            String field,
            String keyword) {

        ArrayList<Event> events = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String column;

        switch (field) {

            case "Event Name":
                column = "event_name";
                break;

            case "Description":
                column = "description";
                break;

            case "Event Date":
                column = "event_date";
                break;

            case "Organiser":
                column = "organiser";
                break;

            default:
                column = "event_name";
                break;
        }

        String query =
                "SELECT * FROM events WHERE " +
                        column + " LIKE ? " +
                        "ORDER BY event_id DESC";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{"%" + keyword + "%"}
        )) {

            while (cursor.moveToNext()) {

                Event event = new Event(

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("event_id")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("event_name")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("event_date")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("organiser")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("location")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("description")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("contact_email")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("contact_phone")
                        )
                );

                events.add(event);
            }
        }

        return events;
    }
    // Advanced session search
    public ArrayList<Session> searchSessionsAdvanced(
            int eventId,
            String field,
            String keyword) {

        ArrayList<Session> sessions = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String column;

        switch (field) {

            case "Description":
                column = "description";
                break;

            case "Session Name":
            default:
                column = "session_name";
                break;
        }

        String query =
                "SELECT * FROM sessions " +
                        "WHERE event_id = ? " +
                        "AND " + column + " LIKE ? " +
                        "ORDER BY session_time ASC";

        try (Cursor cursor = db.rawQuery(
                query,
                new String[]{
                        String.valueOf(eventId),
                        "%" + keyword + "%"
                }
        )) {

            while (cursor.moveToNext()) {

                Session session = new Session(

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("session_id")
                        ),

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("event_id")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("session_name")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("session_time")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("speaker")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("room")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("session_type")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("description")
                        )
                );

                sessions.add(session);
            }
        }

        return sessions;
    }

}
