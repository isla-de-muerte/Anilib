package com.example.sonomi;

import android.app.Application;
import com.google.firebase.auth.FirebaseAuth;

public class SonomiApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        FirebaseAuth.getInstance().setLanguageCode("ru");
    }
}
