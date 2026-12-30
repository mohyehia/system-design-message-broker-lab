package com.moh.yehia.broker.lab.outbox.pattern.repository;

import com.moh.yehia.broker.lab.outbox.pattern.dto.Order;
import org.springframework.data.repository.ListCrudRepository;

public interface OrderRepository extends ListCrudRepository<Order, Long> {
}
