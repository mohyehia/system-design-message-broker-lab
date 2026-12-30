package com.moh.yehia.broker.lab.consumer;

import com.moh.yehia.broker.lab.consumer.config.ManualEventListener;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageResponse;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

@SpringBootApplication
public class ConsumerDemoApplication {

    static void main(String[] args) {
        SpringApplication.run(ConsumerDemoApplication.class, args);
    }

}

//@Component
class ApplicationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ApplicationRunner.class);

    private final ManualEventListener manualEventListener;
    private final SqsAsyncClient sqsAsyncClient;

    public ApplicationRunner(ManualEventListener manualEventListener, SqsAsyncClient sqsAsyncClient) {
        this.manualEventListener = manualEventListener;
        this.sqsAsyncClient = sqsAsyncClient;
    }

    @Override
    public void run(String @NonNull ... args) throws Exception {
//        String queueURL = sqsAsyncClient.createQueue(CreateQueueRequest.builder()
//                .queueName("manual-consuming-queue")
//                .build()).join().queueUrl();

        String queueURL = "http://localhost:4566/000000000000/manual-consuming-queue";

        log.info("Start receiving from the queue =>{}", queueURL);
//        ReceiveMessageResponse receiveMessageResponse = manualEventListener.receiveMessages(queueURL);
//        log.info("receiveMessageResponse => {}", receiveMessageResponse);
//        for (var message : receiveMessageResponse.messages()) {
//            log.info("Received message => {}", message);
//            sqsAsyncClient.deleteMessage(builder -> builder.queueUrl(queueURL).receiptHandle(message.receiptHandle()));
//        }

        manualEventListener.sendBatch(queueURL);

        log.info("All batches have been sent to the queue!");

        ReceiveMessageResponse receiveMessageResponse = manualEventListener.receiveMessages(queueURL);
        log.info("receiveMessageResponse => {}", receiveMessageResponse);
        for (var message : receiveMessageResponse.messages()) {
            log.info("Received message => {}", message);
            DeleteMessageResponse deleteMessageResponse = sqsAsyncClient.deleteMessage(builder -> builder.queueUrl(queueURL).receiptHandle(message.receiptHandle())).join();
            log.info("Deleted message => {}", deleteMessageResponse);
        }

    }
}