package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillTreeView extends View {
    private List<Skill> skills;
    private Paint linePaint;
    private Paint nodePaint;
    private Paint lockedPaint;
    private Paint glowPaint;
    private Paint textPaint;
    private Map<Integer, float[]> nodePositions = new HashMap<>();

    public SkillTreeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        linePaint = new Paint();
        linePaint.setColor(Color.GRAY);
        linePaint.setStrokeWidth(5f);
        linePaint.setAntiAlias(true);

        nodePaint = new Paint();
        nodePaint.setColor(Color.parseColor("#BB86FC"));
        nodePaint.setAntiAlias(true);

        glowPaint = new Paint();
        glowPaint.setColor(Color.parseColor("#BB86FC"));
        glowPaint.setAntiAlias(true);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(10f);

        lockedPaint = new Paint();
        lockedPaint.setColor(Color.DKGRAY);
        lockedPaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(30f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
        calculatePositions();
        invalidate();
    }

    private void calculatePositions() {
        if (skills == null || skills.isEmpty()) return;
        
        nodePositions.clear();
        int width = getWidth();
        if (width == 0) width = 1000;
        int levelHeight = 250;

        // Pre-calculate depths efficiently
        Map<Integer, Skill> skillMap = new HashMap<>();
        for (Skill s : skills) skillMap.put(s.id, s);

        Map<Integer, Integer> skillDepths = new HashMap<>();
        for (Skill s : skills) {
            skillDepths.put(s.id, getSkillDepth(s, skillMap, skillDepths));
        }

        // Group by branches
        Map<String, List<Skill>> branchSkills = new HashMap<>();
        for (Skill s : skills) {
            branchSkills.computeIfAbsent(s.branch, k -> new java.util.ArrayList<>()).add(s);
        }

        int numBranches = branchSkills.size();
        if (numBranches == 0) return;

        float branchWidth = (float) width / numBranches;
        int branchIndex = 0;

        for (String branch : branchSkills.keySet()) {
            List<Skill> skillsInBranch = branchSkills.get(branch);
            if (skillsInBranch == null) continue;

            float branchStartX = branchIndex * branchWidth;
            
            Map<Integer, Integer> levelCounts = new HashMap<>();
            for (Skill s : skillsInBranch) {
                int depth = skillDepths.get(s.id);
                levelCounts.put(depth, (levelCounts.getOrDefault(depth, 0)) + 1);
            }

            Map<Integer, Integer> currentLevelIndex = new HashMap<>();
            for (Skill s : skillsInBranch) {
                int level = skillDepths.get(s.id);
                int countInLevel = levelCounts.get(level);
                int index = currentLevelIndex.getOrDefault(level, 0);

                float x = branchStartX + (branchWidth / (countInLevel + 1) * (index + 1));
                float y = (float) levelHeight * (level + 1);

                nodePositions.put(s.id, new float[]{x, y});
                currentLevelIndex.put(level, index + 1);
            }
            branchIndex++;
        }
    }

    private int getSkillDepth(Skill s, Map<Integer, Skill> map, Map<Integer, Integer> depthCache) {
        if (s.parentId == 0) return 0;
        if (depthCache.containsKey(s.id)) return depthCache.get(s.id);

        Skill parent = map.get(s.parentId);
        if (parent == null) return 0;

        int depth = 1 + getSkillDepth(parent, map, depthCache);
        depthCache.put(s.id, depth);
        return depth;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) calculatePositions();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (skills == null || skills.isEmpty()) {
            canvas.drawText("Нет данных дерева навыков", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }

        int nodeRadius = 60;

        // Draw Lines
        for (Skill s : skills) {
            if (s.parentId != 0 && nodePositions.containsKey(s.parentId) && nodePositions.containsKey(s.id)) {
                float[] start = nodePositions.get(s.parentId);
                float[] end = nodePositions.get(s.id);
                canvas.drawLine(start[0], start[1], end[0], end[1], linePaint);
            }
        }

        // Draw Nodes
        for (Skill s : skills) {
            float[] pos = nodePositions.get(s.id);
            if (pos == null) continue;

            if (s.isUnlocked) {
                if (s.level > 1) {
                    canvas.drawCircle(pos[0], pos[1], nodeRadius + 10, glowPaint);
                }
                canvas.drawCircle(pos[0], pos[1], nodeRadius, nodePaint);
            } else {
                canvas.drawCircle(pos[0], pos[1], nodeRadius, lockedPaint);
            }
            
            canvas.drawText("Lvl " + s.level, pos[0], pos[1] + nodeRadius + 40, textPaint);
            String name = s.name.length() > 10 ? s.name.substring(0, 8) + ".." : s.name;
            canvas.drawText(name, pos[0], pos[1] + 10, textPaint);
        }

        drawOverallProgress(canvas);
    }

    private void drawOverallProgress(Canvas canvas) {
        if (skills == null) return;
        int unlockedCount = 0;
        for (Skill s : skills) if (s.isUnlocked) unlockedCount++;
        int progress = (int) ((float) unlockedCount / skills.size() * 100);
        
        Paint progressPaint = new Paint(textPaint);
        progressPaint.setTextSize(40f);
        progressPaint.setColor(Color.CYAN);
        canvas.drawText("Прогресс Дерева: " + progress + "%", getWidth() / 2f, 80, progressPaint);
        
        if (progress == 100) {
            progressPaint.setColor(Color.parseColor("#FFD700"));
            canvas.drawText("ПОЗДРАВЛЯЕМ! ДЕРЕВО ПОЛНОСТЬЮ ОСВОЕНО!", getWidth() / 2f, 130, progressPaint);
        }
    }
}
