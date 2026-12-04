
package com.example.eventmanager.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.R;
import com.example.eventmanager.cloud.FirebaseSyncManager;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.utils.NetworkUtils;

import com.google.firebase.auth.FirebaseAuth;

public class CloudSyncActivity extends AppCompatActivity {

    private TextView txtNetworkStatus;

    private TextView txtLocalEvents;
    private TextView txtLocalSessions;

    private TextView txtAuthStatus;
    private TextView txtSyncStatus;

    private EditText edtAdminEmail;
    private EditText edtAdminPassword;

    private LinearLayout layoutLogin;

    private Button btnAdminLogin;
    private Button btnAdminLogout;
    private Button btnSyncAll;
    private Button btnBack;

    private ProgressBar progressSync;

    private DatabaseHelper databaseHelper;

    private FirebaseAuth firebaseAuth;

    private FirebaseSyncManager syncManager;

    private boolean busy = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_cloud_sync);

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

        firebaseAuth = FirebaseAuth.getInstance();

        syncManager = new FirebaseSyncManager(this);

        connectViews();

        updateNetworkStatus();

        updateLocalStatistics();

        updateAuthStatus();

        // Admin login
        btnAdminLogin.setOnClickListener(v -> {

            loginAdmin();
        });

        // Admin logout
        btnAdminLogout.setOnClickListener(v -> {

            firebaseAuth.signOut();

            updateAuthStatus();

            txtSyncStatus.setText(
                    "Admin signed out"
            );
        });

        // Synchronize data
        btnSyncAll.setOnClickListener(v -> {

            synchronizeData();
        });

        // Back
        btnBack.setOnClickListener(v -> finish());
    }

    // Connect XML components
    private void connectViews() {

        txtNetworkStatus =
                findViewById(R.id.txtNetworkStatus);

        txtLocalEvents =
                findViewById(R.id.txtLocalEvents);

        txtLocalSessions =
                findViewById(R.id.txtLocalSessions);

        txtAuthStatus =
                findViewById(R.id.txtAuthStatus);

        txtSyncStatus =
                findViewById(R.id.txtSyncStatus);

        edtAdminEmail =
                findViewById(R.id.edtAdminEmail);

        edtAdminPassword =
                findViewById(R.id.edtAdminPassword);

        layoutLogin =
                findViewById(R.id.layoutLogin);

        btnAdminLogin =
                findViewById(R.id.btnAdminLogin);

        btnAdminLogout =
                findViewById(R.id.btnAdminLogout);

        btnSyncAll =
                findViewById(R.id.btnSyncAll);

        btnBack =
                findViewById(R.id.btnBack);

        progressSync =
                findViewById(R.id.progressSync);
    }

    // Check network connection
    private void updateNetworkStatus() {

        boolean connected =
                NetworkUtils.isNetworkAvailable(this);

        if (connected) {

            txtNetworkStatus.setText(
                    "Internet Connected"
            );

            txtNetworkStatus.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.success
                    )
            );

        } else {

            txtNetworkStatus.setText(
                    "No Internet Connection"
            );

            txtNetworkStatus.setTextColor(
                    ContextCompat.getColor(
                            this,
                            R.color.danger
                    )
            );
        }
    }

    // Display local statistics
    private void updateLocalStatistics() {

        txtLocalEvents.setText(

                "Total Events: " +

                        databaseHelper.getTotalEvents()
        );

        txtLocalSessions.setText(

                "Total Sessions: " +

                        databaseHelper.getTotalSessions()
        );
    }

    // Update authentication UI
    private void updateAuthStatus() {

        boolean signedIn =
                firebaseAuth.getCurrentUser() != null;

        if (signedIn) {

            txtAuthStatus.setText(
                    "Signed in: " +

                            firebaseAuth
                                    .getCurrentUser()
                                    .getEmail()
            );

            layoutLogin.setVisibility(View.GONE);

            btnAdminLogout.setVisibility(View.VISIBLE);

        } else {

            txtAuthStatus.setText(
                    "Not signed in"
            );

            layoutLogin.setVisibility(View.VISIBLE);

            btnAdminLogout.setVisibility(View.GONE);
        }

        btnSyncAll.setEnabled(signedIn && !busy);

        btnAdminLogin.setEnabled(!busy);

        btnAdminLogout.setEnabled(!busy);
    }

    // Login using Firebase Authentication
    private void loginAdmin() {

        updateNetworkStatus();

        if (!NetworkUtils.isNetworkAvailable(this)) {

            showError("No Internet connection");

            return;
        }

        String email =
                edtAdminEmail.getText()
                        .toString().trim();

        String password =
                edtAdminPassword.getText()
                        .toString();

        if (email.isEmpty()) {

            edtAdminEmail.setError(
                    "Email is required"
            );

            return;
        }

        if (password.isEmpty()) {

            edtAdminPassword.setError(
                    "Password is required"
            );

            return;
        }

        setBusy(true);

        firebaseAuth
                .signInWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(task -> {

                    if (isDestroyed() || isFinishing()) {
                        return;
                    }

                    setBusy(false);

                    if (task.isSuccessful()) {

                        edtAdminPassword.setText("");

                        updateAuthStatus();

                        txtSyncStatus.setText(
                                "Signed in successfully"
                        );

                        Toast.makeText(
                                this,
                                "Login successful",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        showError(
                                "Login failed. Check your credentials."
                        );
                    }
                });
    }

    // Upload SQLite data to Firebase
    private void synchronizeData() {

        updateNetworkStatus();

        if (!NetworkUtils.isNetworkAvailable(this)) {

            showError(
                    "No Internet connection"
            );

            return;
        }

        setBusy(true);

        txtSyncStatus.setText(
                "Synchronizing data..."
        );

        txtSyncStatus.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.text_secondary
                )
        );

        syncManager.syncAllData(

                new FirebaseSyncManager.SyncCallback() {

                    @Override
                    public void onSuccess(
                            String message) {

                        if (isDestroyed() || isFinishing()) {
                            return;
                        }

                        setBusy(false);

                        txtSyncStatus.setText(message);

                        txtSyncStatus.setTextColor(
                                ContextCompat.getColor(
                                        CloudSyncActivity.this,
                                        R.color.success
                                )
                        );

                        Toast.makeText(
                                CloudSyncActivity.this,
                                "Upload successful",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(
                            String message) {

                        if (isDestroyed() || isFinishing()) {
                            return;
                        }

                        setBusy(false);

                        showError(message);
                    }
                }
        );
    }

    // Show loading status
    private void setBusy(boolean loading) {

        busy = loading;

        progressSync.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );

        updateAuthStatus();
    }

    // Display error message
    private void showError(String message) {

        txtSyncStatus.setText(
                "Error: " + message
        );

        txtSyncStatus.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.danger
                )
        );

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onResume() {

        super.onResume();

        updateNetworkStatus();

        updateLocalStatistics();

        updateAuthStatus();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {

            databaseHelper.close();
        }
    }
}
