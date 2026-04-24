create table exchange_rate_snapshot (
    id uuid primary key,
    rate_date date not null,
    base_currency char(3) not null,
    external_timestamp timestamp,
    created_at timestamp not null default current_timestamp,
    valid_until timestamp,

    constraint uq_exchange_rate_snapshot_rate_date_base_currency
        unique (rate_date, base_currency)
);

create table exchange_rate (
    snapshot_id uuid not null
        references exchange_rate_snapshot(id) on delete cascade,
    currency char(3) not null,
    rate numeric(20, 10) not null,

    primary key (snapshot_id, currency)
);
