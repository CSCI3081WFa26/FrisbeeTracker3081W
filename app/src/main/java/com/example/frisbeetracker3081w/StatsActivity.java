package com.example.frisbeetracker3081w;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatsActivity extends AppCompatActivity {

    static class Stat {
        int catches, goals, assists, drops, blocks, turnovers;
        int attempts, completions, huckAtt, huckComp;
    }

    private List<Player> players;
    private List<Event> events;
    private TextView statsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        statsText = findViewById(R.id.statsText);

        AppDatabase db = AppDatabase.get(this);
        db.playerDao().getAll().observe(this, list -> {
            players = list;
            refresh();
        });
        db.eventDao().getAll().observe(this, list -> {
            events = list;
            refresh();
        });
    }

    private void refresh() {
        if (players == null || events == null) return;

        Map<Long, Stat> stats = new HashMap<>();
        for (Player p : players) stats.put(p.id, new Stat());
        Stat team = new Stat();

        for (Event e : events) {
            boolean huck = e.isHuck;
            if (e.type.equals("CATCH") || e.type.equals("GOAL")) {
                boolean goal = e.type.equals("GOAL");
                Stat c = stats.get(e.playerId);
                Stat t = stats.get(e.throwerId);
                if (c != null) {
                    c.catches++;
                    if (goal) c.goals++;
                }
                if (t != null) {
                    t.attempts++;
                    t.completions++;
                    if (huck) { t.huckAtt++; t.huckComp++; }
                    if (goal) t.assists++;
                }
                team.catches++;
                team.attempts++;
                team.completions++;
                if (huck) { team.huckAtt++; team.huckComp++; }
                if (goal) { team.goals++; team.assists++; }
            } else if (e.type.equals("DROP")) {
                // a drop counts only against the receiver
                Stat d = stats.get(e.playerId);
                if (d != null) { d.drops++; d.turnovers++; }
                team.drops++;
                team.turnovers++;
            } else if (e.type.equals("THROWAWAY")) {
                Stat t = stats.get(e.playerId);
                if (t != null) {
                    t.attempts++;
                    t.turnovers++;
                    if (huck) t.huckAtt++;
                }
                team.attempts++;
                team.turnovers++;
                if (huck) team.huckAtt++;
            } else if (e.type.equals("BLOCK")) {
                Stat b = stats.get(e.playerId);
                if (b != null) b.blocks++;
                team.blocks++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "%-10s %4s %3s %3s %4s %4s %3s %4s %4s %5s %4s %4s\n",
                "Player", "Ctch", "G", "A", "Drp", "Blk", "TO", "Att", "Cmp", "Cmp%", "HkA", "HkC"));
        for (Player p : players) {
            sb.append(row(p.name, stats.get(p.id)));
        }
        sb.append("\n").append(row("TEAM", team));
        sb.append("\nCtch=catches G=goals A=assists Drp=drops Blk=blocks");
        sb.append("\nTO=turnovers Att=throw attempts Cmp=completions");
        sb.append("\nHkA/HkC=huck attempts/completions");
        statsText.setText(sb.toString());
    }

    private String row(String name, Stat s) {
        if (name.length() > 10) name = name.substring(0, 10);
        String pct = s.attempts == 0 ? "-" : Math.round(100f * s.completions / s.attempts) + "%";
        return String.format(Locale.US, "%-10s %4d %3d %3d %4d %4d %3d %4d %4d %5s %4d %4d\n",
                name, s.catches, s.goals, s.assists, s.drops, s.blocks, s.turnovers,
                s.attempts, s.completions, pct, s.huckAtt, s.huckComp);
    }
}