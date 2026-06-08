package com.example.timezoneconverter;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FavoritesManager {

    private static final String PREF_NAME = "timezone_favorites";
    private static final String KEY_FAVS  = "favorites";
    private final SharedPreferences prefs;

    public FavoritesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void addFavorite(String zoneId) {
        Set<String> favs = new HashSet<>(getFavorites());
        favs.add(zoneId);
        prefs.edit().putStringSet(KEY_FAVS, favs).apply();
    }

    public void removeFavorite(String zoneId) {
        Set<String> favs = new HashSet<>(getFavorites());
        favs.remove(zoneId);
        prefs.edit().putStringSet(KEY_FAVS, favs).apply();
    }

    public boolean isFavorite(String zoneId) {
        return getFavorites().contains(zoneId);
    }

    public Set<String> getFavorites() {
        return prefs.getStringSet(KEY_FAVS, new HashSet<>());
    }
}