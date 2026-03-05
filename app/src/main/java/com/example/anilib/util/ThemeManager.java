package com.example.anilib.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

public final class ThemeManager {

    private static final String KEY_THEME_MODE = "theme_mode";

    private ThemeManager() {}

    public static int getSavedMode(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(
                context.getApplicationContext());
        return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public static void setMode(Context context, int mode) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(
                context.getApplicationContext());
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
    }

    public static void applySavedTheme(Context context) {
        AppCompatDelegate.setDefaultNightMode(getSavedMode(context));
    }

    public static int nextToggle(int current) {
        if (current == AppCompatDelegate.MODE_NIGHT_YES) {
            return AppCompatDelegate.MODE_NIGHT_NO;
        }
        if (current == AppCompatDelegate.MODE_NIGHT_NO) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
        return AppCompatDelegate.MODE_NIGHT_YES;
    }

    public static String humanReadableName(int mode) {
        switch (mode) {
            case AppCompatDelegate.MODE_NIGHT_YES:
                return "Тёмная";
            case AppCompatDelegate.MODE_NIGHT_NO:
                return "Светлая";
            default:
                return "Системная";
        }
    }

    public static boolean isDarkModeActive(Context context) {
        int savedMode = getSavedMode(context);
        if (savedMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            int mask = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return mask == Configuration.UI_MODE_NIGHT_YES;
        }
        return savedMode == AppCompatDelegate.MODE_NIGHT_YES;
    }
}