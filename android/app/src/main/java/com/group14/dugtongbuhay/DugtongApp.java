package com.group14.dugtongbuhay;

import android.app.Application;

/** Loads the records once when the app process starts. */
public class DugtongApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCore.start(this);
    }
}
