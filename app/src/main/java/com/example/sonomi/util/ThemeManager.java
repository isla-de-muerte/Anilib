package com.example.sonomi.util;

import android.content.Context;
import android.content.SharedPreferences;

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

    /** Вызывает AppCompatDelegate с сохранённым режимом */
    public static void applySavedTheme(Context context) {
        AppCompatDelegate.setDefaultNightMode(getSavedMode(context));
    }

    /** Следующий режим для простого тумблера (системная -> тёмная -> светлая -> тёмная ...) */
    public static int nextToggle(int current) {
        if (current == AppCompatDelegate.MODE_NIGHT_YES) return AppCompatDelegate.MODE_NIGHT_NO;
        if (current == AppCompatDelegate.MODE_NIGHT_NO)  return AppCompatDelegate.MODE_NIGHT_YES;
        // FOLLOW_SYSTEM: при первом нажатии включаем тёмную
        return AppCompatDelegate.MODE_NIGHT_YES;
    }

    public static String humanReadableName(int mode) {
        switch (mode) {
            case AppCompatDelegate.MODE_NIGHT_YES: return "Тёмная";
            case AppCompatDelegate.MODE_NIGHT_NO:  return "Светлая";
            default: return "Системная";
        }
    }
}
