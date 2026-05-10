package com.example.boxred.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boxred.R;
import com.example.boxred.model.User;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import android.widget.ImageView;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private final List<User> users;
    private final OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    public UserAdapter(List<User> users, OnUserClickListener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_chat, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvName.setText(user.getNombre());
        holder.tvRole.setText(user.getRol());
        
        int color;
        if ("ENTRENADOR".equals(user.getRol())) {
            color = holder.itemView.getContext().getResources().getColor(android.R.color.holo_green_dark);
        } else if ("SCOUTER".equals(user.getRol())) {
            color = holder.itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark);
        } else {
            color = holder.itemView.getContext().getResources().getColor(android.R.color.holo_blue_dark);
        }
        holder.viewIndicator.setBackgroundColor(color);

        String neutralStyleUrl = "https://api.dicebear.com/7.x/shapes/png?seed=" + user.getId();
        Glide.with(holder.itemView.getContext())
                .load(neutralStyleUrl)
                .apply(RequestOptions.circleCropTransform())
                .placeholder(R.drawable.circle_placeholder)
                .into(holder.ivPhoto);

        holder.itemView.setOnClickListener(v -> listener.onUserClick(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public void updateUsers(List<User> newUsers) {
        users.clear();
        users.addAll(newUsers);
        notifyDataSetChanged();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRole;
        View viewIndicator;
        ImageView ivPhoto;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvRole = itemView.findViewById(R.id.tvUserRole);
            viewIndicator = itemView.findViewById(R.id.viewRoleIndicator);
            ivPhoto = itemView.findViewById(R.id.ivUserPhoto);
        }
    }
}
