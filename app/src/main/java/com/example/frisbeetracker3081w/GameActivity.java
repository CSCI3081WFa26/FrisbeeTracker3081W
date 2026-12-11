package com.example.frisbeetracker3081w;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private AppDatabase db;
    private long gameId;
    private long holderId = 0;
    private String mode = "CATCH";
    private List<Player> players = new ArrayList<>();
    private TextView discText, modeText;
    private CheckBox huckCheck;
    private PlayerButtonAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        db = AppDatabase.get(this);
        gameId = getIntent().getLongExtra("gameId", 0);

        discText = findViewById(R.id.discText);
        modeText = findViewById(R.id.modeText);
        huckCheck = findViewById(R.id.huckCheck);

        adapter = new PlayerButtonAdapter(this::onPlayerTapped);
        RecyclerView grid = findViewById(R.id.playerGrid);
        grid.setLayoutManager(new GridLayoutManager(this, 3));
        grid.setAdapter(adapter);

        db.playerDao().getAll().observe(this, list -> {
            players = list;
            adapter.setPlayers(list);
            updateDiscText();
        });

        // The disc holder is rebuilt from the event log, so Undo fixes it automatically
        db.eventDao().getForGame(gameId).observe(this, events -> {
            holderId = computeHolder(events);
            adapter.setHolder(holderId);
            updateDiscText();
        });

        findViewById(R.id.modeCatch).setOnClickListener(v -> setMode("CATCH"));
        findViewById(R.id.modeGoal).setOnClickListener(v -> setMode("GOAL"));
        findViewById(R.id.modeDrop).setOnClickListener(v -> setMode("DROP"));
        findViewById(R.id.modeBlock).setOnClickListener(v -> setMode("BLOCK"));

        findViewById(R.id.throwawayButton).setOnClickListener(v -> {
            if (holderId == 0) {
                toast("Nobody has the disc");
                return;
            }
            logEvent("THROWAWAY", holderId, 0);
        });

        findViewById(R.id.undoButton).setOnClickListener(v ->
                AppDatabase.dbExecutor.execute(() -> db.eventDao().deleteLast(gameId)));
    }

    private void onPlayerTapped(Player p) {
        switch (mode) {
            case "CATCH":
                if (holderId == 0) {
                    logEvent("SET", p.id, 0); // pull catch or pickup, no stats
                } else if (p.id == holderId) {
                    toast(p.name + " already has the disc");
                } else {
                    logEvent("CATCH", p.id, holderId);
                }
                break;
            case "GOAL":
                if (holderId == 0) {
                    toast("Tap who has the disc first");
                } else if (p.id == holderId) {
                    toast("The scorer can't be the thrower");
                } else {
                    logEvent("GOAL", p.id, holderId);
                }
                break;
            case "DROP":
                if (holderId == 0) {
                    toast("Tap who has the disc first");
                } else {
                    logEvent("DROP", p.id, holderId);
                }
                break;
            case "BLOCK":
                logEvent("BLOCK", p.id, 0);
                break;
        }
    }

    private void logEvent(String type, long playerId, long throwerId) {
        boolean usesHuck = !type.equals("SET") && !type.equals("BLOCK");
        Event e = new Event();
        e.gameId = gameId;
        e.type = type;
        e.playerId = playerId;
        e.throwerId = throwerId;
        e.isHuck = usesHuck && huckCheck.isChecked();
        e.timestamp = System.currentTimeMillis();
        AppDatabase.dbExecutor.execute(() -> db.eventDao().insert(e));
        if (usesHuck) huckCheck.setChecked(false);
        setMode("CATCH");
    }

    // Replay the log: SET and CATCH give someone the disc, everything else clears it
    private long computeHolder(List<Event> events) {
        long holder = 0;
        for (Event e : events) {
            if (e.type.equals("SET") || e.type.equals("CATCH")) {
                holder = e.playerId;
            } else {
                holder = 0;
            }
        }
        return holder;
    }

    private void setMode(String m) {
        mode = m;
        modeText.setText("Mode: " + m);
    }

    private void updateDiscText() {
        if (holderId == 0) {
            discText.setText("Disc: nobody (tap who picked it up)");
            return;
        }
        String name = "?";
        for (Player p : players) {
            if (p.id == holderId) name = p.name;
        }
        discText.setText("Disc: " + name);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}