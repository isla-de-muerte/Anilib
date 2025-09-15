package com.example.sonomi;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.sonomi.util.ThemeManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // применяем сохранённую тему ДО setContentView
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }

        bottomNav = findViewById(R.id.bottom_nav);

        if (bottomNav != null && navController != null) {
            // Если id пунктов меню совпадают с id фрагментов в nav_graph — это лучший вариант
            NavigationUI.setupWithNavController(bottomNav, navController);

            // Скрываем bottom nav на экранах авторизации
            navController.addOnDestinationChangedListener((controller, destination, args) -> {
                int id = destination.getId();
                boolean hide = (id == R.id.loginFragment
                        || id == R.id.registerFragment
                        || id == R.id.authGateFragment);
                bottomNav.setVisibility(hide ? View.GONE : View.VISIBLE);
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController != null && navController.navigateUp() || super.onSupportNavigateUp();
    }
}
