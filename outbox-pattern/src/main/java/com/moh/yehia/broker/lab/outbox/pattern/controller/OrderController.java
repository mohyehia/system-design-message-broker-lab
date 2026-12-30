package com.moh.yehia.broker.lab.outbox.pattern.controller;

import com.moh.yehia.broker.lab.outbox.pattern.dto.Order;
import com.moh.yehia.broker.lab.outbox.pattern.dto.OrderDTO;
import com.moh.yehia.broker.lab.outbox.pattern.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    @GetMapping
    List<Order> findAll() {
        log.info("Fetching all orders");
        return orderService.findAll();
    }

    @PostMapping
    public Order createOrder(@RequestBody OrderDTO orderDTO) {
        log.info("Creating new order");
        return orderService.save(orderDTO);
    }
}
