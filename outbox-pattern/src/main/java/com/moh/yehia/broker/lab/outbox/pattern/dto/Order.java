package com.moh.yehia.broker.lab.outbox.pattern.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table(name = "orders")
public record Order(
        @Id
        @Column("id")
        Long id,
        @Column("customer_name")
        String customerName,
        @Column("total")
        Double total,
        @Column("status")
        String status,
        @Column("created_at")
        Instant createdAt
) {
    public static Order from(OrderDTO orderDTO) {
        return new Order(
                null,
                orderDTO.customerName(),
                orderDTO.total(),
                EventType.ORDER_CREATED.name(),
                Instant.now()
        );
    }
}
