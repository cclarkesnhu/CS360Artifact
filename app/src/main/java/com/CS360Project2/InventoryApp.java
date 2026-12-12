package com.CS360Project2;

import android.app.Application;

public class InventoryApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannels(this);
    }
}