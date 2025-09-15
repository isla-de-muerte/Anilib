package com.example.sonomi.ui.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.sonomi.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginFragment extends Fragment {
    private LoginViewModel vm;

    public LoginFragment() { super(R.layout.fragment_login); }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(LoginViewModel.class);

        TextInputEditText etEmail = v.findViewById(R.id.etEmail);
        TextInputEditText etPass  = v.findViewById(R.id.etPass);
        MaterialButton btnLogin   = v.findViewById(R.id.btnLogin);
        MaterialButton btnGoReg   = v.findViewById(R.id.btnGoRegister);
        ProgressBar progress      = v.findViewById(R.id.progress);

        vm.loading.observe(getViewLifecycleOwner(), l -> progress.setVisibility(l ? View.VISIBLE : View.GONE));
        vm.error.observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(requireContext(), getString(R.string.auth_failed, err), Toast.LENGTH_LONG).show();
        });
        vm.user.observe(getViewLifecycleOwner(), u -> {
            if (u != null) Navigation.findNavController(v).navigate(R.id.action_login_to_home);
        });

        btnLogin.setOnClickListener(view -> {
            String email = etEmail.getText()!=null?etEmail.getText().toString().trim():"";
            String pass  = etPass.getText()!=null?etPass.getText().toString().trim():"";
            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
                Toast.makeText(requireContext(), R.string.fill_all, Toast.LENGTH_SHORT).show(); return;
            }
            vm.signIn(email, pass);
        });

        btnGoReg.setOnClickListener(view ->
                Navigation.findNavController(v).navigate(R.id.action_login_to_register)
        );
    }
}
