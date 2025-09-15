package com.example.sonomi.ui.register;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RegisterViewModel extends ViewModel {
    public final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public final MutableLiveData<String> error = new MutableLiveData<>(null);
    public final MutableLiveData<FirebaseUser> user = new MutableLiveData<>(null);

    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public void signUp(String email, String pass) {
        loading.setValue(true);
        error.setValue(null);
        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(t -> {
                    loading.setValue(false);
                    if (t.isSuccessful()) {
                        user.setValue(auth.getCurrentUser());
                    } else {
                        error.setValue(t.getException()!=null ? t.getException().getMessage() : "Ошибка регистрации");
                    }
                });
    }
}
