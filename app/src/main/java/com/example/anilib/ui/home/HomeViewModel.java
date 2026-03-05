package com.example.anilib.ui.home;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.anilib.data.AnimeRepository;
import com.example.anilib.data.model.AnimeShort;
import java.util.List;

public class HomeViewModel extends ViewModel {
    private final AnimeRepository repo;

    public final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public final MutableLiveData<String> section = new MutableLiveData<>("");
    public final MutableLiveData<List<AnimeShort>> items = new MutableLiveData<>();

    // Конструктор для тестирования (DI-friendly)
    public HomeViewModel() {
        this.repo = new AnimeRepository();
    }

    // Для тестов можно передать мок-репозиторий
    public HomeViewModel(AnimeRepository repository) {
        this.repo = repository;
    }

    public void loadPopular() {
        section.postValue("Популярное");
        loading.postValue(true);
        repo.popular(1, result -> {
            items.postValue(result);
            loading.postValue(false);
        });
    }

    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadPopular();
            return;
        }

        String q = query.trim();
        section.postValue("Поиск: " + q);
        loading.postValue(true);
        repo.search(q, 1, result -> {
            items.postValue(result);
            loading.postValue(false);
        });
    }
}