create table work_item_agg(
    work_item_id uuid not null,
    aggregate_id int not null,
    primary key (work_item_id, aggregate_id),
    date_committed timestamp not null default current_timestamp,
    data jsonb not null
);
