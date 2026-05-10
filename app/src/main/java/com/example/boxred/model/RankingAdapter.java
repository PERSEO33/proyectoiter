package com.example.boxred.model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boxred.R;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import android.net.Uri;
import java.util.List;

public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {
    private List<RankingService.Fighter> fighters;

    public RankingAdapter(List<RankingService.Fighter> fighters) {
        this.fighters = fighters;
    }

    public void updateData(List<RankingService.Fighter> newFighters) {
        this.fighters = newFighters;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ranking_fighter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RankingService.Fighter f = fighters.get(position);
        holder.tvRank.setText("#" + (position + 1));
        holder.tvNombre.setText(f.name);
        holder.tvRecord.setText(f.getFormattedRecord());
        String division = (f.division != null) ? f.division.name : "N/A";
        holder.tvStats.setText(f.nationality + " | " + division);
        
        if (f.name != null && !f.name.isEmpty()) {
            String initial = f.name.substring(0, 1).toUpperCase();
            holder.tvInitial.setText(initial);
        } else {
            holder.tvInitial.setText("?");
        }
        holder.tvInitial.setVisibility(View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return (fighters != null) ? fighters.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvNombre, tvRecord, tvStats, tvInitial;
        android.widget.ImageView ivFace;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRankNumber);
            tvInitial = itemView.findViewById(R.id.tvFighterInitial);
            ivFace = itemView.findViewById(R.id.ivFighterFace);
            tvNombre = itemView.findViewById(R.id.tvNombreBoxeador);
            tvRecord = itemView.findViewById(R.id.tvRecord);
            tvStats = itemView.findViewById(R.id.tvStatsExtra);
        }
    }
}
