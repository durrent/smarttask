package id.darrent.smarttask.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "SMARTTASK_PREF";
    private static final String KEY_DARK_MODE = "DARK_MODE";
    
    private SharedPreferences preferences;

    public PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isDarkMode() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean isDark) {
        preferences.edit().putBoolean(KEY_DARK_MODE, isDark).apply();
    }
}