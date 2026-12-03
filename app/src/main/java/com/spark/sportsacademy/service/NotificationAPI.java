package com.spark.sportsacademy.service;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Url;

public interface NotificationAPI {
    @Headers({
            "Content-Type: application/json"
    })
    @POST
    Call<Void> sendNotification(@Url String url, @Body NotificationRequest notificationRequest);
}