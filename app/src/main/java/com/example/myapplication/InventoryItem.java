package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "inventory")
public class InventoryItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public long purchaseDate;

    public InventoryItem(String name) {
        this.name = name;
        this.purchaseDate = System.currentTimeMillis();
    }
}
