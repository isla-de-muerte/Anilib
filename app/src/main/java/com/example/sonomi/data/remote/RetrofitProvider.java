package com.example.sonomi.data.remote;

import android.os.Build;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import okhttp3.ConnectionSpec;
import okhttp3.Dispatcher;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.TlsVersion;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import com.example.sonomi.data.ShikimoriApi;

public final class RetrofitProvider {
    private RetrofitProvider() {}

    private static volatile ShikimoriApi INSTANCE;

    public static ShikimoriApi api() {
        if (INSTANCE == null) {
            synchronized (RetrofitProvider.class) {
                if (INSTANCE == null) {
                    INSTANCE = buildRetrofit().create(ShikimoriApi.class);
                }
            }
        }
        return INSTANCE;
    }

    private static Retrofit buildRetrofit() {
        // 1) Добавляем обязательные заголовки
        Interceptor headers = chain -> {
            Request req = chain.request().newBuilder()
                    .header("User-Agent",
                            // Сделай строку уникальной для приложения
                            "Sonomi/1.0 (Android " + Build.VERSION.RELEASE + "; " + Build.MANUFACTURER + " " + Build.MODEL + ")")
                    .header("Accept", "application/json")
                    .build();
            return chain.proceed(req);
        };

        // 2) Ретраи только на таймаутах (мягко, 2 попытки)
        Interceptor retryOnTimeout = new Interceptor() {
            @Override public Response intercept(Chain chain) throws IOException {
                int tries = 0;
                IOException last;
                long[] backoff = {300, 700}; // мс
                while (true) {
                    try {
                        return chain.proceed(chain.request());
                    } catch (IOException e) {
                        boolean isTimeout = (e instanceof SocketTimeoutException);
                        if (!isTimeout || tries >= backoff.length) throw e;
                        try { Thread.sleep(backoff[tries]); } catch (InterruptedException ignored) {}
                        tries++;
                        last = e;
                    }
                }
            }
        };

        // 3) Ограничение параллелизма для хоста
        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setMaxRequests(4);
        dispatcher.setMaxRequestsPerHost(2);

        // 4) Современный TLS (подстраховка)
        ConnectionSpec modernTls = new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
                .tlsVersions(TlsVersion.TLS_1_2, TlsVersion.TLS_1_3)
                .allEnabledCipherSuites()
                .build();

        OkHttpClient client = new OkHttpClient.Builder()
                .dispatcher(dispatcher)
                .addInterceptor(headers)
                .addInterceptor(retryOnTimeout)
                .retryOnConnectionFailure(true)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(35, TimeUnit.SECONDS)
                .writeTimeout(35, TimeUnit.SECONDS)
                .callTimeout(50, TimeUnit.SECONDS)
                .connectionSpecs(Arrays.asList(modernTls, ConnectionSpec.COMPATIBLE_TLS))
                .build();

        // ВАЖНО: с твоим интерфейсом baseUrl должен быть корнем сайта (у тебя пути уже включают "api/...")
        return new Retrofit.Builder()
                .baseUrl("https://shikimori.one/") // обязательно с хвостовым '/'
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
}
