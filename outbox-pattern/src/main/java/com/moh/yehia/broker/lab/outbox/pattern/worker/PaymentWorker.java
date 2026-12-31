package com.moh.yehia.broker.lab.outbox.pattern.worker;

import com.moh.yehia.broker.lab.outbox.pattern.dto.EventType;
import com.moh.yehia.broker.lab.outbox.pattern.dto.Order;
import com.moh.yehia.broker.lab.outbox.pattern.dto.Outbox;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OrderRepository;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OutBoxRepository;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Component
public class PaymentWorker {
    private static final Logger log = LoggerFactory.getLogger(PaymentWorker.class);
    private final OrderRepository orderRepository;
    private final OutBoxRepository outBoxRepository;
    private final JsonMapper jsonMapper;

    public PaymentWorker(OrderRepository orderRepository, OutBoxRepository outBoxRepository, JsonMapper jsonMapper) {
        this.orderRepository = orderRepository;
        this.outBoxRepository = outBoxRepository;
        this.jsonMapper = jsonMapper;
    }


    @SqsListener("${sqs.payment-processing-queue}")
    @Transactional
    public void handleMessage(Message<Order> message) {
        // Process the message
        log.info("PaymentWorker :: Received message payload: {}", message.getPayload());
        log.info("PaymentWorker :: Received message headers: {}", message.getHeaders());

        Order receivedOrder = message.getPayload();
        var order = orderRepository.findById(receivedOrder.id())
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + receivedOrder.id()));
        var updatedOrder = new Order(
                order.id(),
                order.customerName(),
                order.total(),
                EventType.ORDER_PAID.name(),
                order.createdAt()
        );
        orderRepository.save(updatedOrder);
        log.info("Order updated: {}", updatedOrder);
        var outboxRecord = new Outbox(
                null,
                String.valueOf(updatedOrder.id()),
                updatedOrder.status(),
                jsonMapper.writeValueAsString(updatedOrder),
                String.valueOf(message.getHeaders()),
                Instant.now(),
                null,
                0
        );
        outBoxRepository.save(outboxRecord);
        log.info("new Outbox entry created: {}", outboxRecord);
    }
}
