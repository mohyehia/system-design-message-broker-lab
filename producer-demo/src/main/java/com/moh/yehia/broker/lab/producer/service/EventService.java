package com.moh.yehia.broker.lab.producer.service;

import com.moh.yehia.broker.lab.producer.dto.EventDTO;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EventService {
    private final SqsTemplate sqsTemplate;

    @Value("${aws.sqs.queue-name}")
    private String queueName;

    public EventService(SqsTemplate sqsTemplate) {
        this.sqsTemplate = sqsTemplate;
    }

    public void send(EventDTO eventDTO) {
        sqsTemplate.send(queueName, eventDTO);
    }
}
