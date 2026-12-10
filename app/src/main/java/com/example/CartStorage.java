package com.example;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads cart items in SharedPreferences so the cart survives an app restart.
 */
final class CartStorage {
    private static final String PREFS_NAME = "unibite_cart";
    private static final String KEY_ITEMS = "cart_items";
    private static final String FIELD_SEPARATOR = "\u001F";
    private static final String ITEM_SEPARATOR = "\n";

    private CartStorage() {
    }

    static void save(Context context, List<FoodItem> items) {
        if (context == null) {
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (FoodItem item : items) {
            if (item == null) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(ITEM_SEPARATOR);
            }
            builder.append(item.getItemId()).append(FIELD_SEPARATOR)
                    .append(clean(item.getName())).append(FIELD_SEPARATOR)
                    .append(item.getPrice()).append(FIELD_SEPARATOR)
                    .append(clean(item.getDescription())).append(FIELD_SEPARATOR)
                    .append(item.getCalories()).append(FIELD_SEPARATOR)
                    .append(item.getSaturatedFat()).append(FIELD_SEPARATOR)
                    .append(item.getFat()).append(FIELD_SEPARATOR)
                    .append(item.getQuantity());
        }
        preferences(context).edit().putString(KEY_ITEMS, builder.toString()).apply();
    }

    static List<FoodItem> load(Context context) {
        List<FoodItem> items = new ArrayList<>();
        if (context == null) {
            return items;
        }
        String raw = preferences(context).getString(KEY_ITEMS, "");
        if (raw == null || raw.trim().isEmpty()) {
            return items;
        }
        for (String record : raw.split(ITEM_SEPARATOR)) {
            FoodItem item = parseItem(record);
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static FoodItem parseItem(String record) {
        String[] fields = record.split(FIELD_SEPARATOR, -1);
        if (fields.length != 8) {
            return null;
        }
        try {
            FoodItem item = new FoodItem(
                    Integer.parseInt(fields[0]),
                    fields[1],
                    Integer.parseInt(fields[2]),
                    fields[3],
                    Integer.parseInt(fields[4]),
                    Integer.parseInt(fields[5]),
                    Integer.parseInt(fields[6])
            );
            int quantity = Integer.parseInt(fields[7]);
            item.setQuantity(quantity < 1 ? 1 : quantity);
            return item;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(ITEM_SEPARATOR, " ").replace(FIELD_SEPARATOR, " ");
    }
}
