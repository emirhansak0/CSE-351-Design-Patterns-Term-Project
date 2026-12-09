package com.restaurant.order.state;

import com.restaurant.order.Order;

/**
 * State in the State pattern: defines the lifecycle operations whose behaviour
 * depends on the order's current status.
 */
public interface OrderState {

    /** Moves the order forward in its lifecycle, or throws if that is not allowed. */
    void next(Order order);

    /** Cancels the order, or throws if that is not allowed in this state. */
    void cancel(Order order);

    /** @return status name such as "PLACED" */
    String getName();
}
