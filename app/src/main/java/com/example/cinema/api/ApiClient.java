package com.example.cinema.api;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.cinema.BuildConfig;
import com.example.cinema.R;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private ApiClient() {}

    private static final OkHttpClient OK = buildOkHttp();

    private static OkHttpClient buildOkHttp() {
        HttpLoggingInterceptor log = new HttpLoggingInterceptor();
        log.setLevel(BuildConfig.DEBUG ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.BASIC);

        Interceptor headers = chain -> {
            Request req = chain.request().newBuilder()
                    .addHeader("Accept", "application/json")
                    .addHeader("Accept-Language", "vi-VN,vi;q=0.9")
                    .build();
            return chain.proceed(req);
        };

        return new OkHttpClient.Builder()
                .addInterceptor(headers)
                .addInterceptor(log)
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    private static final Map<String, Retrofit> CACHE = new ConcurrentHashMap<>();

    private static String ensureSlash(@NonNull String baseUrl) {
        return baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    private static Retrofit retrofit(@NonNull String baseUrl) {
        String key = ensureSlash(baseUrl);
        return CACHE.computeIfAbsent(key, k -> new Retrofit.Builder()
                .baseUrl(k)
                .addConverterFactory(GsonConverterFactory.create())
                .client(OK)
                .build());
    }

    public static <T> T server(@NonNull Context ctx, @NonNull Class<T> svc) {
        Context app = ctx.getApplicationContext();
        String base = app.getString(R.string.api_base_url);
        return retrofit(base).create(svc);
    }

    public static <T> T svc(@NonNull String baseUrl, @NonNull Class<T> svc) {
        return retrofit(baseUrl).create(svc);
    }

    public static <T> T tmdb(@NonNull Context ctx, @NonNull Class<T> svc) {
        Context app = ctx.getApplicationContext();
        String base = app.getString(R.string.tmdb_base_url); // thêm vào strings.xml (bên dưới)
        return retrofit(base).create(svc);
    }
}
