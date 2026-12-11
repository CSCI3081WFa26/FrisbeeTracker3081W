package com.example.frisbeetracker3081w;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class Event {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long gameId;
    public String type;      // CATCH, GOAL, DROP, THROWAWAY, BLOCK
    public long playerId;    // who caught / dropped / threw away / blocked
    public long throwerId;   // who had the disc before; 0 if none
    public boolean isHuck;
    public long timestamp;
}