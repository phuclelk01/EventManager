
package com.example.eventmanager.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.eventmanager.R;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;

import java.util.ArrayList;

public class EventAdapter extends ArrayAdapter<Event> {

    private final DatabaseHelper databaseHelper;

    private final EventActionListener listener;

    // Event actions
    public interface EventActionListener {

        void onEdit(Event event);

        void onDelete(Event event);
    }

    // Constructor
    public EventAdapter(
            Context context,
            ArrayList<Event> events,
            DatabaseHelper databaseHelper,
            EventActionListener listener) {

        super(context, 0, events);

        this.databaseHelper = databaseHelper;

        this.listener = listener;
    }

    @Override
    public View getView(
            int position,
            View convertView,
            ViewGroup parent) {

        if (convertView == null) {

            convertView = LayoutInflater
                    .from(getContext())
                    .inflate(
                            R.layout.item_event,
                            parent,
                            false
                    );
        }

        Event event = getItem(position);

        TextView txtEventName =
                convertView.findViewById(
                        R.id.txtEventName
                );

        TextView txtEventDate =
                convertView.findViewById(
                        R.id.txtEventDate
                );

        TextView txtEventOrganiser =
                convertView.findViewById(
                        R.id.txtEventOrganiser
                );

        TextView txtEventLocation =
                convertView.findViewById(
                        R.id.txtEventLocation
                );

        TextView txtEventSessions =
                convertView.findViewById(
                        R.id.txtEventSessions
                );

        Button btnEditEvent =
                convertView.findViewById(
                        R.id.btnEditEvent
                );

        Button btnDeleteEvent =
                convertView.findViewById(
                        R.id.btnDeleteEvent
                );

        if (event != null) {

            txtEventName.setText(
                    event.getEventName()
            );

            txtEventDate.setText(
                    "Date: " + event.getEventDate()
            );

            txtEventOrganiser.setText(
                    "Organiser: " + event.getOrganiser()
            );

            txtEventLocation.setText(
                    "Location: " + event.getLocation()
            );

            // Count sessions belonging to the event
            int sessionCount =
                    databaseHelper.getSessionCountByEvent(
                            event.getEventId()
                    );

            txtEventSessions.setText(
                    sessionCount + " Sessions"
            );

            // Edit event
            btnEditEvent.setOnClickListener(v -> {

                if (listener != null) {

                    listener.onEdit(event);
                }
            });

            // Delete event
            btnDeleteEvent.setOnClickListener(v -> {

                if (listener != null) {

                    listener.onDelete(event);
                }
            });
        }

        return convertView;
    }
}
