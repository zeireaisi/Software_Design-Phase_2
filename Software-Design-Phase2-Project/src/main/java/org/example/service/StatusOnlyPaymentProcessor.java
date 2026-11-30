package org.example.service;

import org.example.model.Order;
import org.example.service.api.PaymentProcessor;

/** Demonstration processor used by this in-memory project; it updates order status without contacting a bank. */
public class StatusOnlyPaymentProcessor implements PaymentProcessor {
    @Override public void process(Order order) { order.markPaid(); }
}
