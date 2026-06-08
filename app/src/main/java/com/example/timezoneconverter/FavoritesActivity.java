package com.example.timezoneconverter;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesActivity extends AppCompatActivity {

    private TimeZoneAdapter adapter;
    private final List<TimeZoneItem> favoriteZones = new ArrayList<>();
    private FavoritesManager favoritesManager;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            if (adapter != null) adapter.updateTimes();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        favoritesManager = new FavoritesManager(this);
        TextView tvEmpty = findViewById(R.id.tvEmpty);

        loadFavorites();

        adapter = new TimeZoneAdapter(favoriteZones,
                new TimeZoneAdapter.OnZoneListener() {
                    @Override
                    public void onRemove(int position) {
                        TimeZoneItem item = favoriteZones.get(position);
                        favoritesManager.removeFavorite(item.zoneId);
                        favoriteZones.remove(position);
                        adapter.notifyItemRemoved(position);
                        tvEmpty.setVisibility(
                                favoriteZones.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                    @Override
                    public void onFavorite(int position) {
                        onRemove(position);
                    }
                }, true);

        RecyclerView rv = findViewById(R.id.recyclerFavorites);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        tvEmpty.setVisibility(
                favoriteZones.isEmpty() ? View.VISIBLE : View.GONE);

        handler.post(clockTick);
    }

    private void loadFavorites() {
        favoriteZones.clear();
        Set<String> favIds = favoritesManager.getFavorites();
        List<TimeZoneItem> all = TimeZoneData.getPopularZones();
        for (TimeZoneItem zone : all) {
            if (favIds.contains(zone.zoneId)) {
                zone.isFavorite = true;
                favoriteZones.add(zone);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockTick);
    }
}