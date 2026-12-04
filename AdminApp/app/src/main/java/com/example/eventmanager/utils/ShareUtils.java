
package com.example.eventmanager.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.FileProvider;

import com.example.eventmanager.model.Event;

import java.io.File;

public class ShareUtils {

    public static String getEventInformation(
            Event event) {

        return "Event: " + event.getEventName()

                + "\nDate: "
                + event.getEventDate()

                + "\nOrganiser: "
                + event.getOrganiser()

                + "\nLocation: "
                + event.getLocation()

                + "\nDescription: "
                + event.getDescription();
    }

    // Share event information as text
    public static void shareEvent(
            Context context,
            Event event) {

        Intent intent = new Intent(
                Intent.ACTION_SEND
        );

        intent.setType("text/plain");

        intent.putExtra(
                Intent.EXTRA_SUBJECT,
                event.getEventName()
        );

        intent.putExtra(
                Intent.EXTRA_TEXT,
                getEventInformation(event)
        );

        context.startActivity(
                Intent.createChooser(
                        intent,
                        "Share Event"
                )
        );
    }

    // Share a generated file
    public static void shareFile(
            Context context,
            File file,
            String mimeType,
            String title) {

        Uri uri = FileProvider.getUriForFile(
                context,
                context.getPackageName()
                        + ".fileprovider",
                file
        );

        Intent intent = new Intent(
                Intent.ACTION_SEND
        );

        intent.setType(mimeType);

        intent.putExtra(
                Intent.EXTRA_STREAM,
                uri
        );

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        context.startActivity(
                Intent.createChooser(
                        intent,
                        title
                )
        );
    }
}
