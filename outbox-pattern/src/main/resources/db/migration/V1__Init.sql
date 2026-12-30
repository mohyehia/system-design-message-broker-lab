create table if not exists orders
(
    id bigint generated always as identity primary key ,
    customer_name varchar(255) not null,
    total numeric(10,2) not null,
    created_at timestamp not null default now(),
    status varchar(50) not null
);