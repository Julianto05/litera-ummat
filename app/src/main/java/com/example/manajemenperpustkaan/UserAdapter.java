package com.example.manajemenperpustkaan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserActionListener {
        void onToggleStatus(User user);
    }

    private final List<User> userList;
    private final OnUserActionListener listener;

    public UserAdapter(List<User> userList, OnUserActionListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = userList.get(position);
        Context context = holder.itemView.getContext();

        String name = user.getNama() != null ? user.getNama() : "Mahasiswa";
        holder.tvUserName.setText(name);
        holder.tvUserInitials.setText(extractInitials(name));
        holder.tvUserNim.setText(user.getNim());

        StringBuilder academic = new StringBuilder();
        if (user.getProdi() != null && !user.getProdi().isEmpty()) {
            academic.append(user.getProdi());
        }
        if (user.getFakultas() != null && !user.getFakultas().isEmpty()) {
            if (academic.length() > 0) academic.append(" • ");
            academic.append(user.getFakultas());
        }
        if (user.getAngkatan() != null && !user.getAngkatan().isEmpty()) {
            academic.append(" (Angkatan ").append(user.getAngkatan()).append(")");
        }
        holder.tvUserAcademicInfo.setText(academic.length() > 0 ? academic.toString() : "-");

        if (user.isActive()) {
            holder.tvUserStatusBadge.setText("Aktif");
            holder.tvUserStatusBadge.setBackgroundResource(R.drawable.bg_badge_teal);
            holder.tvUserStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.brand_teal));

            holder.btnToggleUserStatus.setText("Nonaktifkan");
            holder.btnToggleUserStatus.setTextColor(ContextCompat.getColor(context, R.color.status_danger));
            holder.btnToggleUserStatus.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.status_danger_soft));
        } else {
            holder.tvUserStatusBadge.setText("Non-Aktif");
            holder.tvUserStatusBadge.setBackgroundResource(R.drawable.bg_badge_amber);
            holder.tvUserStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.brand_amber));

            holder.btnToggleUserStatus.setText("Aktifkan");
            holder.btnToggleUserStatus.setTextColor(ContextCompat.getColor(context, R.color.brand_teal));
            holder.btnToggleUserStatus.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.brand_teal_soft));
        }

        holder.btnToggleUserStatus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onToggleStatus(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    private String extractInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "M";
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserInitials, tvUserName, tvUserNim, tvUserStatusBadge, tvUserAcademicInfo;
        MaterialButton btnToggleUserStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserInitials = itemView.findViewById(R.id.tvUserInitials);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserNim = itemView.findViewById(R.id.tvUserNim);
            tvUserStatusBadge = itemView.findViewById(R.id.tvUserStatusBadge);
            tvUserAcademicInfo = itemView.findViewById(R.id.tvUserAcademicInfo);
            btnToggleUserStatus = itemView.findViewById(R.id.btnToggleUserStatus);
        }
    }
}
