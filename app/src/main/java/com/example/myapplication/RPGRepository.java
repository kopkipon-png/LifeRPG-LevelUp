package com.example.myapplication;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RPGRepository {
    private final AppDao appDao;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public RPGRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        appDao = db.appDao();
    }

    public LiveData<UserStats> getUserStats() { return appDao.getUserStats(); }
    public LiveData<List<Skill>> getAllSkills() { return appDao.getAllSkills(); }
    public LiveData<List<Quest>> getActiveQuests() { return appDao.getActiveQuests(); }
    public LiveData<List<InventoryItem>> getInventory() { return appDao.getInventory(); }
    public LiveData<List<Achievement>> getAchievements() { return appDao.getAchievements(); }

    public void completeQuest(Quest quest) {
        executor.execute(() -> {
            quest.isCompleted = true;
            appDao.updateQuest(quest);
            
            UserStats stats = appDao.getUserStatsSync();
            if (stats != null) {
                stats.gold += quest.goldReward;
                stats.totalXp += quest.xpReward;
                stats.level = (stats.totalXp / 1000) + 1;
                
                // Update specific branch XP in UserStats for Radar Chart
                if (quest.branch.equalsIgnoreCase("Intelligence")) stats.intelXp += quest.xpReward;
                else if (quest.branch.equalsIgnoreCase("Strength")) stats.strengthXp += quest.xpReward;
                else if (quest.branch.equalsIgnoreCase("Creativity")) stats.creativityXp += quest.xpReward;
                else if (quest.branch.equalsIgnoreCase("Social")) stats.socialXp += quest.xpReward;
                else if (quest.branch.equalsIgnoreCase("Discipline")) stats.disciplineXp += quest.xpReward;

                appDao.updateUserStats(stats);
                
                // Distribute XP specifically to the branch of the quest
                distributeXpToBranch(quest.branch, quest.xpReward);
                
                checkAchievements(stats);
            }
        });
    }

    private void distributeXpToBranch(String branch, int xpAmount) {
        List<Skill> skills = appDao.getAllSkillsSync();
        if (skills == null) return;
        
        List<Skill> updatedSkills = new java.util.ArrayList<>();
        for (Skill skill : skills) {
            if (skill.isUnlocked && skill.branch.equalsIgnoreCase(branch)) {
                skill.xp += xpAmount;
                if (skill.xp >= 100) {
                    skill.level += skill.xp / 100;
                    skill.xp %= 100;
                    unlockChildren(skill.id);
                }
                updatedSkills.add(skill);
            }
        }
        if (!updatedSkills.isEmpty()) {
            appDao.updateSkills(updatedSkills);
        }
    }

    private void checkAchievements(UserStats stats) {
        List<Achievement> achievements = appDao.getAchievementsSync();
        if (achievements == null) return;

        for (Achievement ach : achievements) {
            if (ach.isUnlocked) continue;

            boolean shouldUnlock = false;
            if (ach.title.equals("Первые шаги")) {
                shouldUnlock = true; 
            } else if (ach.title.equals("Мастер интеллекта")) {
                List<Skill> skills = appDao.getAllSkillsSync();
                if (skills != null) {
                    for (Skill s : skills) {
                        if (s.branch.equalsIgnoreCase("Intelligence") && s.level >= 5) {
                            shouldUnlock = true;
                            break;
                        }
                    }
                }
            }

            if (shouldUnlock) {
                ach.isUnlocked = true;
                appDao.updateAchievement(ach);
            }
        }
    }

    private void unlockChildren(int parentId) {
        List<Skill> children = appDao.getChildSkills(parentId);
        if (children == null || children.isEmpty()) return;
        
        for (Skill child : children) {
            child.isUnlocked = true;
        }
        appDao.updateSkills(children);
    }

    public void buyReward(String itemName, int cost) {
        executor.execute(() -> {
            UserStats stats = appDao.getUserStatsSync();
            if (stats != null && stats.gold >= cost) {
                stats.gold -= cost;
                appDao.updateUserStats(stats);
                appDao.insertInventoryItem(new InventoryItem(itemName));
            }
        });
    }

    public void insertSkill(Skill skill) { executor.execute(() -> appDao.insertSkill(skill)); }
    public void insertQuest(Quest quest) { executor.execute(() -> appDao.insertQuest(quest)); }
    public void insertUserStats(UserStats stats) { executor.execute(() -> appDao.insertUserStats(stats)); }
    public void updateUserStats(UserStats stats) { executor.execute(() -> appDao.updateUserStats(stats)); }
    public void insertAchievement(Achievement achievement) { executor.execute(() -> appDao.insertAchievement(achievement)); }

    public void checkExpiredQuests(Application app) {
        executor.execute(() -> {
            List<Quest> quests = appDao.getActiveQuestsSync();
            if (quests == null) return;
            
            long now = System.currentTimeMillis();
            boolean penaltyApplied = false;
            
            for (Quest q : quests) {
                if (!q.isCompleted && q.expirationTime > 0 && now > q.expirationTime) {
                    q.isCompleted = true; // Mark as failed/closed
                    appDao.updateQuest(q);
                    
                    UserStats stats = appDao.getUserStatsSync();
                    if (stats != null) {
                        stats.hp -= 20;
                        if (stats.hp <= 0) {
                            // RESET GAME - Clear everything
                            AppDatabase.getInstance(app).clearAllTables();
                        } else {
                            appDao.updateUserStats(stats);
                        }
                    }
                    penaltyApplied = true;
                }
            }
        });
    }
}
