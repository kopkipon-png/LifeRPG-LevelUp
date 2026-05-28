package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_stats")
public class UserStats {
    @PrimaryKey
    public int id = 1;
    public String nickname;
    public int level;
    public int totalXp;
    public int gold;
    public int hp;
    
    // Branch XP for Radar Chart
    public int intelXp;
    public int strengthXp;
    public int creativityXp;
    public int socialXp;
    public int disciplineXp;

    public UserStats(String nickname) {
        this.nickname = nickname;
        this.level = 1;
        this.totalXp = 0;
        this.gold = 0;
        this.hp = 100;
        this.intelXp = 0;
        this.strengthXp = 0;
        this.creativityXp = 0;
        this.socialXp = 0;
        this.disciplineXp = 0;
    }
}
