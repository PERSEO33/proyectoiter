package com.example.boxred.model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boxred.R;
import java.util.List;

public class ClubAdapter extends RecyclerView.Adapter<ClubAdapter.ClubViewHolder> {

    private List<Club> clubes;

    public ClubAdapter(List<Club> clubes) {
        this.clubes = clubes;
    }

    public void updateData(List<Club> newClubes) {
        this.clubes = newClubes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ClubViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_club_card, parent, false);
        return new ClubViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClubViewHolder holder, int position) {
        Club club = clubes.get(position);
        holder.tvNombre.setText(club.getNombre());
        holder.tvUbicacion.setText(club.getUbicacion());
        
        if (club.getCoach() != null) {
            holder.tvEntrenador.setText("Coach: " + club.getCoach().getNombre());
            holder.tvEntrenador.setVisibility(View.VISIBLE);
        } else {
            holder.tvEntrenador.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return clubes != null ? clubes.size() : 0;
    }

    static class ClubViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvUbicacion, tvEntrenador;

        public ClubViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreClub);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacionClub);
            tvEntrenador = itemView.findViewById(R.id.tvEntrenadorClub);
        }
    }
}
