package org.example.service.api;
import org.example.model.Order;
/** Contract for processing an order payment. Implementations must either complete the payment or report failure. */
public interface PaymentProcessor { void process(Order order); }
