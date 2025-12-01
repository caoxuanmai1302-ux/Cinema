package com.example.cinema.api;

import android.content.Context;
import com.example.cinema.util.Session;
import java.util.concurrent.TimeUnit;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiServerClient {
    private static Retrofit retrofit;
    private static final String BASE_URL = "http://10.0.2.2:3000/api/";

    public static Retrofit get(Context ctx){
        if (retrofit == null){
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BODY);

            Interceptor headers = chain -> {
                Request original = chain.request();
                Request.Builder b = original.newBuilder()
                        .addHeader("Accept","application/json");
                String token = new Session(ctx).token();
                if (token != null && !token.isEmpty()){
                    b.addHeader("Authorization","Bearer " + token);
                }
                return chain.proceed(b.build());
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(headers)
                    .addInterceptor(log)
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }
}
