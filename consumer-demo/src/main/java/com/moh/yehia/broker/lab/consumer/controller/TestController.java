package com.moh.yehia.broker.lab.consumer.controller;

import com.moh.yehia.broker.lab.consumer.config.FifoProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class TestController {
    private final FifoProducer fifoProducer;
    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    public TestController(FifoProducer fifoProducer) {
        this.fifoProducer = fifoProducer;
    }

    @GetMapping("/send-batch")
    String sendBatch() {
        log.info("Sending batch messages");
        fifoProducer.sendBatchMessages();
        log.info("Batch messages sent");
        return "Batch messages sent";
    }

}
