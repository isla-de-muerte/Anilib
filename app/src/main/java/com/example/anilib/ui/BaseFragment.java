package com.example.anilib.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.anilib.util.ThemeManager;

public abstract class BaseFragment extends Fragment {

    // ✅ Конструктор с layout resource ID
    public BaseFragment(@LayoutRes int contentLayoutId) {
        super(contentLayoutId);
    }

    // Пустой конструктор для восстановления состояния
    public BaseFragment() {
        super();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        // Применяем текущую тему при аттаче фрагмента
        int mode = ThemeManager.getSavedMode(context);
        AppCompatDelegate.setDefaultNightMode(mode);
        super.onAttach(context);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Принудительно обновляем тему для всех view
        applyThemeToView(view);
    }

    private void applyThemeToView(View view) {
        if (view == null) return;

        // Рекурсивно применяем тему ко всем дочерним view
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyThemeToView(group.getChildAt(i));
            }
        }

        // Обновляем view
        view.invalidate();
        view.requestLayout();
    }

    // Вызывайте этот метод при переключении темы из ProfileFragment
    public void refreshTheme() {
        if (getView() != null) {
            applyThemeToView(getView());
        }
    }
}