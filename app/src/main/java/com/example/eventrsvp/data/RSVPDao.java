package com.example.eventrsvp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RSVPDao {
    @Insert
    long insert(RSVP rsvp);

    @Update
    void update(RSVP rsvp);

    @Query("SELECT * FROM rsvps WHERE eventId = :eventId")
    List<RSVP> findForEvent(long eventId);

    @Query("SELECT * FROM rsvps WHERE ticketCode = :ticketCode LIMIT 1")
    RSVP findByTicket(String ticketCode);
}
