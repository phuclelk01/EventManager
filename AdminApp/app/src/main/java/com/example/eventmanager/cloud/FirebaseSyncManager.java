
package com.example.eventmanager.cloud;

import android.content.Context;

import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;
import com.example.eventmanager.utils.NetworkUtils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FirebaseSyncManager {

    // Replace with your actual Firebase Database URL
    private static final String DATABASE_URL =
            "https://eventmanager2-e8853-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private static boolean syncing = false;

    private final Context context;

    private final DatabaseReference databaseReference;

    private final FirebaseAuth firebaseAuth;

    public interface SyncCallback {

        void onSuccess(String message);

        void onFailure(String message);
    }

    public FirebaseSyncManager(Context context) {

        this.context = context.getApplicationContext();

        firebaseAuth = FirebaseAuth.getInstance();

        databaseReference = FirebaseDatabase
                .getInstance(DATABASE_URL)
                .getReference();
    }

    // Upload all events and sessions
    public void syncAllData(SyncCallback callback) {

        if (!NetworkUtils.isNetworkAvailable(context)) {

            callback.onFailure(
                    "No Internet connection"
            );

            return;
        }

        if (firebaseAuth.getCurrentUser() == null) {

            callback.onFailure(
                    "Please sign in as Admin"
            );

            return;
        }

        if (syncing) {

            callback.onFailure(
                    "Synchronization is already running"
            );

            return;
        }

        syncing = true;

        DatabaseHelper databaseHelper =
                new DatabaseHelper(context);

        try {

            ArrayList<Event> events =
                    databaseHelper.getAllEvents();

            ArrayList<Session> sessions =
                    databaseHelper.getAllSessions();

            Map<String, Object> eventMap =
                    new HashMap<>();

            Map<String, Object> sessionMap =
                    new HashMap<>();

            // Convert events to Firebase data
            for (Event event : events) {

                Map<String, Object> data =
                        new HashMap<>();

                data.put(
                        "eventId",
                        event.getEventId()
                );

                data.put(
                        "eventName",
                        event.getEventName()
                );

                data.put(
                        "eventDate",
                        event.getEventDate()
                );

                data.put(
                        "organiser",
                        event.getOrganiser()
                );

                data.put(
                        "location",
                        event.getLocation()
                );

                data.put(
                        "description",
                        event.getDescription()
                );

                data.put(
                        "totalSessions",
                        databaseHelper
                                .getSessionCountByEvent(
                                        event.getEventId()
                                )
                );

                eventMap.put(
                        String.valueOf(event.getEventId()),
                        data
                );
            }

            // Convert sessions to Firebase data
            for (Session session : sessions) {

                Map<String, Object> data =
                        new HashMap<>();

                data.put(
                        "sessionId",
                        session.getSessionId()
                );

                data.put(
                        "eventId",
                        session.getEventId()
                );

                data.put(
                        "sessionName",
                        session.getSessionName()
                );

                data.put(
                        "sessionTime",
                        session.getSessionTime()
                );

                data.put(
                        "speaker",
                        session.getSpeaker()
                );

                data.put(
                        "room",
                        session.getRoom()
                );

                data.put(
                        "sessionType",
                        session.getSessionType()
                );

                data.put(
                        "description",
                        session.getDescription()
                );

                sessionMap.put(
                        String.valueOf(
                                session.getSessionId()
                        ),
                        data
                );
            }

            // Prepare atomic update
            Map<String, Object> updates =
                    new HashMap<>();

            updates.put(
                    "events",
                    eventMap.isEmpty() ? null : eventMap
            );

            updates.put(
                    "sessions",
                    sessionMap.isEmpty() ? null : sessionMap
            );

            updates.put(
                    "lastSync",
                    ServerValue.TIMESTAMP
            );

            int totalEvents = events.size();

            int totalSessions = sessions.size();

            // Upload to Firebase
            databaseReference
                    .updateChildren(updates)
                    .addOnCompleteListener(task -> {

                        syncing = false;

                        if (task.isSuccessful()) {

                            callback.onSuccess(

                                    "Synchronization successful!"

                                            + "\nEvents: "
                                            + totalEvents

                                            + "\nSessions: "
                                            + totalSessions
                            );

                        } else {

                            String error =
                                    task.getException() != null

                                            ? task.getException()
                                            .getMessage()

                                            : "Unknown Firebase error";

                            callback.onFailure(error);
                        }
                    });

        } catch (Exception exception) {

            syncing = false;

            callback.onFailure(
                    exception.getMessage()
            );

        } finally {

            databaseHelper.close();
        }
    }
}
