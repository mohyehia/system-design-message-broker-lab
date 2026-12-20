package com.moh.yehia.broker.lab.consumer.config;

import com.moh.yehia.broker.lab.consumer.dto.EventDTO;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EventListener {
    private static final Logger log = LoggerFactory.getLogger(EventListener.class);

    @SqsListener(value = "${aws.sqs.queue-name}", acknowledgementMode = "ON_SUCCESS")
    public void consumeEvent(EventDTO eventDTO) {
        log.info("Received event: {}", eventDTO);
    }
}
