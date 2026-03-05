package com.example.anilib.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.anilib.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthGateFragment extends Fragment {

    private boolean navigated = false; // защита от двойной навигации при рекреации

    public AuthGateFragment() {
        // Конструктор без аргументов обязателен для Fragment
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_auth_gate, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();

        // Защита от повторной навигации при повороте экрана
        if (navigated) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        NavController navController = NavHostFragment.findNavController(this);

        if (currentUser == null) {
            // Не авторизован → на экран логина
            navController.navigate(R.id.action_authGate_to_login);
        } else {
            // Авторизован → на домашний экран
            navController.navigate(R.id.action_authGate_to_home);
        }

        navigated = true;
    }
}