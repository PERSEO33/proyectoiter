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
import android.widget.ImageView;
import java.util.List;

public class BoxeadorHorizontalAdapter extends RecyclerView.Adapter<BoxeadorHorizontalAdapter.ViewHolder> {
    private List<Boxeador> list;

    public interface OnBoxeadorClickListener {
        void onBoxeadorClick(Boxeador b);
    }

    private OnBoxeadorClickListener listener;

    public BoxeadorHorizontalAdapter(List<Boxeador> list, OnBoxeadorClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_boxeador_horizontal, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Boxeador b = list.get(position);
        holder.nombre.setText(b.getNombre());
        holder.record.setText(b.getRecord());
        
        holder.status.setText(b.getEstadoCombate() != null ? b.getEstadoCombate() : "SIN ACTIVIDAD");

        String fotoUrl = b.getFoto();
        String fullNombre = b.getNombre() != null ? b.getNombre() : "BOXEADOR";
        
        if (fotoUrl != null && !fotoUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(fotoUrl)
                    .apply(RequestOptions.circleCropTransform())
                    .placeholder(R.drawable.circle_placeholder)
                    .into(holder.foto);
        } else {
            String neutralStyleUrl = "https://api.dicebear.com/7.x/shapes/png?seed=" + (b.getUserId() != null ? b.getUserId() : position);
            Glide.with(holder.itemView.getContext())
                    .load(neutralStyleUrl)
                    .apply(RequestOptions.circleCropTransform())
                    .placeholder(R.drawable.circle_placeholder)
                    .into(holder.foto);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onBoxeadorClick(b);
        });
    }

    @Override
    public int getItemCount() {
        return (list != null) ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nombre, record, initial, status;
        ImageView foto;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.tvNombreMate);
            record = itemView.findViewById(R.id.tvRecordMate);
            initial = itemView.findViewById(R.id.tvInitial);
            status = itemView.findViewById(R.id.tvStatusMate);
            foto = itemView.findViewById(R.id.ivBoxeadorFotoMate);
        }
    }
}
