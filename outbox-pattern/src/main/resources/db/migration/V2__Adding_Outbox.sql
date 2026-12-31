create table if not exists outbox
(
    id           varchar(255) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    aggregate_id varchar(255) NOT NULL,
    event_type   VARCHAR(255) NOT NULL,
    payload      text        NOT NULL,
    headers      text,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    published_at TIMESTAMP    NULL,
    retry_count  int          not null default 0
);

create index if not exists idx_outbox_published_at on outbox (created_at) where published_at is null and retry_count < 5;