package com.example.anilib.ui.favorites;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.anilib.data.FirebaseFavorites;
import com.example.anilib.data.model.AnimeShort;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Collections;
import java.util.List;

public class FavoritesViewModel extends ViewModel {

    public final MutableLiveData<Boolean> loading = new MutableLiveData<>(true);
    public final MutableLiveData<List<AnimeShort>> items = new MutableLiveData<>();

    private final FirebaseFavorites favs = new FirebaseFavorites();

    public void load() {
        String uid = FirebaseAuth.getInstance().getUid();

        if (uid == null) {
            loading.postValue(false);
            items.postValue(Collections.emptyList());
            return;
        }

        loading.postValue(true);

        favs.listenAll(uid, list -> {
            items.postValue(list);
            loading.postValue(false);
        });
    }
}