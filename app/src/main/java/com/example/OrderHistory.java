package com.example;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps every placed order on the phone, newest first, so the order history
 * screen can list them after a restart.
 */
public final class OrderHistory {
    private static final String PREFS_NAME = "unibite_order_history";
    private static final String KEY_ORDERS = "orders";
    private static final String FIELD_SEPARATOR = "\u001F";
    private static final String ORDER_SEPARATOR = "\n";
    private static final int MAX_ORDERS = 50;

    private OrderHistory() {
    }

    public static List<Order> getAll(Context context) {
        List<Order> orders = new ArrayList<>();
        if (context == null) {
            return orders;
        }
        String raw = prefs(context).getString(KEY_ORDERS, "");
        if (raw == null || raw.trim().isEmpty()) {
            return orders;
        }
        for (String record : raw.split(ORDER_SEPARATOR)) {
            Order order = parse(record);
            if (order != null) {
                orders.add(order);
            }
        }
        return orders;
    }

    public static void add(Context context, Order order) {
        if (context == null || order == null || order.getId().isEmpty()) {
            return;
        }
        List<Order> orders = getAll(context);
        orders.add(0, order);
        while (orders.size() > MAX_ORDERS) {
            orders.remove(orders.size() - 1);
        }
        save(context, orders);
    }

    private static void save(Context context, List<Order> orders) {
        StringBuilder builder = new StringBuilder();
        for (Order order : orders) {
            if (builder.length() > 0) {
                builder.append(ORDER_SEPARATOR);
            }
            builder.append(clean(order.getId())).append(FIELD_SEPARATOR)
                    .append(clean(order.getTime())).append(FIELD_SEPARATOR)
                    .append(order.getTotal());
        }
        prefs(context).edit().putString(KEY_ORDERS, builder.toString()).apply();
    }

    private static Order parse(String record) {
        String[] fields = record.split(FIELD_SEPARATOR, -1);
        if (fields.length != 3) {
            return null;
        }
        try {
            return new Order(fields[0], fields[1], Integer.parseInt(fields[2]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(ORDER_SEPARATOR, " ").replace(FIELD_SEPARATOR, " ");
    }
}
