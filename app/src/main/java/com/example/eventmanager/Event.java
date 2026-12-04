
package com.example.eventmanager;

public class Event {

    private final long id;
    private final String name;
    private final String date;
    private final String location;
    private final String organiser;
    private final String type;
    private final String status;

    public Event(long id, String name, String date,
                 String location, String organiser,
                 String type, String status) {

        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    public Event(String name, String date,
                 String location, String organiser,
                 String type) {

        this(0, name, date, location,
                organiser, type, "Upcoming");
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return name
                + "\nDate: " + date
                + "\nLocation: " + location
                + "\nOrganiser: " + organiser
                + "\nType: " + type
                + "\nStatus: " + status;
    }
}
