package com.example.eventrsvp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class Event {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String description;
    public long dateTimeMillis;
    public long deadlineMillis; // RSVP deadline before event
    public String location;
    public int capacity; // 0 = unlimited
    public String hostUserId; // Firebase UID of host or local id

    public Event(String title, String description, long dateTimeMillis, long deadlineMillis, String location, int capacity, String hostUserId) {
        this.title = title;
        this.description = description;
        this.dateTimeMillis = dateTimeMillis;
        this.deadlineMillis = deadlineMillis;
        this.location = location;
        this.capacity = capacity;
        this.hostUserId = hostUserId;
    }
}
