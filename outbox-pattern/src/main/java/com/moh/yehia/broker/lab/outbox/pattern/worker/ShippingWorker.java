package com.moh.yehia.broker.lab.outbox.pattern.worker;

import com.moh.yehia.broker.lab.outbox.pattern.dto.EventType;
import com.moh.yehia.broker.lab.outbox.pattern.dto.Order;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OrderRepository;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class ShippingWorker {
    private static final Logger log = LoggerFactory.getLogger(ShippingWorker.class);

    private final OrderRepository orderRepository;

    public ShippingWorker(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @SqsListener("${sqs.shipping-processing-queue}")
    public void handleMessage(Message<Order> message) {
        log.info("ShippingWorker :: Received message payload: {}", message.getPayload());
        Order receivedOrder = message.getPayload();
        var order = orderRepository.findById(receivedOrder.id())
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + receivedOrder.id()));
        var updatedOrder = new Order(
                order.id(),
                order.customerName(),
                order.total(),
                EventType.ORDER_SHIPPED.name(),
                order.createdAt()
        );
        orderRepository.save(updatedOrder);

    }
}
