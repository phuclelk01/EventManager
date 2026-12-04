
package com.example.eventmanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.R;
import com.example.eventmanager.adapter.SessionAdapter;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;
import com.example.eventmanager.utils.AutoSyncUtils;
import java.util.ArrayList;
import com.example.eventmanager.utils.CalendarUtils;
import com.example.eventmanager.utils.ShareUtils;

import java.io.File;

public class EventDetailActivity extends AppCompatActivity {

    private TextView txtDetailEventName;
    private TextView txtDetailEventDate;
    private TextView txtDetailOrganiser;
    private TextView txtDetailLocation;
    private TextView txtDetailDescription;
    private TextView txtDetailEmail;
    private TextView txtDetailPhone;

    private TextView txtSessionCount;
    private TextView txtEmptySessions;

    private LinearLayout sessionContainer;

    private Button btnEditEvent;
    private Button btnAddSession;
    private Button btnBack;

    private DatabaseHelper databaseHelper;

    private Button btnGenerateQRCode;
    private Button btnAddToCalendar;
    private Button btnExportSchedule;
    private Button btnShareEvent;
    private int eventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_event_detail);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return insets;
                }
        );

        databaseHelper = new DatabaseHelper(this);

        connectViews();

        eventId = getIntent().getIntExtra(
                "EVENT_ID",
                -1
        );

        if (eventId == -1) {

            Toast.makeText(
                    this,
                    "Invalid event ID",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Edit event
        btnEditEvent.setOnClickListener(v -> {

            editEvent();
        });

        // Add session
        btnAddSession.setOnClickListener(v -> {

            addSession();
        });

        // Back to event list
        btnBack.setOnClickListener(v -> {

            finish();
        });
        setupAdditionalFeatures();
    }

    // Connect XML components
    private void connectViews() {

        txtDetailEventName =
                findViewById(R.id.txtDetailEventName);

        txtDetailEventDate =
                findViewById(R.id.txtDetailEventDate);

        txtDetailOrganiser =
                findViewById(R.id.txtDetailOrganiser);

        txtDetailLocation =
                findViewById(R.id.txtDetailLocation);

        txtDetailDescription =
                findViewById(R.id.txtDetailDescription);

        txtDetailEmail =
                findViewById(R.id.txtDetailEmail);

        txtDetailPhone =
                findViewById(R.id.txtDetailPhone);

        txtSessionCount =
                findViewById(R.id.txtSessionCount);

        txtEmptySessions =
                findViewById(R.id.txtEmptySessions);

        sessionContainer =
                findViewById(R.id.sessionContainer);

        btnEditEvent =
                findViewById(R.id.btnEditEvent);

        btnAddSession =
                findViewById(R.id.btnAddSession);

        btnBack =
                findViewById(R.id.btnBack);
    }

    // Load event information
    private void loadEventDetails() {

        Event event =
                databaseHelper.getEventById(eventId);

        if (event == null) {

            Toast.makeText(
                    this,
                    "Event not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        txtDetailEventName.setText(
                event.getEventName()
        );

        txtDetailEventDate.setText(
                event.getEventDate()
        );

        txtDetailOrganiser.setText(
                event.getOrganiser()
        );

        txtDetailLocation.setText(
                event.getLocation()
        );

        txtDetailDescription.setText(
                displayValue(event.getDescription())
        );

        txtDetailEmail.setText(
                displayValue(event.getContactEmail())
        );

        txtDetailPhone.setText(
                displayValue(event.getContactPhone())
        );

        loadSessions();
    }

    // Display optional information
    private String displayValue(String value) {

        if (value == null || value.trim().isEmpty()) {

            return "Not provided";
        }

        return value;
    }

    // Load sessions belonging to this event
    private void loadSessions() {

        ArrayList<Session> sessions =
                databaseHelper.getSessionsByEvent(eventId);

        txtSessionCount.setText(
                sessions.size() + " Sessions"
        );

        sessionContainer.removeAllViews();

        if (sessions.isEmpty()) {

            txtEmptySessions.setVisibility(View.VISIBLE);

            return;
        }

        txtEmptySessions.setVisibility(View.GONE);

        SessionAdapter adapter = new SessionAdapter(
                this,
                sessions,
                new SessionAdapter.SessionActionListener() {

                    @Override
                    public void onEdit(Session session) {

                        editSession(session);
                    }

                    @Override
                    public void onDelete(Session session) {

                        confirmDeleteSession(session);
                    }
                }
        );

        // Display session cards
        for (int i = 0; i < adapter.getCount(); i++) {

            View sessionView = adapter.getView(
                    i,
                    null,
                    sessionContainer
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(
                    0,
                    0,
                    0,
                    dpToPx(12)
            );

            sessionView.setLayoutParams(params);

            sessionContainer.addView(sessionView);
        }
    }

    // Edit current event
    private void editEvent() {

        Intent intent = new Intent(
                this,
                EventFormActivity.class
        );

        intent.putExtra(
                "EVENT_ID",
                eventId
        );

        startActivity(intent);
    }

    // Add a new session
    private void addSession() {

        Intent intent = new Intent(
                this,
                SessionFormActivity.class
        );

        intent.putExtra(
                "EVENT_ID",
                eventId
        );

        startActivity(intent);
    }

    // Edit existing session
    private void editSession(Session session) {

        Intent intent = new Intent(
                this,
                SessionFormActivity.class
        );

        intent.putExtra(
                "EVENT_ID",
                eventId
        );

        intent.putExtra(
                "SESSION_ID",
                session.getSessionId()
        );

        startActivity(intent);
    }

    // Confirm session deletion
    private void confirmDeleteSession(Session session) {

        new AlertDialog.Builder(this)

                .setTitle("Delete Session")

                .setMessage(
                        "Are you sure you want to delete " +
                                session.getSessionName() + "?"
                )

                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> deleteSession(session)
                )

                .setNegativeButton("Cancel", null)

                .show();
    }

    // Delete session from SQLite
    private void deleteSession(Session session) {

        int result = databaseHelper.deleteSession(
                session.getSessionId()
        );

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Session deleted successfully",
                    Toast.LENGTH_SHORT
            ).show();
            AutoSyncUtils.synchronize(this);
            loadSessions();

        } else {

            Toast.makeText(
                    this,
                    "Unable to delete session",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Convert dp to pixels
    private int dpToPx(int dp) {

        return Math.round(
                dp * getResources()
                        .getDisplayMetrics().density
        );
    }

    // Refresh event and session information
    @Override
    protected void onResume() {

        super.onResume();

        if (eventId != -1) {

            loadEventDetails();
        }
    }

    // Close database
    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {

            databaseHelper.close();
        }
    }

    // Set up additional event features
    private void setupAdditionalFeatures() {

        btnGenerateQRCode =
                findViewById(R.id.btnGenerateQRCode);

        btnAddToCalendar =
                findViewById(R.id.btnAddToCalendar);

        btnExportSchedule =
                findViewById(R.id.btnExportSchedule);

        btnShareEvent =
                findViewById(R.id.btnShareEvent);

        // Generate QR Code
        btnGenerateQRCode.setOnClickListener(v -> {

            Intent intent = new Intent(
                    EventDetailActivity.this,
                    QRCodeActivity.class
            );

            intent.putExtra(
                    "EVENT_ID",
                    eventId
            );

            startActivity(intent);
        });

        // Add event to calendar
        btnAddToCalendar.setOnClickListener(v -> {

            Event event =
                    databaseHelper.getEventById(eventId);

            if (event == null) {

                return;
            }

            try {

                CalendarUtils.addToCalendar(
                        this,
                        event
                );

            } catch (Exception exception) {

                Toast.makeText(
                        this,
                        "Unable to open calendar",
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        // Export schedule
        btnExportSchedule.setOnClickListener(v -> {

            exportEventSchedule();
        });

        // Share event
        btnShareEvent.setOnClickListener(v -> {

            Event event =
                    databaseHelper.getEventById(eventId);

            if (event != null) {

                ShareUtils.shareEvent(
                        this,
                        event
                );
            }
        });
    }

    // Export event and session schedule
    private void exportEventSchedule() {

        Event event =
                databaseHelper.getEventById(eventId);

        if (event == null) {

            Toast.makeText(
                    this,
                    "Event not found",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            File file = CalendarUtils.exportSchedule(

                    this,

                    event,

                    databaseHelper.searchSessionsAdvanced(
                            eventId,
                            "Session Name",
                            ""
                    )
            );

            Toast.makeText(
                    this,
                    "Schedule exported successfully",
                    Toast.LENGTH_SHORT
            ).show();

            ShareUtils.shareFile(
                    this,
                    file,
                    "text/calendar",
                    "Export Schedule"
            );

        } catch (Exception exception) {

            Toast.makeText(
                    this,
                    "Export failed: "
                            + exception.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

}
