package com.example.anilib.ui.details;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.anilib.data.AnimeRepository;
import com.example.anilib.data.FirebaseFavorites;
import com.example.anilib.data.model.AnimeFull;
import com.google.firebase.auth.FirebaseAuth;

public class DetailsViewModel extends ViewModel {
    private final AnimeRepository repo = new AnimeRepository();
    private final FirebaseFavorites favs = new FirebaseFavorites();
    public final MutableLiveData<AnimeFull> anime = new MutableLiveData<>();
    public final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public final MutableLiveData<Boolean> isFavorite = new MutableLiveData<>(false);
    private int currentId = 0;

    public void load(int id) {
        currentId = id;
        loading.postValue(true);
        repo.details(id, a -> {
            anime.postValue(a);
            loading.postValue(false);
            String uid = FirebaseAuth.getInstance().getUid();
            if (uid != null) favs.observeFavorite(uid, id, isFavorite::postValue);
        });
    }

    public void toggleFavorite() {
        String uid = FirebaseAuth.getInstance().getUid();
        AnimeFull a = anime.getValue();
        if (uid == null || a == null) return;
        if (Boolean.TRUE.equals(isFavorite.getValue())) {
            favs.remove(uid, currentId);
        } else {
            favs.add(uid, a);
        }
    }
}
