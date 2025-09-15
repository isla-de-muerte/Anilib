// NetworkModule.java
package com.example.sonomi.data.remote;

import android.os.Build;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import okhttp3.Dispatcher;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ConnectionSpec;
import okhttp3.TlsVersion;
import okhttp3.ConnectionSpec.Builder;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class NetworkModule {
    private static Retrofit retrofit;

    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            // 1) Заголовки
            Interceptor uaInterceptor = chain -> {
                Request original = chain.request();
                Request req = original.newBuilder()
                        .header("User-Agent",
                                "Sonomi/1.0 (Android " + Build.VERSION.RELEASE + "; " + Build.MANUFACTURER + " " + Build.MODEL + ")")
                        .header("Accept", "application/json")
                        .build();
                return chain.proceed(req);
            };

            // 2) Ограничение параллелизма
            Dispatcher dispatcher = new Dispatcher();
            dispatcher.setMaxRequests(4);
            dispatcher.setMaxRequestsPerHost(2);

            // 3) Современный TLS (подстраховка)
            ConnectionSpec modernTls = new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS)
                    .tlsVersions(TlsVersion.TLS_1_2, TlsVersion.TLS_1_3)
                    .allEnabledCipherSuites()
                    .build();

            OkHttpClient client = new OkHttpClient.Builder()
                    .dispatcher(dispatcher)
                    .addInterceptor(uaInterceptor)
                    .retryOnConnectionFailure(true)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .callTimeout(45, TimeUnit.SECONDS)
                    .connectionSpecs(Arrays.asList(modernTls, ConnectionSpec.COMPATIBLE_TLS))
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://shikimori.one/api/") // важно: с хвостовым '/'
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
