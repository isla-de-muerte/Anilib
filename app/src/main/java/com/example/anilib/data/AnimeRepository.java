package com.example.anilib.data;

import android.os.Handler;
import android.os.Looper;
import androidx.annotation.Nullable;
import com.example.anilib.data.model.AnimeFull;
import com.example.anilib.data.model.AnimeShort;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnimeRepository {
    public interface ListCallback { void onResult(List<AnimeShort> list); }
    public interface ItemCallback { void onResult(@Nullable AnimeFull item); }

    private final ShikimoriApi api = ApiClients.shikimori().create(ShikimoriApi.class);
    private final Handler main = new Handler(Looper.getMainLooper());

    public void popular(int page, ListCallback cb) {
        api.popular(page, 30, "popularity").enqueue(new Callback<List<AnimeShort>>() {
            @Override public void onResponse(Call<List<AnimeShort>> c, Response<List<AnimeShort>> r) {
                main.post(() -> cb.onResult(r.isSuccessful() && r.body()!=null ? r.body() : Collections.emptyList()));
            }
            @Override public void onFailure(Call<List<AnimeShort>> c, Throwable t) {
                main.post(() -> cb.onResult(Collections.emptyList()));
            }
        });
    }

    public void search(String q, int page, ListCallback cb) {
        api.search(q, page, 30, "popularity").enqueue(new Callback<List<AnimeShort>>() {
            @Override public void onResponse(Call<List<AnimeShort>> c, Response<List<AnimeShort>> r) {
                main.post(() -> cb.onResult(r.isSuccessful() && r.body()!=null ? r.body() : Collections.emptyList()));
            }
            @Override public void onFailure(Call<List<AnimeShort>> c, Throwable t) {
                main.post(() -> cb.onResult(Collections.emptyList()));
            }
        });
    }

    public void details(int id, ItemCallback cb) {
        api.details(id).enqueue(new Callback<AnimeFull>() {
            @Override public void onResponse(Call<AnimeFull> c, Response<AnimeFull> r) {
                main.post(() -> cb.onResult(r.body()));
            }
            @Override public void onFailure(Call<AnimeFull> c, Throwable t) { main.post(() -> cb.onResult(null)); }
        });
    }
}
