package com.example.eventrsvp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EventDao {
    @Insert
    long insert(Event event);

    @Update
    void update(Event event);

    @Query("SELECT * FROM events ORDER BY dateTimeMillis ASC")
    List<Event> getAll();

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    Event findById(long id);
}
