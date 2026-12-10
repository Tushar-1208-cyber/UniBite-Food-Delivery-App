package com.example;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Saves the user profile fields on the phone, so the app can show them even when
 * the Firebase database is not reachable.
 */
final class ProfileStore {
    private static final String PREFS_NAME = "unibite_profile";
    private static final String SEPARATOR = "\u001F";

    private ProfileStore() {
    }

    static void save(Context context, String uid, ReadWriteUserDetails details) {
        if (context == null || uid == null || details == null) {
            return;
        }
        String value = clean(details.fullname) + SEPARATOR
                + clean(details.address) + SEPARATOR
                + clean(details.mobilenumber);
        prefs(context).edit().putString(uid, value).apply();
    }

    static ReadWriteUserDetails load(Context context, String uid) {
        if (context == null || uid == null) {
            return null;
        }
        String raw = prefs(context).getString(uid, "");
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        String[] parts = raw.split(SEPARATOR, -1);
        if (parts.length != 3) {
            return null;
        }
        return new ReadWriteUserDetails(parts[0], parts[1], parts[2]);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(SEPARATOR, " ");
    }
}
