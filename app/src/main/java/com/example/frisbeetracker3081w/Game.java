package com.example.frisbeetracker3081w;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "games")
public class Game {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String opponent;
    public long date;
}
