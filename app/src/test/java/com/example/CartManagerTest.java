package com.example;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class CartManagerTest {

    @Before
    public void clearCart() {
        CartManager.clear();
    }

    private FoodItem item(String name, int price) {
        return new FoodItem(name.hashCode(), name, price, "", 0, 0, 0);
    }

    @Test
    public void addItem_addsNewItemOnce() {
        CartManager.addItem(item("Pizza", 199));

        assertEquals(1, CartManager.getItems().size());
        assertTrue(CartManager.containsItem("Pizza"));
    }

    @Test
    public void addItem_sameName_raisesQuantity() {
        CartManager.addItem(item("Pizza", 199));
        CartManager.addItem(item("Pizza", 199));

        assertEquals(1, CartManager.getItems().size());
        assertEquals(2, CartManager.getItems().get(0).getQuantity());
    }

    @Test
    public void subtotal_multipliesPriceWithQuantity() {
        CartManager.addItem(item("Pizza", 199));
        CartManager.addItem(item("Pizza", 199));
        CartManager.addItem(item("Espresso", 59));

        assertEquals(199 * 2 + 59, CartManager.getSubtotal());
    }

    @Test
    public void removeItemByName_removesTheItem() {
        CartManager.addItem(item("Pizza", 199));
        CartManager.removeItemByName("Pizza");

        assertFalse(CartManager.containsItem("Pizza"));
        assertTrue(CartManager.isEmpty());
    }

    @Test
    public void clear_emptiesTheCart() {
        CartManager.addItem(item("Pizza", 199));
        CartManager.clear();

        assertTrue(CartManager.isEmpty());
        assertEquals(0, CartManager.getSubtotal());
    }

    @Test
    public void containsItem_nullName_isFalse() {
        assertFalse(CartManager.containsItem(null));
    }
}
