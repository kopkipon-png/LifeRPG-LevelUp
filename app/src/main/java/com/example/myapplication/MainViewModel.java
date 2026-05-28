package com.example.myapplication;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private final RPGRepository repository;
    private final LiveData<UserStats> userStats;
    private final LiveData<List<Skill>> allSkills;
    private final LiveData<List<Quest>> activeQuests;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new RPGRepository(application);
        userStats = repository.getUserStats();
        allSkills = repository.getAllSkills();
        activeQuests = repository.getActiveQuests();
    }

    public LiveData<UserStats> getUserStats() { return userStats; }
    public LiveData<List<Skill>> getAllSkills() { return allSkills; }
    public LiveData<List<Quest>> getActiveQuests() { return activeQuests; }

    public void checkQuests() {
        repository.checkExpiredQuests(getApplication());
    }

    public void insertDefaultData() {
        repository.insertUserStats(new UserStats("Герой"));
        
        // --- Intelligence Branch (EXPANDED) ---
        repository.insertSkill(new Skill(1, "Основы Python", "Intelligence", 0));
        repository.insertSkill(new Skill(2, "Алгоритмы", "Intelligence", 1));
        repository.insertSkill(new Skill(10, "Data Science", "Intelligence", 2));
        repository.insertSkill(new Skill(11, "Machine Learning", "Intelligence", 10));
        repository.insertSkill(new Skill(12, "Deep Learning", "Intelligence", 11));
        
        repository.insertSkill(new Skill(13, "Английский A1", "Intelligence", 0));
        repository.insertSkill(new Skill(14, "Английский A2", "Intelligence", 13));
        repository.insertSkill(new Skill(15, "Английский B1", "Intelligence", 14));
        
        // --- Strength Branch (EXPANDED) ---
        repository.insertSkill(new Skill(3, "Зарядка", "Strength", 0));
        repository.insertSkill(new Skill(4, "Бег 5км", "Strength", 3));
        repository.insertSkill(new Skill(20, "Марафон", "Strength", 4));
        repository.insertSkill(new Skill(21, "Подтягивания", "Strength", 3));
        repository.insertSkill(new Skill(22, "Выход силой", "Strength", 21));
        
        // --- Creativity Branch (EXPANDED) ---
        repository.insertSkill(new Skill(5, "Рисование", "Creativity", 0));
        repository.insertSkill(new Skill(6, "Дизайн", "Creativity", 5));
        repository.insertSkill(new Skill(30, "UI/UX", "Creativity", 6));
        repository.insertSkill(new Skill(31, "3D Моделирование", "Creativity", 5));
        
        // --- Social Branch (EXPANDED) ---
        repository.insertSkill(new Skill(7, "Общение", "Social", 0));
        repository.insertSkill(new Skill(40, "Публичные речи", "Social", 7));
        repository.insertSkill(new Skill(41, "Переговоры", "Social", 40));
        repository.insertSkill(new Skill(42, "Лидерство", "Social", 41));

        // --- Discipline Branch (EXPANDED) ---
        repository.insertSkill(new Skill(8, "Режим дня", "Discipline", 0));
        repository.insertSkill(new Skill(50, "Ранний подъем", "Discipline", 8));
        repository.insertSkill(new Skill(51, "Медитация", "Discipline", 8));
        repository.insertSkill(new Skill(52, "Фокус 4 часа", "Discipline", 50));
        
        long now = System.currentTimeMillis();
        // --- Default Quests (Study Focused + Deadlines) ---
        repository.insertQuest(new Quest("Выучить 10 слов", "Daily", "Intelligence", "Easy", 10, 20, "2 часа", now + 7200000));
        repository.insertQuest(new Quest("Подготовка к экзамену", "Task", "Intelligence", "Hard", 150, 400, "1 день", now + 86400000));
        repository.insertQuest(new Quest("Прочитать главу учебника", "Daily", "Intelligence", "Medium", 30, 60, "4 часа", now + 14400000));
        repository.insertQuest(new Quest("Решить 5 задач по матану", "Task", "Intelligence", "Medium", 50, 100, "3 часа", now + 10800000));
        
        repository.insertQuest(new Quest("Утренняя тренировка", "Daily", "Strength", "Easy", 20, 50, "1 час", now + 3600000));
        repository.insertQuest(new Quest("Лечь до 23:00", "Daily", "Discipline", "Easy", 15, 30, "Сегодня", now + 43200000));
        
        // Achievements
        repository.insertAchievement(new Achievement("Первые шаги", "Выполните свой первый квест"));
        repository.insertAchievement(new Achievement("Мастер интеллекта", "Достигните 5 уровня в ветке Интеллект"));
    }

    public void completeQuest(Quest quest) {
        repository.completeQuest(quest);
    }

    public void updateUserStats(UserStats stats) {
        repository.updateUserStats(stats);
    }

    public void insertQuest(Quest quest) {
        repository.insertQuest(quest);
    }

    public void buyReward(String name, int cost) {
        repository.buyReward(name, cost);
    }

    public LiveData<List<InventoryItem>> getInventory() {
        return repository.getInventory();
    }

    public LiveData<List<Achievement>> getAchievements() {
        return repository.getAchievements();
    }
}
