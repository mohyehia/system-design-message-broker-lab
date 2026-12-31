package com.moh.yehia.broker.lab.outbox.pattern.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("outbox")
public record Outbox(
        @Column("id")
        @Id String id,
        @Column("aggregate_id")
        String aggregateId,
        @Column("event_type")
        String eventType,
        @Column("payload")
        String payload,
        @Column("headers")
        String headers,
        @Column("created_at")
        Instant createdAt,
        @Column("published_at")
        Instant publishedAt,
        @Column("retry_count")
        int retryCount
) {
}
