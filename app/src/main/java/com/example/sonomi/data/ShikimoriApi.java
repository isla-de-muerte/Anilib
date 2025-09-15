package com.example.sonomi.data;

import com.example.sonomi.data.model.AnimeFull;
import com.example.sonomi.data.model.AnimeShort;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ShikimoriApi {
    @GET("api/animes")
    Call<List<AnimeShort>> popular(@Query("page") Integer page,
                                   @Query("limit") Integer limit,
                                   @Query("order") String order); // "popularity"

    @GET("api/animes")
    Call<List<AnimeShort>> search(@Query("search") String q,
                                  @Query("page") Integer page,
                                  @Query("limit") Integer limit,
                                  @Query("order") String order); // "popularity"

    @GET("api/animes/{id}")
    Call<AnimeFull> details(@Path("id") int id);
}
