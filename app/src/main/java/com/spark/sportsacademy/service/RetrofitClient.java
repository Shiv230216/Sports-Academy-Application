package com.spark.sportsacademy.service;

import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://api.razorpay.com/v1/";
    private static Retrofit retrofit = null;

    // TODO: Replace with your actual Razorpay API Key ID and Secret
    private static String apiKeyId = "rzp_test_YOUR_KEY_ID";
    private static String apiKeySecret = "YOUR_KEY_SECRET";

    public static Retrofit getClient() {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request().newBuilder()
                            .header("Authorization", Credentials.basic(apiKeyId, apiKeySecret))
                            .build();
                    return chain.proceed(request);
                })
                .build();

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}