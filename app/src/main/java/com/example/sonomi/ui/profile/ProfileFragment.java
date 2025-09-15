package com.example.sonomi.ui.profile;

import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.sonomi.R;
import com.example.sonomi.util.ThemeManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    private static final int ID_TOGGLE_THEME = R.id.action_toggle_theme;
    private static final int ID_SIGN_OUT     = R.id.action_sign_out;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Подставляем e-mail юзера
        TextView tvHello   = view.findViewById(R.id.tvHello);
        TextView tvInitial = view.findViewById(R.id.tvInitial);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            // На всякий случай: если вдруг попали сюда без авторизации — уводим на gate
            goAuthGate();
            return;
        }

        String email = user.getEmail();
        if (TextUtils.isEmpty(email)) {
            email = getString(R.string.unknown_email);
        }
        // "Привет, <email>"
        tvHello.setText(getString(R.string.hello_email, email));

        // Инициал (первая буква имени/почты)
        String display = user.getDisplayName();
        String initial = null;
        if (!TextUtils.isEmpty(display)) {
            initial = String.valueOf(display.trim().charAt(0));
        } else if (!TextUtils.isEmpty(email)) {
            // берём символ до '@', либо первый символ всей строки
            int at = email.indexOf('@');
            String base = (at > 0) ? email.substring(0, at) : email;
            if (!TextUtils.isEmpty(base)) {
                initial = String.valueOf(base.charAt(0));
            }
        }
        tvInitial.setText(initial != null ? initial.toUpperCase() : "?");

        // --- Переключатель темы
        SwitchMaterial switchTheme = view.findViewById(R.id.switchTheme);
        int savedMode = ThemeManager.getSavedMode(requireContext());
        boolean isDarkNow = (savedMode == AppCompatDelegate.MODE_NIGHT_YES)
                || (savedMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM && isSystemInDark());
        switchTheme.setChecked(isDarkNow);
        switchTheme.setOnCheckedChangeListener((button, isChecked) -> {
            int newMode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            ThemeManager.setMode(requireContext(), newMode);
            AppCompatDelegate.setDefaultNightMode(newMode);
        });

        // --- Кнопка «Выйти»
        MaterialButton btnSignOut = view.findViewById(R.id.btnSignOut);
        if (btnSignOut != null) {
            btnSignOut.setOnClickListener(v -> doSignOutAndGoAuthGate());
        }

        // Если у вас ещё есть пункты меню в тулбаре активити — раскомментируйте:
        // attachMenuToActivityToolbar();
    }

    private void attachMenuToActivityToolbar() {
        MenuHost host = requireActivity();
        host.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                menu.clear();
                inflater.inflate(R.menu.menu_profile, menu);
                updateToggleTitle(menu);
            }
            @Override public void onPrepareMenu(@NonNull Menu menu) { updateToggleTitle(menu); }
            @Override public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == ID_TOGGLE_THEME) { toggleTheme(); return true; }
                if (item.getItemId() == ID_SIGN_OUT)     { doSignOutAndGoAuthGate(); return true; }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void updateToggleTitle(@NonNull Menu menu) {
        MenuItem toggle = menu.findItem(ID_TOGGLE_THEME);
        if (toggle != null) toggle.setTitle(nextThemeTitle());
    }

    private void toggleTheme() {
        int current = ThemeManager.getSavedMode(requireContext());
        int newMode = ThemeManager.nextToggle(current);
        ThemeManager.setMode(requireContext(), newMode);
        AppCompatDelegate.setDefaultNightMode(newMode);
    }

    private void doSignOutAndGoAuthGate() {
        FirebaseAuth.getInstance().signOut();
        goAuthGate();
    }

    private void goAuthGate() {
        NavController nav = NavHostFragment.findNavController(this);
        NavOptions opts = new NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build();
        nav.navigate(R.id.authGateFragment, null, opts);
    }

    private boolean isSystemInDark() {
        int mask = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private String nextThemeTitle() {
        int current = ThemeManager.getSavedMode(requireContext());
        return (current == AppCompatDelegate.MODE_NIGHT_YES)
                ? getString(R.string.light_theme)
                : getString(R.string.dark_theme);
    }
}
