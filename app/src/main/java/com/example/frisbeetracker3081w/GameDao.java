package com.example.frisbeetracker3081w;

import androidx.room.Dao;
import androidx.room.Insert;

@Dao
public interface GameDao {
    @Insert
    long insert(Game game);
}