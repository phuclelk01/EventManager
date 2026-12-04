
package com.example.eventmanager.utils;

import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;

import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;

import java.io.File;
import java.io.FileOutputStream;

import java.nio.charset.StandardCharsets;

import java.text.SimpleDateFormat;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class CalendarUtils {

    private static final TimeZone UTC =
            TimeZone.getTimeZone("UTC");

    private static Date parseDate(
            String value,
            String pattern,
            TimeZone zone) throws Exception {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        pattern,
                        Locale.US
                );

        format.setLenient(false);

        format.setTimeZone(zone);

        Date date = format.parse(value);

        if (date == null) {

            throw new Exception("Invalid date");
        }

        return date;
    }

    // Open phone calendar
    public static void addToCalendar(
            Context context,
            Event event) throws Exception {

        Date startDate = parseDate(
                event.getEventDate(),
                "dd/MM/yyyy",
                UTC
        );

        long startTime = startDate.getTime();

        long endTime =
                startTime + 24 * 60 * 60 * 1000L;

        Intent intent = new Intent(
                Intent.ACTION_INSERT
        );

        intent.setData(
                CalendarContract.Events.CONTENT_URI
        );

        intent.putExtra(
                CalendarContract.Events.TITLE,
                event.getEventName()
        );

        intent.putExtra(
                CalendarContract.Events.DESCRIPTION,
                event.getDescription()
        );

        intent.putExtra(
                CalendarContract.Events.EVENT_LOCATION,
                event.getLocation()
        );

        intent.putExtra(
                CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                startTime
        );

        intent.putExtra(
                CalendarContract.EXTRA_EVENT_END_TIME,
                endTime
        );

        intent.putExtra(
                CalendarContract.EXTRA_EVENT_ALL_DAY,
                true
        );

        context.startActivity(intent);
    }

    // Escape special calendar characters
    private static String escape(String value) {

        if (value == null) {

            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\r", "\\n")
                .replace(",", "\\,")
                .replace(";", "\\;");
    }

    // Convert date to UTC calendar format
    private static String formatUTC(Date date) {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "yyyyMMdd'T'HHmmss'Z'",
                        Locale.US
                );

        format.setTimeZone(UTC);

        return format.format(date);
    }

    // Export event and sessions
    public static File exportSchedule(
            Context context,
            Event event,
            List<Session> sessions) throws Exception {

        Date eventDate = parseDate(
                event.getEventDate(),
                "dd/MM/yyyy",
                UTC
        );

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "yyyyMMdd",
                        Locale.US
                );

        dateFormat.setTimeZone(UTC);

        Calendar calendar =
                Calendar.getInstance(UTC);

        calendar.setTime(eventDate);

        String startDate =
                dateFormat.format(calendar.getTime());

        calendar.add(Calendar.DAY_OF_MONTH, 1);

        String endDate =
                dateFormat.format(calendar.getTime());

        String timestamp = formatUTC(new Date());

        StringBuilder content =
                new StringBuilder();

        content.append("BEGIN:VCALENDAR\r\n");
        content.append("VERSION:2.0\r\n");
        content.append("PRODID:-//EventManager//EN\r\n");
        content.append("CALSCALE:GREGORIAN\r\n");

        // Main event
        content.append("BEGIN:VEVENT\r\n");

        content.append("UID:event-")
                .append(event.getEventId())
                .append("@eventmanager.local\r\n");

        content.append("DTSTAMP:")
                .append(timestamp)
                .append("\r\n");

        content.append("DTSTART;VALUE=DATE:")
                .append(startDate)
                .append("\r\n");

        content.append("DTEND;VALUE=DATE:")
                .append(endDate)
                .append("\r\n");

        content.append("SUMMARY:")
                .append(escape(event.getEventName()))
                .append("\r\n");

        content.append("LOCATION:")
                .append(escape(event.getLocation()))
                .append("\r\n");

        content.append("DESCRIPTION:")
                .append(escape(event.getDescription()))
                .append("\r\n");

        content.append("END:VEVENT\r\n");

        // Export each session
        for (Session session : sessions) {

            Date sessionStart = parseDate(

                    event.getEventDate()
                            + " "
                            + session.getSessionTime(),

                    "dd/MM/yyyy HH:mm",

                    TimeZone.getDefault()
            );

            Date sessionEnd = new Date(
                    sessionStart.getTime()
                            + 60 * 60 * 1000L
            );

            content.append("BEGIN:VEVENT\r\n");

            content.append("UID:session-")
                    .append(session.getSessionId())
                    .append("@eventmanager.local\r\n");

            content.append("DTSTAMP:")
                    .append(timestamp)
                    .append("\r\n");

            content.append("DTSTART:")
                    .append(formatUTC(sessionStart))
                    .append("\r\n");

            content.append("DTEND:")
                    .append(formatUTC(sessionEnd))
                    .append("\r\n");

            content.append("SUMMARY:")
                    .append(escape(
                            session.getSessionName()
                    ))
                    .append("\r\n");

            content.append("LOCATION:")
                    .append(escape(session.getRoom()))
                    .append("\r\n");

            content.append("DESCRIPTION:")
                    .append(escape(
                            "Speaker: "
                                    + session.getSpeaker()
                                    + "\n"
                                    + session.getDescription()
                    ))
                    .append("\r\n");

            content.append("END:VEVENT\r\n");
        }

        content.append("END:VCALENDAR\r\n");

        File directory = new File(
                context.getCacheDir(),
                "shared"
        );

        if (!directory.exists()
                && !directory.mkdirs()) {

            throw new Exception(
                    "Cannot create export directory"
            );
        }

        File file = new File(
                directory,
                "event_" + event.getEventId()
                        + "_schedule.ics"
        );

        try (FileOutputStream output =
                     new FileOutputStream(file)) {

            output.write(
                    content.toString().getBytes(
                            StandardCharsets.UTF_8
                    )
            );
        }

        return file;
    }
}
