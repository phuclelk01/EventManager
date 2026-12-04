
package com.example.eventmanager.utils;

import android.content.Context;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import com.example.eventmanager.cloud.FirebaseSyncManager;
import com.google.firebase.auth.FirebaseAuth;

public class AutoSyncUtils {

    private static final Handler handler =
            new Handler(Looper.getMainLooper());

    private static Runnable pendingTask;

    public static void synchronize(Context context) {

        Context appContext =
                context.getApplicationContext();

        appContext.getSharedPreferences(
                "cloud_sync", Context.MODE_PRIVATE
        ).edit().putBoolean("pending", true).apply();

        if (pendingTask != null) {

            handler.removeCallbacks(pendingTask);
        }

        pendingTask = () -> {

            if (!NetworkUtils.isNetworkAvailable(appContext)) {

                Log.d(
                        "AutoSync",
                        "Offline. Sync pending."
                );

                return;
            }

            if (FirebaseAuth.getInstance()
                    .getCurrentUser() == null) {

                return;
            }

            FirebaseSyncManager manager =
                    new FirebaseSyncManager(appContext);

            manager.syncAllData(
                    new FirebaseSyncManager.SyncCallback() {

                        @Override
                        public void onSuccess(String message) {

                            Log.d("AutoSync", message);
                        }

                        @Override
                        public void onFailure(String message) {

                            Log.e("AutoSync", message);

                            if ("Synchronization is already running"
                                    .equals(message)) {

                                synchronize(appContext);
                            }
                        }
                    }
            );
        };

        handler.postDelayed(pendingTask, 1000);
    }

    public static void retryPending(Context context) {

        boolean pending =
                context.getSharedPreferences(
                        "cloud_sync", Context.MODE_PRIVATE
                ).getBoolean("pending", false);

        if (pending) {

            synchronize(context);
        }
    }
}
