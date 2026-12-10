package com.example;

/**
 * One placed order: its id, its time and its total in rupees.
 */
public class Order {
    private final String id;
    private final String time;
    private final int total;

    public Order(String id, String time, int total) {
        this.id = id == null ? "" : id;
        this.time = time == null ? "" : time;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public String getTime() {
        return time;
    }

    public int getTotal() {
        return total;
    }
}
