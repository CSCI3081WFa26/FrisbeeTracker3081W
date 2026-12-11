package com.example.frisbeetracker3081w;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AppDatabase db = AppDatabase.get(this);
        EditText nameInput = findViewById(R.id.nameInput);
        Button addButton = findViewById(R.id.addButton);
        Button startButton = findViewById(R.id.startButton);
        Button statsButton = findViewById(R.id.statsButton);
        RecyclerView list = findViewById(R.id.playerList);

        PlayerAdapter adapter = new PlayerAdapter(player ->
                AppDatabase.dbExecutor.execute(() ->
                        db.playerDao().delete(player.id)));
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        db.playerDao().getAll().observe(this, adapter::setPlayers);

        addButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) return;
            Player p = new Player();
            p.name = name;
            AppDatabase.dbExecutor.execute(() -> db.playerDao().insert(p));
            nameInput.setText("");
        });

        startButton.setOnClickListener(v ->
                AppDatabase.dbExecutor.execute(() -> {
                    Game g = new Game();
                    g.opponent = "Game";
                    g.date = System.currentTimeMillis();
                    long id = db.gameDao().insert(g);
                    runOnUiThread(() -> {
                        Intent i = new Intent(this, GameActivity.class);
                        i.putExtra("gameId", id);
                        startActivity(i);
                    });
                }));

        statsButton.setOnClickListener(v ->
                startActivity(new Intent(this, StatsActivity.class)));
    }
}