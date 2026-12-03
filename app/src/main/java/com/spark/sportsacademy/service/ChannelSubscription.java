package com.spark.sportsacademy.service;

import android.content.Context;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessaging;


public class ChannelSubscription {
    private static final String TAG = "FCM";

    // Method to subscribe to a topic
    public static void subscribeToTopic(Context context, String topicName) {
        FirebaseMessaging.getInstance().subscribeToTopic(topicName)
                .addOnCompleteListener(task -> {
                    String msg = "Subscribed to " + topicName + " topic";
                    if (!task.isSuccessful()) {
                        msg = "Subscription to " + topicName + " failed";
                    }
                    Log.d(TAG, msg);
                    //Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                });
    }

    // Method to unsubscribe from a topic
    public static void unsubscribeFromTopic(Context context, String topicName) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topicName)
                .addOnCompleteListener(task -> {
                    String msg = "Unsubscribed from " + topicName + " topic";
                    if (!task.isSuccessful()) {
                        msg = "Unsubscription from " + topicName + " failed";
                    }
                    Log.d(TAG, msg);
                    //Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                });
    }
}
