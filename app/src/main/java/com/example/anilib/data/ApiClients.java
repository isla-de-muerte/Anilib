package com.example.anilib.data;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClients {
    private static Retrofit shiki;

    public static Retrofit shikimori() {
        if (shiki == null) {
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BASIC);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(userAgentInterceptor())
                    .addInterceptor(log)
                    .build();

            shiki = new Retrofit.Builder()
                    .baseUrl("https://shikimori.one/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return shiki;
    }

    private static Interceptor userAgentInterceptor() {
        return chain -> {
            Request req = chain.request().newBuilder()
                    .header("User-Agent", "Sonomi/1.0 (Android)")
                    .build();
            return chain.proceed(req);
        };
    }
}
