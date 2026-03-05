package com.example.anilib;

import android.app.Application;
import com.google.firebase.auth.FirebaseAuth;

public class Anilib extends Application {
    @Override public void onCreate() {
        super.onCreate();
        FirebaseAuth.getInstance().setLanguageCode("ru");
    }
}
