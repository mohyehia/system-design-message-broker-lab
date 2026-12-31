package com.moh.yehia.broker.lab.outbox.pattern.service;

import com.moh.yehia.broker.lab.outbox.pattern.dto.Order;
import com.moh.yehia.broker.lab.outbox.pattern.dto.OrderDTO;
import com.moh.yehia.broker.lab.outbox.pattern.dto.Outbox;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OrderRepository;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OutBoxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutBoxRepository outBoxRepository;
    private final JsonMapper jsonMapper;

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public OrderService(OrderRepository orderRepository, OutBoxRepository outBoxRepository, JsonMapper jsonMapper) {
        this.orderRepository = orderRepository;
        this.outBoxRepository = outBoxRepository;
        this.jsonMapper = jsonMapper;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order save(OrderDTO orderDTO) {
        var order = Order.from(orderDTO);
        Order savedOrder = orderRepository.save(order);
        log.info("Saved order: {}", savedOrder);
        var outboxRecord = new Outbox(
                null,
                String.valueOf(savedOrder.id()),
                savedOrder.status(),
                jsonMapper.writeValueAsString(savedOrder),
                null,
                Instant.now(),
                null,
                0
        );
        Outbox savedOutboxRecord = outBoxRepository.save(outboxRecord);
        log.info("Saved outbox record: {}", savedOutboxRecord);
        return savedOrder;
    }
}
