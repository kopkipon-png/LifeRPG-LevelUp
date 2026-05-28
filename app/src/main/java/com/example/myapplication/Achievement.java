package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "achievements")
public class Achievement {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String description;
    public boolean isUnlocked;

    public Achievement(String title, String description) {
        this.title = title;
        this.description = description;
        this.isUnlocked = false;
    }
}
