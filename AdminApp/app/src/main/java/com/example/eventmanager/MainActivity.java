
package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.eventmanager.utils.AutoSyncUtils;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.ui.EventListActivity;
import com.example.eventmanager.ui.SearchActivity;
import com.example.eventmanager.ui.CloudSyncActivity;

public class MainActivity extends AppCompatActivity {

    private TextView txtTotalEvents;
    private TextView txtTotalSessions;

    private Button btnManageEvents;
    private Button btnManageSessions;
    private Button btnSearchEvents;
    private Button btnCloudSync;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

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

        txtTotalEvents =
                findViewById(R.id.txtTotalEvents);

        txtTotalSessions =
                findViewById(R.id.txtTotalSessions);

        btnManageEvents =
                findViewById(R.id.btnManageEvents);

        btnManageSessions =
                findViewById(R.id.btnManageSessions);

        btnSearchEvents =
                findViewById(R.id.btnSearchEvents);

        btnCloudSync =
                findViewById(R.id.btnCloudSync);

        // Manage Events
        btnManageEvents.setOnClickListener(v -> {

            openEventList();
        });

        // Manage Sessions
        btnManageSessions.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "Select an event to manage its sessions",
                    Toast.LENGTH_SHORT
            ).show();

            openEventList();
        });

        // Search
        btnSearchEvents.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    SearchActivity.class
            );

            startActivity(intent);
        });

        // Cloud Synchronization
        btnCloudSync.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    CloudSyncActivity.class
            );

            startActivity(intent);
        });
    }

    private void openEventList() {

        Intent intent = new Intent(
                this,
                EventListActivity.class
        );

        startActivity(intent);
    }

    private void updateDashboard() {

        txtTotalEvents.setText(
                String.valueOf(
                        databaseHelper.getTotalEvents()
                )
        );

        txtTotalSessions.setText(
                String.valueOf(
                        databaseHelper.getTotalSessions()
                )
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        updateDashboard();

        AutoSyncUtils.retryPending(this);
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {

            databaseHelper.close();
        }
    }
}
