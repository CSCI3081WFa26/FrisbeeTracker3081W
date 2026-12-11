package com.example.frisbeetracker3081w;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface PlayerDao {
    @Insert
    long insert(Player player);

    @Update
    void update(Player player);

    @Query("DELETE FROM players WHERE id = :playerId")
    void delete(long playerId);

    @Query("SELECT * FROM players ORDER BY name")
    LiveData<List<Player>> getAll();
}