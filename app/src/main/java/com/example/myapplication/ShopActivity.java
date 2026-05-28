package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ShopActivity extends AppCompatActivity {
    private MainViewModel viewModel;
    private TextView goldText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        goldText = findViewById(R.id.shopGold);
        RecyclerView recyclerView = findViewById(R.id.shopRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<ShopItem> items = new ArrayList<>();
        items.add(new ShopItem("Видеоигры", 50));
        items.add(new ShopItem("Поход в кафе", 150));
        items.add(new ShopItem("Вкусняшка", 30));
        items.add(new ShopItem("Новая книга", 200));
        items.add(new ShopItem("Билет в кино", 120));
        items.add(new ShopItem("Дополнительный отдых", 300));
        items.add(new ShopItem("Пицца", 250));
        items.add(new ShopItem("Гаджет", 2000));
        items.add(new ShopItem("Выходной", 500));
        items.add(new ShopItem("Путешествие", 5000));

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        
        ShopAdapter adapter = new ShopAdapter(items, item -> {
            UserStats stats = viewModel.getUserStats().getValue();
            if (stats != null && stats.gold >= item.cost) {
                viewModel.buyReward(item.name, item.cost);
                Toast.makeText(this, "Куплено: " + item.name, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Недостаточно золота!", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setAdapter(adapter);

        viewModel.getUserStats().observe(this, stats -> {
            if (stats != null) {
                goldText.setText("Золото: " + stats.gold);
            }
        });
    }

    static class ShopItem {
        String name;
        int cost;
        ShopItem(String name, int cost) { this.name = name; this.cost = cost; }
    }

    private static class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.ViewHolder> {
        private List<ShopItem> items;
        private OnItemClickListener listener;

        interface OnItemClickListener { void onItemClick(ShopItem item); }

        ShopAdapter(List<ShopItem> items, OnItemClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quest, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ShopItem item = items.get(position);
            holder.title.setText(item.name);
            holder.reward.setText("Цена: " + item.cost + " Gold");
            holder.btn.setText("КУПИТЬ");
            holder.btn.setOnClickListener(v -> listener.onItemClick(item));
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView title, reward;
            Button btn;
            ViewHolder(View v) {
                super(v);
                title = v.findViewById(R.id.questTitle);
                reward = v.findViewById(R.id.questReward);
                btn = v.findViewById(R.id.btnComplete);
            }
        }
    }
}
