package com.example.timezoneconverter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TimeZoneAdapter extends RecyclerView.Adapter<TimeZoneAdapter.ViewHolder> {

    public interface OnZoneListener {
        void onRemove(int position);
        void onFavorite(int position);
    }

    private final List<TimeZoneItem> zones;
    private final OnZoneListener listener;
    private final boolean showRemove;

    public TimeZoneAdapter(List<TimeZoneItem> zones,
                           OnZoneListener listener,
                           boolean showRemove) {
        this.zones      = zones;
        this.listener   = listener;
        this.showRemove = showRemove;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_timezone, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimeZoneItem item = zones.get(position);
        TimeZone tz = TimeZone.getTimeZone(item.zoneId);

        holder.tvName.setText(item.displayName);
        holder.tvCity.setText(item.city);

        // UTC offset
        int offsetMs  = tz.getOffset(System.currentTimeMillis());
        int offsetHrs = offsetMs / 3600000;
        int offsetMin = Math.abs((offsetMs % 3600000) / 60000);
        String offset = String.format(Locale.getDefault(),
                "UTC%+d:%02d", offsetHrs, offsetMin);
        holder.tvOffset.setText(offset);

        // Live time
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        SimpleDateFormat dateFmt = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());
        timeFmt.setTimeZone(tz);
        dateFmt.setTimeZone(tz);
        Date now = new Date();
        holder.tvTime.setText(timeFmt.format(now));
        holder.tvDate.setText(dateFmt.format(now));

        // Favorite button
        holder.btnFavorite.setText(item.isFavorite ? "★" : "⭐");
        holder.btnFavorite.setTextColor(item.isFavorite ? 0xFFFFD700 : Color.GRAY);
        holder.btnFavorite.setOnClickListener(v -> {
            if (listener != null) listener.onFavorite(holder.getAdapterPosition());
        });

        // Remove button
        if (showRemove) {
            holder.btnRemove.setVisibility(View.VISIBLE);
            holder.btnRemove.setOnClickListener(v -> {
                if (listener != null) listener.onRemove(holder.getAdapterPosition());
            });
        } else {
            holder.btnRemove.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return zones.size(); }

    public void updateTimes() { notifyDataSetChanged(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCity, tvOffset, tvTime, tvDate;
        Button btnFavorite, btnRemove;

        ViewHolder(View v) {
            super(v);
            tvName      = v.findViewById(R.id.tvZoneName);
            tvCity      = v.findViewById(R.id.tvZoneCity);
            tvOffset    = v.findViewById(R.id.tvZoneOffset);
            tvTime      = v.findViewById(R.id.tvZoneTime);
            tvDate      = v.findViewById(R.id.tvZoneDate);
            btnFavorite = v.findViewById(R.id.btnFavorite);
            btnRemove   = v.findViewById(R.id.btnRemove);
        }
    }
}