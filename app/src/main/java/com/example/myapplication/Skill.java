package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "skills")
public class Skill {
    @PrimaryKey
    public int id;
    public String name;
    public String branch;
    public int level;
    public int xp;
    public int parentId;
    public boolean isUnlocked;

    public Skill(int id, String name, String branch, int parentId) {
        this.id = id;
        this.name = name;
        this.branch = branch;
        this.parentId = parentId;
        this.level = 1;
        this.xp = 0;
        this.isUnlocked = (parentId == 0);
    }
}
