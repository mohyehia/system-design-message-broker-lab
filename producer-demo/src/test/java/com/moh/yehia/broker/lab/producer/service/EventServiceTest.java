package com.moh.yehia.broker.lab.producer.service;

import com.moh.yehia.broker.lab.producer.config.MinistackContainer;
import com.moh.yehia.broker.lab.producer.dto.EventDTO;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.shaded.org.awaitility.Awaitility;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
public class EventServiceTest extends MinistackContainer {
    @Autowired
    private EventService eventService;

        @Autowired
        private SqsAsyncClient sqsAsyncClient;

        private final JsonMapper jsonMapper = new JsonMapper();

        private static final String QUEUE_NAME = "system-design-lab";

    @BeforeEach
    void setup() {
        sqsAsyncClient.createQueue(
                builder -> builder.queueName(QUEUE_NAME)
        ).join();
    }

    @Test
    void givenEventDTO_whenSend_thenMessageSent() {
        eventService.send(new EventDTO("1", "Hello from producer-demo!"));

        String queueURL = sqsAsyncClient.getQueueUrl(
                builder -> builder.queueName(QUEUE_NAME)
        ).join().queueUrl();

        var messages = Awaitility.await()
                .until(
                        () -> sqsAsyncClient.receiveMessage(
                                builder -> builder.queueUrl(queueURL).maxNumberOfMessages(1)
                        ).join().messages(),
                        received -> !received.isEmpty()
                );

        Assertions.assertThat(messages).isNotNull()
                .isNotEmpty()
                .hasSize(1);

        Assertions.assertThat(messages.getFirst()).isNotNull();

        var received = jsonMapper.readValue(messages.getFirst().body(), EventDTO.class);
        Assertions.assertThat(received).isNotNull();
        Assertions.assertThat(received.id()).isEqualTo("1");
        Assertions.assertThat(received.message()).isEqualTo("Hello from producer-demo!");

    }

    @AfterEach
    void cleanup() {
        String queueURL = sqsAsyncClient.getQueueUrl(
                builder -> builder.queueName(QUEUE_NAME)
        ).join().queueUrl();

        sqsAsyncClient.deleteQueue(builder -> builder.queueUrl(queueURL)).join();
    }
}
