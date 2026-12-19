package com.moh.yehia.broker.lab.producer;

import com.moh.yehia.broker.lab.producer.config.MinistackContainer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.GetQueueAttributesResponse;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
public class SqsTest extends MinistackContainer {
    @Autowired
    private SqsAsyncClient sqsAsyncClient;

    @Test
    void testQueueOperations() {
        String queueURL = sqsAsyncClient.createQueue(
                builder -> builder.queueName("test-queue")
                        .attributes(
                                Map.of(
                                        QueueAttributeName.DELAY_SECONDS, "1",
                                        QueueAttributeName.MESSAGE_RETENTION_PERIOD, "86400",
                                        QueueAttributeName.VISIBILITY_TIMEOUT, "60"
                                )
                        )
        ).join().queueUrl();

        Assertions.assertThat(sqsAsyncClient.listQueues().join().queueUrls())
                .isNotNull()
                .isNotEmpty()
                .contains(queueURL);

        GetQueueAttributesResponse attributesResponse = sqsAsyncClient.getQueueAttributes(
                builder -> builder.queueUrl(queueURL).attributeNamesWithStrings("All")
        ).join();

        Assertions.assertThat(attributesResponse.attributes()).isNotNull()
                .isNotEmpty()
                .containsKey(QueueAttributeName.QUEUE_ARN)
                .containsKey(QueueAttributeName.DELAY_SECONDS)
                .containsKey(QueueAttributeName.MESSAGE_RETENTION_PERIOD)
                .containsKey(QueueAttributeName.VISIBILITY_TIMEOUT);

        assertThat(attributesResponse.attributes().get(QueueAttributeName.DELAY_SECONDS)).isEqualTo("1");
        assertThat(attributesResponse.attributes().get(QueueAttributeName.MESSAGE_RETENTION_PERIOD)).isEqualTo("86400");
        assertThat(attributesResponse.attributes().get(QueueAttributeName.VISIBILITY_TIMEOUT)).isEqualTo("60");

        sqsAsyncClient.deleteQueue(builder -> builder.queueUrl(queueURL)).join();

        Assertions.assertThat(sqsAsyncClient.listQueues().join().queueUrls())
                .isNotNull()
                .isEmpty();
    }
}
