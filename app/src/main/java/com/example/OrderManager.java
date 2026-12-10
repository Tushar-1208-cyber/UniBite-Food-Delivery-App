package com.example;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Keeps the details of the last placed order, so the cart screen and the
 * track order screen show the same order id and time.
 * The order is also saved on the phone, so it stays after a restart.
 */
public final class OrderManager {

    private static String lastOrderId = "";
    private static String lastOrderTime = "";
    private static int lastOrderTotal = 0;
    private static Context appContext;
    private static boolean loaded;

    private OrderManager() {
    }

    /**
     * Binds the app context and loads the saved order once.
     * Safe to call more than one time.
     */
    public static void attach(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        if (!loaded) {
            lastOrderId = OrderStorage.loadId(appContext);
            lastOrderTime = OrderStorage.loadTime(appContext);
            lastOrderTotal = OrderStorage.loadTotal(appContext);
            loaded = true;
        }
    }

    public static void placeOrder(int total) {
        lastOrderId = "#UNI" + (System.currentTimeMillis() % 100000);
        lastOrderTime = new SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.getDefault())
                .format(new Date());
        lastOrderTotal = total;
        OrderStorage.save(appContext, lastOrderId, lastOrderTime, lastOrderTotal);
        OrderHistory.add(appContext, new Order(lastOrderId, lastOrderTime, lastOrderTotal));
    }

    public static String getLastOrderId() {
        return lastOrderId;
    }

    public static String getLastOrderTime() {
        return lastOrderTime;
    }

    public static int getLastOrderTotal() {
        return lastOrderTotal;
    }

    public static boolean hasOrder() {
        return !lastOrderId.isEmpty();
    }
}
