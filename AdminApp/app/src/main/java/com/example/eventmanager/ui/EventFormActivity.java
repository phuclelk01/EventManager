
package com.example.eventmanager.ui;

import android.app.DatePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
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
import com.example.eventmanager.utils.ValidationUtils;

import java.util.Calendar;
import java.util.Locale;
import com.example.eventmanager.utils.AutoSyncUtils;

public class EventFormActivity extends AppCompatActivity {

    private TextView txtFormTitle;

    private EditText edtEventName;
    private EditText edtEventDate;
    private EditText edtOrganiser;
    private EditText edtLocation;
    private EditText edtDescription;
    private EditText edtContactEmail;
    private EditText edtContactPhone;

    private Button btnSaveEvent;
    private Button btnCancel;

    private DatabaseHelper databaseHelper;

    private int eventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_event_form);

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

        // Get event ID from previous activity
        eventId = getIntent().getIntExtra(
                "EVENT_ID", -1
        );

        // Edit mode
        if (eventId != -1) {

            txtFormTitle.setText("Edit Event");

            btnSaveEvent.setText("Update Event");

            loadEvent();
        }

        // Open date picker
        edtEventDate.setOnClickListener(v -> {

            showDatePicker();
        });

        // Validate and save event
        btnSaveEvent.setOnClickListener(v -> {

            validateAndConfirm();
        });

        // Close form
        btnCancel.setOnClickListener(v -> {

            finish();
        });
    }

    // Connect Java with XML
    private void connectViews() {

        txtFormTitle = findViewById(R.id.txtFormTitle);

        edtEventName = findViewById(R.id.edtEventName);

        edtEventDate = findViewById(R.id.edtEventDate);

        edtOrganiser = findViewById(R.id.edtOrganiser);

        edtLocation = findViewById(R.id.edtLocation);

        edtDescription = findViewById(R.id.edtDescription);

        edtContactEmail = findViewById(R.id.edtContactEmail);

        edtContactPhone = findViewById(R.id.edtContactPhone);

        btnSaveEvent = findViewById(R.id.btnSaveEvent);

        btnCancel = findViewById(R.id.btnCancel);
    }

    // Select event date
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);

        int month = calendar.get(Calendar.MONTH);

        int day = calendar.get(Calendar.DAY_OF_MONTH);

        String currentDate =
                edtEventDate.getText().toString();

        if (ValidationUtils.isValidDate(currentDate)) {

            String[] parts = currentDate.split("/");

            day = Integer.parseInt(parts[0]);

            month = Integer.parseInt(parts[1]) - 1;

            year = Integer.parseInt(parts[2]);
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    String date = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear
                    );

                    edtEventDate.setText(date);
                },
                year,
                month,
                day
        );

        dialog.show();
    }

    // Load existing event
    private void loadEvent() {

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

        edtEventName.setText(event.getEventName());

        edtEventDate.setText(event.getEventDate());

        edtOrganiser.setText(event.getOrganiser());

        edtLocation.setText(event.getLocation());

        edtDescription.setText(event.getDescription());

        edtContactEmail.setText(event.getContactEmail());

        edtContactPhone.setText(event.getContactPhone());
    }

    // Validate user input
    private void validateAndConfirm() {

        String name =
                edtEventName.getText().toString().trim();

        String date =
                edtEventDate.getText().toString().trim();

        String organiser =
                edtOrganiser.getText().toString().trim();

        String location =
                edtLocation.getText().toString().trim();

        String description =
                edtDescription.getText().toString().trim();

        String email =
                edtContactEmail.getText().toString().trim();

        String phone =
                edtContactPhone.getText().toString().trim();

        String error = ValidationUtils.validateEvent(
                name,
                date,
                organiser,
                location,
                email,
                phone
        );

        // Display validation error
        if (error != null) {

            Toast.makeText(
                    this,
                    error,
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Check duplicate event
        if (databaseHelper.isDuplicateEvent(
                name,
                date,
                eventId)) {

            Toast.makeText(
                    this,
                    "An event with the same name and date already exists",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Event event = new Event(
                eventId,
                name,
                date,
                organiser,
                location,
                description,
                email,
                phone
        );

        showConfirmation(event);
    }

    // Confirm event information
    private void showConfirmation(Event event) {

        String message =
                "Event Name: " + event.getEventName() +

                        "\n\nDate: " + event.getEventDate() +

                        "\n\nOrganiser: " + event.getOrganiser() +

                        "\n\nLocation: " + event.getLocation() +

                        "\n\nDescription: " + event.getDescription() +

                        "\n\nEmail: " + event.getContactEmail() +

                        "\n\nPhone: " + event.getContactPhone();

        new AlertDialog.Builder(this)

                .setTitle("Confirm Event Information")

                .setMessage(message)

                .setPositiveButton(
                        "Confirm",
                        (dialog, which) -> saveEvent(event)
                )

                .setNegativeButton("Edit", null)

                .show();
    }

    // Save event to SQLite
    private void saveEvent(Event event) {

        boolean success;

        try {

            if (eventId == -1) {

                long result =
                        databaseHelper.addEvent(event);

                success = result != -1;

            } else {

                int result =
                        databaseHelper.updateEvent(event);

                success = result > 0;
            }

        } catch (SQLiteException e) {

            success = false;
        }

        if (success) {

            Toast.makeText(
                    this,
                    "Event saved successfully",
                    Toast.LENGTH_SHORT
            ).show();
            AutoSyncUtils.synchronize(this);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save event",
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
