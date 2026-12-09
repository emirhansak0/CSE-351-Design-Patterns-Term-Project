package com.restaurant.observer;

import com.restaurant.order.Order;

/** Observer in the Observer pattern: gets notified whenever an order changes status. */
public interface OrderObserver {

    void onStatusChanged(Order order, String from, String to);
}
