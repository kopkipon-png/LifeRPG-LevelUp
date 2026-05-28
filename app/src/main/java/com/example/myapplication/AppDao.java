package com.example.myapplication;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface AppDao {
    // Skills
    @Query("SELECT * FROM skills")
    LiveData<List<Skill>> getAllSkills();

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    void insertSkill(Skill skill);

    @Update
    void updateSkill(Skill skill);

    @Update
    void updateSkills(List<Skill> skills);

    @Query("SELECT * FROM skills WHERE parentId = :id")
    List<Skill> getChildSkills(int id);

    // Quests
    @Query("SELECT * FROM quests WHERE isCompleted = 0")
    LiveData<List<Quest>> getActiveQuests();

    @Query("SELECT * FROM quests WHERE isCompleted = 0")
    List<Quest> getActiveQuestsSync();

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    void insertQuest(Quest quest);

    @Update
    void updateQuest(Quest quest);

    // User Stats
    @Query("SELECT * FROM user_stats WHERE id = 1")
    LiveData<UserStats> getUserStats();

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    void insertUserStats(UserStats stats);

    @Update
    void updateUserStats(UserStats stats);

    @Query("SELECT * FROM user_stats WHERE id = 1")
    UserStats getUserStatsSync();

    @Query("SELECT * FROM skills")
    List<Skill> getAllSkillsSync();

    // Inventory
    @Query("SELECT * FROM inventory")
    LiveData<List<InventoryItem>> getInventory();

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    void insertInventoryItem(InventoryItem item);

    // Achievements
    @Query("SELECT * FROM achievements")
    LiveData<List<Achievement>> getAchievements();

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    void insertAchievement(Achievement achievement);

    @Query("SELECT * FROM achievements")
    List<Achievement> getAchievementsSync();

    @Update
    void updateAchievement(Achievement achievement);
}
