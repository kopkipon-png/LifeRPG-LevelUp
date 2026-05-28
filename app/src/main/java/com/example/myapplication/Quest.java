package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quests")
public class Quest {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String type;
    public String branch; // NEW: Intelligence, Strength, Creativity, Social, Discipline
    public String difficulty;
    public int goldReward;
    public int xpReward;
    public boolean isCompleted;
    public String deadline; 
    public long expirationTime; // NEW: Timestamp when quest expires

    public Quest(String title, String type, String branch, String difficulty, int goldReward, int xpReward, String deadline, long expirationTime) {
        this.title = title;
        this.type = type;
        this.branch = branch;
        this.difficulty = difficulty;
        this.goldReward = goldReward;
        this.xpReward = xpReward;
        this.isCompleted = false;
        this.deadline = deadline;
        this.expirationTime = expirationTime;
    }
}
