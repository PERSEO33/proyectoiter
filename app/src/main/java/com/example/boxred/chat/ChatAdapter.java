package com.example.boxred.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boxred.R;
import com.example.boxred.model.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final List<ChatMessage> messages;
    private final String currentUserId;
    private boolean isBoardMode = false;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public ChatAdapter(List<ChatMessage> messages, String currentUserId) {
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    public void setBoardMode(boolean boardMode) {
        this.isBoardMode = boardMode;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId;
        if (viewType == 2) {
            layoutId = R.layout.item_announcement;
        } else {
            layoutId = viewType == 1 ? R.layout.item_chat_mine : R.layout.item_chat_other;
        }
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public int getItemViewType(int position) {
        if (isBoardMode) {
            return 2; // Modo Anuncio/Tablón
        }
        if (messages.get(position).getSenderId().equals(currentUserId)) {
            return 1; // Mi mensaje
        } else {
            return 0; // Mensaje de otro
        }
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.tvMessage.setText(message.getMessage());
        holder.tvSender.setText(message.getSenderName());
        
        if (message.getTimestamp() != null) {
            try {
                // Supabase envía ISO 8601, ej: 2024-05-06T15:30:27.123+00
                String timeStr = message.getTimestamp();
                if (timeStr.contains("T")) {
                    timeStr = timeStr.split("T")[1]; // Obtenemos la parte de la hora
                    if (timeStr.contains(":")) {
                        String[] parts = timeStr.split(":");
                        holder.tvTime.setText(parts[0] + ":" + parts[1]);
                    }
                } else {
                    holder.tvTime.setText(timeStr);
                }
            } catch (Exception e) {
                holder.tvTime.setText("");
            }
        } else {
            holder.tvTime.setText("...");
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public void updateMessages(List<ChatMessage> newMessages) {
        if (newMessages == null) return;
        this.messages.clear();
        this.messages.addAll(newMessages);
        notifyDataSetChanged();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvSender, tvTime;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvSender = itemView.findViewById(R.id.tvSender);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
