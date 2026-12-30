package com.moh.yehia.broker.lab.outbox.pattern.dto;

public record OrderDTO(String customerName, String status, Double total) {
}
