package com.moh.yehia.broker.lab.consumer;

import com.moh.yehia.broker.lab.consumer.config.MinistackContainer;
import com.moh.yehia.broker.lab.consumer.dto.EventDTO;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
public class EventListenerTest extends MinistackContainer {

    @Autowired
    private SqsAsyncClient sqsAsyncClient;

    private final JsonMapper jsonMapper = new JsonMapper();

    private static final String QUEUE_NAME = "system-design-lab";


    @Test
    void givenEventDTO_whenSend_thenConsumePublishedMessage(CapturedOutput output) {
        String queueURL = sqsAsyncClient.getQueueUrl(
                builder -> builder.queueName(QUEUE_NAME)
        ).join().queueUrl();

        var id = UUID.randomUUID().toString();

        var eventDTO = new EventDTO(id, "Hello from consumer-demo!");

        sqsAsyncClient.sendMessage(
                builder -> builder.queueUrl(queueURL).messageBody(jsonMapper.writeValueAsString(eventDTO))
        ).join();

        Awaitility.await().untilAsserted(() -> Assertions.assertThat(output)
                .isNotBlank()
                .contains("Received event: EventDTO[id=" + id + ", message=Hello from consumer-demo!]"));
    }

}
