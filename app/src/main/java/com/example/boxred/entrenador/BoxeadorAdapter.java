package com.example.boxred.entrenador;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.boxred.R;
import com.example.boxred.databinding.ItemBoxeadorCardBinding;
import com.example.boxred.model.Boxeador;

import android.net.Uri;

import java.util.List;

public class BoxeadorAdapter extends RecyclerView.Adapter<BoxeadorAdapter.ViewHolder> {

    private final List<Boxeador> list;
    private final OnBoxeadorClickListener listener;

    public interface OnBoxeadorClickListener {
        void onBoxeadorClick(Boxeador boxeador);
    }

    public BoxeadorAdapter(List<Boxeador> list, OnBoxeadorClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBoxeadorCardBinding binding = ItemBoxeadorCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Boxeador boxeador = list.get(position);
        String fullNombre = boxeador.getNombre() != null ? boxeador.getNombre() : "BOXEADOR";
        
        String nombre = "";
        String apellido = "";
        
        int lastSpace = fullNombre.lastIndexOf(" ");
        if (lastSpace != -1) {
            nombre = fullNombre.substring(0, lastSpace).trim();
            apellido = fullNombre.substring(lastSpace).trim().toUpperCase();
        } else {
            nombre = fullNombre;
            apellido = "";
        }

        holder.binding.tvNombreBoxeador.setText(nombre);
        holder.binding.tvApellidoBoxeador.setText(apellido);
        holder.binding.tvRecordBoxeador.setText(boxeador.getRecord());
        holder.binding.tvRankBadge.setText(String.valueOf(position + 1));
        
        String status = boxeador.getEstadoCombate() != null ? boxeador.getEstadoCombate() : "SIN ACTIVIDAD";
        holder.binding.tvEstadoCombate.setText(status);

       
            String neutralStyleUrl = "https://api.dicebear.com/7.x/shapes/png?seed=" + (boxeador.getUserId() != null ? boxeador.getUserId() : position);
            Glide.with(holder.itemView.getContext())
                    .load(neutralStyleUrl)
                    .apply(RequestOptions.circleCropTransform())
                    .placeholder(R.drawable.circle_placeholder)
                    .into(holder.binding.ivBoxeadorFoto);

        
        holder.itemView.setOnClickListener(v -> listener.onBoxeadorClick(boxeador));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateData(List<Boxeador> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemBoxeadorCardBinding binding;

        ViewHolder(ItemBoxeadorCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
