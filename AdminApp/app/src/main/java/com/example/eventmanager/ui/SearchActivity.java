
package com.example.eventmanager.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.R;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class SearchActivity extends AppCompatActivity {

    private RadioGroup radioSearchMode;

    private LinearLayout layoutSelectEvent;

    private Spinner spinnerSelectEvent;
    private Spinner spinnerSearchField;

    private EditText edtSearchKeyword;

    private Button btnSearch;
    private Button btnClearSearch;
    private Button btnBack;

    private TextView txtSearchResultCount;
    private TextView txtEmptySearch;

    private ListView listViewSearchResults;

    private DatabaseHelper databaseHelper;

    private ArrayList<Event> allEvents = new ArrayList<>();

    private ArrayList<Event> eventResults = new ArrayList<>();

    private ArrayList<Session> sessionResults = new ArrayList<>();

    private boolean searchSessionMode = false;

    private final String[] eventFields = {

            "Event Name",
            "Description",
            "Event Date",
            "Organiser"
    };

    private final String[] sessionFields = {

            "Session Name",
            "Description"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_search);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    int padding = Math.round(
                            20 * getResources()
                                    .getDisplayMetrics().density
                    );

                    view.setPadding(
                            bars.left + padding,
                            bars.top + padding,
                            bars.right + padding,
                            bars.bottom + padding
                    );

                    return insets;
                }
        );

        databaseHelper = new DatabaseHelper(this);

        connectViews();

        loadEventSpinner();

        setupSearchFields();

        // Change search mode
        radioSearchMode.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    searchSessionMode =
                            checkedId == R.id.radioSessions;

                    if (searchSessionMode) {

                        layoutSelectEvent.setVisibility(
                                View.VISIBLE
                        );

                    } else {

                        layoutSelectEvent.setVisibility(
                                View.GONE
                        );
                    }

                    edtSearchKeyword.setText("");

                    setupSearchFields();

                    clearResults();
                }
        );

        // Change search field
        spinnerSearchField.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateKeywordInput();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        // Clear results when parent event changes
        spinnerSelectEvent.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (searchSessionMode) {

                            clearResults();
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        // Search button
        btnSearch.setOnClickListener(v -> {

            performSearch();
        });

        // Clear button
        btnClearSearch.setOnClickListener(v -> {

            edtSearchKeyword.setText("");

            clearResults();
        });

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Open selected search result
        listViewSearchResults.setOnItemClickListener(
                (parent, view, position, id) -> {

                    openSearchResult(position);
                }
        );
    }

    // Connect XML components
    private void connectViews() {

        radioSearchMode =
                findViewById(R.id.radioSearchMode);

        layoutSelectEvent =
                findViewById(R.id.layoutSelectEvent);

        spinnerSelectEvent =
                findViewById(R.id.spinnerSelectEvent);

        spinnerSearchField =
                findViewById(R.id.spinnerSearchField);

        edtSearchKeyword =
                findViewById(R.id.edtSearchKeyword);

        btnSearch =
                findViewById(R.id.btnSearch);

        btnClearSearch =
                findViewById(R.id.btnClearSearch);

        btnBack =
                findViewById(R.id.btnBack);

        txtSearchResultCount =
                findViewById(R.id.txtSearchResultCount);

        txtEmptySearch =
                findViewById(R.id.txtEmptySearch);

        listViewSearchResults =
                findViewById(R.id.listViewSearchResults);
    }

    // Load all events into spinner
    private void loadEventSpinner() {

        allEvents = databaseHelper.getAllEvents();

        ArrayList<String> eventNames = new ArrayList<>();

        eventNames.add("Select an Event");

        for (Event event : allEvents) {

            eventNames.add(

                    event.getEventName() +

                            " - " +

                            event.getEventDate()
            );
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        eventNames
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerSelectEvent.setAdapter(adapter);
    }

    // Set up search fields
    private void setupSearchFields() {

        String[] fields;

        if (searchSessionMode) {

            fields = sessionFields;

        } else {

            fields = eventFields;
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        fields
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerSearchField.setAdapter(adapter);

        updateKeywordInput();
    }

    // Change input according to selected field
    private void updateKeywordInput() {

        if (spinnerSearchField.getSelectedItem() == null) {

            return;
        }

        String field =
                spinnerSearchField
                        .getSelectedItem()
                        .toString();

        edtSearchKeyword.setText("");

        if (field.equals("Event Date")) {

            edtSearchKeyword.setHint("Select DD/MM/YYYY");

            edtSearchKeyword.setFocusable(false);

            edtSearchKeyword.setCursorVisible(false);

            edtSearchKeyword.setOnClickListener(v -> {

                showDatePicker();
            });

        } else {

            edtSearchKeyword.setHint(
                    "Enter " + field.toLowerCase(Locale.US)
            );

            edtSearchKeyword.setOnClickListener(null);

            edtSearchKeyword.setFocusable(true);

            edtSearchKeyword.setFocusableInTouchMode(true);

            edtSearchKeyword.setCursorVisible(true);
        }
    }

    // Select event date
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,

                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    edtSearchKeyword.setText(date);
                },

                calendar.get(Calendar.YEAR),

                calendar.get(Calendar.MONTH),

                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // Perform selected search
    private void performSearch() {

        String keyword =
                edtSearchKeyword
                        .getText()
                        .toString()
                        .trim();

        if (keyword.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please enter a search keyword",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String field =
                spinnerSearchField
                        .getSelectedItem()
                        .toString();

        if (searchSessionMode) {

            searchSessions(field, keyword);

        } else {

            searchEvents(field, keyword);
        }
    }

    // Search events
    private void searchEvents(
            String field,
            String keyword) {

        eventResults =
                databaseHelper.searchEventsAdvanced(
                        field,
                        keyword
                );

        sessionResults.clear();

        ArrayList<String> displayResults =
                new ArrayList<>();

        for (Event event : eventResults) {

            int sessionCount =
                    databaseHelper.getSessionCountByEvent(
                            event.getEventId()
                    );

            String result =

                    event.getEventName() +

                            "\nDate: " +
                            event.getEventDate() +

                            "\nOrganiser: " +
                            event.getOrganiser() +

                            "\nLocation: " +
                            event.getLocation() +

                            "\nSessions: " +
                            sessionCount;

            displayResults.add(result);
        }

        showResults(displayResults);
    }

    // Search sessions in selected event
    private void searchSessions(
            String field,
            String keyword) {

        int position =
                spinnerSelectEvent.getSelectedItemPosition();

        if (position <= 0 ||
                position > allEvents.size()) {

            Toast.makeText(
                    this,
                    "Please select an event",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Event selectedEvent =
                allEvents.get(position - 1);

        sessionResults =
                databaseHelper.searchSessionsAdvanced(
                        selectedEvent.getEventId(),
                        field,
                        keyword
                );

        eventResults.clear();

        ArrayList<String> displayResults =
                new ArrayList<>();

        for (Session session : sessionResults) {

            String result =

                    session.getSessionName() +

                            "\nTime: " +
                            session.getSessionTime() +

                            "\nSpeaker: " +
                            session.getSpeaker() +

                            "\nRoom: " +
                            session.getRoom() +

                            "\nType: " +
                            session.getSessionType();

            displayResults.add(result);
        }

        showResults(displayResults);
    }

    // Display search results
    private void showResults(
            ArrayList<String> results) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        results
                );

        listViewSearchResults.setAdapter(adapter);

        txtSearchResultCount.setText(
                results.size() + " results found"
        );

        if (results.isEmpty()) {

            txtEmptySearch.setVisibility(View.VISIBLE);

        } else {

            txtEmptySearch.setVisibility(View.GONE);
        }
    }

    // Open event details from result
    private void openSearchResult(int position) {

        int eventId;

        if (searchSessionMode) {

            if (position >= sessionResults.size()) {

                return;
            }

            eventId = sessionResults
                    .get(position)
                    .getEventId();

        } else {

            if (position >= eventResults.size()) {

                return;
            }

            eventId = eventResults
                    .get(position)
                    .getEventId();
        }

        Intent intent = new Intent(
                this,
                EventDetailActivity.class
        );

        intent.putExtra(
                "EVENT_ID",
                eventId
        );

        startActivity(intent);
    }

    // Clear search results
    private void clearResults() {

        eventResults.clear();

        sessionResults.clear();

        listViewSearchResults.setAdapter(null);

        txtSearchResultCount.setText(
                "0 results found"
        );

        txtEmptySearch.setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (databaseHelper != null) {

            loadEventSpinner();

            clearResults();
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
