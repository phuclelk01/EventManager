
package com.example.eventmanager.utils;

import android.util.Patterns;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Locale;

public class ValidationUtils {

    // Validate date
    public static boolean isValidDate(String date) {

        if (date == null ||
                !date.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) {

            return false;
        }

        SimpleDateFormat format =
                new SimpleDateFormat("dd/MM/yyyy", Locale.US);

        format.setLenient(false);

        try {

            format.parse(date);
            return true;

        } catch (ParseException e) {

            return false;
        }
    }

    // Validate time
    public static boolean isValidTime(String time) {

        if (time == null) {

            return false;
        }

        return time.matches(
                "([01][0-9]|2[0-3]):[0-5][0-9]"
        );
    }

    // Validate optional email
    public static boolean isValidEmail(String email) {

        if (email == null || email.trim().isEmpty()) {

            return true;
        }

        return Patterns.EMAIL_ADDRESS
                .matcher(email.trim())
                .matches();
    }

    // Validate optional phone
    public static boolean isValidPhone(String phone) {

        if (phone == null || phone.trim().isEmpty()) {

            return true;
        }

        return phone.trim().matches("\\+?[0-9]{7,15}");
    }

    // Validate event
    public static String validateEvent(
            String name,
            String date,
            String organiser,
            String location,
            String email,
            String phone) {

        if (name.trim().isEmpty()) {

            return "Please enter the event name";
        }

        if (date.trim().isEmpty()) {

            return "Please select the event date";
        }

        if (!isValidDate(date)) {

            return "Invalid date. Use DD/MM/YYYY";
        }

        if (organiser.trim().isEmpty()) {

            return "Please enter the organiser";
        }

        if (location.trim().isEmpty()) {

            return "Please enter the location";
        }

        if (!isValidEmail(email)) {

            return "Please enter a valid email";
        }

        if (!isValidPhone(phone)) {

            return "Please enter a valid phone number";
        }

        return null;
    }

    // Validate session
    public static String validateSession(
            String name,
            String time,
            String speaker,
            String room,
            String type) {

        if (name.trim().isEmpty()) {

            return "Please enter the session name";
        }

        if (time.trim().isEmpty()) {

            return "Please select the session time";
        }

        if (!isValidTime(time)) {

            return "Invalid time. Use HH:mm";
        }

        if (speaker.trim().isEmpty()) {

            return "Please enter the speaker name";
        }

        if (room.trim().isEmpty()) {

            return "Please enter the room";
        }

        if (type == null ||
                type.trim().isEmpty() ||
                type.equals("Select Session Type")) {

            return "Please select the session type";
        }

        return null;
    }
}
