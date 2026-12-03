package com.spark.sportsacademy.Services;

import android.app.Application;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.Manifest;

import com.onesignal.OneSignal;
import com.onesignal.debug.LogLevel;
import com.spark.sportsacademy.BuildConfig;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import androidx.core.content.ContextCompat;
import android.content.pm.PackageManager;

public class ApplicationClass extends Application {

    private static final String ONESIGNAL_APP_ID = BuildConfig.ONESIGNAL_APP_ID;

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Announcements";
            String description = "Notifications for important announcements";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("announcements", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();

        // Verbose logging only in debug builds
        boolean isDebuggable = (0 != (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE));
        OneSignal.getDebug().setLogLevel(isDebuggable ? LogLevel.VERBOSE : LogLevel.NONE);

        // OneSignal Initialization for SDK 5.4.2
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID);

        // Create Notification Channel
        createNotificationChannel();

        // Request notification permission
        requestNotificationPermission();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Check if permission already granted
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("OneSignal", "✓ Notification permission already granted");
            } else {
                // Request permission with continuation callback
                OneSignal.getNotifications().requestPermission(true, new kotlin.coroutines.Continuation<Boolean>() {
                    @Override
                    public kotlin.coroutines.CoroutineContext getContext() {
                        return kotlin.coroutines.EmptyCoroutineContext.INSTANCE;
                    }

                    @Override
                    public void resumeWith(Object result) {
                        try {
                            Boolean success = (Boolean) result;
                            if (success != null && success) {
                                android.util.Log.d("OneSignal", "✓ Permission granted");
                            } else {
                                android.util.Log.d("OneSignal", "✗ Permission denied");
                            }
                        } catch (Exception e) {
                            android.util.Log.e("OneSignal", "Permission error: " + e.getMessage());
                        }
                    }
                });
            }
        }
        // Android 12 and below: permission automatically granted
    }
}
