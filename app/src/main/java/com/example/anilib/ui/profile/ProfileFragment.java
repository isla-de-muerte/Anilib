package com.example.anilib.ui.profile;

import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.anilib.MainActivity;
import com.example.anilib.R;
import com.example.anilib.util.ThemeManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Подставляем e-mail юзера ---
        TextView tvHello   = view.findViewById(R.id.tvHello);
        TextView tvInitial = view.findViewById(R.id.tvInitial);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            goAuthGate();
            return;
        }

        String email = user.getEmail();
        if (TextUtils.isEmpty(email)) {
            email = getString(R.string.unknown_email);
        }
        tvHello.setText(getString(R.string.hello_email, email));

        // Инициал
        String display = user.getDisplayName();
        String initial = null;
        if (!TextUtils.isEmpty(display)) {
            initial = String.valueOf(display.trim().charAt(0));
        } else if (!TextUtils.isEmpty(email)) {
            int at = email.indexOf('@');
            String base = (at > 0) ? email.substring(0, at) : email;
            if (!TextUtils.isEmpty(base)) {
                initial = String.valueOf(base.charAt(0));
            }
        }
        tvInitial.setText(initial != null ? initial.toUpperCase() : "?");

        // --- Переключатель темы ---
        SwitchMaterial switchTheme = view.findViewById(R.id.switchTheme);

        int savedMode = ThemeManager.getSavedMode(requireContext());
        boolean isDarkNow = (savedMode == AppCompatDelegate.MODE_NIGHT_YES)
                || (savedMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM && isSystemInDark());

        switchTheme.setChecked(isDarkNow);

        // ✅ ИСПРАВЛЕНИЕ: полный перезапуск активности
        switchTheme.setOnCheckedChangeListener((button, isChecked) -> {
            int newMode = isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO;

            // 1. Сохраняем
            ThemeManager.setMode(requireContext(), newMode);

            // 2. Применяем глобально
            AppCompatDelegate.setDefaultNightMode(newMode);

            // 3. ✅ Перезапускаем активность полностью
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).restartWithNewTheme();
            } else {
                requireActivity().recreate();
            }
        });

        // --- Кнопка «Выйти» ---
        MaterialButton btnSignOut = view.findViewById(R.id.btnSignOut);
        if (btnSignOut != null) {
            btnSignOut.setOnClickListener(v -> doSignOutAndGoAuthGate());
        }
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
}