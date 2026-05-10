package com.example.boxred.model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boxred.R;
import java.util.List;

public class PeleaBoxeadorAdapter extends RecyclerView.Adapter<PeleaBoxeadorAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(PeleaBoxeador p);
    }

    private List<PeleaBoxeador> peleas;
    private OnItemClickListener listener;

    public PeleaBoxeadorAdapter(List<PeleaBoxeador> peleas, OnItemClickListener listener) {
        this.peleas = peleas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evento_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PeleaBoxeador p = peleas.get(position);
        holder.tvNombre.setText(p.getVeladaNombre().toUpperCase());
        holder.tvFecha.setText(p.getFecha());
        holder.tvUbicacion.setText(p.getUbicacion());

        StringBuilder sb = new StringBuilder();
        sb.append(p.getFase()).append(" | ").append(p.getMiEsquina()).append("\n");
        sb.append("Rival: ").append(p.getRivalNombre()).append(" (").append(p.getRivalRecord()).append(")");
        
        if (p.isFinalizado()) {
            sb.append("\nResultado: ").append(p.getResultado());
            holder.tvResultado.setVisibility(View.VISIBLE);
        } else {
            holder.tvResultado.setVisibility(View.GONE);
        }
        
        holder.tvNombre.setText(p.getVeladaNombre().toUpperCase());
        // Usamos el campo de descripción o similar para el detalle del rival si existiera en el layout
        // Pero item_evento_card solo tiene tvNombre, tvFecha, tvLugar, tvResultado
        // Vamos a meter la info extra en el nombre o resultado por ahora
        holder.tvResultado.setVisibility(View.VISIBLE);
        holder.tvResultado.setText(sb.toString());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(p);
        });
    }

    @Override
    public int getItemCount() {
        return peleas != null ? peleas.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvFecha, tvUbicacion, tvResultado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreVelada);
            tvFecha = itemView.findViewById(R.id.tvFechaVelada);
            tvUbicacion = itemView.findViewById(R.id.tvLugarVelada);
            tvResultado = itemView.findViewById(R.id.tvResultadoVelada);
        }
    }
}
