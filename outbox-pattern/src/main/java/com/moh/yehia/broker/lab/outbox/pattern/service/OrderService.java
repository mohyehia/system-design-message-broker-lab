package com.moh.yehia.broker.lab.outbox.pattern.service;

import com.moh.yehia.broker.lab.outbox.pattern.dto.Order;
import com.moh.yehia.broker.lab.outbox.pattern.dto.OrderDTO;
import com.moh.yehia.broker.lab.outbox.pattern.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order save(OrderDTO orderDTO) {
        var order = Order.from(orderDTO);
        return orderRepository.save(order);
    }
}
