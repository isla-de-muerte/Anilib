package com.example.sonomi.ui.home;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.sonomi.data.AnimeRepository;
import com.example.sonomi.data.model.AnimeShort;
import java.util.List;

public class HomeViewModel extends ViewModel {
    private final AnimeRepository repo = new AnimeRepository();
    public final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public final MutableLiveData<String> section = new MutableLiveData<>("");
    public final MutableLiveData<List<AnimeShort>> items = new MutableLiveData<>();

    public void loadPopular() {
        section.postValue("Популярное");
        loading.postValue(true);
        repo.popular(1, result -> { items.postValue(result); loading.postValue(false); });
    }

    public void search(String q) {
        section.postValue("Поиск: " + q);
        loading.postValue(true);
        repo.search(q, 1, result -> { items.postValue(result); loading.postValue(false); });
    }
}
