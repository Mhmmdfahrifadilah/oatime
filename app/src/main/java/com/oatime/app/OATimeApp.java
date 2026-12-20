package com.oatime.app;

import android.app.Application;

public class OATimeApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SupabaseClient.init(this);
        Store.init(this);
        Reminders.createChannel(this);
    }
}
