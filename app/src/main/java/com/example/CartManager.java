package com.example;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the cart items shared across item detail and cart screens.
 * The items are cached in memory and saved to the phone, so they stay after a restart.
 */
public final class CartManager {
    private static final List<FoodItem> CART_ITEMS = new ArrayList<>();
    private static Context appContext;
    private static boolean loaded;

    private CartManager() {
    }

    /**
     * Binds the app context and loads the saved cart once.
     * Safe to call more than one time.
     */
    public static void attach(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        if (!loaded) {
            CART_ITEMS.clear();
            CART_ITEMS.addAll(CartStorage.load(appContext));
            loaded = true;
        }
    }

    public static List<FoodItem> getItems() {
        return CART_ITEMS;
    }

    public static boolean containsItem(String name) {
        if (name == null) {
            return false;
        }
        for (FoodItem item : CART_ITEMS) {
            if (name.equals(item.getName())) {
                return true;
            }
        }
        return false;
    }

    public static void addItem(FoodItem newItem) {
        if (newItem == null || newItem.getName() == null) {
            return;
        }
        for (FoodItem existing : CART_ITEMS) {
            if (newItem.getName().equals(existing.getName())) {
                existing.setQuantity(existing.getQuantity() + 1);
                save();
                return;
            }
        }
        CART_ITEMS.add(newItem);
        save();
    }

    public static void removeItemByName(String name) {
        if (name == null) {
            return;
        }
        for (int i = 0; i < CART_ITEMS.size(); i++) {
            if (name.equals(CART_ITEMS.get(i).getName())) {
                CART_ITEMS.remove(i);
                save();
                return;
            }
        }
    }

    public static int getSubtotal() {
        int total = 0;
        for (FoodItem item : CART_ITEMS) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }

    public static boolean isEmpty() {
        return CART_ITEMS.isEmpty();
    }

    public static void clear() {
        CART_ITEMS.clear();
        save();
    }

    /**
     * Writes the current items to the phone. Call this after a change made
     * directly on an item, for example a quantity change.
     */
    public static void save() {
        CartStorage.save(appContext, CART_ITEMS);
    }
}
