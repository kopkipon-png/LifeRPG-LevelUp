package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class QuestBoardActivity extends AppCompatActivity {
    private MainViewModel viewModel;
    private QuestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quest_board);

        RecyclerView recyclerView = findViewById(R.id.questRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new QuestAdapter(new ArrayList<>(), quest -> viewModel.completeQuest(quest));
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnAddQuest).setOnClickListener(v -> showCreateQuestDialog());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getActiveQuests().observe(this, quests -> {
            adapter.setQuests(quests);
            if (quests.isEmpty()) {
                TextView title = findViewById(R.id.questBoardTitle);
                title.setText("ВСЕ КВЕСТЫ ВЫПОЛНЕНЫ! ПРОВЕРЬТЕ ДЕРЕВО");
                title.setTextColor(android.graphics.Color.parseColor("#FFD700"));
            } else {
                TextView title = findViewById(R.id.questBoardTitle);
                title.setText("ДОСКА КВЕСТОВ");
                title.setTextColor(android.graphics.Color.parseColor("#03DAC5"));
            }
        });
    }

    private void showCreateQuestDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_create_quest, null);
        EditText editTitle = view.findViewById(R.id.editQuestTitle);
        EditText editXp = view.findViewById(R.id.editXpReward);
        EditText editGold = view.findViewById(R.id.editGoldReward);
        Spinner spinner = view.findViewById(R.id.spinnerDifficulty);
        Spinner spinnerBranch = view.findViewById(R.id.spinnerBranch);
        Button btnSave = view.findViewById(R.id.btnSaveQuest);

        String[] levels = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, levels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        String[] branches = {"Intelligence", "Strength", "Creativity", "Social", "Discipline"};
        ArrayAdapter<String> branchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, branches);
        branchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBranch.setAdapter(branchAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        btnSave.setOnClickListener(v -> {
            String title = editTitle.getText().toString();
            String xpStr = editXp.getText().toString();
            String goldStr = editGold.getText().toString();
            String diff = spinner.getSelectedItem().toString();
            String branch = spinnerBranch.getSelectedItem().toString();
            String deadline = ((EditText)view.findViewById(R.id.editQuestDeadline)).getText().toString();
            
            long expirationTime;
            if (deadline.contains("час")) {
                try {
                    int hours = Integer.parseInt(deadline.replaceAll("[^0-9]", ""));
                    expirationTime = System.currentTimeMillis() + (long) hours * 3600000;
                } catch (Exception e) {
                    expirationTime = System.currentTimeMillis() + 3600000; // 1h default
                }
            } else {
                expirationTime = System.currentTimeMillis() + 86400000; // 1 day default
            }

            if (!title.isEmpty() && !xpStr.isEmpty() && !goldStr.isEmpty()) {
                try {
                    int gold = Integer.parseInt(goldStr);
                    int xp = Integer.parseInt(xpStr);
                    
                    Quest newQuest = new Quest(title, "Task", branch, diff, gold, xp, deadline, expirationTime);
                    viewModel.insertQuest(newQuest);
                    
                    android.widget.Toast.makeText(QuestBoardActivity.this, "Квест добавлен!", android.widget.Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    android.widget.Toast.makeText(QuestBoardActivity.this, "Введите корректные числа для наград", android.widget.Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    android.widget.Toast.makeText(QuestBoardActivity.this, "Ошибка при сохранении: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                }
            } else {
                android.widget.Toast.makeText(QuestBoardActivity.this, "Пожалуйста, заполните название и награды", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private static class QuestAdapter extends RecyclerView.Adapter<QuestAdapter.ViewHolder> {
        private List<Quest> quests;
        private OnQuestClickListener listener;

        public interface OnQuestClickListener {
            void onQuestClick(Quest quest);
        }

        public QuestAdapter(List<Quest> quests, OnQuestClickListener listener) {
            this.quests = quests;
            this.listener = listener;
        }

        public void setQuests(List<Quest> newQuests) {
            androidx.recyclerview.widget.DiffUtil.DiffResult result = androidx.recyclerview.widget.DiffUtil.calculateDiff(new androidx.recyclerview.widget.DiffUtil.Callback() {
                @Override
                public int getOldListSize() { return quests.size(); }
                @Override
                public int getNewListSize() { return newQuests.size(); }
                @Override
                public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                    return quests.get(oldItemPosition).id == newQuests.get(newItemPosition).id;
                }
                @Override
                public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                    Quest oldQ = quests.get(oldItemPosition);
                    Quest newQ = newQuests.get(newItemPosition);
                    return oldQ.title.equals(newQ.title) && 
                           oldQ.isCompleted == newQ.isCompleted &&
                           oldQ.xpReward == newQ.xpReward &&
                           oldQ.goldReward == newQ.goldReward;
                }
            });
            this.quests = new ArrayList<>(newQuests);
            result.dispatchUpdatesTo(this);
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quest, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Quest quest = quests.get(position);
            holder.title.setText(quest.title);
            holder.reward.setText("Награда: " + quest.xpReward + " XP, " + quest.goldReward + " Gold");
            holder.deadline.setText("Срок: " + quest.deadline);
            holder.btnComplete.setOnClickListener(v -> listener.onQuestClick(quest));
        }

        @Override
        public int getItemCount() { return quests.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView title, reward, deadline;
            Button btnComplete;
            ViewHolder(View v) {
                super(v);
                title = v.findViewById(R.id.questTitle);
                reward = v.findViewById(R.id.questReward);
                deadline = v.findViewById(R.id.questDeadline);
                btnComplete = v.findViewById(R.id.btnComplete);
            }
        }
    }
}
