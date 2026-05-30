package com.shopease.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

public class PreferencesManager {
    private static PreferencesManager instance;
    private final SharedPreferences prefs;
    private final Context context;

    private PreferencesManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized PreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferencesManager(context);
        }
        return instance;
    }

    public void setLoggedIn(boolean isLoggedIn) {
        prefs.edit().putBoolean(Constants.KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    public void setUserId(String userId) {
        prefs.edit().putString(Constants.KEY_USER_ID, userId).apply();
    }

    public String getUserId() {
        return prefs.getString(Constants.KEY_USER_ID, null);
    }

    public void setUserEmail(String email) {
        prefs.edit().putString(Constants.KEY_USER_EMAIL, email).apply();
    }

    public String getUserEmail() {
        return prefs.getString(Constants.KEY_USER_EMAIL, null);
    }

    public void setUserName(String name) {
        prefs.edit().putString(Constants.KEY_USER_NAME, name).apply();
    }

    public String getUserName() {
        return prefs.getString(Constants.KEY_USER_NAME, null);
    }

    public void setDarkMode(boolean isDarkMode) {
        prefs.edit().putBoolean("dark_mode", isDarkMode).apply();
        int mode = isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public boolean isDarkMode() {
        int currentMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (currentMode == Configuration.UI_MODE_NIGHT_YES) {
            return true;
        }
        return prefs.getBoolean("dark_mode", false);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public void saveSearchQuery(String query) {
        String recent = prefs.getString("recent_searches", "");
        if (!recent.contains(query)) {
            recent = query + "," + recent;
            String[] parts = recent.split(",");
            StringBuilder sb = new StringBuilder();
            int max = Math.min(parts.length, 10);
            for (int i = 0; i < max; i++) {
                if (i > 0) sb.append(",");
                sb.append(parts[i]);
            }
            prefs.edit().putString("recent_searches", sb.toString()).apply();
        }
    }

    public String[] getRecentSearches() {
        String recent = prefs.getString("recent_searches", "");
        if (recent.isEmpty()) return new String[0];
        return recent.split(",");
    }

    public void clearRecentSearches() {
        prefs.edit().remove("recent_searches").apply();
    }

    public void setDeliveryFee(double fee) {
        prefs.edit().putFloat(Constants.DELIVERY_FEE, (float) fee).apply();
    }

    public double getDeliveryFee() {
        return prefs.getFloat(Constants.DELIVERY_FEE, (float) Constants.STANDARD_DELIVERY_FEE);
    }
}
