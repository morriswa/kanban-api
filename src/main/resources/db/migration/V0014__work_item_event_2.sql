drop table work_item_event;
create table work_item_event(
    event_id uuid primary key default pg_catalog.gen_random_uuid(),
    board_id uuid not null,
    work_item_id int not null,
    event_type varchar(20) not null,
    date_committed timestamp not null default current_timestamp,
    data jsonb not null
);
