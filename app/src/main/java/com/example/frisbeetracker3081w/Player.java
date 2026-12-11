package com.example.frisbeetracker3081w;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "players")
public class Player {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String line = "NONE"; // "O", "D", "D2", or "NONE"
}
