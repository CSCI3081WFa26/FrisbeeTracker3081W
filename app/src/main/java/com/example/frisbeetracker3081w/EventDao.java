package com.example.frisbeetracker3081w;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface EventDao {
    @Insert
    long insert(Event event);

    // Undo: remove the most recent event in a game
    @Query("DELETE FROM events WHERE id = (SELECT MAX(id) FROM events WHERE gameId = :gameId)")
    void deleteLast(long gameId);

    @Query("SELECT * FROM events WHERE gameId = :gameId ORDER BY id")
    LiveData<List<Event>> getForGame(long gameId);

    @Query("SELECT * FROM events ORDER BY id")
    LiveData<List<Event>> getAll();
}