
package com.example.eventmanager.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.eventmanager.R;
import com.example.eventmanager.model.Session;

import java.util.ArrayList;

public class SessionAdapter extends ArrayAdapter<Session> {

    private final SessionActionListener listener;

    // Session actions
    public interface SessionActionListener {

        void onEdit(Session session);

        void onDelete(Session session);
    }

    // Constructor
    public SessionAdapter(
            Context context,
            ArrayList<Session> sessions,
            SessionActionListener listener) {

        super(context, 0, sessions);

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
                            R.layout.item_session,
                            parent,
                            false
                    );
        }

        Session session = getItem(position);

        TextView txtSessionName =
                convertView.findViewById(R.id.txtSessionName);

        TextView txtSessionTime =
                convertView.findViewById(R.id.txtSessionTime);

        TextView txtSessionSpeaker =
                convertView.findViewById(R.id.txtSessionSpeaker);

        TextView txtSessionRoom =
                convertView.findViewById(R.id.txtSessionRoom);

        TextView txtSessionType =
                convertView.findViewById(R.id.txtSessionType);

        TextView txtSessionDescription =
                convertView.findViewById(
                        R.id.txtSessionDescription
                );

        Button btnEditSession =
                convertView.findViewById(R.id.btnEditSession);

        Button btnDeleteSession =
                convertView.findViewById(R.id.btnDeleteSession);

        if (session != null) {

            txtSessionName.setText(
                    session.getSessionName()
            );

            txtSessionTime.setText(
                    "Time: " + session.getSessionTime()
            );

            txtSessionSpeaker.setText(
                    "Speaker: " + session.getSpeaker()
            );

            txtSessionRoom.setText(
                    "Room: " + session.getRoom()
            );

            txtSessionType.setText(
                    "Type: " + session.getSessionType()
            );

            String description =
                    session.getDescription();

            if (description == null ||
                    description.trim().isEmpty()) {

                txtSessionDescription.setVisibility(
                        View.GONE
                );

            } else {

                txtSessionDescription.setVisibility(
                        View.VISIBLE
                );

                txtSessionDescription.setText(
                        "Description: " + description
                );
            }

            // Edit session
            btnEditSession.setOnClickListener(v -> {

                if (listener != null) {

                    listener.onEdit(session);
                }
            });

            // Delete session
            btnDeleteSession.setOnClickListener(v -> {

                if (listener != null) {

                    listener.onDelete(session);
                }
            });
        }

        return convertView;
    }
}
