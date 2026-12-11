package com.example.frisbeetracker3081w;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class PlayerButtonAdapter extends RecyclerView.Adapter<PlayerButtonAdapter.Holder> {

    public interface OnTap {
        void onTap(Player player);
    }

    private List<Player> players = new ArrayList<>();
    private long holderId = 0;
    private final OnTap listener;

    public PlayerButtonAdapter(OnTap listener) {
        this.listener = listener;
    }

    public void setPlayers(List<Player> newPlayers) {
        this.players = newPlayers;
        notifyDataSetChanged();
    }

    public void setHolder(long id) {
        this.holderId = id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player_button, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Player p = players.get(position);
        holder.button.setText(p.id == holderId ? p.name + " \u25CF" : p.name);
        holder.button.setOnClickListener(v -> listener.onTap(p));
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        Button button;

        Holder(View itemView) {
            super(itemView);
            button = (Button) itemView;
        }
    }
}