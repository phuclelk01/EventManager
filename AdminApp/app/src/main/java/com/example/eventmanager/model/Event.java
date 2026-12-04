
package com.example.eventmanager.model;

public class Event {

    private int eventId;
    private String eventName;
    private String eventDate;
    private String organiser;
    private String location;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private int totalSessions;

    // Empty constructor
    public Event() {
    }

    // Constructor
    public Event(
            int eventId,
            String eventName,
            String eventDate,
            String organiser,
            String location,
            String description,
            String contactEmail,
            String contactPhone) {

        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.organiser = organiser;
        this.location = location;
        this.description = description;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getOrganiser() {
        return organiser;
    }

    public void setOrganiser(String organiser) {
        this.organiser = organiser;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(int totalSessions) {
        this.totalSessions = totalSessions;
    }
}
