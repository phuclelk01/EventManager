
package com.example.eventmanager.ui;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.R;
import com.example.eventmanager.database.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.utils.QRCodeUtils;
import com.example.eventmanager.utils.ShareUtils;

import java.io.File;
import java.io.FileOutputStream;

public class QRCodeActivity extends AppCompatActivity {

    private TextView txtQREventName;
    private TextView txtQRInformation;

    private ImageView imgQRCode;

    private Button btnShareQRCode;
    private Button btnBack;

    private DatabaseHelper databaseHelper;

    private Event event;

    private Bitmap qrBitmap;

    private int eventId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_qr_code);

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

        txtQREventName =
                findViewById(R.id.txtQREventName);

        txtQRInformation =
                findViewById(R.id.txtQRInformation);

        imgQRCode =
                findViewById(R.id.imgQRCode);

        btnShareQRCode =
                findViewById(R.id.btnShareQRCode);

        btnBack =
                findViewById(R.id.btnBack);

        eventId = getIntent().getIntExtra(
                "EVENT_ID",
                -1
        );

        btnShareQRCode.setEnabled(false);

        if (eventId == -1) {

            Toast.makeText(
                    this,
                    "Invalid event",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        event = databaseHelper.getEventById(
                eventId
        );

        if (event == null) {

            Toast.makeText(
                    this,
                    "Event not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return;
        }

        generateQRCode();

        btnShareQRCode.setOnClickListener(v -> {

            shareQRCode();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void generateQRCode() {

        txtQREventName.setText(
                event.getEventName()
        );

        String information =
                ShareUtils.getEventInformation(event);

        txtQRInformation.setText(information);

        try {

            qrBitmap =
                    QRCodeUtils.generateQRCode(
                            information,
                            800
                    );

            imgQRCode.setImageBitmap(qrBitmap);

            btnShareQRCode.setEnabled(true);

        } catch (Exception exception) {

            Toast.makeText(
                    this,
                    "Unable to generate QR Code",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void shareQRCode() {

        if (qrBitmap == null) {

            return;
        }

        try {

            File directory = new File(
                    getCacheDir(),
                    "shared"
            );

            if (!directory.exists()
                    && !directory.mkdirs()) {

                throw new Exception(
                        "Cannot create directory"
                );
            }

            File file = new File(
                    directory,
                    "event_" + eventId + "_qr.png"
            );

            try (FileOutputStream output =
                         new FileOutputStream(file)) {

                boolean saved = qrBitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        output
                );

                if (!saved) {

                    throw new Exception(
                            "Cannot save QR Code"
                    );
                }
            }

            ShareUtils.shareFile(
                    this,
                    file,
                    "image/png",
                    "Share QR Code"
            );

        } catch (Exception exception) {

            Toast.makeText(
                    this,
                    "Error: " + exception.getMessage(),
                    Toast.LENGTH_LONG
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
