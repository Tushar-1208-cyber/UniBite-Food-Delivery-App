package com.example;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Saves the last placed order on the phone, so the track order screen can show it
 * after the app restarts.
 */
final class OrderStorage {
    private static final String PREFS_NAME = "unibite_order";
    private static final String KEY_ID = "order_id";
    private static final String KEY_TIME = "order_time";
    private static final String KEY_TOTAL = "order_total";

    private OrderStorage() {
    }

    static void save(Context context, String id, String time, int total) {
        if (context == null) {
            return;
        }
        prefs(context).edit()
                .putString(KEY_ID, id == null ? "" : id)
                .putString(KEY_TIME, time == null ? "" : time)
                .putInt(KEY_TOTAL, total)
                .apply();
    }

    static String loadId(Context context) {
        return read(context, KEY_ID, "");
    }

    static String loadTime(Context context) {
        return read(context, KEY_TIME, "");
    }

    static int loadTotal(Context context) {
        if (context == null) {
            return 0;
        }
        return prefs(context).getInt(KEY_TOTAL, 0);
    }

    private static String read(Context context, String key, String fallback) {
        if (context == null) {
            return fallback;
        }
        String value = prefs(context).getString(key, fallback);
        return value == null ? fallback : value;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
