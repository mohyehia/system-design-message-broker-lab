package com.moh.yehia.broker.lab.consumer.config;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.HttpWaitStrategy;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

import java.net.URI;
import java.time.Duration;

public abstract class MinistackContainer {
    static final GenericContainer<?> MINISTACK_CONTAINER;
    static {
        MINISTACK_CONTAINER = new GenericContainer<>(DockerImageName.parse("ministackorg/ministack:latest"))
                .withExposedPorts(4566)
                .withEnv("GATEWAY_PORT", "4566")
                .withEnv("LOG_LEVEL", "INFO")
                .waitingFor(new HttpWaitStrategy()
                        .forPath("/_ministack/health")
                        .forPort(4566)
                        .withStartupTimeout(Duration.ofSeconds(60))
                );
        MINISTACK_CONTAINER.start();
        var endpoint = URI.create("http://" + MINISTACK_CONTAINER.getHost()
                + ":" + MINISTACK_CONTAINER.getMappedPort(4566));
        try (var sqs = SqsAsyncClient.builder()
                .endpointOverride(endpoint)
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test", "test")))
                .build()) {
            sqs.createQueue(request -> request.queueName("system-design-lab"))
                    .join();
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.aws.endpoint", () -> "http://" + MINISTACK_CONTAINER.getHost() + ":" + MINISTACK_CONTAINER.getMappedPort(4566));
        registry.add("spring.cloud.aws.region.static", () -> "us-east-1");
    }
}
