
package com.example.eventmanager.ui;

import android.app.TimePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.R;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;
import com.example.eventmanager.utils.ValidationUtils;
import com.example.eventmanager.utils.AutoSyncUtils;
import java.util.Calendar;
import java.util.Locale;

public class SessionFormActivity extends AppCompatActivity {

    private TextView txtSessionFormTitle;
    private TextView txtParentEvent;

    private EditText edtSessionName;
    private EditText edtSessionTime;
    private EditText edtSpeaker;
    private EditText edtRoom;
    private EditText edtSessionDescription;

    private Spinner spinnerSessionType;

    private Button btnSaveSession;
    private Button btnCancel;

    private DatabaseHelper databaseHelper;

    private int eventId = -1;
    private int sessionId = -1;

    private final String[] sessionTypes = {
            "Select Session Type",
            "Presentation",
            "Workshop",
            "Seminar",
            "Panel Discussion",
            "Networking",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_session_form);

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

        setupSpinner();

        // Receive event and session IDs
        eventId = getIntent().getIntExtra(
                "EVENT_ID", -1
        );

        sessionId = getIntent().getIntExtra(
                "SESSION_ID", -1
        );

        // Check parent event
        Event event = databaseHelper.getEventById(eventId);

        if (event == null) {

            Toast.makeText(
                    this,
                    "Event not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        txtParentEvent.setText(
                "Event: " + event.getEventName()
        );

        // Edit mode
        if (sessionId != -1) {

            txtSessionFormTitle.setText("Edit Session");

            btnSaveSession.setText("Update Session");

            loadSession();
        }

        // Select time
        edtSessionTime.setOnClickListener(v -> {

            showTimePicker();
        });

        // Save session
        btnSaveSession.setOnClickListener(v -> {

            validateAndConfirm();
        });

        // Cancel
        btnCancel.setOnClickListener(v -> {

            finish();
        });
    }

    // Connect XML components
    private void connectViews() {

        txtSessionFormTitle =
                findViewById(R.id.txtSessionFormTitle);

        txtParentEvent =
                findViewById(R.id.txtParentEvent);

        edtSessionName =
                findViewById(R.id.edtSessionName);

        edtSessionTime =
                findViewById(R.id.edtSessionTime);

        edtSpeaker =
                findViewById(R.id.edtSpeaker);

        edtRoom =
                findViewById(R.id.edtRoom);

        edtSessionDescription =
                findViewById(R.id.edtSessionDescription);

        spinnerSessionType =
                findViewById(R.id.spinnerSessionType);

        btnSaveSession =
                findViewById(R.id.btnSaveSession);

        btnCancel =
                findViewById(R.id.btnCancel);
    }

    // Set up session type spinner
    private void setupSpinner() {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        sessionTypes
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerSessionType.setAdapter(adapter);
    }

    // Select session time
    private void showTimePicker() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        int minute = calendar.get(Calendar.MINUTE);

        String currentTime =
                edtSessionTime.getText().toString();

        if (ValidationUtils.isValidTime(currentTime)) {

            String[] parts = currentTime.split(":");

            hour = Integer.parseInt(parts[0]);

            minute = Integer.parseInt(parts[1]);
        }

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    String time = String.format(
                            Locale.US,
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    edtSessionTime.setText(time);
                },
                hour,
                minute,
                true
        );

        dialog.show();
    }

    // Load an existing session
    private void loadSession() {

        Session session =
                databaseHelper.getSessionById(sessionId);

        if (session == null ||
                session.getEventId() != eventId) {

            Toast.makeText(
                    this,
                    "Session not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        edtSessionName.setText(
                session.getSessionName()
        );

        edtSessionTime.setText(
                session.getSessionTime()
        );

        edtSpeaker.setText(
                session.getSpeaker()
        );

        edtRoom.setText(
                session.getRoom()
        );

        edtSessionDescription.setText(
                session.getDescription()
        );

        // Select existing session type
        for (int i = 0; i < sessionTypes.length; i++) {

            if (sessionTypes[i].equals(
                    session.getSessionType())) {

                spinnerSessionType.setSelection(i);

                break;
            }
        }
    }

    // Validate user input
    private void validateAndConfirm() {

        String name =
                edtSessionName.getText().toString().trim();

        String time =
                edtSessionTime.getText().toString().trim();

        String speaker =
                edtSpeaker.getText().toString().trim();

        String room =
                edtRoom.getText().toString().trim();

        String type =
                spinnerSessionType
                        .getSelectedItem()
                        .toString();

        String description =
                edtSessionDescription
                        .getText()
                        .toString()
                        .trim();

        String error =
                ValidationUtils.validateSession(
                        name,
                        time,
                        speaker,
                        room,
                        type
                );

        if (error != null) {

            Toast.makeText(
                    this,
                    error,
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Session session = new Session(
                sessionId,
                eventId,
                name,
                time,
                speaker,
                room,
                type,
                description
        );

        showConfirmation(session);
    }

    // Confirm session information
    private void showConfirmation(Session session) {

        String message =
                "Session Name: " +
                        session.getSessionName() +

                        "\n\nTime: " +
                        session.getSessionTime() +

                        "\n\nSpeaker: " +
                        session.getSpeaker() +

                        "\n\nRoom: " +
                        session.getRoom() +

                        "\n\nType: " +
                        session.getSessionType() +

                        "\n\nDescription: " +
                        session.getDescription();

        new AlertDialog.Builder(this)

                .setTitle("Confirm Session Information")

                .setMessage(message)

                .setPositiveButton(
                        "Confirm",
                        (dialog, which) -> saveSession(session)
                )

                .setNegativeButton("Edit", null)

                .show();
    }

    // Save session to SQLite
    private void saveSession(Session session) {

        boolean success;

        try {

            if (sessionId == -1) {

                long result =
                        databaseHelper.addSession(session);

                success = result != -1;

            } else {

                int result =
                        databaseHelper.updateSession(session);

                success = result > 0;
            }

        } catch (SQLiteException e) {

            success = false;
        }

        if (success) {

            Toast.makeText(
                    this,
                    "Session saved successfully",
                    Toast.LENGTH_SHORT
            ).show();
            AutoSyncUtils.synchronize(this);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save session",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {

            databaseHelper.close();
        }
    }
}
