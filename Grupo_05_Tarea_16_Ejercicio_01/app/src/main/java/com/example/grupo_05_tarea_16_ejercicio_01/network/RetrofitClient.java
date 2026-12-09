package com.example.grupo_05_tarea_16_ejercicio_01.network;

import android.content.Context;

import com.example.grupo_05_tarea_16_ejercicio_01.util.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente Retrofit singleton que adjunta automáticamente el token Bearer de SharedPreferences.
 */
public final class RetrofitClient {

    private static volatile Retrofit retrofit;
    private static String currentBaseUrl;

    private RetrofitClient() {
    }

    public static ApiService getApiService(Context context) {
        SessionManager session = new SessionManager(context);
        String baseUrl = session.getBaseUrl();

        if (retrofit == null || !baseUrl.equals(currentBaseUrl)) {
            synchronized (RetrofitClient.class) {
                if (retrofit == null || !baseUrl.equals(currentBaseUrl)) {
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(HttpLoggingInterceptor.Level.NONE);

                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(ApiConfig.CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
                            .readTimeout(ApiConfig.READ_TIMEOUT_SEC, TimeUnit.SECONDS)
                            .writeTimeout(ApiConfig.WRITE_TIMEOUT_SEC, TimeUnit.SECONDS)
                            .addInterceptor(chain -> {
                                Request original = chain.request();
                                String token = new SessionManager(context).getToken();
                                if (token != null && !token.isEmpty()) {
                                    Request authorized = original.newBuilder()
                                            .header("Authorization", "Bearer " + token)
                                            .build();
                                    return chain.proceed(authorized);
                                }
                                return chain.proceed(original);
                            })
                            .addInterceptor(logging)
                            .build();

                    retrofit = new Retrofit.Builder()
                            .baseUrl(baseUrl)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    currentBaseUrl = baseUrl;
                }
            }
        }
        return retrofit.create(ApiService.class);
    }

    public static void reset() {
        retrofit = null;
        currentBaseUrl = null;
    }

    public static ApiService crearApiSincronizacion(String baseUrl, String token) {

        OkHttpClient client = new OkHttpClient.Builder()

                .connectTimeout(ApiConfig.CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.READ_TIMEOUT_SEC, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.WRITE_TIMEOUT_SEC, TimeUnit.SECONDS)

                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder().header(
                            "Authorization", "Bearer " + token).build();
                    return chain.proceed(request);
                }).build();

        return new Retrofit.Builder().baseUrl(baseUrl).client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build().create(ApiService.class);
    }

}
