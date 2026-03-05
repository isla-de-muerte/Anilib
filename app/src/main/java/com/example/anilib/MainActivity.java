package com.example.anilib;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.anilib.util.ThemeManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ✅ ПРИМЕНЯЕМ ТЕМУ ПЕРЕД super.onCreate()
        ThemeManager.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация NavController
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        bottomNav = findViewById(R.id.bottom_nav);

        if (bottomNav != null && navController != null) {
            NavigationUI.setupWithNavController(bottomNav, navController);

            // Скрываем bottom nav на экранах авторизации
            navController.addOnDestinationChangedListener(
                    (controller, destination, args) -> {
                        int id = destination.getId();
                        boolean hide = (id == R.id.loginFragment
                                || id == R.id.registerFragment
                                || id == R.id.authGateFragment);
                        bottomNav.setVisibility(hide ? View.GONE : View.VISIBLE);
                    });
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Принудительно применяем тему при изменении конфигурации
        ThemeManager.applySavedTheme(this);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController != null && navController.navigateUp()
                || super.onSupportNavigateUp();
    }

    // ✅ Метод для полного перезапуска активности с новой темой
    public void restartWithNewTheme() {
        Intent intent = getIntent();
        finish();
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}