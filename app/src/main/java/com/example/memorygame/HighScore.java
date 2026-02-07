package com.example.memorygame;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "high_scores")
public class HighScore {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String playerName;
    public int score;

    public HighScore(String playerName, int score) {
        this.playerName = playerName;
        this.score = score;
    }
}