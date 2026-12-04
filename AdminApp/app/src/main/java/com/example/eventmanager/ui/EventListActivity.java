
package com.example.eventmanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.R;
import com.example.eventmanager.adapter.EventAdapter;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.utils.AutoSyncUtils;
import java.util.ArrayList;

public class EventListActivity extends AppCompatActivity {

    private EditText edtSearchEvent;

    private TextView txtEventCount;
    private TextView txtEmptyEvents;

    private Button btnAddEvent;
    private Button btnBack;

    private ListView listViewEvents;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_event_list);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            bars.left + dpToPx(20),
                            bars.top + dpToPx(20),
                            bars.right + dpToPx(20),
                            bars.bottom + dpToPx(20)
                    );

                    return insets;
                }
        );

        databaseHelper = new DatabaseHelper(this);

        connectViews();

        // Add event
        btnAddEvent.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    EventFormActivity.class
            );

            startActivity(intent);
        });

        // Back to dashboard
        btnBack.setOnClickListener(v -> finish());

        // Search events
        edtSearchEvent.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        loadEvents(s.toString());
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s) {
                    }
                }
        );
    }

    // Connect XML components
    private void connectViews() {

        edtSearchEvent =
                findViewById(R.id.edtSearchEvent);

        txtEventCount =
                findViewById(R.id.txtEventCount);

        txtEmptyEvents =
                findViewById(R.id.txtEmptyEvents);

        btnAddEvent =
                findViewById(R.id.btnAddEvent);

        btnBack =
                findViewById(R.id.btnBack);

        listViewEvents =
                findViewById(R.id.listViewEvents);
    }

    // Load events
    private void loadEvents(String keyword) {

        ArrayList<Event> events;

        if (keyword.trim().isEmpty()) {

            events = databaseHelper.getAllEvents();

        } else {

            events = databaseHelper.searchEvents(
                    keyword.trim()
            );
        }

        EventAdapter adapter = new EventAdapter(
                this,
                events,
                databaseHelper,
                new EventAdapter.EventActionListener() {

                    @Override
                    public void onEdit(Event event) {

                        editEvent(event);
                    }

                    @Override
                    public void onDelete(Event event) {

                        confirmDelete(event);
                    }
                }
        );

        listViewEvents.setAdapter(adapter);

        txtEventCount.setText(
                events.size() + " Events"
        );

        if (events.isEmpty()) {

            txtEmptyEvents.setVisibility(View.VISIBLE);

        } else {

            txtEmptyEvents.setVisibility(View.GONE);
        }

        // Open event details
        listViewEvents.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Event event = adapter.getItem(position);

                    if (event != null) {

                        openEventDetails(event);
                    }
                }
        );
    }

    // Open event details
    private void openEventDetails(Event event) {

        Intent intent = new Intent(
                this,
                EventDetailActivity.class
        );

        intent.putExtra(
                "EVENT_ID",
                event.getEventId()
        );

        startActivity(intent);
    }

    // Edit event
    private void editEvent(Event event) {

        Intent intent = new Intent(
                this,
                EventFormActivity.class
        );

        intent.putExtra(
                "EVENT_ID",
                event.getEventId()
        );

        startActivity(intent);
    }

    // Confirm event deletion
    private void confirmDelete(Event event) {

        int sessionCount =
                databaseHelper.getSessionCountByEvent(
                        event.getEventId()
                );

        String message =
                "Are you sure you want to delete " +

                        event.getEventName() + "?" +

                        "\n\nThis event contains " +

                        sessionCount + " session(s)." +

                        "\nAll related sessions will also be deleted.";

        new AlertDialog.Builder(this)

                .setTitle("Delete Event")

                .setMessage(message)

                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> deleteEvent(event)
                )

                .setNegativeButton("Cancel", null)

                .show();
    }

    // Delete event and related sessions
    private void deleteEvent(Event event) {

        int result = databaseHelper.deleteEvent(
                event.getEventId()
        );

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Event deleted successfully",
                    Toast.LENGTH_SHORT
            ).show();

            AutoSyncUtils.synchronize(this);

            loadEvents(
                    edtSearchEvent.getText().toString()
            );

        } else {

            Toast.makeText(
                    this,
                    "Unable to delete event",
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

    // Refresh event list
    @Override
    protected void onResume() {

        super.onResume();

        loadEvents(
                edtSearchEvent.getText().toString()
        );
    }

    // Close database
    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {

            databaseHelper.close();
        }
    }
}
