package com.moh.yehia.broker.lab.producer.controller;

import com.moh.yehia.broker.lab.producer.dto.EventDTO;
import com.moh.yehia.broker.lab.producer.service.EventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class TestController {
    private final EventService eventService;

    public TestController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    String sendMessage() {
        eventService.send(new EventDTO(UUID.randomUUID().toString(), "Hello from producer-demo!"));
        return "Message sent!";
    }
}
