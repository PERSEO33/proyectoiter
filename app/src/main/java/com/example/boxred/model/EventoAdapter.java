package com.example.boxred.model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boxred.R;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class EventoAdapter extends RecyclerView.Adapter<EventoAdapter.EventoViewHolder> {

    private List<Evento> eventos;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM, yyyy", new Locale("es", "ES"));

    public EventoAdapter(List<Evento> eventos) {
        this.eventos = eventos;
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evento_card, parent, false);
        return new EventoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        Evento evento = eventos.get(position);
        holder.tvNombre.setText(evento.getNombre().toUpperCase());
        
        String fechaStr = evento.getFecha();
        holder.tvFecha.setText(fechaStr != null ? fechaStr : "Próximamente");

        holder.tvUbicacion.setText(evento.getUbicacion());

        if (evento.isFinalizado()) {
            holder.tvResultado.setVisibility(View.VISIBLE);
            holder.tvResultado.setText(evento.getResultado() != null ? evento.getResultado() : "FINALIZADO");
        } else {
            holder.tvResultado.setVisibility(View.GONE);
        }

        // Al hacer clic en la tarjeta de la velada, abrimos el cuadro del torneo
        holder.itemView.setOnClickListener(v -> {
            if (v.getContext() instanceof androidx.fragment.app.FragmentActivity) {
                androidx.fragment.app.FragmentActivity activity = (androidx.fragment.app.FragmentActivity) v.getContext();
                
                com.example.boxred.CuadroTorneoFragment fragment = new com.example.boxred.CuadroTorneoFragment();
                android.os.Bundle args = new android.os.Bundle();
                args.putInt("velada_id", evento.getId());
                fragment.setArguments(args);

                activity.getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    @Override
    public int getItemCount() {
        return eventos.size();
    }

    static class EventoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvFecha, tvUbicacion, tvResultado;

        public EventoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreVelada);
            tvFecha = itemView.findViewById(R.id.tvFechaVelada);
            tvUbicacion = itemView.findViewById(R.id.tvLugarVelada);
            tvResultado = itemView.findViewById(R.id.tvResultadoVelada);
        }
    }
}