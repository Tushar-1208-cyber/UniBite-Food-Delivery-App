package com.example;

import android.app.Application;

/**
 * Loads the saved cart and the saved order from the phone when the app process starts.
 */
public class UniBiteApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        CartManager.attach(this);
        OrderManager.attach(this);
    }
}
