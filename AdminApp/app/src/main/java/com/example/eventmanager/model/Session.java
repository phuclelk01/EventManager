
package com.example.eventmanager.model;

public class Session {

    private int sessionId;

    private int eventId;

    private String sessionName;

    private String sessionTime;

    private String speaker;

    private String room;

    private String sessionType;

    private String description;

    // Empty constructor
    public Session() {
    }

    // Full constructor
    public Session(
            int sessionId,
            int eventId,
            String sessionName,
            String sessionTime,
            String speaker,
            String room,
            String sessionType,
            String description) {

        this.sessionId = sessionId;
        this.eventId = eventId;
        this.sessionName = sessionName;
        this.sessionTime = sessionTime;
        this.speaker = speaker;
        this.room = room;
        this.sessionType = sessionType;
        this.description = description;
    }

    public int getSessionId() {

        return sessionId;
    }

    public void setSessionId(int sessionId) {

        this.sessionId = sessionId;
    }

    public int getEventId() {

        return eventId;
    }

    public void setEventId(int eventId) {

        this.eventId = eventId;
    }

    public String getSessionName() {

        return sessionName;
    }

    public void setSessionName(String sessionName) {

        this.sessionName = sessionName;
    }

    public String getSessionTime() {

        return sessionTime;
    }

    public void setSessionTime(String sessionTime) {

        this.sessionTime = sessionTime;
    }

    public String getSpeaker() {

        return speaker;
    }

    public void setSpeaker(String speaker) {

        this.speaker = speaker;
    }

    public String getRoom() {

        return room;
    }

    public void setRoom(String room) {

        this.room = room;
    }

    public String getSessionType() {

        return sessionType;
    }

    public void setSessionType(String sessionType) {

        this.sessionType = sessionType;
    }

    public String getDescription() {

        return description;
    }

    public void setDescription(String description) {

        this.description = description;
    }
}
