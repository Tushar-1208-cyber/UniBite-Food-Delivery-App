package com.example;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OrderManagerTest {

    @Test
    public void placeOrder_createsIdTimeAndTotal() {
        OrderManager.placeOrder(250);

        assertTrue(OrderManager.hasOrder());
        assertTrue(OrderManager.getLastOrderId().startsWith("#UNI"));
        assertEquals(5, OrderManager.getLastOrderId().length() - 4);
        assertFalse(OrderManager.getLastOrderTime().isEmpty());
        assertEquals(250, OrderManager.getLastOrderTotal());
    }
}
