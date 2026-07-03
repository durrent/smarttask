package id.darrent.smarttask;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import id.darrent.smarttask.utils.PreferenceManager;

public class SmartTaskApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        
        PreferenceManager pref = new PreferenceManager(this);
        if (pref.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
