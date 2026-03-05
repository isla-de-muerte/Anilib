package com.example.anilib.ui.register;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.anilib.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterFragment extends Fragment {

    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();

        // Toolbar со стрелкой «назад»
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        toolbar.setNavigationOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_register_to_login));

        EditText emailEt = view.findViewById(R.id.et_email);
        EditText passwordEt = view.findViewById(R.id.et_password);
        EditText confirmEt = view.findViewById(R.id.et_confirm);
        Button btnRegister = view.findViewById(R.id.btn_register);

        btnRegister.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String pass = passwordEt.getText().toString();
            String confirm = confirmEt.getText().toString();

            if (TextUtils.isEmpty(email)) {
                emailEt.setError(getString(R.string.required));
                return;
            }
            if (TextUtils.isEmpty(pass) || pass.length() < 6) {
                passwordEt.setError(getString(R.string.min_6_chars));
                return;
            }
            if (!pass.equals(confirm)) {
                confirmEt.setError(getString(R.string.passwords_not_match));
                return;
            }

            view.setEnabled(false);
            auth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        view.setEnabled(true);
                        if (task.isSuccessful()) {
                            Toast.makeText(requireContext(), R.string.register_success, Toast.LENGTH_SHORT).show();
                            // после регистрации — в Home
                            NavHostFragment.findNavController(this)
                                    .navigate(R.id.action_register_to_home);
                        } else {
                            Toast.makeText(requireContext(),
                                    task.getException() != null ? task.getException().getLocalizedMessage() : getString(R.string.error),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
