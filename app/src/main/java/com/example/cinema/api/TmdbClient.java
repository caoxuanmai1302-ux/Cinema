package com.example.cinema.api;

import android.content.Context;
import com.example.cinema.R;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class TmdbClient {
    private static Retrofit I;
    private TmdbClient(){}

    public static Retrofit get(Context ctx){
        if (I == null){
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BASIC);

            final String token = ctx.getString(R.string.tmdb_api_key);

            Interceptor auth = chain -> {
                Request req = chain.request().newBuilder()
                        .addHeader("Authorization","Bearer " + token)
                        .addHeader("Accept","application/json")
                        .build();
                return chain.proceed(req);
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(auth).addInterceptor(log)
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            I = new Retrofit.Builder()
                    .baseUrl("https://api.themoviedb.org/3/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return I;
    }
}
