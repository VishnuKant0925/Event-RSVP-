package com.example.eventrsvp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "rsvps")
public class RSVP {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long eventId;
    public String userId; // Firebase UID or local identifier
    public String displayName;
    public String ticketCode; // unique ticket code (could be UUID)
    public boolean checkedIn;

    public RSVP(long eventId, String userId, String displayName, String ticketCode) {
        this.eventId = eventId;
        this.userId = userId;
        this.displayName = displayName;
        this.ticketCode = ticketCode;
        this.checkedIn = false;
    }
}
