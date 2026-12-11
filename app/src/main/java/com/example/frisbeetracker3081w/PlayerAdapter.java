package com.example.frisbeetracker3081w;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.Holder> {

    public interface OnDeleteListener {
        void onDelete(Player player);
    }

    private List<Player> players = new ArrayList<>();
    private final OnDeleteListener listener;

    public PlayerAdapter(OnDeleteListener listener) {
        this.listener = listener;
    }

    public void setPlayers(List<Player> newPlayers) {
        this.players = newPlayers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_player, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Player p = players.get(position);
        holder.name.setText(p.name);
        holder.delete.setOnClickListener(v -> listener.onDelete(p));
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView name;
        Button delete;

        Holder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.playerName);
            delete = itemView.findViewById(R.id.deleteButton);
        }
    }
}