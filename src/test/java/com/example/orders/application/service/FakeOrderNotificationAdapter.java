package com.example.orders.application.service;

import com.example.orders.application.port.out.OrderNotificationPort;
import com.example.orders.domain.model.Order;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador FALSO para tests: implementa el puerto de salida y solo "anota" lo que le piden.
 * Otro adaptador más del mismo puerto: el núcleo no nota la diferencia. Sin Mockito, sin magia.
 */
class FakeOrderNotificationAdapter implements OrderNotificationPort {

    final List<String> sent = new ArrayList<>();

    @Override
    public void notifyOrderConfirmed(Order order) {
        sent.add("CONFIRMED:" + order.id());
    }

    @Override
    public void notifyOrderCancelled(Order order) {
        sent.add("CANCELLED:" + order.id());
    }
}
